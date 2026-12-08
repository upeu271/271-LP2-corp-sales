# Semana 16 · Evaluación final individual y sustentaciones

<!-- gen:encabezado -->
| Unidad | Semana | Fecha | Rama de inicio | Rama de llegada | Tiempo total |
|---|:---:|---|---|---|---|
| 3. Proyecto Integrador Full-Stack | 16 de 16 | 28-06-2027 | [`semana-15`](https://github.com/upeu271/271-LP2-corp-sales/tree/semana-15) | [`semana-16`](https://github.com/upeu271/271-LP2-corp-sales/tree/semana-16) | 4 h (2 h teoría + 2 h práctica) + 1.5 h autónomas |
<!-- /gen:encabezado -->

<!-- gen:meditacion -->
## 🙏 Meditación (3–5 min) · La buena obra continúa

> **Filipenses 1:6 (RVR1960).** «estando persuadido de esto, que el que comenzó en vosotros la buena obra, la perfeccionará hasta el día de Jesucristo;»

Pablo escribe desde la prisión a una iglesia que amaba, y les dice algo esperanzador: la obra que Dios empezó en ellos no está terminada, y Él la llevará a su plenitud. El crecimiento es un proceso, no un evento.

Llegas al final del curso con un sistema que hace dieciséis semanas no existía. Seguramente hay partes de las que te sientes orgulloso y otras que harías distinto. Eso es normal: el software nunca está "terminado", siempre hay una versión siguiente. Lo importante es lo que aprendiste a hacer y en quién te estás convirtiendo como profesional.

Esta promesa también es para ti. Tus errores de este ciclo no te definen; son parte de una obra en progreso. Mira hacia atrás con gratitud por lo aprendido y por quienes te ayudaron, y hacia adelante con la confianza de que tu formación, técnica y personal, continúa.

**Para dialogar:** ¿Qué es lo que más agradeces de este ciclo, y qué quieres seguir mejorando después del curso?

**Para esta semana:** Escribe una breve reflexión final con tres logros, dos mejoras pendientes y una persona a quien agradecer.

<sub>Esta meditación forma parte de las [16 meditaciones del curso](../meditaciones.md).</sub>
<!-- /gen:meditacion -->

## 🎯 Objetivo de la evaluación

Es la última sesión del curso. Hoy no construyes un módulo nuevo: **demuestras, tú solo, que dominas el Sistema de Ventas completo** que levantaste en las semanas 1 a 14. Lo haces de dos maneras:

1. **Un cambio en vivo.** Sacas por sorteo un cambio pequeño de punta a punta (base de datos, backend, SPA y pruebas) y lo implementas sobre **tu propio sistema**, en el tiempo de la sesión.
2. **Una sustentación individual.** Haces una demo de 5 minutos del flujo completo (login → venta → reporte → anulación), explicas tu cambio y respondes preguntas sobre arquitectura, decisiones, seguridad, pruebas y despliegue.

Al terminar debes poder demostrar, con tu código y tu pila corriendo, que sabes:

- Recorrer una funcionalidad por **todas sus capas**: tabla Oracle → entidad JPA → DTO y validación → servicio con `@Transactional` → controlador REST → servicio HTTP de Angular → componente y formulario reactivo.
- Agregar un cambio **sin romper lo anterior**: `./mvnw verify` (unitarias, integración y JaCoCo), `npx ng test --watch=false` y la suite E2E de Playwright en verde.
- Proteger cada operación por rol en **las dos puntas** (`SecurityConfig` y guards/menú/botones) y explicar por qué la del backend es la que protege.
- Levantar la pila de producción (`deploy/compose.yml`) en un solo comando y explicar qué hace cada contenedor.
- Explicar tus decisiones con lenguaje técnico preciso y reconocer con honestidad lo que harías distinto.

> [!IMPORTANT]
> Según la sección [Evaluación del README](../../../README.md#evaluación), la semana 16 cierra el curso con la **evaluación final individual y las sustentaciones pendientes**. Con la nota de hoy se califica la **evaluación final individual teórico-práctica (10 %)**, y quien no sustentó el **Producto de la Unidad 3** (30 %) en la semana 15 lo sustenta hoy con la [guía de la semana 15](semana-15-evaluacion-unidad-3.md). La **Competencia general (10 %)** se califica aparte, con las sustentaciones de las semanas 6, 12 y 15 ([matriz de competencias](../../proyecto-sello/matriz-competencias.md)). La nota mínima aprobatoria del curso es **13**.

## 🔁 Repaso integrador

Antes de empezar, explícale a tu compañero (3 minutos cada uno) **qué piezas del sistema** intervienen en esta respuesta real de la pila de producción, desde el clic en "Registrar venta" hasta Oracle, y por qué el stock del arroz **no cambió**:

```bash
curl -s -X POST http://localhost:8088/api/v1/ventas -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" -d '{"detalles":[{"productoId":3,"cantidad":999}]}'
```

```json
{"timestamp":"2026-12-07T23:54:24.856555719Z","status":409,"error":"Conflict","message":"Stock insuficiente para Arroz extra 5 kg: disponible 38, solicitado 999","path":"/api/v1/ventas"}
```

Si puedes nombrar, en orden, **nginx** (que reenvía `/api` al backend), la cadena de **Spring Security** con el JWT RS256, `CorrelationIdFilter`, `VentaController` con `@Valid`, `VentaServiceImpl.crear` con `@Transactional`, `ProductoService.descontarStock` (la API pública de `catalogo`), `StockInsuficienteException`, el *rollback*, `GlobalExceptionHandler`, y del lado de la SPA `authInterceptor` y el `VentaForm` que muestra el mensaje sin perder lo ingresado, estás listo. Si no, abre la explicación interactiva de esta semana y recorre el sistema completo.

## 🗺️ Ruta de la sesión

<!-- gen:ruta -->
| Bloque | Duración | Reloj |
|---|:---:|:---:|
| Repaso integrador | 30 min | 0:00 – 0:30 |
| Verificación del producto | 30 min | 0:30 – 1:00 |
| Evaluación teórico-práctica | 90 min | 1:00 – 2:30 |
| Sustentaciones | 80 min | 2:30 – 3:50 |
| Retroalimentación y cierre | 10 min | 3:50 – 4:00 |
<!-- /gen:ruta -->

| Bloque | Qué haces |
|---|---|
| Repaso integrador | Repaso en parejas y [autochequeo](#-checklist-previo-y-de-entrega) de la explicación interactiva. |
| Verificación del producto | El docente revisa tu pila: backend, SPA y pruebas en verde **antes** del sorteo. Sin base sana no hay cambio en vivo. |
| Evaluación teórico-práctica | **Sorteo** del cambio (minuto 0) y **cambio en vivo** sobre tu sistema, con commits por paso. Desde la mitad del bloque el docente empieza a llamar a sustentar. |
| Sustentaciones | Pasas por turnos de **10 minutos** (guion fijo). Mientras esperas, terminas tu cambio y tus evidencias. |
| Retroalimentación y cierre | Resultados generales, errores frecuentes y cierre del curso. |

## 🕒 Formato de la jornada

### Orden y horario por estudiante

- El **orden de sustentación** se publica al inicio de la sesión: es el orden de la lista oficial, rotado a partir de un número sorteado en voz alta. Nadie elige su turno.
- Cada estudiante tiene un **turno de 10 minutos**: 5 de demo, 2 de explicación del cambio en vivo y 3 de preguntas. El docente controla el tiempo; al minuto 10 el turno termina, haya acabado o no.
- Las sustentaciones empiezan a la **mitad de la evaluación teórico-práctica** (reloj 1:45) y siguen durante todo el bloque de sustentaciones (hasta 3:50). Eso da lugar a unos **12 turnos**; si el grupo es más grande, el docente publica con anticipación una segunda franja o una segunda mesa.
- Si te llaman antes de terminar tu cambio, **sustentas con lo que tengas**: explicas qué falta y cómo lo harías. Después de tu turno puedes seguir trabajando hasta el cierre del bloque de sustentaciones (último `git push` a las 3:50).
- Llegar tarde no mueve tu turno: si no estás cuando te llaman, pasas al final de la lista y el criterio de comunicación y actitud baja un nivel.

| Reloj | Qué pasa | Tú |
|:---:|---|---|
| 0:00 – 0:30 | Repaso integrador | Repaso en parejas, autochequeo. |
| 0:30 – 1:00 | Verificación del producto | Muestras al docente: `docker compose ps`, pruebas en verde y login en la SPA. |
| 1:00 – 1:05 | Sorteo | Sacas tu cambio (C1 a C10) y creas tu rama. |
| 1:05 – 2:30 | Cambio en vivo | Implementas, pruebas y haces commits pequeños con el código del cambio. |
| 1:45 – 3:50 | Sustentaciones (10 min por turno) | Cuando te llamen: demo, cambio y preguntas. |
| 3:50 – 4:00 | Retroalimentación y cierre | Último `git push` antes de las 3:50. |

### El día de la evaluación, de principio a fin

```mermaid
flowchart TD
    A["Llegas con la pila lista<br/>(checklist previo)"] --> B{"¿Pila y pruebas<br/>en verde?"}
    B -- "no" --> B1["Lo reportas en la verificación<br/>y lo arreglas antes del sorteo"]
    B1 --> B
    B -- "sí" --> C["Sorteo del cambio en vivo<br/>C1 a C10"]
    C --> D["Rama final-tu-codigo<br/>desde tu proyecto o semana-16"]
    D --> E["Implementas por capas:<br/>SQL, backend, SPA, pruebas"]
    E --> F{"¿Te llamaron<br/>a sustentar?"}
    F -- "todavía no" --> E
    F -- "sí" --> G["Turno de 10 min:<br/>demo 5, cambio 2, preguntas 3"]
    G --> H["Sigues hasta las 3:50:<br/>pruebas, README y evidencias"]
    H --> I["git push final"]
    I --> J["Retroalimentación<br/>y cierre del curso"]
```

## 📚 Alcance evaluado: el Sistema de Ventas completo

Todo lo que se evalúa ya existe en tu proyecto y en la rama `semana-16` (copia de `semana-15`, el Proyecto Integrador). Lo construiste en estas semanas:

| Semana | Lo que aporta al producto | Lo que se puede sortear o preguntar hoy |
|:---:|---|---|
| 1–2 | Capas, `Producto`, CRUD REST, Bean Validation, `GlobalExceptionHandler`, MapStruct | Un campo nuevo de punta a punta; una validación con mensaje |
| 3 | `Producto` → `Categoria`, 409 al eliminar con productos, N+1 | Relaciones, `ddl-auto: validate` |
| 4 | Módulo `ventas`: `Venta` / `DetalleVenta`, transacción y *rollback* | Reglas de negocio con 409 dentro de la transacción |
| 5 | Paginación, reporte con JPQL y proyecciones a `record`, CORS | Un filtro o un agregado nuevo en el reporte |
| 7–9 | SPA Angular: `core`, `shared`, `features`, tablas, formulario cabecera–detalle | Formularios reactivos, columnas, filtros en la pantalla |
| 10–11 | JWT RS256, roles, `SecurityConfig`; login, interceptores, guards | Una regla de rol nueva en las dos puntas |
| 13 | Caché con Redis, perfil `prod`, Docker multi-etapa, nginx, `deploy/compose.yml` | Invalidación de caché, despliegue en un comando |
| 14 | Pruebas de integración (`*IT` con Failsafe), cobertura con JaCoCo, E2E con Playwright, accesibilidad, CI en GitHub Actions y estabilización | Un caso E2E nuevo; leer un reporte de cobertura; pipeline en verde |

> [!TIP]
> Los diagramas globales del sistema (módulos, modelo de datos, clases de backend y frontend, secuencias de login, venta, anulación, renovación del token, caché y despliegue) están en [**Diagramas del Sistema de Ventas**](../diagramas.md). Úsalos para preparar la parte de arquitectura de tu sustentación.

### Diagrama de clases del sistema completo (resumen)

Solo las piezas que vas a nombrar en la demo. Los DTO de cada recurso, los mappers y los componentes de categorías se omiten; están en los [diagramas globales](../diagramas.md#3-diagrama-de-clases--backend).

```mermaid
classDiagram
    direction LR
    namespace sales_frontend {
        class AuthService {
            <<Injectable root>>
            +usuario Signal
            +roles Signal
            +login(LoginRequest c) Observable
            +refrescar() Observable
            +tieneRol(Rol roles) boolean
        }
        class authInterceptor {
            <<HttpInterceptorFn>>
            Bearer, refresh y reintento
        }
        class rolGuard {
            <<CanActivateChildFn>>
            lee data.roles
        }
        class VentaForm {
            <<Component>>
            FormArray detalles
            +guardar() void
        }
        class VentaReporte {
            <<Component>>
            rango desde y hasta
        }
        class VentaList {
            <<Component>>
            +anular(Venta v) void
        }
        class VentaService {
            <<Injectable root>>
            +crear(VentaRequest r) Observable
            +anular(number id) Observable
            +reporte(string desde, string hasta) Observable
        }
    }
    namespace sales_backend {
        class SecurityConfig {
            <<Configuration>>
            reglas por rol
        }
        class VentaController {
            <<RestController>>
            /api/v1/ventas
        }
        class VentaServiceImpl {
            <<Service>>
            +crear(VentaRequest r, String vendedor) VentaResponse
            +anular(Long id) VentaResponse
            +reporte(LocalDate desde, LocalDate hasta) VentaReporte
        }
        class ProductoService {
            <<interface>>
            +descontarStock(Long id, Integer cantidad) void
            +reponerStock(Long id, Integer cantidad) void
        }
        class VentaRepository {
            <<JpaRepository>>
            +agregar(EstadoVenta e, LocalDateTime i, LocalDateTime f) VentaAgregado
        }
        class Venta {
            <<Entity>>
            -EstadoVenta estado
            -BigDecimal total
            -String vendedor
        }
        class DetalleVenta {
            <<Entity>>
            -Long productoId
            -Integer cantidad
            -BigDecimal subtotal
        }
        class GlobalExceptionHandler {
            <<RestControllerAdvice>>
            400, 404, 409 en JSON
        }
    }

    VentaForm --> VentaService
    VentaList --> VentaService
    VentaReporte --> VentaService
    rolGuard --> AuthService
    authInterceptor --> AuthService
    VentaService ..> VentaController : HTTP con Bearer
    SecurityConfig ..> VentaController : protege
    VentaController --> VentaServiceImpl
    VentaServiceImpl --> VentaRepository
    VentaServiceImpl --> ProductoService : API pública de catalogo
    VentaRepository ..> Venta
    Venta "1" *-- "1..*" DetalleVenta : detalles
    GlobalExceptionHandler ..> VentaController : traduce excepciones
```

### Diagrama de secuencia: el flujo de la demo

Es el guion de tus 5 minutos de demo, sobre la pila de producción (`http://localhost:8088`). Incluye los dos errores que debes **provocar a propósito**: el 409 por stock y el 403 del vendedor que intenta anular.

```mermaid
sequenceDiagram
    autonumber
    actor V as Vendedor
    actor S as Supervisor
    participant SPA as SPA (nginx)
    participant SEC as SecurityConfig + JWT
    participant VC as VentaController
    participant VS as VentaServiceImpl
    participant R as Redis
    participant DB as Oracle

    V->>SPA: /login (vendedor)
    SPA->>SEC: POST /api/v1/auth/login
    SEC-->>SPA: 200 accessToken y refreshToken
    V->>SPA: Nueva venta (2 líneas)
    SPA->>SEC: POST /api/v1/ventas + Bearer
    SEC->>VC: rol VENDEDOR permitido
    VC->>VS: crear(request, "vendedor")
    alt stock suficiente
        VS->>DB: INSERT venta y detalles, UPDATE stock (COMMIT)
        VS->>R: @CacheEvict reporte-ventas
        VC-->>SPA: 201 venta REGISTRADA
    else cantidad 999
        VS-->>DB: ROLLBACK
        VC-->>SPA: 409 "Stock insuficiente para ..."
    end
    V->>SPA: clic en Anular (forzado o por curl)
    SPA->>SEC: PATCH /api/v1/ventas/N/anular
    SEC-->>SPA: 403 "El usuario 'vendedor' no tiene permiso..."
    S->>SPA: /login (supervisor) y /ventas/reporte
    SPA->>SEC: GET /api/v1/ventas/reporte?desde&hasta
    SEC->>VC: rol SUPERVISOR permitido
    VC->>VS: reporte(desde, hasta)
    VS->>R: GET reporte-ventas (fallo la primera vez)
    VS->>DB: agregados y resumen (JPQL)
    VC-->>SPA: 200 VentaReporte
    S->>SPA: Anular venta N y confirmar
    SPA->>SEC: PATCH /api/v1/ventas/N/anular
    SEC->>VC: rol SUPERVISOR permitido
    VC->>VS: anular(N)
    VS->>DB: reponer stock, estado ANULADA (COMMIT)
    VS->>R: @CacheEvict reporte-ventas
    VC-->>SPA: 200 venta ANULADA
    Note over S,DB: El reporte vuelve a calcularse y ya no cuenta la venta anulada
```

<!-- gen:enlaces -->
> [!TIP]
> **Explicación interactiva de la semana 16:** [ábrela en GitHub Pages](https://upeu271.github.io/271-LP2-corp-sales/interactivo/semana-16/)
> o, si clonaste el repositorio, con doble clic en [`docs/interactivo/semana-16/index.html`](../../interactivo/semana-16/index.html).
<!-- /gen:enlaces -->

## 🎲 Evaluación individual: el cambio en vivo

### Reglas

- El cambio se hace **sobre tu propio sistema**: el repositorio de tu equipo (en tu rama) o, si no lo tienes sano, la rama `semana-16` del curso. Si tu equipo cambió nombres (otro dominio, otra entidad), aplicas el cambio a la pieza **equivalente** y lo dices al empezar.
- El cambio se sortea al minuto 0 del bloque (papeles numerados o el [simulador de la explicación interactiva](../../interactivo/semana-16/index.html#sorteo), proyectado). Puedes pedir **un** segundo sorteo, solo en ese momento; si lo haces, el criterio 1 de la rúbrica se califica como máximo en **B**.
- Tienes **85 minutos** (1:05 a 2:30) para la versión mínima y hasta las 3:50 para pruebas, README y evidencias.
- Todos los cambios tienen el mismo tamaño aproximado. Los que tocan menos capas piden **una prueba más**.

### Punto de partida

```bash
git fetch origin
git switch -c final-<tu-codigo> origin/semana-16      # o desde la rama de tu proyecto

cd sales-backend
docker compose -f compose-dev.yml up -d                # Oracle (healthy) y Redis
./mvnw verify                                          # unitarias + *IT + JaCoCo: BUILD SUCCESS
./mvnw spring-boot:run                                 # en otra terminal: queda en el 8080

cd ../sales-frontend
npm ci
npx ng test --watch=false                              # Vitest en verde
npx ng serve                                           # http://localhost:4200 -> /login
npm run e2e                                            # Playwright contra ng serve, en verde
```

> [!WARNING]
> Si algo de esto **no** está en verde antes del sorteo, avísalo en el bloque de verificación. No empieces un cambio sobre una base rota: no podrás distinguir tus errores de los que ya estaban, y la regla "sin romper lo anterior" se evalúa contra lo que mostraste a las 1:00.

### Definición de terminado (vale para los 10 cambios)

Un cambio está **terminado** solo si cumple todo esto:

1. Funciona de punta a punta **en el navegador** (no solo con `curl`).
2. Respeta las capas: DTO y no entidades en la API; validación espejo en la SPA y en el backend; el componente no arma URL a mano (`ApiService`).
3. Los errores llegan con el JSON de siempre del `GlobalExceptionHandler` y la SPA los muestra donde corresponde (400 bajo el campo; 403, 404 y 409 en una alerta con el mensaje del backend).
4. Hay **al menos una prueba nueva** que falla sin tu cambio y pasa con él.
5. `./mvnw verify`, `npx ng test --watch=false` y `npm run e2e` siguen en verde; `ModularityTests` también.
6. Commits pequeños con el código del cambio (por ejemplo `C4: regla de anulación solo del día`).
7. Una sección "Cambio en vivo (evaluación final)" en el README de tu proyecto con qué pediste, qué tocaste y cómo se prueba.

> [!NOTE]
> El proyecto no usa Flyway ni Liquibase: las tablas se crean con los scripts `sales-backend/db/01…06_*.sql`, que Oracle ejecuta **solo la primera vez** que se crea el volumen. Una "migración" es un script nuevo `db/07_*.sql` (con `ALTER SESSION SET CONTAINER = FREEPDB1;` como los demás) que además aplicas a tu base ya creada:
>
> ```bash
> docker exec -i sales-oracle sqlplus -s / as sysdba < db/07_<nombre>.sql
> ```
>
> Si cambias la entidad y olvidas aplicar el script, `ddl-auto: validate` detiene el arranque del backend con un error de *schema validation*. Es justamente lo que tiene que pasar.

### Los 10 cambios del sorteo

<details>
<summary><b>C1 · Código de barras en el producto (migración + DTO + formulario)</b></summary>

**Pedido del negocio:** la caja quiere registrar el código de barras de cada producto. Es opcional, pero si se escribe debe tener entre 8 y 13 dígitos y no puede repetirse.

**Capas:** `db/07_producto_codigo.sql` (`ALTER TABLE SALES_APP.PRODUCTOS ADD (CODIGO VARCHAR2(13))` y un índice único) → `Producto` → `ProductoRequest` (`@Pattern(regexp = "\\d{8,13}", message = "El código debe tener entre 8 y 13 dígitos")`) → `ProductoResponse` y `ProductoMapper` → `ProductoServiceImpl` (409 si el código es de otro producto) → `producto.model.ts` → `ProductoForm` (control con `Validators.pattern`) → columna en `ProductoList`.

**Criterios de aceptación**

- [ ] El backend arranca con `ddl-auto: validate` después de aplicar el script.
- [ ] `POST /api/v1/productos` con `"codigo":"12AB"` → 400 con `errores.codigo` = `El código debe tener entre 8 y 13 dígitos`; en la SPA el mensaje sale **bajo el campo** y no sale ninguna petición si la validación local ya lo detecta.
- [ ] Guardar dos productos con el mismo código → 409 con un mensaje claro que la SPA muestra en la alerta.
- [ ] Un producto sin código se sigue guardando (el campo es opcional) y la lista muestra la columna "Código".
- [ ] Prueba nueva: un caso en `ProductoControllerTest` (400 por patrón) **y** uno en `producto-form.spec.ts`.

</details>

<details>
<summary><b>C2 · Filtro por vendedor en el reporte de ventas</b></summary>

**Pedido del negocio:** el supervisor quiere ver el reporte de un rango de fechas **solo de un vendedor**.

**Capas:** `VentaRepository.agregar` y `resumir` con `AND (:vendedor IS NULL OR v.vendedor = :vendedor)` → `VentaService.reporte(desde, hasta, vendedor)` → `VentaController` con `@RequestParam(required = false) String vendedor` → `VentaService.reporte(...)` de la SPA (no envía el parámetro vacío) → campo "Vendedor" en el componente `VentaReporte` (`venta-reporte.ts`).

**Criterios de aceptación**

- [ ] `GET /api/v1/ventas/reporte?desde=…&hasta=…&vendedor=vendedor` devuelve solo las ventas de `vendedor` y los agregados (`cantidadVentas`, `totalVendido`, `ticketPromedio`) cambian en consecuencia.
- [ ] Sin `vendedor`, la respuesta es **idéntica** a la de antes del cambio.
- [ ] La caché `reporte-ventas` no mezcla resultados: el reporte de `vendedor` y el general quedan en **claves distintas** (compruébalo con `redis-cli --scan --pattern "sales::reporte-ventas*"`).
- [ ] En la SPA, escribir el vendedor y cambiar el rango hace **una** petición con `vendedor=` en Network.
- [ ] Prueba nueva: un caso en el backend (servicio o controlador) que filtra por vendedor y uno en Vitest que comprueba el parámetro.

</details>

<details>
<summary><b>C3 · Nueva regla de rol: el SUPERVISOR administra categorías (pero no las elimina)</b></summary>

**Pedido del negocio:** el supervisor de tienda debe poder crear y editar categorías; eliminar sigue siendo solo del ADMIN.

**Capas:** `SecurityConfig` (reglas por método **antes** de la regla general `CATALOGO` → ADMIN) → rutas `catalogo/categorias/nueva` y `:id/editar` con `SUPERVISOR_O_ADMIN` → botones de `CategoriaList` (crear y editar con `SUPERVISOR_O_ADMIN`, eliminar con `SOLO_ADMIN`).

**Criterios de aceptación**

- [ ] Como `supervisor`: `POST` y `PUT /api/v1/categorias` → 201 y 200; `DELETE` → 403 `El usuario 'supervisor' no tiene permiso para esta operación`.
- [ ] Como `vendedor`: `POST /api/v1/categorias` → 403. Sin token → 401.
- [ ] Productos **no** cambia: el supervisor sigue sin poder crear productos (403).
- [ ] En la SPA, el supervisor ve "Nueva categoría" y "Editar", no ve "Eliminar"; el vendedor no ve ninguno y `/catalogo/categorias/nueva` lo lleva a `/sin-permiso`.
- [ ] Pruebas nuevas (cambio corto, pide dos): `CategoriaControllerTest` con `TokensDePrueba` para supervisor (201 y 403 en `DELETE`) y una prueba de la SPA que verifica los botones por rol con `proveerAuthFalso(['SUPERVISOR', 'VENDEDOR'])`.

</details>

<details>
<summary><b>C4 · Regla de negocio: solo se anulan ventas del día (409)</b></summary>

**Pedido del negocio:** contabilidad cierra cada día; una venta de un día anterior ya no se puede anular.

**Capas:** `VentaServiceImpl.anular` (comparar `venta.getFecha().toLocalDate()` con la fecha de hoy y lanzar una excepción de conflicto **antes** de reponer stock) → `GlobalExceptionHandler` (409 con el JSON de siempre) → `VentaList` y `VentaDetalle` (el botón Anular se deshabilita con un *tooltip* si la venta no es de hoy; el 409 se muestra igual si llega).

**Criterios de aceptación**

- [ ] `PATCH /api/v1/ventas/{id}/anular` sobre una venta de ejemplo de noviembre (`db/04_ventas_ejemplo.sql`) → 409 `Solo se pueden anular ventas del día` y el stock **no** cambia.
- [ ] Anular una venta registrada hoy sigue funcionando (200, stock repuesto).
- [ ] El orden de las reglas se respeta: inexistente → 404; ya anulada → 409 `La venta N ya está anulada`; de otro día → 409 nuevo.
- [ ] La suite E2E sigue en verde (sus ventas son de hoy y se anulan en el `afterEach`).
- [ ] Prueba nueva: una prueba del servicio o una `*IT` que verifica el 409 **y** que el stock quedó igual.

> [!TIP]
> Recuerda el error 7 de la semana 13: el contenedor corre con `TZ: America/Lima`. Si comparas fechas en UTC, una venta de las 8 p. m. queda en "mañana".

</details>

<details>
<summary><b>C5 · Nueva validación: máximo 100 unidades por línea de venta</b></summary>

**Pedido del negocio:** para evitar errores de digitación, ninguna línea puede tener más de 100 unidades.

**Capas:** `DetalleVentaRequest` (`@Max(value = 100, message = "La cantidad máxima por línea es 100")`) → `VentaForm` (`Validators.max(100)` en el control `cantidad` de cada línea del `FormArray`, con su mensaje).

**Criterios de aceptación**

- [ ] `POST /api/v1/ventas` con `{"detalles":[{"productoId":1,"cantidad":101}]}` → 400 con `errores["detalles[0].cantidad"]` = `La cantidad máxima por línea es 100`.
- [ ] Con cantidad 100 y stock suficiente → 201. Con cantidad 100 y stock insuficiente → 409 de stock (la validación no tapa la regla de negocio).
- [ ] En la SPA, escribir 101 marca el campo con el mensaje, deshabilita "Registrar venta" y no sale ninguna petición.
- [ ] Pruebas nuevas (cambio corto, pide dos): `VentaControllerTest` (400 con la clave `detalles[0].cantidad`) y `venta-form.spec.ts` (no envía con 101).

</details>

<details>
<summary><b>C6 · Nuevo caso E2E: el supervisor anula una venta y el stock vuelve</b></summary>

**Pedido del negocio:** QA quiere que la anulación quede protegida por una prueba de navegador, como ya lo está el registro.

**Capas:** `sales-frontend/e2e/ventas.spec.ts` (o un archivo nuevo en `e2e/`) reutilizando `iniciarSesion` y `Api` de `e2e/utilidades.ts`. Si algún selector no es accesible (botón sin nombre, diálogo sin título), lo corriges en el HTML del componente.

**Criterios de aceptación**

- [ ] La prueba prepara su venta **por la API** (no por la pantalla), lee el stock antes, inicia sesión como `supervisor` por la pantalla de login, anula desde la lista con el `ConfirmDialog` y verifica el estado `ANULADA` en pantalla.
- [ ] Comprueba por la API que el stock volvió al valor inicial.
- [ ] Un segundo caso: como `vendedor`, el botón Anular **no** está en la página.
- [ ] Usa selectores por rol y nombre (`getByRole`, `getByLabel`), no clases CSS ni `nth-child`.
- [ ] `npm run e2e` en verde dos veces seguidas (la prueba deja la base como la encontró). Muestras el reporte con `npm run e2e:reporte`.

</details>

<details>
<summary><b>C7 · Venta mayor del periodo en el reporte</b></summary>

**Pedido del negocio:** además del total y el ticket promedio, la gerencia quiere ver la venta más alta del rango.

**Capas:** `VentaAgregado` (nuevo componente `ventaMayor`; el constructor de la consulta JPQL recibe `MAX(v.total)` con `COALESCE`) → `VentaRepository.agregar` → interfaz `VentaAgregado` de `venta.model.ts` → tarjeta nueva en el componente `VentaReporte` (`venta-reporte.ts`).

**Criterios de aceptación**

- [ ] `GET /api/v1/ventas/reporte?desde=…&hasta=…` incluye `agregado.ventaMayor`; con un rango sin ventas vale `0` (no `null`).
- [ ] Las ventas `ANULADAS` no cuentan (igual que el total).
- [ ] La SPA muestra "Venta mayor" con el formato de moneda `S/` que ya usa el reporte.
- [ ] La caché sigue funcionando: tras registrar una venta mayor, el reporte se recalcula (log `consulta real a la base`).
- [ ] Prueba nueva: una `*IT` del repositorio (como `VentaRepositoryReporteIT`) con el valor esperado y una de Vitest para la tarjeta.

</details>

<details>
<summary><b>C8 · Validación de precio: máximo 2 decimales</b></summary>

**Pedido del negocio:** se registró un producto a S/ 4.199 y la caja no puede cobrar milésimas.

**Capas:** `ProductoRequest.precio` (`@Digits(integer = 8, fraction = 2, message = "El precio admite como máximo 2 decimales")`) → `ProductoForm` (validador propio o `Validators.pattern` con su mensaje bajo el campo).

**Criterios de aceptación**

- [ ] `POST` o `PUT /api/v1/productos` con `"precio": 4.199` → 400 con `errores.precio` = `El precio admite como máximo 2 decimales`.
- [ ] `4.19`, `4.1` y `4` se aceptan; un precio negativo sigue dando `El precio no puede ser negativo`.
- [ ] La SPA muestra el mensaje bajo el campo y no envía; si el backend igual responde 400, el mensaje del servidor sale bajo el mismo campo.
- [ ] Pruebas nuevas (cambio corto, pide dos): `ProductoControllerTest` (400) y `producto-form.spec.ts` (validador con 3 decimales y con 2).

</details>

<details>
<summary><b>C9 · Auditoría de la anulación: quién y cuándo (migración + DTO + detalle)</b></summary>

**Pedido del negocio:** al anular, debe quedar registrado quién lo hizo y a qué hora.

**Capas:** `db/07_ventas_anulacion.sql` (`ALTER TABLE SALES_APP.VENTAS ADD (ANULADO_POR VARCHAR2(50), FECHA_ANULACION TIMESTAMP)`) → `Venta` → `VentaResponse` y `VentaMapper` → `VentaController.anular` recibe `Authentication` (como ya hace `crear`) → `VentaServiceImpl.anular(id, usuario)` → `venta.model.ts` → `VentaDetalle` muestra "Anulada por … el …".

**Criterios de aceptación**

- [ ] Script aplicado y backend arrancando con `ddl-auto: validate`.
- [ ] `PATCH /api/v1/ventas/{id}/anular` como `supervisor` → 200 con `anuladoPor: "supervisor"` y `fechaAnulacion` con la hora de Lima.
- [ ] Una venta `REGISTRADA` tiene los dos campos en `null` y la SPA no muestra la línea.
- [ ] El `username` sale del **token** (`authentication.getName()`), nunca del cuerpo de la petición.
- [ ] Prueba nueva: `VentaAnularIT` (o el `VentaControllerTest`) verifica `anuladoPor`; un `venta-detalle.spec.ts` verifica la línea.

</details>

<details>
<summary><b>C10 · Exportar el reporte a CSV</b></summary>

**Pedido del negocio:** el supervisor quiere abrir el reporte en una hoja de cálculo.

**Capas:** solo la SPA: botón "Exportar CSV" en el componente `VentaReporte` (`venta-reporte.ts`) que arma el archivo con las filas de `reporte().ventas` (sin otra petición al backend) y lo descarga con un `Blob`; función pura `aCsv(...)` en un archivo propio para poder probarla.

**Criterios de aceptación**

- [ ] El archivo se llama `reporte-ventas-<desde>-<hasta>.csv` y tiene la cabecera `id;fecha;estado;total;detalles` y una fila por venta.
- [ ] Los decimales usan punto, el separador es `;` y un texto con `;` va entre comillas.
- [ ] El botón está deshabilitado si no hay reporte cargado o si no hay ventas.
- [ ] No sale ninguna petición nueva en Network al exportar.
- [ ] Pruebas nuevas (cambio de una sola capa, pide dos): Vitest de `aCsv` (cabecera, decimales, comillas) **y** un caso E2E que pulsa el botón y verifica el nombre del archivo descargado (`page.waitForEvent('download')`).

</details>

## 🎤 Sustentación

### Guion del turno (10 minutos)

| Minuto | Qué haces | Qué muestras |
|:---:|---|---|
| 0:00 – 5:00 | **Demo del flujo completo** sobre la pila de producción (`http://localhost:8088`), con DevTools → Network abierto | 1) Login como `vendedor` → nueva venta de 2 líneas → 201. 2) Misma venta con cantidad 999 → 409 y el formulario conserva los datos. 3) Como `vendedor`, el reporte te lleva a `/sin-permiso`. 4) Login como `supervisor` → reporte del día con la venta. 5) Anular la venta con confirmación → el stock vuelve y el reporte se recalcula. |
| 5:00 – 7:00 | **Tu cambio en vivo** | Qué pediste, qué capas tocaste (abre el diff), tu prueba nueva corriendo, y lo que falta si no terminaste. |
| 7:00 – 10:00 | **Preguntas** | El docente elige 2 o 3 preguntas del banco, de temas distintos, y puede pedirte un mini cambio de una línea. |

> [!TIP]
> Practica la demo con cronómetro. Si te pasas de 5 minutos, recorta el login (deja la sesión de `vendedor` abierta en una pestaña y la de `supervisor` en otra: la sesión es **por pestaña**, `sessionStorage`). Ten a mano la terminal con `docker compose ps` para la pregunta de despliegue.

### Banco de preguntas

El docente elige por tema. Responde con el código y el navegador abiertos: una respuesta que se demuestra vale más que una recitada.

<details>
<summary><b>Arquitectura (1–5)</b></summary>

| # | Pregunta | Qué se espera en la respuesta |
|:---:|---|---|
| 1 | Muéstrame el camino de "Registrar venta" desde el clic hasta Oracle. | Nombra en orden `VentaForm` → `VentaService` (SPA) → interceptores → nginx `/api` → seguridad → `VentaController` → `VentaServiceImpl` → `ProductoService` → repositorios → Oracle, y la respuesta de vuelta. Abre al menos dos de esos archivos. |
| 2 | ¿Por qué `ventas` llama a `ProductoService` y no a `ProductoRepository`? ¿Qué lo impide? | Monolito modular con Spring Modulith: `ventas` solo usa la API pública de `catalogo` (`@NamedInterface`); `ModularityTests` falla si se cruza la frontera. Menciona el beneficio: se puede cambiar el interior de `catalogo` sin tocar `ventas`. |
| 3 | ¿Por qué la API devuelve DTO (`record`) y no las entidades? | Contrato estable, no se filtran campos internos (el hash de la contraseña), se evitan problemas de carga diferida y ciclos al serializar; MapStruct hace la conversión. |
| 4 | ¿Por qué `DetalleVenta` guarda el nombre y el precio del producto si ya tiene el `productoId`? | Es una foto del momento de la venta: si mañana cambia el precio o el nombre, la venta histórica no debe cambiar. Distingue dato histórico de dato maestro. |
| 5 | ¿Cómo está organizada la SPA y dónde pondrías una pantalla nueva? | `core` (una sola vez: auth, interceptores, guards, `ApiService`), `shared` (reutilizable), `layout`, `features/<funcionalidad>` con modelo, servicio y componentes; ruta *lazy* con `loadComponent` y `data.roles`. |

</details>

<details>
<summary><b>Decisiones de diseño y datos (6–9)</b></summary>

| # | Pregunta | Qué se espera en la respuesta |
|:---:|---|---|
| 6 | ¿Qué hace `@Transactional` en `crear` y qué pasaría sin ella cuando la segunda línea no tiene stock? | Todo o nada: la excepción provoca *rollback* y el stock de la primera línea no se descuenta. Sin la transacción, la primera línea quedaría descontada sin venta. Lo demuestra con el 409 de la demo. |
| 7 | ¿Por qué el reporte usa una consulta JPQL con `SELECT new ...VentaAgregado(...)` y no un `findAll()` con sumas en Java? | Oracle calcula `COUNT` y `SUM` y a Java llega una fila: menos datos por la red, menos memoria. Proyección a `record`, no entidad. |
| 8 | ¿Qué es el problema N+1 y dónde lo resolviste? | Una consulta para la lista y una más por cada fila para la relación. Lo resolvió con `@EntityGraph` (o `JOIN FETCH`) en las consultas de ventas con detalles y productos con categoría; lo muestra en el log SQL. |
| 9 | ¿Por qué `ddl-auto: validate` y no `update`? ¿Qué pasa si agregas un campo a la entidad sin script? | El esquema lo controlan los scripts versionados en `db/`; Hibernate solo comprueba que coincida y detiene el arranque si falta una columna. Con `update` el esquema cambiaría sin control ni historial. |

</details>

<details>
<summary><b>Seguridad (10–15)</b></summary>

| # | Pregunta | Qué se espera en la respuesta |
|:---:|---|---|
| 10 | ¿Qué hay dentro del accessToken y por qué la SPA puede leerlo pero no falsificarlo? | Payload base64url con `sub`, roles, `exp`; firmado con RS256 por la clave privada del backend. Si se cambia un rol, la firma no coincide y el backend responde 401. La SPA lo lee solo para mostrar y para saber cuándo vence. |
| 11 | Un vendedor fuerza visible el botón Anular. ¿Qué pasa y quién lo detiene? | 403 desde `SecurityConfig` (`hasAnyRole("SUPERVISOR", "ADMIN")` en `PATCH /api/v1/ventas/*/anular`); la venta sigue REGISTRADA. Ocultar en la SPA es experiencia de usuario, no protección. |
| 12 | ¿Por qué el accessToken dura 15 minutos y el refreshToken 8 horas? ¿Qué pasa con 3 peticiones a la vez y el token vencido? | Equilibrio entre seguridad (ventana corta si se roba el token) y comodidad. `authInterceptor` renueva una sola vez (`shareReplay(1)`) y reintenta las tres. |
| 13 | ¿Por qué un usuario desactivado ve "Usuario o contraseña incorrectos"? | Para no revelar qué cuentas existen (enumeración de usuarios). Mismo mensaje para usuario inexistente, contraseña errada o desactivado. |
| 14 | En producción, ¿dónde están las claves del JWT y la contraseña de Oracle? | Fuera de la imagen y fuera de git: secretos montados por Docker en `/run/secrets/` (generados con `generar-claves.sh`) y variables en `deploy/.env` (ignorado por git; se versiona solo `.env.example`). |
| 15 | ¿Por qué en producción no hay CORS y en desarrollo sí? | En producción nginx sirve la SPA y reenvía `/api` al backend: mismo origen. En desarrollo la SPA está en el 4200 y el backend en el 8080: orígenes distintos, se necesita `CorsConfig`. Menciona el cuidado con `apiBaseUrl: ''` y `rutaDelBackend` para que el Bearer no salga a otros dominios. |

</details>

<details>
<summary><b>Pruebas y calidad (16–20)</b></summary>

| # | Pregunta | Qué se espera en la respuesta |
|:---:|---|---|
| 16 | ¿Qué diferencia hay entre una prueba `*Test` y una `*IT` en tu backend? ¿Cuándo corre cada una? | `*Test`: unitarias o de capa (`@WebMvcTest`, Mockito), rápidas, con Surefire en `test`. `*IT`: contexto completo contra Oracle, con Failsafe en `integration-test`/`verify`. `./mvnw verify` corre ambas. |
| 17 | Abre tu reporte de JaCoCo. ¿Qué clase tiene menos cobertura y te preocupa? | Sabe dónde está (`target/site/jacoco/index.html`), distingue cobertura de líneas y de ramas, y argumenta: no es lo mismo una clase de configuración poco cubierta que una regla de negocio sin probar. Sabe que el umbral corta el build. |
| 18 | ¿Qué prueba una E2E de Playwright que no prueba Vitest? | El sistema real integrado (navegador, SPA, backend, Oracle) sin mocks, como lo usa una persona. Es más lenta y frágil, por eso hay pocas y las unitarias son muchas (pirámide). Explica cómo deja la base limpia (anular en `afterEach`). |
| 19 | ¿Por qué tus pruebas E2E buscan elementos con `getByRole` y `getByLabel`? | Son selectores accesibles y estables: si funcionan, un lector de pantalla también encuentra el control. Las clases CSS cambian con el diseño. Relaciona con la revisión de accesibilidad de la semana 14. |
| 20 | ¿Qué hace tu pipeline de GitHub Actions y qué pasa si alguien sube código que rompe una prueba? | Explica los pasos de su *workflow* (compilar, pruebas del backend y de la SPA, lo que haya configurado su equipo) y que el commit o el *pull request* queda en rojo. Muestra una ejecución real en la pestaña Actions. |

</details>

<details>
<summary><b>Despliegue y operación (21–24)</b></summary>

| # | Pregunta | Qué se espera en la respuesta |
|:---:|---|---|
| 21 | Levanta tu sistema desde cero. ¿Qué contenedores hay y por qué solo uno publica puerto? | `cd deploy && docker compose up -d --build`; `oracle`, `redis`, `backend`, `frontend`. Solo nginx publica el 8088; backend, Oracle y Redis quedan en la red interna de compose (menos superficie de ataque). |
| 22 | ¿Qué gana la imagen del backend con un `Dockerfile` multi-etapa? | La etapa de construcción (JDK, Maven, `~/.m2`, fuentes) no viaja: la imagen final solo lleva el JRE y el jar en capas, corre como usuario no root. Las capas de dependencias se cachean y la reconstrucción es rápida. |
| 23 | Apaga Redis (`docker compose stop redis`). ¿Qué le pasa a la API? | Sigue respondiendo: `CacheErrorHandler` registra un WARN y consulta la base; cada petición paga el *timeout* de Lettuce. El *healthcheck* usa `readiness` (estado y base de datos) para no marcar caído al backend por Redis. |
| 24 | ¿Cómo sabes que la caché del reporte no muestra datos viejos después de anular una venta? | `@CacheEvict(value = "reporte-ventas", allEntries = true)` en `crear` y `anular`; lo demuestra con `redis-cli --scan --pattern "sales::*"` antes y después, o con el log `consulta real a la base`. |

</details>

**Mini cambios de una línea** (el docente puede pedir uno en el turno de preguntas):

- Cambia el mensaje de un `@NotBlank` y muestra dónde aparece en la SPA.
- Quita `@Transactional` de `crear`, repite la venta con 999 y explica lo que pasó con el stock (y vuelve a ponerla).
- Cambia el `data.roles` de `/ventas/reporte` a `SOLO_ADMIN` e inicia sesión como `supervisor`.
- Comenta la regla de `PATCH /api/v1/ventas/*/anular` en `SecurityConfig` y demuestra con `curl` que un vendedor puede anular (y vuelve a ponerla).

## 📊 Rúbrica

Cada criterio se califica en un nivel (A = 20, B = 15, C = 10, D = 5 puntos; 0 si no se presenta). La nota es la suma de `peso / 100 × puntos del nivel`, sobre 20. La columna **Máx.** muestra cuánto aporta cada criterio si alcanzas el nivel A.

| Criterio | Peso | Máx. | A · 20 | B · 15 | C · 10 | D · 5 |
|---|---:|---:|---|---|---|---|
| 1. Cambio en vivo: funcionalidad de punta a punta | 25 | 5.0 | Cumple **todos** los criterios de aceptación de su cambio y la definición de terminado; funciona en el navegador y respeta las capas. | Funciona de punta a punta, pero falla un criterio de aceptación (un mensaje, un caso borde, la SPA no muestra un error). | Funciona solo en una capa (solo backend con `curl` o solo la pantalla), o rompe algo que antes funcionaba. | Empezó el cambio, pero no funciona ni puede explicar qué falta. |
| 2. Cambio en vivo: pruebas y calidad del código | 15 | 3.0 | Las pruebas pedidas fallan sin el cambio y pasan con él; las tres suites en verde; commits pequeños con el código del cambio. | Falta una de las pruebas pedidas o una suite tiene un fallo que explica. | Sin pruebas nuevas, o un único commit al final. | Suites en rojo por su cambio. |
| 3. Demo del sistema completo | 15 | 3.0 | En 5 minutos y sobre la pila de producción: login, venta, 409, 403, reporte y anulación con stock repuesto, con Network abierto. | Completa, pero en desarrollo (`ng serve`) o se pasa del tiempo. | Falta uno de los pasos o un error del flujo no se puede mostrar. | La pila no arranca o solo muestra pantallas sueltas. |
| 4. Arquitectura y decisiones de diseño | 15 | 3.0 | Responde con precisión y con el código abierto; justifica decisiones (DTO, módulos, transacción, proyecciones) y sus alternativas. | Responde bien con pequeñas imprecisiones. | Responde de memoria, sin poder mostrarlo en su código. | No puede explicar la estructura de su propio sistema. |
| 5. Seguridad, pruebas y despliegue | 15 | 3.0 | Explica y demuestra JWT, roles en las dos puntas, tipos de prueba y la pila Docker; responde por qué, no solo qué. | Explica bien dos de los tres temas y el tercero con dudas. | Confunde conceptos centrales (por ejemplo, cree que ocultar un botón protege). | No responde las preguntas de estos temas. |
| 6. Repositorio, README y evidencias | 10 | 2.0 | Checklist de entrega completo: rama, README con el cambio, pila documentada, evidencias reales, topics del repositorio. | Falta un elemento del checklist. | Faltan varios elementos o las evidencias no son reales. | Sin README del cambio ni evidencias. |
| 7. Comunicación, actitud e integridad | 5 | 1.0 | Puntual, claro, ordenado, lenguaje técnico preciso, reconoce con honestidad lo que no logró. | Pequeños problemas de orden o tiempo. | Desordenado o fuera de tiempo; respuestas vagas. | Llega tarde sin aviso o actitud no profesional. |
| **Total** | **100** | **20.0** | | | | |

**Correspondencia con el [sílabo](../../silabo_lp2_2026_2.md)** (sesión 16: evaluación final individual teórico-práctica mediante demostración, preguntas técnicas y revisión de evidencias): la parte práctica son los criterios 1 y 2; la demostración, el 3; las preguntas técnicas, el 4 y el 5; la revisión de evidencias, el 6; y el 7 recoge la comunicación y la integridad. Esta rúbrica califica la evaluación final individual (10 %); las sustentaciones pendientes del Producto de la Unidad 3 se califican con la [rúbrica de la semana 15](semana-15-evaluacion-unidad-3.md#-rúbrica).

**Subaspectos que el docente observa en la sustentación** (criterios 3, 4, 5 y 7):

| Subaspecto | Qué se observa |
|---|---|
| Aporte individual | Demuestras que **tú** entiendes y puedes cambiar el sistema completo, no solo la parte que hiciste en el equipo. |
| Comunicación y orden | Claridad, estructura, tiempo y lenguaje técnico. |
| Presentación personal y actitud | Puntualidad, vestimenta adecuada, actitud profesional, honestidad y coherencia con los valores institucionales. |
| Repositorio y estándares | Topics académicos, organización, commits ([guía del Proyecto Sello](../../proyecto-sello/index.md)). |
| Documentación | README navegable y alineado con lo que muestras. |
| Demo ejecutiva | Introducción breve del producto (qué problema resuelve y para quién) antes de la demo. |

> [!NOTE]
> El umbral de logro es **70 % de los estudiantes en nivel B o superior** en cada criterio técnico ([matriz de competencias](../../proyecto-sello/matriz-competencias.md)).

## ✅ Checklist previo y de entrega

Hazlo en casa y otra vez al llegar. En la explicación interactiva tienes este mismo checklist con casillas que se guardan en tu navegador.

**Repositorio y ramas**

- [ ] Tu repositorio remoto acepta `git push` y tiene los topics académicos del [Proyecto Sello](../../proyecto-sello/index.md#5-repositorio-académico-y-topics).
- [ ] Tienes la rama de partida descargada (`git fetch origin`; la de tu proyecto o `semana-16`) y sabes crear `final-<tu-codigo>` desde ella.
- [ ] El historial muestra commits pequeños y descriptivos de todo el ciclo (es tu evidencia de proceso).

**Pila funcionando**

- [ ] `java -version` dice 21, `node -v` dice 22, `docker ps` funciona.
- [ ] Desarrollo: `docker compose -f compose-dev.yml up -d` deja `sales-oracle` **(healthy)** y `sales-redis`; el backend arranca en el 8080 y `ng serve` en el 4200.
- [ ] Producción: `cd deploy && cp .env.example .env && ./generar-claves.sh && docker compose up -d --build` deja los cuatro contenedores **healthy** y `http://localhost:8088` abre el login.
- [ ] Sabes aplicar un script nuevo a la base ya creada: `docker exec -i sales-oracle sqlplus -s / as sysdba < db/07_<nombre>.sql`.

**Pruebas en verde**

- [ ] `./mvnw verify`: unitarias, `*IT`, `ModularityTests` y el umbral de JaCoCo, `BUILD SUCCESS`.
- [ ] `npx ng test --watch=false` en verde y `npx ng build` sin errores ni avisos de presupuesto.
- [ ] `npm run e2e` en verde contra `ng serve` (y, si lo configuraste, con `E2E_BASE_URL=http://localhost:8088`).
- [ ] El último *workflow* de GitHub Actions de tu repositorio está en verde.

**README y evidencias**

- [ ] El README del proyecto explica cómo levantar desarrollo y producción, los usuarios de prueba y cómo correr cada suite de pruebas.
- [ ] Tienes una carpeta o archivo de evidencias con salidas **reales**: resumen de `./mvnw verify`, de Vitest y de Playwright, `docker compose ps` y capturas del flujo de la demo con Network.
- [ ] Al terminar el cambio en vivo: sección "Cambio en vivo (evaluación final)" con el código del cambio (C1–C10), archivos tocados, cómo se prueba y lo que **no** te funcionó, si algo falló.

**Demo y conceptos**

- [ ] Practicaste la demo de 5 minutos con cronómetro, con dos pestañas (`vendedor` y `supervisor`).
- [ ] Puedes responder al menos una pregunta de cada tema del banco sin mirar tus apuntes.

**Entrega final** (antes de las 3:50):

```bash
git add -A
git commit -m "C<n>: pruebas, README y evidencias del cambio en vivo"
git push -u origin final-<tu-codigo>
```

## ⚖️ Integridad académica

- La evaluación es **individual**. Puedes consultar tus guías, la documentación oficial (Spring, Angular, Playwright, Docker) y **tu propio** repositorio.
- No está permitido copiar código de compañeros ni compartir el tuyo durante la sesión. Tampoco puedes pedirle a un asistente de IA que resuelva tu cambio. Si el docente autoriza alguna herramienta, decláralo en el README con lo que te ayudó a hacer.
- Reutilizar código de tu equipo y de tus semanas anteriores **está permitido y se espera**, pero debes poder explicar cada línea que muestres. En la sustentación se evalúa lo que **tú** entiendes, no lo que el equipo entregó.
- Si reutilizas un fragmento de una fuente externa, cítalo en un comentario o en el README.
- Tus commits del día son tu evidencia de proceso. Un cambio que aparece en un solo commit, o que no puedes explicar, se califica en **D** en los criterios 1 y 2, aunque funcione.
- Dos cambios con la misma estructura no trivial (nombres, comentarios, errores idénticos) se revisan en una sustentación ampliada. Se aplica el Reglamento de Estudios de la UPeU.
- Lo honesto se premia: decir "esto no lo logré y así lo haría" vale más que ocultarlo.

> [!TIP]
> Hoy cierras un trabajo de dieciséis semanas. Que lo último que muestres sea lo mismo que esperas de un buen profesional: un sistema que funciona, un código que puedes explicar y la honestidad de decir qué falta.

## 🆘 ¿Te atascaste?

<details>
<summary><b>El backend no arranca después de agregar un campo a la entidad</b></summary>

`ddl-auto: validate` compara la entidad con la tabla y detiene el arranque si falta la columna. Los scripts de `db/` solo se ejecutan cuando se **crea** el volumen de Oracle, así que tu `07_*.sql` no corrió solo. Aplícalo a mano con `docker exec -i sales-oracle sqlplus -s / as sysdba < db/07_<nombre>.sql` (revisa que empiece con `ALTER SESSION SET CONTAINER = FREEPDB1;` y use el esquema `SALES_APP.`). Para la pila de producción, el mismo script con `docker compose exec -T oracle ...`, o recrea el volumen si no te importa perder los datos de prueba.
</details>

<details>
<summary><b>La app no arranca: <i>Can't configure requestMatchers after anyRequest</i></b></summary>

Agregaste tu regla nueva (C3) **después** de `.anyRequest().authenticated()`. Spring Security evalúa las reglas en orden: muévela antes. Y ojo con el orden entre tus reglas: la regla por método (`HttpMethod.POST` de categorías para SUPERVISOR) debe ir **antes** de la regla general `CATALOGO` → ADMIN, o nunca se alcanzará.
</details>

<details>
<summary><b><code>ModularityTests</code> falla después del cambio</b></summary>

Usaste desde un módulo un tipo interno de otro (por ejemplo, la entidad `Producto` desde `ventas`). Es el error 1 de la semana 13: *depends on non-exposed type ... within module 'catalogo'*. Usa la API pública (`ProductoService` y sus DTO) o declara el tipo en el módulo correcto. No abras dependencias nuevas entre módulos para "salir del paso".
</details>

<details>
<summary><b>El reporte muestra datos viejos después de mi cambio (C2, C7)</b></summary>

El reporte está en la caché `reporte-ventas` de Redis, con TTL de unos minutos. Si cambiaste la **forma** del `VentaReporte` (C7), las entradas viejas en Redis tienen la forma anterior: lo más simple es reiniciar Redis (`docker restart sales-redis`; no tiene volumen, la caché empieza vacía) o borrar la clave exacta con `redis-cli DEL "<clave>"`, copiada de la salida de `--scan`. Si agregaste un parámetro (C2), la clave `SimpleKey [...]` ya lo incluye; compruébalo con `--scan`. Recuerda que la clave lleva un **espacio** después de cada coma.
</details>

<details>
<summary><b>Mis fechas salen corridas 5 horas (C4, C9)</b></summary>

Es el error 7 de la semana 13: `LocalDateTime.now()` usa la zona de la JVM. En la pila de producción, `backend` y `oracle` tienen `TZ: America/Lima` en `deploy/compose.yml`; si ejecutas otra cosa (una prueba, otro contenedor), revisa su zona antes de comparar "hoy".
</details>

<details>
<summary><b>Mi prueba E2E pasa una vez y falla la segunda (C6, C10)</b></summary>

La prueba dejó la base distinta: el stock bajó o una venta quedó registrada. Las pruebas de `e2e/` comparten la base y corren en orden (`workers: 1`); prepara los datos por la API y límpialos en `afterEach` (anular repone el stock), como hace `ventas.spec.ts`. Si falla, el reporte de Playwright guarda la captura y la traza: `npm run e2e:reporte`.
</details>

<details>
<summary><b>Pruebas viejas de la SPA fallan con <code>Cannot read properties of null (reading 'click')</code></b></summary>

Es el error 2 de la semana 11: cambiaste qué botones ve cada rol (C3, C4) y la prueba arranca sin sesión o con otros roles. Usa `proveerAuthFalso([...])` con los roles que necesita cada caso.
</details>

<details>
<summary><b>El 400 de una línea de venta no aparece bajo el campo (C5)</b></summary>

La clave del error es `detalles[0].cantidad`, no `cantidad`. Para encontrar el control en el `FormArray`, convierte la clave en una ruta: `this.form.get(['detalles', 0, 'cantidad'])`. Si no te alcanza el tiempo, la validación local (`Validators.max(100)`) ya impide enviar y el 400 del backend se muestra en la alerta: explícalo en tu README.
</details>

<details>
<summary><b>La pila de producción no levanta o el backend se reinicia en bucle</b></summary>

Mira `docker compose logs backend`. Los errores reales de la semana 13 fueron: una clave duplicada en `application-prod.yml` (*found duplicate key health*), una propiedad de Hikari con unidades (`5s` en vez de milisegundos) y Logback intentando escribir `logs/sales.log` en la imagen. Si cambiaste código, reconstruye con `docker compose up -d --build`: sin `--build` corres la imagen anterior.
</details>

## 👩‍🏫 Para el docente: organización y pistas de solución

<details>
<summary><b>Sorteo, turnos y pistas por cambio (resumen, sin código completo)</b></summary>

**Antes de la sesión**

- Publica la lista con el orden de sustentación rotado desde un número sorteado, y una segunda franja si el grupo supera los 12 estudiantes.
- Ten 10 papeles numerados (C1–C10) o proyecta la sección "Sorteo" de la explicación interactiva. Anota el cambio de cada estudiante y si pidió un segundo sorteo (tope B en el criterio 1).
- Ten a mano los usuarios de `db/05_seguridad.sql` (`admin/admin123`, `supervisor/super123`, `vendedor/vende123`).

**Verificación del producto (0:30 – 1:00)**: pide `docker compose ps` de la pila de producción, el resumen de `./mvnw verify` y de Vitest, y un login. Anota lo que **no** estaba en verde antes del sorteo para no cargarlo al cambio.

**Pistas por cambio**

| Cambio | Lo esencial | Señales de alerta |
|---|---|---|
| C1 | Script con `ALTER TABLE` + índice único; `@Pattern` en el DTO; 409 en el servicio con un `exists...AndIdNot` | Columna agregada con `update` en vez de script; validación solo en la SPA |
| C2 | Parámetro opcional en JPQL (`:vendedor IS NULL OR ...`); la clave de la caché incluye el parámetro | Filtrar en Java la lista completa; parámetro vacío enviado como `vendedor=` |
| C3 | Reglas por método antes de `CATALOGO`; rutas y botones con las constantes de roles | Solo ocultar botones; regla después de `anyRequest()` |
| C4 | Regla **antes** de reponer stock, dentro de la transacción; excepción mapeada a 409 | Comparar con UTC; reponer stock y luego lanzar (el *rollback* lo salva, pero debe explicarlo) |
| C5 | `@Max` en `DetalleVentaRequest` (ya tiene `@Valid` en la lista); `Validators.max` en cada línea | Validar solo en la SPA; no saber de dónde sale la clave `detalles[0].cantidad` |
| C6 | Datos por API, acciones por la pantalla, limpieza en `afterEach`, selectores por rol | `waitForTimeout`, selectores CSS, prueba que deja la base cambiada |
| C7 | Nuevo componente del `record` y del constructor JPQL con `COALESCE(MAX(...), 0)` | Calcular el máximo en la SPA; olvidar las anuladas |
| C8 | `@Digits(integer, fraction)` y validador espejo | Redondear en silencio en vez de rechazar |
| C9 | Script + entidad + DTO; `Authentication` en `anular`; usuario del token | Recibir el usuario en el cuerpo de la petición |
| C10 | Función pura `aCsv` probada; `Blob` + `URL.createObjectURL`; nada de peticiones nuevas | Un endpoint nuevo en el backend para algo que ya está en pantalla |

**En la sustentación**: elige preguntas de **temas distintos** (por ejemplo, una de arquitectura, una de seguridad y una de pruebas o despliegue). Prioriza las que toquen la zona de su cambio: si sacó C3, pregunta la 11; si sacó C6, la 18 o la 19. Si la respuesta es buena pero de memoria, pide que la muestre en el código.

**Cierre (3:50 – 4:00)**: errores frecuentes del día y la reflexión final del curso (ver Cierre).

</details>

## 🏁 Cierre del curso

**Ya sé hacer…**

- [ ] Construir un backend REST por capas y módulos, con validación, errores uniformes, transacciones y reportes.
- [ ] Construir una SPA Angular por funcionalidades, con formularios reactivos, tablas paginadas en el servidor y manejo de errores.
- [ ] Proteger un sistema con JWT y roles en las dos puntas, y explicar quién protege de verdad.
- [ ] Llevarlo a producción con Docker, caché y configuración por ambiente.
- [ ] Demostrar que funciona con pruebas unitarias, de integración y E2E, y con evidencias reales.
- [ ] Hacer un cambio de punta a punta en un sistema que conozco, sin romper lo anterior, y explicarlo ante otros.

### Reflexión final

Hace dieciséis semanas, en la [semana 1](semana-01-arquitectura-backend-rest.md), tu sistema era un controlador que devolvía una lista de productos. Hoy es un sistema de ventas con módulos, seguridad, una SPA, caché, contenedores y pruebas que se ejecutan solas. Ninguna de esas piezas apareció de golpe: cada semana le agregó una capa a lo de la anterior.

Antes de irte, escribe en el README de tu proyecto (o en tu cuaderno) una reflexión breve, como pide la [meditación de esta semana](../meditaciones/semana-16.md):

1. **Tres logros** de este ciclo de los que te sientas orgulloso (técnicos o personales).
2. **Dos mejoras** que harías a tu sistema si tuvieras una semana más, y por qué.
3. **Una persona** a quien agradecer, y qué aprendiste de ella.

El software nunca está terminado: siempre hay una versión siguiente. Tu formación tampoco. Gracias por el esfuerzo de estas dieciséis semanas. 🙏
