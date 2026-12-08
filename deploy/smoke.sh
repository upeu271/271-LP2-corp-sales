#!/usr/bin/env bash
# Prueba de humo (semana 14): ¿la pila desplegada responde lo básico? Se ejecuta DESPUÉS de cada despliegue.
#
#   cd deploy && ./smoke.sh                       # contra http://localhost:8088
#   BASE_URL=https://ventas.midominio.pe ./smoke.sh
#   SMOKE_VENTA=0 ./smoke.sh                      # solo lecturas (no registra la venta de prueba)
#
# Qué revisa:
#   1. Contenedores (si hay docker compose aquí): todos "healthy".
#   2. Salud del backend (/actuator/health/readiness, desde dentro de la red de compose).
#   3. El frontend (nginx) sirve la SPA.
#   4. La API exige token (401 con el formato de error uniforme).
#   5. Login, listar productos y categorías.
#   6. Venta de 1 unidad (VENDEDOR) y su anulación (SUPERVISOR): el stock queda igual que antes.
#      Queda una venta ANULADA como rastro (no hay DELETE de ventas, a propósito).
#
# Solo usa bash, curl, grep y sed (sin jq ni python), para que corra en cualquier servidor.
# Sale con código 0 si todo pasa y 1 si algo falla (sirve para un pipeline de CI/CD).
set -uo pipefail

BASE_URL="${BASE_URL:-http://localhost:8088}"
SMOKE_VENTA="${SMOKE_VENTA:-1}"
VENDEDOR="${SMOKE_VENDEDOR:-vendedor}"; CLAVE_VENDEDOR="${SMOKE_CLAVE_VENDEDOR:-vende123}"
SUPERVISOR="${SMOKE_SUPERVISOR:-supervisor}"; CLAVE_SUPERVISOR="${SMOKE_CLAVE_SUPERVISOR:-super123}"
PRODUCTO_ID="${SMOKE_PRODUCTO_ID:-1}"

cd "$(dirname "$0")"
ok=0; fallos=0
pasa() { echo "  OK    $*"; ok=$((ok + 1)); }
falla() { echo "  FALLA $*"; fallos=$((fallos + 1)); }
# Cuerpo en una sola línea y recortado (una página HTML de error no debe llenar la pantalla).
corto() { printf '%s' "$CUERPO" | tr -s '\n\r\t' '   ' | cut -c1-140; }

# Petición HTTP: deja el cuerpo en $CUERPO y el código en $CODIGO.
http() {
  local salida
  salida=$(curl -s -m 10 -w $'\n%{http_code}' "$@") || { CUERPO=""; CODIGO="000"; return; }
  CODIGO="${salida##*$'\n'}"
  CUERPO="${salida%$'\n'*}"
}
# Valor de un campo JSON simple ("clave":"texto" o "clave":número) del cuerpo; primer match.
campo() { printf '%s' "$CUERPO" | grep -o "\"$1\":\"\{0,1\}[^\",}]*" | head -n 1 | sed 's/^[^:]*://; s/^"//'; }

login() {
  http -X POST "$BASE_URL/api/v1/auth/login" -H 'Content-Type: application/json' \
    -d "{\"username\":\"$1\",\"password\":\"$2\"}"
  [ "$CODIGO" = 200 ] && campo accessToken
}

echo "Prueba de humo contra $BASE_URL"

echo "[1] Contenedores"
if command -v docker >/dev/null && docker compose ps --quiet >/dev/null 2>&1 && [ -n "$(docker compose ps --quiet)" ]; then
  for servicio in oracle redis backend frontend; do
    estado=$(docker inspect -f '{{if .State.Health}}{{.State.Health.Status}}{{else}}{{.State.Status}}{{end}}' \
      "$(docker compose ps --all --quiet "$servicio")" 2>/dev/null)
    [ "$estado" = healthy ] && pasa "$servicio: $estado" || falla "$servicio: ${estado:-no existe}"
  done
  echo "[2] Salud del backend (dentro de la red de compose)"
  salud=$(docker compose exec -T backend wget -qO- http://localhost:8080/actuator/health/readiness 2>/dev/null)
  [[ "$salud" == *'"status":"UP"'* ]] && pasa "readiness: $salud" || falla "readiness: ${salud:-sin respuesta}"
else
  echo "  (sin docker compose en esta carpeta: se omiten 1 y 2)"
fi

echo "[3] Frontend"
http "$BASE_URL/"
[ "$CODIGO" = 200 ] && [[ "$CUERPO" == *'<title>Sistema de Ventas</title>'* ]] \
  && pasa "GET / -> 200 (index.html de la SPA)" || falla "GET / -> $CODIGO"
http "$BASE_URL/ventas/1"
[ "$CODIGO" = 200 ] && pasa "GET /ventas/1 -> 200 (fallback de la SPA)" || falla "GET /ventas/1 -> $CODIGO"

echo "[4] La API exige token"
http "$BASE_URL/api/v1/productos"
[ "$CODIGO" = 401 ] && [[ "$CUERPO" == *'"status":401'* && "$CUERPO" == *'"message"'* ]] \
  && pasa "GET /api/v1/productos sin token -> 401 JSON" || falla "sin token -> $CODIGO $(corto)"

echo "[5] Login y lecturas"
TOKEN=$(login "$VENDEDOR" "$CLAVE_VENDEDOR")
[ -n "$TOKEN" ] && pasa "login $VENDEDOR -> 200 (token de ${#TOKEN} caracteres)" || falla "login $VENDEDOR -> $CODIGO $(corto)"
AUTH="Authorization: Bearer $TOKEN"
http "$BASE_URL/api/v1/productos?page=0&size=5&sort=id,asc" -H "$AUTH"
total=$(campo totalElements)
[ "$CODIGO" = 200 ] && [ "${total:-0}" -gt 0 ] && pasa "GET /api/v1/productos -> 200 ($total productos)" \
  || falla "GET /api/v1/productos -> $CODIGO"
http "$BASE_URL/api/v1/categorias" -H "$AUTH"
[ "$CODIGO" = 200 ] && [[ "$CUERPO" == \[* ]] && pasa "GET /api/v1/categorias -> 200" || falla "categorías -> $CODIGO"

if [ "$SMOKE_VENTA" = 1 ]; then
  echo "[6] Venta de prueba y anulación"
  http "$BASE_URL/api/v1/productos/$PRODUCTO_ID" -H "$AUTH"; stock_antes=$(campo stock)
  http -X POST "$BASE_URL/api/v1/ventas" -H "$AUTH" -H 'Content-Type: application/json' \
    -d "{\"detalles\":[{\"productoId\":$PRODUCTO_ID,\"cantidad\":1}]}"
  venta=$(campo id)
  [ "$CODIGO" = 201 ] && pasa "POST /api/v1/ventas -> 201 (venta N.º $venta, stock antes: $stock_antes)" \
    || falla "POST /api/v1/ventas -> $CODIGO $(corto)"
  if [ "$CODIGO" = 201 ]; then
    TOKEN_SUP=$(login "$SUPERVISOR" "$CLAVE_SUPERVISOR")
    http -X PATCH "$BASE_URL/api/v1/ventas/$venta/anular" -H "Authorization: Bearer $TOKEN_SUP"
    [ "$CODIGO" = 200 ] && [ "$(campo estado)" = ANULADA ] && pasa "PATCH /api/v1/ventas/$venta/anular -> 200 ANULADA" \
      || falla "anular -> $CODIGO $(corto)"
    http "$BASE_URL/api/v1/productos/$PRODUCTO_ID" -H "$AUTH"; stock_despues=$(campo stock)
    [ "$stock_despues" = "$stock_antes" ] && pasa "stock del producto $PRODUCTO_ID repuesto ($stock_despues)" \
      || falla "stock antes $stock_antes, después $stock_despues"
  fi
fi

echo "Resultado: $ok OK, $fallos con falla"
[ "$fallos" -eq 0 ]
