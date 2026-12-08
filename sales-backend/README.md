# sales-backend

Backend REST del **Sistema de Ventas** del curso Lenguaje de Programación II:
Spring Boot 4.0.7, Java 21, Spring Data JPA (Hibernate), Oracle 23 Free y
Spring Modulith. Es un único proyecto Maven organizado por paquetes de módulo
(`catalogo`, y luego `ventas` y `seguridad`).

## Requisitos

- **Java 21.** No instales Maven: el proyecto trae Maven Wrapper (`mvnw` / `mvnw.cmd`).
- **Docker**, para el contenedor Oracle del ambiente DEV.

## Levantar el ambiente DEV

1. Base de datos (la primera vez descarga la imagen y ejecuta los scripts de `db/` en orden:
   `01_catalogo.sql`, `02_producto_categoria.sql`, `03_ventas.sql`, `04_ventas_ejemplo.sql`,
   `05_seguridad.sql`, `06_ventas_vendedor.sql`):

   ```bash
   docker compose -f compose-dev.yml up -d
   docker ps        # espera a ver sales-oracle (healthy) y sales-redis (healthy)
   ```

   Desde la semana 13 el mismo archivo levanta también **Redis** (`sales-redis`, puerto 6379), la caché
   de `@Cacheable`. Si Redis no está, la API igual responde (consulta Oracle y registra un WARN).

2. Aplicación (perfil `dev`, definido en `application-dev.yml`):

   ```bash
   ./mvnw spring-boot:run          # macOS / Linux
   .\mvnw.cmd spring-boot:run      # Windows
   ```

## Verificar

Desde la semana 10 casi todo exige un token (ver [Seguridad](#seguridad-jwt-y-roles-semana-10)): sin él,
el navegador recibe **401**. Públicos: salud, login/refresh, JWKS y Swagger.

| Qué | URL |
|---|---|
| Salud (incluye la conexión a Oracle) | <http://localhost:8080/actuator/health> |
| Endpoint de verificación | <http://localhost:8080/api/v1/hello> |
| Categorías (CRUD) | <http://localhost:8080/api/v1/categorias> |
| Productos (CRUD, paginado) | <http://localhost:8080/api/v1/productos?page=0&size=5&sort=precio,desc> |
| Reporte de ventas | <http://localhost:8080/api/v1/ventas/reporte?desde=2026-11-01&hasta=2026-11-30> |
| Contrato OpenAPI | <http://localhost:8080/v3/api-docs> |
| Swagger UI | <http://localhost:8080/swagger-ui.html> |

## API de productos (semana 2)

| Método | Ruta | Respuesta |
|---|---|---|
| GET | `/api/v1/productos` | 200 con la lista |
| GET | `/api/v1/productos/{id}` | 200, o 404 si no existe |
| POST | `/api/v1/productos` | 201 con el producto creado, o 400 si los datos no son válidos |
| PUT | `/api/v1/productos/{id}` | 200, 400 o 404 |
| DELETE | `/api/v1/productos/{id}` | 204 sin cuerpo, o 404 |

Ejemplo (desde la semana 3 el producto exige `categoriaId`):

```bash
curl -i -X POST http://localhost:8080/api/v1/productos \
  -H 'Content-Type: application/json' \
  -d '{"nombre":"Yogurt fresa 1 L","precio":7.20,"stock":30,"categoriaId":4}'
```

Reglas de `ProductoRequest` (Bean Validation): `nombre` obligatorio y de hasta 120
caracteres; `precio` obligatorio y `>= 0`; `stock` obligatorio y `>= 0`;
`categoriaId` obligatorio (semana 3).
La tabla `PRODUCTOS` repite las dos últimas reglas con restricciones `CHECK`.

Los errores los arma `GlobalExceptionHandler` con el mismo formato:

```json
{"timestamp":"...","status":400,"error":"Bad Request",
 "message":"Error de validación en los datos enviados","path":"/api/v1/productos",
 "errores":{"nombre":"El nombre es obligatorio","precio":"El precio no puede ser negativo"}}
```

Otras piezas de la semana:

- **MapStruct** (`ProductoMapper`) convierte entre entidad y DTO; la implementación
  se genera al compilar en `target/generated-sources/annotations`.
- **`CorrelationIdFilter`** asigna a cada petición un `X-Trace-ID` (o reutiliza el
  que envía el cliente), lo devuelve en la respuesta y lo imprime en cada línea de
  log (`logback-spring.xml`). Los logs también se escriben en `logs/sales.log`.

## Objetos relacionados: categorías y productos (semana 3)

Cada producto pertenece a una categoría (`@ManyToOne(fetch = LAZY)` sobre la columna
`ID_CATEGORIA`, que `db/02_producto_categoria.sql` vuelve `NOT NULL`).

| Método | Ruta | Respuesta |
|---|---|---|
| GET | `/api/v1/categorias` | 200 con la lista |
| GET | `/api/v1/categorias/{id}` | 200, o 404 |
| GET | `/api/v1/categorias/{id}/productos` | 200 con los productos de la categoría, o 404 |
| POST | `/api/v1/categorias` | 201, 400 (datos inválidos) o 409 (nombre repetido) |
| PUT | `/api/v1/categorias/{id}` | 200, 400, 404 o 409 |
| DELETE | `/api/v1/categorias/{id}` | 204, 404, o **409 si tiene productos** |
| GET | `/api/v1/productos?categoriaId=1` | 200 filtrado, o 404 si la categoría no existe |

El producto ahora responde con su categoría anidada (`CategoriaResumen`):

```json
{"id":9,"nombre":"Yogurt fresa 1 L","precio":7.20,"stock":30,"categoria":{"id":4,"nombre":"Lácteos"}}
```

Crear o actualizar un producto con un `categoriaId` que no existe responde 404
(`"Categoría no encontrada: 99"`). Eliminar una categoría con productos responde 409
(`ConflictException`); como red de seguridad, `GlobalExceptionHandler` también
convierte cualquier `DataIntegrityViolationException` de Oracle en 409.

Para evitar el problema N+1, `ProductoRepository` carga la categoría en el mismo
`SELECT` con `@EntityGraph(attributePaths = "categoria")` (míralo en la consola:
`show-sql` está activo en el perfil `dev`).

## Ventas: operación cabecera–detalle (semana 4)

Nuevo módulo Spring Modulith `ventas` (`pe.edu.upeu.sales.ventas`). Tablas en `db/03_ventas.sql`:
`VENTAS` (cabecera: fecha, estado `REGISTRADA`/`ANULADA`, total) y `DETALLE_VENTAS`
(una fila por producto: cantidad, precio unitario, subtotal; FK a `VENTAS` y a `PRODUCTOS`,
`CHECK (CANTIDAD > 0)`).

| Método | Ruta | Respuesta |
|---|---|---|
| GET | `/api/v1/ventas` | 200 con las ventas y sus detalles |
| GET | `/api/v1/ventas/{id}` | 200, o 404 |
| POST | `/api/v1/ventas` | 201, 400 (sin detalles, cantidad <= 0...), 404 (producto inexistente) o **409 (stock insuficiente)** |

```bash
curl -i -X POST http://localhost:8080/api/v1/ventas -H 'Content-Type: application/json' \
  -d '{"detalles":[{"productoId":1,"cantidad":2},{"productoId":2,"cantidad":3}]}'
```

El cliente solo envía `productoId` y `cantidad`; el precio lo toma el servidor del catálogo.
`VentaServiceImpl.crear` es `@Transactional`: si una línea falla (por ejemplo
`"Stock insuficiente para Detergente 2 kg: disponible 25, solicitado 100"`), se hace
**rollback** de todo: no se crea la venta y no cambia el stock de ninguna línea anterior.

`ventas` solo usa la API pública del catálogo (`ProductoService` y `ProductoResponse`, expuestos con
`@NamedInterface` en sus `package-info.java`); `ventas/package-info.java` lo declara con
`allowedDependencies` y `ModularityTests` lo verifica.

Si ya tenías el volumen de Oracle creado, aplica el script nuevo reiniciando la base de datos
(ver abajo) o ejecútalo a mano:

```bash
docker exec -i sales-oracle sqlplus -s / as sysdba < db/03_ventas.sql
```

## Consultas, reportes y CORS (semana 5)

`db/04_ventas_ejemplo.sql` carga 6 ventas de noviembre y diciembre de 2026 (una `ANULADA`)
para practicar los reportes. Si ya tenías el volumen, aplícalo a mano:

```bash
docker exec -i sales-oracle sqlplus -s / as sysdba < db/04_ventas_ejemplo.sql
```

### Productos: paginación, orden y búsqueda

`GET /api/v1/productos` ahora devuelve **una página** (antes, una lista):

| Parámetro | Ejemplo | Por defecto |
|---|---|---|
| `page` | `page=1` (empieza en 0) | `0` |
| `size` | `size=5` (máximo 50) | `10` |
| `sort` | `sort=precio,desc` (se puede repetir: `&sort=nombre`) | `id` |
| `q` | `q=agua` (contiene, sin distinguir mayúsculas) | sin filtro |
| `categoriaId` | `categoriaId=2` | sin filtro |

```json
{"content":[{"id":3,"nombre":"Arroz extra 5 kg","precio":22.5,"stock":40,"categoria":{"id":2,"nombre":"Abarrotes"}}],
 "page":0,"size":5,"totalElements":8,"totalPages":2,"first":true,"last":false}
```

La respuesta es el record propio `PaginaResponse<T>` y no `Page<T>`: Spring Data no garantiza un
JSON estable para `PageImpl` (lo avisa con un WARN en el log). Un `sort` por un campo que no
existe responde 400 (`"No se puede ordenar ni filtrar por 'precioo'"`).

| Método | Ruta | Respuesta |
|---|---|---|
| GET | `/api/v1/productos/stock-bajo?umbral=40` | 200: productos con `stock <= umbral`, del menor stock al mayor; 400 si el umbral es negativo |

Sin `umbral` se usa `sales.inventario.umbral-stock-bajo` de `application.yml` (10).

### Ventas: filtros y reportes

| Método | Ruta | Respuesta |
|---|---|---|
| GET | `/api/v1/ventas?desde=2026-11-01&hasta=2026-11-30&estado=REGISTRADA` | 200 (los tres filtros son opcionales; más recientes primero) |
| GET | `/api/v1/ventas/reporte?desde=2026-11-01&hasta=2026-11-30` | 200: `agregado` (cantidad, total vendido, ticket promedio) y resumen por venta |
| GET | `/api/v1/ventas/top-productos?desde=...&hasta=...&limite=5` | 200: productos más vendidos en unidades (`limite` de 1 a 50) |

Las fechas son días completos en formato `yyyy-MM-dd` (`hasta` incluye todo ese día). Los reportes
solo cuentan ventas `REGISTRADA`. Errores: fecha mal formada, estado desconocido, `desde` posterior a
`hasta`, falta una fecha obligatoria o `limite` fuera de rango → **400** con un mensaje claro.

Los agregados los calcula Oracle (`COUNT`, `SUM`, `GROUP BY`) y Hibernate arma los DTO directamente
con *constructor expressions* JPQL: `SELECT new ...VentaAgregado(COUNT(v), COALESCE(SUM(v.total), 0))`.

### CORS

`CorsConfig` permite que el frontend (otro origen) llame a `/api/**` con GET, POST, PUT, PATCH y
DELETE. Los orígenes salen de `sales.cors.allowed-origins` (por defecto `http://localhost:4200`;
varios separados por comas; en otro ambiente: variable `SALES_CORS_ALLOWED_ORIGINS`).

```bash
# preflight permitido: 200 con Access-Control-Allow-Origin
curl -i -X OPTIONS http://localhost:8080/api/v1/productos \
  -H 'Origin: http://localhost:4200' -H 'Access-Control-Request-Method: POST'
# origen no permitido: 403 "Invalid CORS request"
curl -i -X OPTIONS http://localhost:8080/api/v1/productos \
  -H 'Origin: http://sitio-malicioso.com' -H 'Access-Control-Request-Method: POST'
```

## Ajustes descubiertos desde el frontend (semana 8)

Al construir el CRUD de productos en `sales-frontend` aparecieron dos detalles del backend:

- **Eliminar un producto con ventas** devolvía un 409 genérico ("La operación entra en conflicto con los
  datos existentes") y además el log decía `Producto eliminado id=1` aunque el `DELETE` fallaba al hacer
  commit. Ahora `ProductoServiceImpl.eliminar` hace `flush()` dentro del método y traduce la FK de
  `DETALLE_VENTAS` a un `ConflictException` con un mensaje claro:

  ```bash
  curl -i -X DELETE http://localhost:8080/api/v1/productos/1
  # 409 {"message":"No se puede eliminar el producto 'Agua mineral 625 ml' porque tiene ventas registradas", ...}
  ```

- **`{"stock": 2.5}` se guardaba como 2**: Jackson truncaba el decimal en un `Integer`. Con
  `spring.jackson.deserialization.accept-float-as-int: false` ahora responde 400.

## Anular una venta (semana 9)

Para el formulario de ventas de `sales-frontend` se agregó la operación inversa de registrar:

| Método | Ruta | Respuesta |
|---|---|---|
| PATCH | `/api/v1/ventas/{id}/anular` | 200 con la venta en estado `ANULADA`, 404 si no existe o **409 si ya estaba anulada** |

```bash
curl -i -X PATCH http://localhost:8080/api/v1/ventas/7/anular
# 200 {"id":7,...,"estado":"ANULADA",...}   y el stock de cada producto vuelve a subir
curl -i -X PATCH http://localhost:8080/api/v1/ventas/7/anular
# 409 {"message":"La venta 7 ya está anulada", ...}
```

- La venta **no se borra**: cambia de estado (queda como historial; el reporte y el ranking solo cuentan
  las `REGISTRADA`). Por eso es `PATCH` (cambio parcial) y no `DELETE`.
- `VentaServiceImpl.anular` es `@Transactional`: repone el stock de cada línea con el método nuevo
  `ProductoService.reponerStock(id, cantidad)` (API pública del catálogo, igual que `descontarStock`)
  y cambia el estado; si algo falla, se deshace todo.
- `VentaYaAnuladaException extends ConflictException`: el handler existente ya la responde con 409.
- Un método equivocado (p. ej. `POST /ventas/7/anular`) ahora responde 405 con el cuerpo de error
  habitual y la cabecera `Allow: PATCH` (antes, con DevTools, el 405 incluía el stack trace completo).

## Seguridad: JWT y roles (semana 10)

El backend **emite** sus propios JWT (firmados con RS256 por `NimbusJwtEncoder`) y los **valida** en
cada petición como *resource server* (`spring-boot-starter-security-oauth2-resource-server`).
Todo vive en el módulo `seguridad` (`pe.edu.upeu.sales.seguridad`).

### Usuarios de prueba (solo desarrollo, `db/05_seguridad.sql`)

| Usuario | Contraseña | Correo | Roles |
|---|---|---|---|
| `admin` | `admin123` | admin@minimarket.pe | ADMIN, SUPERVISOR, VENDEDOR |
| `supervisor` | `super123` | supervisor@minimarket.pe | SUPERVISOR, VENDEDOR |
| `vendedor` | `vende123` | vendedor@minimarket.pe | VENDEDOR |

En la tabla `USUARIOS` solo está el **hash BCrypt** (`$2a$10$...`), nunca la contraseña.
Se puede iniciar sesión con el username o con el correo.

### Endpoints

| Método | Ruta | Acceso | Respuesta |
|---|---|---|---|
| POST | `/api/v1/auth/login` | público | `{accessToken, tokenType:"Bearer", expiresIn, refreshToken, usuario{..., roles}}`; 401 si falla |
| POST | `/api/v1/auth/refresh` | público | tokens nuevos a cambio de `{"refreshToken": "..."}`; 401 si no sirve |
| GET | `/api/v1/auth/me` | con token | el usuario del token |
| POST | `/api/v1/auth/registro` | ADMIN | 201 con el usuario; 409 si el username/correo existe; 400 si el rol no existe |
| GET | `/.well-known/jwks.json` | público | la clave **pública** (JWK Set) |

```bash
TOKEN=$(curl -s -X POST http://localhost:8080/api/v1/auth/login -H 'Content-Type: application/json' \
  -d '{"username":"vendedor","password":"vende123"}' | jq -r .accessToken)
curl -H "Authorization: Bearer $TOKEN" http://localhost:8080/api/v1/productos
```

En Swagger UI: ejecuta el login, copia `accessToken` y pégalo en **Authorize** (esquema `bearerAuth`).

### Quién puede qué (`SecurityConfig`)

| Operación | Roles |
|---|---|
| Leer catálogo (`GET /productos/**`, `/categorias/**`), listar y ver ventas, `/auth/me` | cualquiera con token |
| Crear, editar o eliminar productos y categorías | ADMIN |
| Registrar una venta (`POST /ventas`) | VENDEDOR, SUPERVISOR, ADMIN |
| Anular una venta (`PATCH /ventas/{id}/anular`) | SUPERVISOR, ADMIN |
| Reportes (`/ventas/reporte`, `/ventas/top-productos`) | SUPERVISOR, ADMIN |
| Registrar usuarios, `/actuator/**` (salvo `health`) | ADMIN |

- **401** (sin token, firma alterada, vencido, emisor distinto o un refreshToken usado como accessToken):
  cabecera `WWW-Authenticate: Bearer error="invalid_token", error_description="..."` y el cuerpo JSON
  habitual `{timestamp, status, error, message, path}`.
- **403** (token válido, rol insuficiente): `WWW-Authenticate: Bearer error="insufficient_scope"` y
  `{"message":"El usuario 'vendedor' no tiene permiso para esta operación"}`.

### Tokens

- **accessToken** (15 min, `sales.jwt.expiracion-minutos`): claims `iss=sales-backend`, `sub`=username,
  `iat`, `exp`, `email`, `nombre`, `realm_access.roles` (formato Keycloak) y `tipo=access`. Los roles se
  convierten en `ROLE_*` con un `JwtAuthenticationConverter`.
- **refreshToken** (8 h, `sales.jwt.refresh-expiracion-minutos`): solo `sub`, `jti` y `tipo=refresh`.
  La API lo rechaza como accessToken; al renovar, los roles se vuelven a leer de la base de datos.
- `/auth/login` y `/auth/refresh` **ignoran** la cabecera `Authorization` (un Bearer vencido no los bloquea).
- Cada venta guarda quién la registró (`VENTAS.VENDEDOR`, el `sub` del token, nunca el cuerpo) y la
  respuesta lo incluye: `{"id":7, ..., "vendedor":"vendedor", ...}`.

### Claves

`src/main/resources/keys/dev-private.pem` y `dev-public.pem` son **solo para desarrollo** (están en el
repositorio para que los tokens sobrevivan a los reinicios de DevTools). En producción usa otro par,
fuera del repositorio:

```bash
openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:2048 -out private.pem
openssl pkey -in private.pem -pubout -out public.pem
SALES_JWT_CLAVEPRIVADA=file:/ruta/private.pem SALES_JWT_CLAVEPUBLICA=file:/ruta/public.pem java -jar ...
```

Si no se configuran claves, se genera un par en memoria (advertencia en el log): los tokens dejan de
servir al reiniciar.

### El frontend (semana 11)

Desde la semana 11 `sales-frontend` inicia sesión con `/auth/login`, envía el `accessToken` en
`Authorization: Bearer` (nunca en `/auth/login` ni `/auth/refresh`: ver el `BearerTokenResolver`), lo
renueva con `/auth/refresh` cuando vence y oculta menú y botones según el rol. Las reglas de esta tabla
siguen siendo las que valen: el frontend solo las refleja. Con `--sales.jwt.expiracion-minutos=1` se puede
ver la renovación en el navegador (ver `sales-frontend/README.md`, sección Seguridad).

## Caché con Redis (semana 13)

`spring-boot-starter-cache` (anotaciones) + `spring-boot-starter-data-redis` (Redis como almacén).

| Caché | Método | Clave en Redis | TTL (`sales.cache.ttl.*`) | Se invalida al |
|---|---|---|---|---|
| `categorias` | `CategoriaService.listar()` | `sales::categorias::SimpleKey []` | 30 min | crear, actualizar o eliminar una categoría |
| `categoria` | `CategoriaService.obtener(id)` | `sales::categoria::1` | 30 min | actualizar o eliminar **esa** categoría |
| `reporte-ventas` | `VentaService.reporte(desde, hasta)` | `sales::reporte-ventas::SimpleKey [2026-11-01, 2026-11-30]` | 2 min | registrar o anular una venta |

- `CacheConfig` (raíz): `@EnableCaching`, reglas comunes (`transactionAware`: el put/evict se aplica tras el
  commit; estadísticas; no crear cachés no declaradas) y un `CacheErrorHandler`: si Redis se cae, se
  registra un WARN y se consulta la base.
- `CategoriaCacheConfig` y `VentaCacheConfig` (cada módulo declara sus cachés; Spring Modulith no deja que la
  raíz importe DTO internos): valores en **JSON del tipo exacto** (`JacksonJsonRedisSerializer` + `JavaType`,
  Jackson 3), legibles con `redis-cli`.
- Cada lectura real a Oracle deja en el log `... - consulta real a la base`: si no aparece, fue un acierto.

```bash
docker exec sales-redis redis-cli --scan --pattern 'sales::*'          # qué hay en caché
docker exec sales-redis redis-cli GET 'sales::categorias::SimpleKey []' # el JSON guardado
docker exec sales-redis redis-cli TTL 'sales::categorias::SimpleKey []' # segundos que le quedan
docker exec sales-redis redis-cli FLUSHALL                              # vaciarla
curl -H "Authorization: Bearer $TOKEN" 'http://localhost:8080/actuator/metrics/cache.gets?tag=name:categorias&tag=result:hit'
```

## Producción: perfil `prod` y Docker (semana 13)

`application-prod.yml` (se activa con `SPRING_PROFILES_ACTIVE=prod`): datasource, Redis y claves JWT por
variables de entorno (`DB_HOST`, `DB_USERNAME`, `DB_PASSWORD`, `REDIS_HOST`, `SALES_JWT_CLAVEPRIVADA`, …),
`ddl-auto: validate`, `show-sql: false`, Swagger y `/v3/api-docs` deshabilitados, actuator solo
`health` e `info` (sin detalles; `/actuator/health/readiness` = app + Oracle), compresión gzip, pool Hikari
de 10 conexiones, apagado ordenado y logs JSON (formato ECS, una línea por evento).

```bash
docker build -t sales-backend:semana-14 .    # Dockerfile multi-etapa: JDK 21 compila, JRE 21 ejecuta
```

La imagen final (`eclipse-temurin:21-jre-alpine`) corre como usuario `sales` (no root) y copia el jar en
capas de Spring Boot (`dependencies` ≈ 90 MB, `application` ≈ 0.7 MB): al cambiar el código solo cambia la
última capa. La pila completa (Oracle + Redis + backend + nginx) está en [`../deploy/compose.yml`](../deploy/compose.yml).

Semana 14: después de cada despliegue, `../deploy/smoke.sh` (prueba de humo) revisa que los 4 contenedores
estén `healthy`, la salud del backend, que nginx sirva la SPA, que la API pida token (401), el login, los
listados y una venta de 1 unidad que luego se anula (el stock queda igual). Sale con código 1 si algo falla.

```bash
cd ../deploy && ./smoke.sh                          # BASE_URL=http://localhost:8088 por defecto
SMOKE_VENTA=0 ./smoke.sh                            # solo lecturas
```

## Pruebas

Semana 14: dos tipos de pruebas, separadas por el **nombre** de la clase.

| Tipo | Clases | Plugin y fase | ¿Necesita Oracle? | Comando |
|---|---|---|---|---|
| Unitarias y de capa web | `*Test` (Mockito, `@WebMvcTest`, `ModularityTests`) | Surefire, `test` | No | `./mvnw test` |
| Integración | `*IT` con `@Tag("integracion")` (`@SpringBootTest`, `@DataJpaTest`) | Failsafe, `integration-test` + `verify` | Sí (`sales-oracle`) | `./mvnw verify` |

```bash
./mvnw test                          # solo unitarias: rápido y sin base de datos
./mvnw verify                        # unitarias + integración + cobertura (JaCoCo) con umbral
./mvnw verify -Dit.test=FlujoVentaIT # una sola prueba de integración
open target/site/jacoco/index.html   # reporte de cobertura (líneas, ramas, por paquete y clase)
```

Pruebas de integración (`*IT`): `SalesBackendApplicationIT` (el contexto arranca), `VentaRollbackIT`
(rollback real de una venta sin stock), `VentaRepositoryReporteIT` (`@DataJpaTest` de las consultas de
reporte), `ProductoEliminarIT` (409 al eliminar un producto con ventas), `VentaAnularIT` (anular repone el
stock real), `AuthIntegracionIT` (login real -> token -> endpoint protegido) y, nuevas en la semana 14,
las de HTTP real con `RestTestClient` sobre Tomcat en un puerto aleatorio:

- `integracion/FlujoVentaIT`: ADMIN crea un producto -> VENDEDOR lo vende -> el stock baja -> pedir más que
  el stock da 409 sin tocar nada -> SUPERVISOR ve la venta en el reporte -> VENDEDOR no puede anular (403) ->
  SUPERVISOR anula -> el stock vuelve -> anular otra vez da 409.
- `integracion/ErroresHttpIT`: 401 (sin token, token alterado, clave incorrecta), 403, 404, 405, 409 y 415
  con el **mismo** formato `{timestamp, status, error, message, path}`.

Todas dejan la base como estaba (borran en `@AfterEach` lo que crean; las identidades de Oracle sí avanzan).

**Cobertura (JaCoCo)**: el agente se engancha a Surefire y Failsafe (`prepare-agent`), ambos escriben en
`target/jacoco.exec` y en `verify` se generan el reporte y el control de umbral (`jacoco.lineas.minimo` =
0.80, `jacoco.ramas.minimo` = 0.55 en `pom.xml`). Si la cobertura baja, `verify` falla:
`Rule violated for bundle sales-backend: lines covered ratio is 0.85, but expected minimum is 0.90`.
Se excluye el código generado por MapStruct (`*MapperImpl`).

**Errores** (semana 14): `GlobalExceptionHandler` responde con el formato uniforme también el 415 (Content-Type
equivocado) y cualquier excepción inesperada (500 genérico con el código de traza; el detalle queda en el
log). `GlobalExceptionHandlerTest` lo comprueba sin Oracle.

Semana 10: los `@WebMvcTest` importan `SecurityConfig` (`@Import`) y simulan al usuario con
`.with(vendedor())`, `.with(supervisor())` o `.with(admin())` (`TokensDePrueba`, basado en
`jwt()` de `spring-security-test`); sin eso responden 401. `JwtServiceTest` (sin Spring) firma y valida
tokens reales; `AuthIntegracionIT` (Oracle) hace login -> token -> endpoint protegido.

Semana 13: las pruebas **no necesitan Redis**. `src/test/resources/config/application.yml` activa los
perfiles `dev,test` y `application-test.yml` usa `spring.cache.type: simple` (mapa en memoria).
`CategoriaCacheTest` (sin Oracle ni Redis: contexto mínimo con `@EnableCaching` y repositorios mock)
demuestra que la segunda llamada a `listar()` no consulta el repositorio y que crear/actualizar invalida;
`CategoriaCacheSerializacionTest` y `VentaCacheSerializacionTest` hacen la ida y vuelta por el JSON que se
guarda en Redis.

## Reiniciar la base de datos

Los scripts de `db/` solo corren cuando se crea el volumen. Para empezar de cero:

```bash
docker compose -f compose-dev.yml down -v
docker compose -f compose-dev.yml up -d
```
