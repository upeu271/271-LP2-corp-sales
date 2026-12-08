# Semana 14 · Integración y estabilización

<!-- gen:encabezado -->
| Unidad | Semana | Fecha | Rama de inicio | Rama de llegada | Tiempo total |
|---|:---:|---|---|---|---|
| 3. Proyecto Integrador Full-Stack | 14 de 16 | 14-06-2027 | [`semana-13`](https://github.com/upeu271/271-LP2-corp-sales/tree/semana-13) | [`semana-14`](https://github.com/upeu271/271-LP2-corp-sales/tree/semana-14) | 4 h (2 h teoría + 2 h práctica) + 1.5 h autónomas |
<!-- /gen:encabezado -->

<!-- gen:meditacion -->
## 🙏 Meditación (3–5 min) · Examinadlo todo

> **1 Tesalonicenses 5:21 (RVR1960).** «Examinadlo todo; retened lo bueno.»

Pablo pide a los creyentes que no acepten todo sin pensar ni rechacen todo por desconfianza, sino que examinen, comparen y se queden con lo bueno. Es una invitación al pensamiento crítico con un propósito.

Esta semana estabilizas el sistema: pruebas de extremo a extremo, auditoría y corrección de errores. Una prueba es exactamente eso: examinar el comportamiento del sistema para retener lo que funciona y corregir lo que no. La auditoría registra quién hizo qué y cuándo, porque un sistema confiable rinde cuentas, idea que la Biblia también aplica a cada persona (Romanos 14:12).

Examinar no es buscar culpables, sino aprender. Un error encontrado en las pruebas es una buena noticia: es un error que no llegará al usuario. Del mismo modo, revisar nuestra propia conducta con honestidad, sin dureza ni excusas, es el camino para crecer.

**Para dialogar:** ¿Cómo podemos examinar el trabajo de otros (y el nuestro) de manera que ayude a mejorar y no a herir?

**Para esta semana:** Escribe una prueba de extremo a extremo para el flujo principal y documenta cada error que encuentres y cómo lo corregiste.

<sub>Esta meditación forma parte de las [16 meditaciones del curso](../meditaciones.md).</sub>
<!-- /gen:meditacion -->

## 🎯 Meta de hoy

En la semana 13 el Sistema de Ventas aprendió a vivir en un servidor: caché, perfil `prod`, imágenes Docker y una pila de cuatro contenedores. Funciona... **cuando todo sale bien**. Esta semana te toca la parte menos vistosa y más importante de un proyecto: **demostrar que funciona, encontrar dónde no y dejarlo estable** para la evaluación final.

Al terminar vas a tener:

- Una **pirámide de pruebas** con cuatro pisos, cada uno con su comando: **104 unitarias** (`*Test`, Surefire, sin Oracle), **20 de integración** (`*IT`, Failsafe, con Oracle y HTTP real), **14 escenarios E2E** con Playwright en el Chrome que ya tienes instalado y una **prueba de humo** de 14 comprobaciones sobre la pila desplegada.
- `FlujoVentaIT`: **una sola prueba** que recorre el negocio completo con los **tres roles reales**: el ADMIN crea un producto, el VENDEDOR lo vende, una venta sin stock da **409** y no toca nada, el SUPERVISOR la ve en el reporte y la anula, y el stock **vuelve**.
- `ErroresHttpIT`: la prueba de que **todos** los errores (400, 401, 403, 404, 405, 409, 415) tienen **el mismo formato** `{timestamp, status, error, message, path}`, vengan de un filtro de seguridad, de un controller o del `GlobalExceptionHandler`.
- **Cobertura medida con JaCoCo**: **85.8 %** de líneas y **60.3 %** de ramas, con un **umbral** (80 % / 55 %) que hace fallar `./mvnw verify` si alguien la baja. Y vas a ver ese umbral fallar a propósito.
- **Seis bugs reales** encontrados y corregidos: un 415 sin mensaje, errores inesperados que mostraban el *stack trace*, un `/ventas/abc` que llamaba a `/api/v1/ventas/NaN`, la página HTML de nginx cuando el backend se cae y un puñado de problemas de **accesibilidad** detectados con axe-core.
- `deploy/smoke.sh`, que revisa la pila en 2 segundos y **sale con código 1** si algo falla.
- Un **CI en GitHub Actions** que compila y prueba backend (con Oracle como *service container*) y frontend en cada *pull request*.
- Un `CHANGELOG.md` que resume las 14 semanas.

Partes de la rama `semana-13` y llegas a la rama `semana-14`. **No hay endpoints nuevos.** Lo nuevo son las pruebas, las correcciones y la automatización que te avisa cuando algo se rompe.

## 🔥 Reto de arranque

Estas tres salidas son reales: aparecieron mientras se construía la rama `semana-14`. Míralas con tu pareja:

```text
1) Un compañero prueba la API con un formulario en vez de JSON:
   $ curl -s -X POST http://localhost:8080/api/v1/productos -H "Authorization: Bearer $TOKEN" \
       -H "Content-Type: text/plain" -d 'hola'
   {"timestamp":"2026-12-08T00:03:32.122Z","status":415,"error":"Unsupported Media Type","path":"/api/v1/productos"}

2) Alguien escribe a mano http://localhost:4200/ventas/abc y Playwright registra:
   [http 400] GET http://localhost:8081/api/v1/ventas/NaN
       url=/ventas/abc h1= alert=El parámetro 'id' tiene un valor inválido: NaN

3) El paso del CI que espera a Oracle agota sus 60 intentos (5 min 28 s) sin decir "Oracle listo",
   aunque el log del contenedor sí dice "DATABASE IS READY TO USE!":
   if docker logs "$ORACLE" 2>&1 | grep -q "DATABASE IS READY TO USE"; then ...   # con set -o pipefail
```

Piensa durante 3 minutos:

1. En la 1, ¿qué **campo** falta en comparación con los demás errores de la API? ¿Qué le muestra la SPA al usuario cuando falta?
2. En la 2, ¿de dónde sale `NaN`? ¿Debería el backend enterarse siquiera de esa petición?
3. En la 3, `grep -q` sale **en cuanto encuentra** la línea. ¿Qué le pasa al comando que todavía le estaba escribiendo por el *pipe*? ¿Y qué hace `pipefail` con eso?

> [!NOTE]
> La 1 se corrige en el Bloque B, la 2 en el Bloque E y la 3 en el Bloque I. Todas están también en [¿Te atascaste?](#-te-atascaste) y en el "bug bash" de la explicación interactiva.

## 🗺️ Ruta de la sesión

<!-- gen:ruta -->
| Bloque | Duración | Reloj |
|---|:---:|:---:|
| Reto de arranque | 10 min | 0:00 – 0:10 |
| Teoría en corto + explicación interactiva | 70 min | 0:10 – 1:20 |
| Práctica guiada paso a paso | 105 min | 1:20 – 3:05 |
| Retos por niveles | 35 min | 3:05 – 3:40 |
| Autoevaluación y cierre | 20 min | 3:40 – 4:00 |
<!-- /gen:ruta -->

## 📚 Teoría en corto

**Integrar** es juntar piezas que funcionan por separado y comprobar que funcionan **juntas**. **Estabilizar** es buscar a propósito lo que falla en los bordes (URLs raras, servidores caídos, tipos de contenido equivocados, usuarios sin permiso, teclado sin ratón) y corregirlo antes de que lo encuentre el usuario. Las dos cosas necesitan lo mismo: **pruebas automáticas** que puedas repetir cada vez que cambias algo.

### La pirámide de pruebas del Sistema de Ventas

No todas las pruebas cuestan lo mismo. Las de abajo son rápidas y baratas: muchas. Las de arriba son lentas y frágiles, pero son las únicas que ven el sistema como lo ve el usuario: pocas y bien elegidas.

| Piso | Qué prueba | Herramienta | Comando | Cantidad (rama) | Necesita | Tiempo aprox. |
|---|---|---|---|---:|---|---|
| Humo | "¿La pila desplegada responde lo básico?" | `deploy/smoke.sh` (bash + curl) | `./smoke.sh` | 14 checks | La pila de `deploy/` | ≈2 s |
| E2E | Un navegador de verdad contra la aplicación de verdad | Playwright + axe-core | `npm run e2e` | 14 escenarios | Frontend + backend + Oracle | 22.9 s |
| Integración | Varias capas juntas: HTTP, seguridad, JSON, services, Oracle | JUnit 5 + Failsafe | `./mvnw verify` | 20 en 8 clases `*IT` | Oracle | ≈22 s el `verify` completo |
| Unitarias | Una clase o una "rebanada" (`@WebMvcTest`), con *mocks* | JUnit 5 + Surefire / Vitest | `./mvnw test` · `ng test` | 104 en 15 clases `*Test` · 126 en 24 archivos | Nada | segundos |

> [!IMPORTANT]
> La pirámide no es una regla estética. Si casi todo se prueba arriba (E2E), cada cambio tarda minutos en verificarse y un fallo no dice **dónde** está el problema. Si solo hay pruebas abajo, todo pasa en verde y el sistema igual se cae al integrar. Necesitas los cuatro pisos.

### Unitarias (`*Test`) e integración (`*IT`): dos plugins, dos fases

Hasta la semana 13, `./mvnw test` corría **todo** junto, y seis clases levantaban el contexto completo contra Oracle. Consecuencia: sin el contenedor de Oracle no podías ni correr las pruebas de un controller. Esta semana se separan **por nombre**, que es la convención de Maven:

| | Surefire | Failsafe |
|---|---|---|
| Fase de Maven | `test` | `integration-test` + `verify` |
| Clases que toma por defecto | `*Test`, `*Tests`, `Test*`, `*TestCase` | `*IT`, `IT*`, `*ITCase` (en la rama: `**/*IT.java`) |
| Si una prueba falla | Corta el build **en ese momento** | Termina **todas** y marca el fallo en `verify` (así se pueden limpiar recursos) |
| En la rama | `excludedGroups=integracion` | Las 8 clases `*IT` |

Por eso las seis pruebas que ya usaban Oracle **se renombraron** con `git mv` (y llevan `@Tag("integracion")` como doble seguro: si alguien crea una IT y la llama `...Test`, Surefire igual la excluye):

| Antes (semana 13) | Ahora (semana 14) | Por qué necesita Oracle |
|---|---|---|
| `SalesBackendApplicationTests` | `SalesBackendApplicationIT` | Arranca el contexto completo |
| `ProductoEliminarTest` | `ProductoEliminarIT` | Borra contra la FK real |
| `AuthIntegracionTest` | `AuthIntegracionIT` | Login con usuarios de Oracle |
| `VentaRepositoryReporteTest` | `VentaRepositoryReporteIT` | `@DataJpaTest` de las consultas del reporte |
| `VentaAnularTest` | `VentaAnularIT` | Anula y repone stock de verdad |
| `VentaRollbackTest` | `VentaRollbackIT` | Rollback real de una venta sin stock |

### Integración por HTTP real: `RANDOM_PORT` + `RestTestClient`

`MockMvc` (lo que usas desde la semana 2) llama al `DispatcherServlet` **sin red**: rápido, pero no pasa por Tomcat. Las dos IT nuevas usan `@SpringBootTest(webEnvironment = RANDOM_PORT)`, que **arranca Tomcat de verdad en un puerto libre**, y `RestTestClient` (Spring Framework 7, `@AutoConfigureRestTestClient` de Spring Boot 4), que hace peticiones HTTP reales. Cada petición atraviesa los filtros de Spring Security, la validación del JWT, la serialización JSON, el controller, el service y Oracle.

Dos consecuencias importantes:

- **El login es real.** `ApiDePrueba.login(cliente, "vendedor")` hace `POST /api/v1/auth/login` y recibe un `accessToken` firmado por el backend. No hay tokens falsos.
- **No sirve `@Transactional` para limpiar.** El servidor atiende la petición en **otro hilo** y con **su propia transacción**: un *rollback* de la prueba no le alcanza. Por eso `FlujoVentaIT` anota lo que crea y lo borra en `@AfterEach` (primero detalles y ventas por la FK, luego el producto).

### Un solo formato de error, siempre

La SPA muestra `error.message` (semana 8). Si un error llega **sin** `message`, el usuario ve un texto genérico que no le dice qué hacer. Por eso la regla de la semana es: **cualquier** error de la API tiene exactamente estas cinco claves (y `errores` en los 400 de validación):

| Código | Ejemplo real de la rama | `message` |
|:---:|---|---|
| 400 | `POST /api/v1/ventas {"detalles":[]}` | `Error de validación en los datos enviados` + `"errores":{"detalles":"La venta debe tener al menos un detalle"}` |
| 400 | `GET /api/v1/ventas/reporte?desde=2026-12-07&hasta=2026-12-01` | `La fecha 'desde' (2026-12-07) no puede ser posterior a la fecha 'hasta' (2026-12-01)` |
| 401 | `GET /api/v1/productos` sin token | `Debes iniciar sesión: envía el token en la cabecera Authorization: Bearer <token>` |
| 403 | `DELETE /api/v1/productos/1` como `vendedor` | `El usuario 'vendedor' no tiene permiso para esta operación` |
| 404 | `GET /api/v1/ventas/999999` | `Venta no encontrada: 999999` |
| 405 | `POST /api/v1/ventas/1/anular` (es `PATCH`) | `El método POST no está permitido en esta ruta; usa PATCH`, con la cabecera `Allow: PATCH` |
| 409 | Vender más que el stock | `Stock insuficiente para Gaseosa 1.5 L: disponible 57, solicitado 58` |
| 415 **(nuevo)** | `Content-Type: text/plain` | `El tipo de contenido text/plain no está soportado; envía application/json` |
| 500 **(nuevo)** | Un bug nuestro | `Error interno del servidor. Código de traza: <traceId>` (el detalle, solo en el log) |
| 503 **(nuevo, nginx)** | Backend caído en producción | `El servidor no está disponible en este momento. Intenta de nuevo en unos minutos.` |

> [!WARNING]
> Un `@ExceptionHandler(Exception.class)` "atrapa todo" es una red de seguridad, pero también **atrapa lo que no debería convertir en 500**: las excepciones de Spring MVC que ya saben su código (406, 413...) y un `AccessDeniedException` lanzado dentro de un service. La rama trata esos dos casos **antes** de responder 500. Lo verás en el Bloque B.

### Cobertura: qué mide y qué no

**JaCoCo** instrumenta las clases mientras corren las pruebas y cuenta qué se ejecutó. Los dos números que importan:

- **Líneas**: ¿se ejecutó esta línea al menos una vez?
- **Ramas**: en cada `if`, `?:` o `switch`, ¿se probaron **los dos** caminos?

| Medición real (`target/site/jacoco/index.html`) | Solo unitarias | Unitarias + integración |
|---|---:|---:|
| Líneas | 64.6 % (332/514) | **85.8 % (441/514)** |
| Ramas | 48.7 % (38/78) | **60.3 % (47/78)** |
| Instrucciones | 65.6 % | 84.2 % |

Las pruebas de integración suben la cobertura de líneas **21 puntos**: los services y la configuración de seguridad solo se ejecutan "de verdad" con el contexto completo. Y lo que queda sin cubrir también enseña: el `CacheErrorHandler` (0/9 líneas: solo corre con Redis caído), el `main` de la aplicación y `AuthServiceImpl` (27/48: el registro de usuarios y algunas ramas del refresh).

> [!CAUTION]
> Cobertura alta **no** significa "sin bugs". Una línea "cubierta" solo se ejecutó; puede que ninguna aserción haya revisado su resultado. El umbral sirve para otra cosa: para que la cobertura **no baje sin que nadie se entere**.

### E2E, humo y CI

- **Playwright** maneja un navegador real. La rama usa el **Google Chrome instalado** (`channel: 'chrome'`), así no hace falta `npx playwright install` (~150 MB). Va con `workers: 1` porque todas las pruebas comparten la misma base de datos (el stock).
- **axe-core** revisa automáticamente reglas de accesibilidad WCAG 2.1 A/AA y buenas prácticas en cada pantalla.
- La **prueba de humo** no busca bugs finos: responde en segundos "¿está viva la pila?" después de cada despliegue y sale con código 0 o 1 para que un script pueda decidir.
- El **CI** (*integración continua*) corre las pruebas en un servidor limpio en cada *pull request*: si algo pasa "solo en mi máquina", allí se nota.

### Los diagramas de la semana

**La infraestructura de pruebas.** A la izquierda, las pruebas del backend; a la derecha, las del frontend. Fíjate en quién usa red real (`RestTestClient`, Playwright) y quién no (`MockMvc`):

```mermaid
classDiagram
  direction LR
  class FlujoVentaIT {
    <<Tag integracion · RANDOM_PORT>>
    -RestTestClient cliente
    -JdbcTemplate jdbc
    -String admin
    -String supervisor
    -String vendedor
    -Long productoCreado
    -List~Long~ ventasCreadas
    +iniciarSesiones() void
    +crearProducto_vender_reportar_anular_yElStockVuelve() void
    -stockDe(Long productoId) int
    -cantidadVentasEnReporte(LocalDate dia) long
    +limpiar() void
  }
  class ErroresHttpIT {
    <<Tag integracion · RANDOM_PORT>>
    +sinToken_401ConCabeceraWwwAuthenticate() void
    +tokenAlterado_401() void
    +loginConClaveIncorrecta_401() void
    +vendedor_noPuedeCrearProductos_niVerElReporte_403() void
    +conflictos_409() void
    +validacion400_noEncontrado404_metodo405_tipo415() void
    -formatoUniforme(String cuerpo, int status, String path)$ void
  }
  class ApiDePrueba {
    <<final · utilidad>>
    +Map CLAVES$
    +login(RestTestClient cliente, String usuario)$ String
    +bearer(String token)$ String
  }
  class GlobalExceptionHandlerTest {
    <<WebMvcTest CategoriaController>>
    -MockMvc mockMvc
    -CategoriaService categoriaService
    +contentTypeEquivocado_devuelve415ConMensaje() void
    +errorInesperado_devuelve500GenericoSinDetallesInternos() void
    +accessDeniedDentroDelService_devuelve403Uniforme() void
    +excepcionDeSpringConCodigoPropio_conservaElCodigo() void
  }
  class GlobalExceptionHandler {
    <<RestControllerAdvice>>
    +handleMediaType(HttpMediaTypeNotSupportedException ex, HttpServletRequest request) ResponseEntity
    +handleAccessDenied(AccessDeniedException ex, HttpServletRequest request) ResponseEntity
    +handleInesperado(Exception ex, HttpServletRequest request) ResponseEntity
    -construir(HttpStatus status, String mensaje, HttpServletRequest request) ResponseEntity
  }
  class RestTestClient {
    <<HTTP real · Tomcat en puerto aleatorio>>
  }
  class MockMvc {
    <<sin red · DispatcherServlet>>
  }
  class JdbcTemplate {
    <<limpieza en AfterEach>>
  }
  class Api {
    <<e2e/utilidades.ts>>
    -APIRequestContext request
    -string base
    -string token
    +comoUsuario(request, base, usuario)$ Promise~Api~
    +stock(productoId) Promise~number~
    +anularVenta(ventaId) Promise~void~
  }
  class Utilidades {
    <<e2e/utilidades.ts · funciones>>
    +USUARIOS admin, supervisor, vendedor
    +urlApi(baseURL) string
    +iniciarSesion(page, usuario, destino) Promise~void~
  }
  class VentasSpec {
    <<e2e/ventas.spec.ts · 2 escenarios>>
  }
  class PermisosSpec {
    <<e2e/permisos.spec.ts · 3 escenarios>>
  }
  class AutenticacionSpec {
    <<e2e/autenticacion.spec.ts · 4 escenarios>>
  }
  class AccesibilidadSpec {
    <<e2e/accesibilidad.spec.ts · 5 escenarios>>
    -revisar(page, pantalla) Promise~void~
  }
  class AxeBuilder {
    <<@axe-core/playwright>>
  }
  FlujoVentaIT ..> ApiDePrueba : login de 3 roles
  ErroresHttpIT ..> ApiDePrueba : login
  FlujoVentaIT "1" --> "1" RestTestClient
  ErroresHttpIT "1" --> "1" RestTestClient
  FlujoVentaIT "1" --> "1" JdbcTemplate
  GlobalExceptionHandlerTest "1" --> "1" MockMvc
  RestTestClient ..> GlobalExceptionHandler : errores reales
  MockMvc ..> GlobalExceptionHandler : errores simulados
  VentasSpec ..> Api : supervisor prepara y limpia
  VentasSpec ..> Utilidades
  PermisosSpec ..> Utilidades
  AutenticacionSpec ..> Utilidades
  AccesibilidadSpec ..> Utilidades
  AccesibilidadSpec ..> AxeBuilder : WCAG 2.1 A y AA
```

**El flujo que prueba `FlujoVentaIT`.** Una prueba, tres usuarios, siete pasos y dos errores esperados (409 y 403). Todo por HTTP real:

```mermaid
sequenceDiagram
  autonumber
  participant T as FlujoVentaIT
  participant C as RestTestClient
  participant A as sales-backend (Tomcat, puerto aleatorio)
  participant O as Oracle
  T->>C: login de admin, supervisor y vendedor
  C->>A: POST /api/v1/auth/login (x3)
  A->>O: usuarios y roles (BCrypt)
  A-->>C: 200 con 3 accessToken firmados
  T->>C: reporte de hoy (SUPERVISOR)
  C->>A: GET /api/v1/ventas/reporte?desde=hoy&hasta=hoy
  A-->>C: 200, agregado.cantidadVentas = N
  T->>C: ADMIN crea "Yogurt IT ..." con stock 10
  C->>A: POST /api/v1/productos
  A->>O: insert en PRODUCTOS
  A-->>C: 201 con id y categoria Lácteos
  T->>C: VENDEDOR vende 3
  C->>A: POST /api/v1/ventas
  A->>O: insert venta y detalle, stock 10 a 7, commit
  A-->>C: 201, total 10.50, REGISTRADA, vendedor
  Note over A: la caché reporte-ventas se vacía
  T->>C: VENDEDOR pide 8
  C->>A: POST /api/v1/ventas
  A->>O: stock disponible 7
  O-->>A: rollback, nada cambia
  A-->>C: 409 "Stock insuficiente para Yogurt IT ...: disponible 7, solicitado 8"
  T->>C: reporte de hoy otra vez
  C->>A: GET /api/v1/ventas/reporte
  A-->>C: 200, cantidadVentas = N + 1
  T->>C: VENDEDOR intenta anular
  C->>A: PATCH /api/v1/ventas/{id}/anular
  A-->>C: 403 "El usuario 'vendedor' no tiene permiso para esta operación"
  T->>C: SUPERVISOR anula
  C->>A: PATCH /api/v1/ventas/{id}/anular
  A->>O: estado ANULADA y stock 7 a 10
  A-->>C: 200 ANULADA (stock 10, reporte vuelve a N)
  T->>C: SUPERVISOR anula otra vez
  C->>A: PATCH /api/v1/ventas/{id}/anular
  A-->>C: 409 y el stock sigue en 10
  T->>C: ADMIN borra el producto
  C->>A: DELETE /api/v1/productos/{id}
  A-->>C: 409 (tiene una venta, aunque esté anulada)
  T->>O: AfterEach con JdbcTemplate: DELETE detalles, venta y producto
```

**El pipeline de CI** (`.github/workflows/ci.yml`). Dos jobs en paralelo; el de backend trae su propio Oracle:

```mermaid
flowchart LR
  PR(["pull_request<br/>o workflow_dispatch"]) --> B & F
  subgraph B["Job backend · ubuntu-latest · 30 min máx."]
    direction TB
    S[("service: oracle<br/>gvenzl/oracle-free:23-slim<br/>healthcheck.sh")]
    B1["checkout + JDK 21<br/>(caché de Maven)"]
    B2{"¿docker logs dice<br/>DATABASE IS READY TO USE?"}
    B3["db/*.sql con sqlplus<br/>(docker exec, WHENEVER SQLERROR)"]
    B4["./mvnw -B -ntp verify<br/>Surefire 104 + Failsafe 20<br/>JaCoCo: umbral 80 % / 55 %"]
    B5["upload-artifact<br/>jacoco + reportes"]
    S -.-> B2
    B1 --> B2
    B2 -->|"sí"| B3
    B2 -->|"60 intentos sin verlo"| X1["exit 1"]
    B3 --> B4
    B4 -->|"siempre (if: always)"| B5
  end
  subgraph F["Job frontend · ubuntu-latest · 20 min máx."]
    direction TB
    F1["checkout + Node 22<br/>(caché de npm)"] --> F2["npm ci"] --> F3["format:check<br/>(Prettier)"] --> F4["e2e:tipos<br/>(tsc)"] --> F5["ng test<br/>(Vitest, 126)"] --> F6["ng build<br/>(presupuestos)"]
  end
  B4 -->|"una prueba o el umbral falla"| R["PR en rojo"]
  F6 --> V["PR en verde<br/>si los dos jobs pasan"]
  B5 --> V
```

<!-- gen:enlaces -->
> [!TIP]
> **Explicación interactiva de la semana 14:** [ábrela en GitHub Pages](https://upeu271.github.io/271-LP2-corp-sales/interactivo/semana-14/)
> o, si clonaste el repositorio, con doble clic en [`docs/interactivo/semana-14/index.html`](../../interactivo/semana-14/index.html).
<!-- /gen:enlaces -->

## 🛠️ Práctica guiada

> [!IMPORTANT]
> Requisitos: los de la semana 13 (**Java 21**, **Node.js 22**, Oracle de desarrollo **healthy** con `db/01..06`, Redis y **Docker**) y **Google Chrome instalado** (Playwright lo usa en lugar de descargar su propio navegador). Para el Bloque G necesitas la pila de `deploy/` levantada (`docker compose up -d --build --wait`) o `ng serve` + el backend de desarrollo.

Lo nuevo de la semana, de un vistazo:

```text
.github/workflows/ci.yml                         (NUEVO) CI: backend con Oracle + frontend
CHANGELOG.md                                     (NUEVO) semanas 1 a 14
deploy/
├── smoke.sh                                     (NUEVO) prueba de humo
└── compose.yml                                  imágenes :semana-14
sales-backend/
├── pom.xml                                      Surefire, Failsafe, JaCoCo
└── src/
    ├── main/java/.../exception/GlobalExceptionHandler.java   + 415, 403 en service, 500 genérico
    └── test/java/pe/edu/upeu/sales/
        ├── integracion/                         (NUEVO) ApiDePrueba, FlujoVentaIT, ErroresHttpIT
        ├── exception/GlobalExceptionHandlerTest.java          (NUEVO)
        └── 6 clases renombradas *Test -> *IT
sales-frontend/
├── playwright.config.ts, e2e/                   (NUEVO) 4 specs + utilidades
├── nginx.conf                                   503 JSON si el backend no responde
└── src/app/
    ├── core/guards/id-valido-guard.ts           (NUEVO)
    ├── features/no-encontrado/no-encontrado.ts  (NUEVO)
    ├── core/http/api-error.ts                   502/503/504
    └── layout/                                  header, nav, main, "Saltar al contenido", foco
```

### Bloque A · Separar unitarias e integración

- [ ] **A1.** Renombra las seis pruebas que usan Oracle con `git mv` (así Git conserva su historia) y cambia el nombre de la clase dentro de cada archivo:

  ```bash
  cd sales-backend/src/test/java/pe/edu/upeu/sales
  git mv SalesBackendApplicationTests.java SalesBackendApplicationIT.java
  git mv catalogo/producto/service/ProductoEliminarTest.java catalogo/producto/service/ProductoEliminarIT.java
  git mv seguridad/auth/AuthIntegracionTest.java seguridad/auth/AuthIntegracionIT.java
  git mv ventas/venta/repository/VentaRepositoryReporteTest.java ventas/venta/repository/VentaRepositoryReporteIT.java
  git mv ventas/venta/service/VentaAnularTest.java ventas/venta/service/VentaAnularIT.java
  git mv ventas/venta/service/VentaRollbackTest.java ventas/venta/service/VentaRollbackIT.java
  ```

- [ ] **A2.** A cada una agrégale la etiqueta. Por ejemplo:

  ```java
  import org.junit.jupiter.api.Tag;

  @Tag("integracion")
  @SpringBootTest
  class SalesBackendApplicationIT {

      @Test
      void contextLoads() {
      }
  }
  ```

- [ ] **A3.** En el `pom.xml`, dentro de `<build><plugins>`, configura los dos plugins. Spring Boot ya declara la versión de ambos y los *goals* de Failsafe; solo cambias qué toma cada uno:

  ```xml
  <!-- Semana 14: dos tipos de pruebas, dos plugins.
       ./mvnw test   -> solo unitarias (sin Oracle)
       ./mvnw verify -> unitarias + integración + reporte y umbral de cobertura -->
  <plugin>
      <groupId>org.apache.maven.plugins</groupId>
      <artifactId>maven-surefire-plugin</artifactId>
      <configuration>
          <excludedGroups>integracion</excludedGroups>
      </configuration>
  </plugin>
  <plugin>
      <groupId>org.apache.maven.plugins</groupId>
      <artifactId>maven-failsafe-plugin</artifactId>
      <configuration>
          <includes>
              <include>**/*IT.java</include>
          </includes>
      </configuration>
  </plugin>
  ```

- [ ] **A4.** Comprueba la separación:

  ```bash
  cd sales-backend
  export JAVA_HOME=$(/usr/libexec/java_home -v 21)   # macOS; en Windows/Linux, el JDK 21 en JAVA_HOME
  ./mvnw test                                        # solo Surefire
  ```

> [!TIP]
> **Punto de control A.** `./mvnw test` termina con `Tests run: 104, Failures: 0, Errors: 0, Skipped: 0` (el total de la rama, con las 4 pruebas nuevas del Bloque B) y **ninguna** de las seis clases `*IT` aparece en la salida. Haz la prueba de fuego: `docker stop sales-oracle` y vuelve a correr `./mvnw test`. Debe seguir en verde. Luego `docker start sales-oracle`.

### Bloque B · El formato de error uniforme

Primero, reproduce el problema. Con el backend de la semana 13 corriendo y un token de `admin`:

```bash
curl -s -X POST http://localhost:8080/api/v1/productos -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: text/plain" -d 'hola'
```

```text
{"timestamp":"2026-12-08T00:03:32.122Z","status":415,"error":"Unsupported Media Type","path":"/api/v1/productos"}
```

Sin `message`. Ese JSON no lo arma tu `GlobalExceptionHandler` sino el `/error` de Spring Boot, porque ningún handler atrapa `HttpMediaTypeNotSupportedException`. La SPA, al no encontrar `message`, mostraría su texto genérico.

- [ ] **B1.** En `GlobalExceptionHandler`, agrega el handler del 415. Fíjate en cómo se arma el tipo recibido:

  ```java
  /**
   * Semana 14: Content-Type equivocado (p. ej. un formulario o texto plano en lugar de JSON). Sin este
   * handler respondía el /error de Spring Boot: {"status":415,"error":"Unsupported Media Type"} SIN "message",
   * y el frontend mostraba su mensaje genérico.
   */
  @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
  public ResponseEntity<Map<String, Object>> handleMediaType(HttpMediaTypeNotSupportedException ex,
                                                             HttpServletRequest request) {
      MediaType tipo = ex.getContentType();
      String recibido = tipo == null ? "(ninguno)" : tipo.getType() + "/" + tipo.getSubtype();   // sin ";charset=..."
      return construir(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "El tipo de contenido " + recibido
              + " no está soportado; envía " + MediaType.APPLICATION_JSON_VALUE, request);
  }
  ```

  > [!NOTE]
  > La primera versión usaba `tipo.toString()` y la prueba falló: `expected ...text/plain no está... but was ...text/plain;charset=UTF-8...`. MockMvc (y muchos clientes) agregan el `charset`. `getType() + "/" + getSubtype()` deja solo `text/plain`.

- [ ] **B2.** Agrega la **última red**: cualquier excepción que nadie atrapó. Es un error **nuestro**, así que se registra completo en el log y al cliente solo le llega un mensaje genérico con el código de traza (el `traceId` de la semana 5):

  ```java
  /**
   * Semana 14: la ÚLTIMA red. Cualquier otra excepción:
   * - Si es una excepción de Spring MVC que ya sabe su código (implementa ErrorResponse: 406, 413...),
   *   se respeta ese código con el mismo formato.
   * - Si no, es un error NUESTRO (un bug): se registra con el stack trace y al cliente solo le llega un
   *   500 genérico con el traceId para buscarlo en el log.
   */
  @ExceptionHandler(Exception.class)
  public ResponseEntity<Map<String, Object>> handleInesperado(Exception ex, HttpServletRequest request) {
      if (ex instanceof ErrorResponse conocido) {
          HttpStatusCode codigo = conocido.getStatusCode();
          String detalle = conocido.getBody().getDetail();
          HttpStatus status = HttpStatus.resolve(codigo.value());
          return construir(status == null ? HttpStatus.INTERNAL_SERVER_ERROR : status,
                  detalle == null ? "No se pudo procesar la petición" : detalle, request);
      }
      String traza = MDC.get("traceId");
      log.error("Error inesperado en {} {}", request.getMethod(), request.getRequestURI(), ex);
      return construir(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno del servidor"
              + (traza == null ? "" : ". Código de traza: " + traza), request);
  }
  ```

  Antes, esas excepciones iban al `/error` de Spring Boot, que **en desarrollo** (con DevTools) incluye el *stack trace* completo en la respuesta: nombres de clases, rutas internas y, con mala suerte, un `ORA-xxxxx`.

- [ ] **B3.** Ahora el efecto secundario: con `@ExceptionHandler(Exception.class)`, un `AccessDeniedException` lanzado **dentro** de un service (por ejemplo, una regla "solo puedes ver tus ventas") se convertiría en **500**. Agrégale su propio handler:

  ```java
  /**
   * 403 lanzado DENTRO del controller o del service (p. ej. una regla de negocio "solo tus ventas").
   * Sin este handler, el de Exception de arriba lo convertiría en un 500.
   */
  @ExceptionHandler(AccessDeniedException.class)
  public ResponseEntity<Map<String, Object>> handleAccessDenied(AccessDeniedException ex,
                                                                HttpServletRequest request) {
      return construir(HttpStatus.FORBIDDEN, "No tienes permiso para esta operación", request);
  }
  ```

  Importa `org.springframework.security.access.AccessDeniedException`, `org.springframework.web.ErrorResponse`, `org.springframework.web.HttpMediaTypeNotSupportedException`, `org.springframework.http.HttpStatusCode`, `org.springframework.http.MediaType` y `org.slf4j.MDC`.

- [ ] **B4.** Crea `src/test/java/pe/edu/upeu/sales/exception/GlobalExceptionHandlerTest.java`. Usa `CategoriaController` como "cualquier controller": lo que se prueba es el `@RestControllerAdvice`. El caso más importante es el del 500:

  ```java
  @Import(SecurityConfig.class)
  @WebMvcTest(CategoriaController.class)
  class GlobalExceptionHandlerTest {

      @Autowired
      private MockMvc mockMvc;

      @MockitoBean
      private CategoriaService categoriaService;

      @MockitoBean
      private ProductoService productoService;

      @Test
      void errorInesperado_devuelve500GenericoSinDetallesInternos() throws Exception {
          when(categoriaService.listar()).thenThrow(new IllegalStateException("ORA-12345 detalle interno"));

          mockMvc.perform(get("/api/v1/categorias").with(vendedor()))
                  .andExpect(status().isInternalServerError())
                  .andExpect(jsonPath("$.status").value(500))
                  .andExpect(jsonPath("$.message", containsString("Error interno del servidor")))
                  .andExpect(content().string(not(containsString("ORA-12345"))))
                  .andExpect(jsonPath("$.trace").doesNotExist());
      }

      @Test
      void accessDeniedDentroDelService_devuelve403Uniforme() throws Exception {
          when(categoriaService.listar()).thenThrow(new AccessDeniedException("no"));

          mockMvc.perform(get("/api/v1/categorias").with(vendedor()))
                  .andExpect(status().isForbidden())
                  .andExpect(jsonPath("$.status").value(403))
                  .andExpect(jsonPath("$.message").value("No tienes permiso para esta operación"));
      }

      @Test
      void excepcionDeSpringConCodigoPropio_conservaElCodigo() throws Exception {
          // Accept: application/xml en una API que solo produce JSON -> 406 (HttpMediaTypeNotAcceptableException).
          when(categoriaService.listar()).thenReturn(java.util.List.of());

          mockMvc.perform(get("/api/v1/categorias").with(vendedor()).accept(MediaType.APPLICATION_XML))
                  .andExpect(status().isNotAcceptable());
      }
      // + contentTypeEquivocado_devuelve415ConMensaje (en la rama)
  }
  ```

  `admin()` y `vendedor()` son los `TokensDePrueba` de la semana 10. Copia la [clase completa de la rama](https://github.com/upeu271/271-LP2-corp-sales/blob/semana-14/sales-backend/src/test/java/pe/edu/upeu/sales/exception/GlobalExceptionHandlerTest.java).

- [ ] **B5.** Reinicia el backend y repite el `curl`, ahora con las dos formas típicas de equivocarse (salidas reales):

  ```bash
  curl -s -X POST http://localhost:8080/api/v1/categorias -H "Authorization: Bearer $TOKEN" \
    -H "Content-Type: text/plain" -d "Bebidas"
  curl -s -X POST http://localhost:8080/api/v1/categorias -H "Authorization: Bearer $TOKEN" -d "nombre=Bebidas"
  ```

  ```text
  {"timestamp":"2026-12-08T00:35:23.593265Z","status":415,"error":"Unsupported Media Type","message":"El tipo de contenido text/plain no está soportado; envía application/json","path":"/api/v1/categorias"}
  {"timestamp":"2026-12-08T00:35:23.607112Z","status":415,"error":"Unsupported Media Type","message":"El tipo de contenido application/x-www-form-urlencoded no está soportado; envía application/json","path":"/api/v1/categorias"}
  ```

  El segundo es el error clásico: sin `-H "Content-Type: ..."`, `curl -d` envía `application/x-www-form-urlencoded`.

> [!TIP]
> **Punto de control B.** `./mvnw test` pasa con las 4 pruebas nuevas de `GlobalExceptionHandlerTest`. En la salida de la prueba del 500 verás el `ERROR` en el log (es lo esperado: la respuesta es genérica, el log tiene todo):
>
> ```text
> ERROR p.e.u.s.e.GlobalExceptionHandler - Error inesperado en GET /api/v1/categorias
> java.lang.IllegalStateException: ORA-12345 detalle interno
> ```

### Bloque C · Pruebas de integración por HTTP real

- [ ] **C1.** `src/test/java/pe/edu/upeu/sales/integracion/ApiDePrueba.java`: los atajos que comparten las dos IT. El login es **real**:

  ```java
  /**
   * Atajos para las pruebas de integración HTTP (semana 14). Todo pasa por la red de verdad: Tomcat en un
   * puerto aleatorio, filtros de Spring Security, JSON, controllers, services y Oracle.
   */
  final class ApiDePrueba {

      /** Usuarios de db/05_seguridad.sql. */
      static final Map<String, String> CLAVES = Map.of(
              "admin", "admin123",
              "supervisor", "super123",
              "vendedor", "vende123");

      private ApiDePrueba() {
      }

      /** Login REAL: POST /api/v1/auth/login y devuelve el accessToken firmado por el backend. */
      static String login(RestTestClient cliente, String usuario) {
          String cuerpo = cliente.post().uri("/api/v1/auth/login")
                  .contentType(MediaType.APPLICATION_JSON)
                  .body(Map.of("username", usuario, "password", CLAVES.get(usuario)))
                  .exchange()
                  .expectStatus().isOk()
                  .expectBody(String.class).returnResult().getResponseBody();
          return JsonPath.read(cuerpo, "$.accessToken");
      }

      static String bearer(String token) {
          return "Bearer " + token;
      }
  }
  ```

  > [!NOTE]
  > `RestTestClient` es de Spring Framework 7 (`org.springframework.test.web.servlet.client`) y `@AutoConfigureRestTestClient`, de Spring Boot 4 (`org.springframework.boot.resttestclient.autoconfigure`). **No agregas dependencias**: ya venían con `spring-boot-starter-webmvc-test`.

- [ ] **C2.** `FlujoVentaIT.java`. La cabecera de la clase explica las dos decisiones (`RANDOM_PORT` y la limpieza manual):

  ```java
  @Tag("integracion")
  @SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
  @AutoConfigureRestTestClient
  class FlujoVentaIT {

      private static final long CATEGORIA_LACTEOS = 4L;

      @Autowired
      private RestTestClient cliente;
      @Autowired
      private JdbcTemplate jdbc;

      private String admin;
      private String supervisor;
      private String vendedor;

      private Long productoCreado;
      private final List<Long> ventasCreadas = new ArrayList<>();

      @BeforeEach
      void iniciarSesiones() {
          admin = login(cliente, "admin");
          supervisor = login(cliente, "supervisor");
          vendedor = login(cliente, "vendedor");
      }

      @Test
      void crearProducto_vender_reportar_anular_yElStockVuelve() {
          LocalDate hoy = LocalDate.now();
          long ventasHoyAntes = cantidadVentasEnReporte(hoy);

          // 1) ADMIN crea un producto con stock 10.
          String nombre = "Yogurt IT " + System.nanoTime();
          String producto = cliente.post().uri("/api/v1/productos")
                  .header(HttpHeaders.AUTHORIZATION, bearer(admin))
                  .contentType(MediaType.APPLICATION_JSON)
                  .body(Map.of("nombre", nombre, "precio", 3.50, "stock", 10, "categoriaId", CATEGORIA_LACTEOS))
                  .exchange()
                  .expectStatus().isCreated()
                  .expectBody(String.class).returnResult().getResponseBody();
          productoCreado = ((Number) JsonPath.read(producto, "$.id")).longValue();

          // 2) VENDEDOR registra una venta de 3 unidades: 201, total 10.50 y queda a su nombre.
          String venta = cliente.post().uri("/api/v1/ventas")
                  .header(HttpHeaders.AUTHORIZATION, bearer(vendedor))
                  .contentType(MediaType.APPLICATION_JSON)
                  .body(Map.of("detalles", List.of(Map.of("productoId", productoCreado, "cantidad", 3))))
                  .exchange()
                  .expectStatus().isCreated()
                  .expectBody(String.class).returnResult().getResponseBody();
          Long ventaId = ((Number) JsonPath.read(venta, "$.id")).longValue();
          ventasCreadas.add(ventaId);
          assertThat(((Number) JsonPath.read(venta, "$.total")).doubleValue()).isEqualTo(10.50);
          assertThat(stockDe(productoCreado)).isEqualTo(7);

          // 3) Pedir más de lo que hay: 409 con el mensaje del negocio, y el stock NO cambia (rollback).
          cliente.post().uri("/api/v1/ventas")
                  .header(HttpHeaders.AUTHORIZATION, bearer(vendedor))
                  .contentType(MediaType.APPLICATION_JSON)
                  .body(Map.of("detalles", List.of(Map.of("productoId", productoCreado, "cantidad", 8))))
                  .exchange()
                  .expectStatus().isEqualTo(409)
                  .expectBody()
                  .jsonPath("$.message").isEqualTo("Stock insuficiente para " + nombre + ": disponible 7, solicitado 8");
          assertThat(stockDe(productoCreado)).isEqualTo(7);

          // 4) SUPERVISOR ve la venta en el reporte de hoy (la caché del reporte se vació al registrar).
          assertThat(cantidadVentasEnReporte(hoy)).isEqualTo(ventasHoyAntes + 1);

          // 5) VENDEDOR no puede anular (403)  6) SUPERVISOR anula: stock 10 y sale del reporte
          // 7) anular otra vez: 409             8) borrar un producto con ventas: 409   (en la rama)
      }

      /** Deja la BD como estaba: primero los detalles y las ventas (FK), luego el producto. */
      @AfterEach
      void limpiar() {
          for (Long id : ventasCreadas) {
              jdbc.update("DELETE FROM DETALLE_VENTAS WHERE ID_VENTA = ?", id);
              jdbc.update("DELETE FROM VENTAS WHERE ID = ?", id);
          }
          if (productoCreado != null) {
              jdbc.update("DELETE FROM PRODUCTOS WHERE ID = ?", productoCreado);
          }
      }
  }
  ```

  Copia los pasos 5 a 8 y los métodos `stockDe` y `cantidadVentasEnReporte` de la [clase de la rama](https://github.com/upeu271/271-LP2-corp-sales/blob/semana-14/sales-backend/src/test/java/pe/edu/upeu/sales/integracion/FlujoVentaIT.java). Fíjate en que `stockDe` lee el stock **por la API** y no por JDBC: así ve lo mismo que vería el frontend.

  > [!TIP]
  > El nombre lleva `System.nanoTime()` para que dos ejecuciones nunca choquen con la restricción de nombre único, aunque la limpieza de una ejecución anterior haya fallado.

- [ ] **C3.** `ErroresHttpIT.java`: seis pruebas que **no modifican datos** y comprueban el contrato de errores. El corazón es este método:

  ```java
  /** Mismo contrato para todos los errores: exactamente estas 5 claves, status y path coherentes. */
  private static void formatoUniforme(String cuerpo, int status, String path) {
      Map<String, Object> json = JsonPath.read(cuerpo, "$");
      assertThat(json).containsOnlyKeys("timestamp", "status", "error", "message", "path");
      assertThat(json.get("status")).isEqualTo(status);
      assertThat(json.get("path")).isEqualTo(path);
      assertThat((String) json.get("message")).isNotBlank();
  }
  ```

  `containsOnlyKeys` es estricto a propósito: si mañana un error trae `trace` o le falta `message`, la prueba falla. Y la del 401 revisa la cabecera con una expresión regular:

  ```java
  @Test
  void sinToken_401ConCabeceraWwwAuthenticate() {
      String cuerpo = cliente.get().uri("/api/v1/productos")
              .exchange()
              .expectStatus().isUnauthorized()
              .expectHeader().valueMatches(HttpHeaders.WWW_AUTHENTICATE, "Bearer.*")
              .expectBody(String.class).returnResult().getResponseBody();
      formatoUniforme(cuerpo, 401, "/api/v1/productos");
  }
  ```

  Las otras cinco (token alterado, clave incorrecta, 403 del vendedor, 409 de categoría repetida y de producto con ventas, y 400/404/405/415 en una sola) están en la [rama](https://github.com/upeu271/271-LP2-corp-sales/blob/semana-14/sales-backend/src/test/java/pe/edu/upeu/sales/integracion/ErroresHttpIT.java).

- [ ] **C4.** Corre **una sola** IT mientras la escribes (las unitarias corren igual, son rápidas):

  ```bash
  ./mvnw verify -Dit.test=FlujoVentaIT
  ```

  ```text
  [INFO] Tests run: 104, Failures: 0, Errors: 0, Skipped: 0
  [INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
  [INFO] BUILD SUCCESS
  ```

> [!TIP]
> **Punto de control C.** `./mvnw clean verify` muestra dos bloques: Surefire con `Tests run: 104` y Failsafe con las 8 clases `*IT` (`FlujoVentaIT` 1, `ErroresHttpIT` 6, `SalesBackendApplicationIT` 1, `VentaRepositoryReporteIT` 5, `VentaAnularIT` 1, `VentaRollbackIT` 1, `AuthIntegracionIT` 4, `ProductoEliminarIT` 1) y `Tests run: 20`. Total: **124 pruebas**. Después de correrlas, la base queda igual: compruébalo con `SELECT COUNT(*) FROM PRODUCTOS`.

### Bloque D · Cobertura con JaCoCo y un umbral que falla

- [ ] **D1.** En las `<properties>` del `pom.xml`:

  ```xml
  <!-- Semana 14: cobertura con JaCoCo. Umbrales mínimos de líneas y de ramas cubiertas (unitarias + integración)
       para que "./mvnw verify" falle si la cobertura cae. -->
  <jacoco.version>0.8.13</jacoco.version>
  <jacoco.lineas.minimo>0.80</jacoco.lineas.minimo>
  <jacoco.ramas.minimo>0.55</jacoco.ramas.minimo>
  ```

- [ ] **D2.** El plugin, **después** de Failsafe (el orden de declaración decide el orden dentro de la fase `verify`):

  ```xml
  <!-- prepare-agent pone el agente en la propiedad argLine, que usan Surefire y Failsafe;
       ambos escriben en target/jacoco.exec. En "verify" se genera el reporte y se comprueba el umbral. -->
  <plugin>
      <groupId>org.jacoco</groupId>
      <artifactId>jacoco-maven-plugin</artifactId>
      <version>${jacoco.version}</version>
      <configuration>
          <excludes>
              <!-- Código generado por MapStruct: no lo escribimos nosotros. -->
              <exclude>**/*MapperImpl.class</exclude>
          </excludes>
      </configuration>
      <executions>
          <execution>
              <id>agente</id>
              <goals><goal>prepare-agent</goal></goals>
          </execution>
          <execution>
              <id>reporte</id>
              <phase>verify</phase>
              <goals><goal>report</goal></goals>
          </execution>
          <execution>
              <id>umbral</id>
              <phase>verify</phase>
              <goals><goal>check</goal></goals>
              <configuration>
                  <rules>
                      <rule>
                          <element>BUNDLE</element>
                          <limits>
                              <limit>
                                  <counter>LINE</counter>
                                  <value>COVEREDRATIO</value>
                                  <minimum>${jacoco.lineas.minimo}</minimum>
                              </limit>
                              <limit>
                                  <counter>BRANCH</counter>
                                  <value>COVEREDRATIO</value>
                                  <minimum>${jacoco.ramas.minimo}</minimum>
                              </limit>
                          </limits>
                      </rule>
                  </rules>
              </configuration>
          </execution>
      </executions>
  </plugin>
  ```

  > [!NOTE]
  > El *parent* de Spring Boot gestiona Surefire y Failsafe, pero **no** la versión de JaCoCo: por eso va `${jacoco.version}`.

- [ ] **D3.** Corre todo y abre el reporte:

  ```bash
  ./mvnw clean verify
  open target/site/jacoco/index.html          # Windows: start target\site\jacoco\index.html
  ```

  ```text
  [INFO] argLine set to -javaagent:.../org.jacoco.agent-0.8.13-runtime.jar=destfile=.../sales-backend/target/jacoco.exec,excludes=**/*MapperImpl.class
  [INFO] Tests run: 104, Failures: 0, Errors: 0, Skipped: 0
  [INFO] Tests run: 20, Failures: 0, Errors: 0, Skipped: 0
  [INFO] --- jacoco:0.8.13:report (reporte) ---
  [INFO] --- jacoco:0.8.13:check (umbral) ---
  [INFO] All coverage checks have been met.
  [INFO] BUILD SUCCESS
  ```

  En el reporte, entra a los paquetes con menos cobertura. Resultado real de la rama (líneas / ramas):

  | Paquete | Líneas | Ramas |
  |---|---:|---:|
  | `pe.edu.upeu.sales` | 62.5 % (25/40) | n/a |
  | `catalogo.producto.service` | 64.7 % (33/51) | 50.0 % (4/8) |
  | `catalogo.categoria.service` | 72.2 % (26/36) | 50.0 % (3/6) |
  | `seguridad.auth.service` | 73.1 % (57/78) | **0.0 % (0/6)** |
  | `ventas.venta.service` | 93.8 % (60/64) | 75.0 % (12/16) |
  | `exception` | 94.7 % (71/75) | 66.7 % (12/18) |
  | `seguridad.config` | 99.0 % (97/98) | 75.0 % (12/16) |
  | controllers, DTO, entidades, filtro, `usuario.service` | 100 % | — |

- [ ] **D4.** **Haz fallar el umbral a propósito.** Si nunca lo viste fallar, no sabes si funciona:

  ```bash
  ./mvnw verify -Djacoco.lineas.minimo=0.90
  ```

  ```text
  [INFO] Tests run: 104, Failures: 0, Errors: 0, Skipped: 0
  [INFO] Tests run: 20, Failures: 0, Errors: 0, Skipped: 0
  [WARNING] Rule violated for bundle sales-backend: lines covered ratio is 0.85, but expected minimum is 0.90
  [INFO] BUILD FAILURE
  ```

  Todas las pruebas pasaron y aun así el build falló: el umbral es una regla más del build.

> [!TIP]
> **Punto de control D.** Tu `index.html` de JaCoCo muestra un total cercano a **85.8 %** de líneas y **60.3 %** de ramas, y el comando con `0.90` termina en `BUILD FAILURE` con la línea `Rule violated`. Anota en tu evidencia **qué clase** baja más tu cobertura y **por qué** (en la rama: el `CacheErrorHandler`, 0/9, porque solo corre con Redis caído).

### Bloque E · Estabilizar el frontend: URLs raras y servidor caído

Recorre la SPA "como un usuario despistado" (en la rama se hizo con un script de Playwright que registraba cada petición). Esto fue lo que apareció:

```text
--- /ventas/abc
[http 400] GET http://localhost:8081/api/v1/ventas/NaN
    url=/ventas/abc h1= alert=El parámetro 'id' tiene un valor inválido: NaN
--- /noexiste
    url=/inicio h1=Bienvenido, Ana Administradora alert=        <- redirección silenciosa
```

Dos bugs: `Number('abc')` es `NaN` y viajó hasta el backend, y una URL inexistente te mandaba al inicio **sin decir nada**.

- [ ] **E1.** `src/app/core/guards/id-valido-guard.ts`:

  ```typescript
  import { inject } from '@angular/core';
  import { CanActivateFn, Router } from '@angular/router';

  /**
   * Semana 14 (estabilización): /ventas/abc llamaba a GET /api/v1/ventas/NaN (Number('abc') = NaN) y la
   * pantalla mostraba "El parámetro 'id' tiene un valor inválido: NaN". Un :id que no es un entero positivo
   * no puede existir: se va directo a "Página no encontrada" sin molestar al backend.
   */
  export const idValidoGuard: CanActivateFn = (route) => {
    const id = route.paramMap.get('id');
    return id !== null && /^[1-9]\d*$/.test(id)
      ? true
      : inject(Router).createUrlTree(['/no-encontrado']);
  };
  ```

  Su prueba (`id-valido-guard.spec.ts`) usa `it.each(['abc', '0', '-3', '1.5', '1e3'])`. Ojo con `'1e3'`: `Number('1e3')` es `1000`, un número válido, pero no es un id que el usuario haya escrito a propósito.

- [ ] **E2.** `src/app/features/no-encontrado/no-encontrado.ts`:

  ```typescript
  /** Semana 14: destino de las URL que no existen (antes se redirigía al inicio sin decir nada). */
  @Component({
    selector: 'app-no-encontrado',
    imports: [RouterLink, MatButtonModule, MatIconModule],
    template: `
      <h1><mat-icon>search_off</mat-icon> Página no encontrada</h1>
      <p>La dirección que escribiste no existe o el enlace está incompleto.</p>
      <a matButton="filled" routerLink="/inicio">Volver al inicio</a>
    `,
    styles: `
      h1 {
        display: flex;
        align-items: center;
        gap: 8px;
      }
    `,
  })
  export class NoEncontrado {}
  ```

- [ ] **E3.** En `app.routes.ts`, agrega `canActivate: [idValidoGuard]` a las **tres** rutas con `:id` (`catalogo/categorias/:id/editar`, `catalogo/productos/:id/editar` y `ventas/:id`), agrega el comodín **dentro** de las rutas hijas del layout y **borra** el `{ path: '**', redirectTo: '' }` del final:

  ```typescript
        {
          path: 'ventas/:id',
          canActivate: [idValidoGuard],
          title: 'Detalle de venta · Sistema de Ventas',
          loadComponent: () => import('./features/ventas/venta-detalle').then((m) => m.VentaDetalle),
        },
        // Semana 14: cualquier otra URL (con sesión) muestra "Página no encontrada" en lugar de ir al inicio.
        {
          path: '**',
          title: 'Página no encontrada · Sistema de Ventas',
          loadComponent: () =>
            import('./features/no-encontrado/no-encontrado').then((m) => m.NoEncontrado),
        },
      ],
    },
  ];
  ```

  Al estar **dentro** del layout, la página aparece con el menú y la barra superior, y sigue protegida por el `authGuard`. `/no-encontrado` no necesita ruta propia: el comodín la atiende.

  > ![Página no encontrada dentro del layout del Sistema de Ventas, con el menú lateral (Inicio, Categorías, Productos, Ventas), el usuario Valeria Vendedora arriba a la derecha y el botón Volver al inicio](img/semana-14/02-pagina-no-encontrada.png)

- [ ] **E4.** **Backend caído en producción.** Levanta la pila de `deploy/` y detén solo el backend (`docker compose stop backend`). En la rama, nginx respondía primero `504 Gateway Time-out` (tras los 5 s de `proxy_connect_timeout`) y luego `502 Bad Gateway`, ambos como **página HTML**, y la SPA mostraba "Error interno del servidor.". Dos arreglos:

  En `sales-frontend/nginx.conf`, dentro de `location /api/` y en un `location` nuevo:

  ```nginx
      location /api/ {
          ...
          # Semana 14: si el backend está caído o reiniciándose, nginx respondía su página HTML "502 Bad Gateway"
          # / "504 Gateway Time-out" y la SPA mostraba "Error interno del servidor". Ahora responde 503 con el
          # MISMO JSON de errores que el backend, y el frontend muestra el mensaje.
          error_page 502 503 504 = @api_no_disponible;
      }

      location @api_no_disponible {
          default_type application/json;
          add_header Cache-Control "no-store" always;
          add_header Retry-After "30" always;
          return 503 '{"timestamp":"$time_iso8601","status":503,"error":"Service Unavailable","message":"El servidor no está disponible en este momento. Intenta de nuevo en unos minutos.","path":"$uri"}';
      }
  ```

  Y en `core/http/api-error.ts`, por si el 502/503/504 llega **sin** cuerpo JSON (otro proxy, otro servidor):

  ```typescript
    if (body?.message) {
      return body.message;
    }
    if (err.status === 502 || err.status === 503 || err.status === 504) {
      // Semana 14: el proxy (nginx) no llega al backend: caído, reiniciándose o sobrecargado.
      return 'El servidor no está disponible en este momento. Intenta de nuevo en unos minutos.';
    }
    return err.status >= 500 ? 'Error interno del servidor.' : porDefecto;
  ```

- [ ] **E5.** Reconstruye el frontend y vuelve a probar con el backend detenido (salida real):

  ```bash
  docker compose up -d --build frontend
  docker compose stop backend
  curl -s -i http://localhost:8088/api/v1/productos
  docker compose start backend
  ```

  ```text
  HTTP/1.1 503 Service Temporarily Unavailable
  Content-Type: application/json
  Cache-Control: no-store
  Retry-After: 30

  {"timestamp":"2026-12-08T00:27:56+00:00","status":503,"error":"Service Unavailable","message":"El servidor no está disponible en este momento. Intenta de nuevo en unos minutos.","path":"/api/v1/productos"}
  tiempo: 0.007882s
  ```

  8 milisegundos, JSON con el formato de siempre y una cabecera `Retry-After` que le dice al cliente cuándo reintentar.

> [!TIP]
> **Punto de control E.** `npx ng test --watch=false` pasa (en la rama: **126 pruebas en 24 archivos**, con 6 nuevas del guard y 1 de `api-error`). En el navegador, `/ventas/abc` muestra "Página no encontrada" y en DevTools → Network **no** aparece ninguna petición con `NaN`.

### Bloque F · Accesibilidad: que se pueda usar sin ratón y con lector de pantalla

Antes de corregir, la rama corrió axe-core sobre 9 pantallas. Estas fueron las violaciones reales:

| Pantalla | Regla de axe-core (impacto) | Qué significa |
|---|---|---|
| login | `page-has-heading-one` (moderate) | No hay `<h1>`: un lector de pantalla no sabe dónde empieza la página |
| inicio y todas las del layout | `landmark-one-main`, `region` (moderate) | No hay `<main>` y el contenido no está dentro de regiones (`header`, `nav`, `main`) |
| formularios (nueva venta, nuevo producto) | `page-has-heading-one` (moderate) | El título era un `mat-card-title` (un `div`) |
| ventas, categorías | `empty-table-header` (minor) | La columna de botones tenía un `<th>` vacío |
| reporte (mientras cargaba) | `aria-progressbar-name` (serious) | La `mat-progress-bar` no tenía nombre accesible |

Y una revisión **manual** con el teclado agregó tres más: al cambiar de página, el foco se quedaba en el menú; no había forma de saltar el menú, y el menú no indicaba cuál era la página actual.

- [ ] **F1.** `layout.html`: regiones, enlace para saltar el menú y `aria-current`:

  ```html
  <!-- Semana 14 (accesibilidad): primer elemento enfocable; con Tab aparece y salta el menú. -->
  <a class="saltar-contenido" href="#contenido" (click)="irAlContenido($event)">Saltar al contenido</a>

  <header>
    <mat-toolbar class="toolbar">
      <button matIconButton aria-label="Mostrar u ocultar el menú" aria-controls="menu-principal"
              [attr.aria-expanded]="menuAbierto()" (click)="alternarMenu()">
        <mat-icon>menu</mat-icon>
      </button>
      ...
    </mat-toolbar>
  </header>
  <mat-sidenav-container class="contenedor">
    <mat-sidenav mode="side" [opened]="menuAbierto()" class="sidenav" id="menu-principal">
      <nav aria-label="Menú principal"><mat-nav-list>
        <a mat-list-item [routerLink]="opcion.ruta" [activated]="opcion.ruta === rutaActiva()"
           [attr.aria-current]="opcion.ruta === rutaActiva() ? 'page' : null">…</a>
      </mat-nav-list></nav>
    </mat-sidenav>
    <mat-sidenav-content>
      <main id="contenido" class="contenido" tabindex="-1" #principal><router-outlet /></main>
    </mat-sidenav-content>
  </mat-sidenav-container>
  ```

  `tabindex="-1"` hace que el `<main>` pueda recibir el foco por código, pero sin agregarse al recorrido con Tab.

- [ ] **F2.** `layout.ts`: mover el foco al contenido cuando cambia la ruta.

  ```typescript
  private readonly principal = viewChild.required<ElementRef<HTMLElement>>('principal');

  /** Ruta sin query params: buscar o paginar no cuenta como "cambiar de página". */
  private readonly ruta = computed(() => this.url().split('?')[0]);
  private rutaAnterior: string | null = null;

  constructor() {
    /**
     * Semana 14 (accesibilidad): en una SPA el navegador no recarga la página, así que el foco se queda en
     * el enlace del menú que se pulsó y un lector de pantalla no anuncia nada. Al cambiar de ruta se mueve
     * el foco al <main>: el lector lee la nueva página y el siguiente Tab parte desde el contenido.
     */
    effect(() => {
      const ruta = this.ruta();
      if (this.rutaAnterior !== null && ruta !== this.rutaAnterior) {
        this.principal().nativeElement.focus();
      }
      this.rutaAnterior = ruta;
    });
  }

  protected irAlContenido(evento: Event): void {
    evento.preventDefault(); // sin esto el enlace #contenido cambiaría la URL del router
    this.principal().nativeElement.focus();
  }
  ```

- [ ] **F3.** En `styles.css`, las dos clases de apoyo:

  ```css
  /* Texto que NO se ve pero que SÍ lee un lector de pantalla. */
  .solo-lector {
    position: absolute;
    width: 1px;
    height: 1px;
    padding: 0;
    margin: -1px;
    overflow: hidden;
    clip: rect(0, 0, 0, 0);
    white-space: nowrap;
    border: 0;
  }

  /* Enlace "Saltar al contenido": oculto hasta que recibe el foco con Tab. */
  .saltar-contenido {
    position: absolute;
    left: 8px;
    top: -48px;
    z-index: 1000;
    padding: 8px 16px;
    border-radius: 8px;
    background: var(--mat-sys-primary-container);
    color: var(--mat-sys-on-primary-container);
    font: var(--mat-sys-label-large);
  }

  .saltar-contenido:focus {
    top: 8px;
  }
  ```

- [ ] **F4.** Los arreglos pequeños, en cada pantalla:
  - Login, formularios y detalle: `<mat-card-title>` → `<h1 mat-card-title>` (mismo estilo, ahora es un encabezado de verdad).
  - Las **9** `mat-progress-bar`: `<mat-progress-bar mode="indeterminate" aria-label="Cargando…" />`.
  - Columna de botones en las listas: `<th mat-header-cell *matHeaderCellDef><span class="solo-lector">Acciones</span></th>`.

  Las pruebas de `categoria-form`, `producto-form` y `venta-detalle` que buscaban el título por `mat-card-title` deben buscar ahora el `h1`.

- [ ] **F5.** Pruébalo con el teclado: recarga `/inicio` y pulsa **Tab**. Aparece el enlace:

  > ![Pantalla de inicio de Valeria Vendedora con el enlace "Saltar al contenido" visible arriba a la izquierda, sobre la barra azul, después de pulsar Tab](img/semana-14/01-saltar-al-contenido.png)

  Pulsa **Enter**: el foco queda en el contenido. Ahora haz clic en "Productos" del menú y pulsa Tab: el foco parte desde la página, no desde el menú.

> [!TIP]
> **Punto de control F.** En DevTools → Elements, el enlace del menú de la página actual tiene `aria-current="page"` y el botón del menú tiene `aria-expanded="true"`. Las nuevas pruebas de `layout.spec.ts` (aria-current y foco) pasan.

### Bloque G · Pruebas E2E con Playwright (y axe-core)

- [ ] **G1.** Instala las dependencias de desarrollo. **No** ejecutes `npx playwright install`: vas a usar tu Chrome.

  ```bash
  cd sales-frontend
  npm install -D @playwright/test@^1.65.2 @axe-core/playwright@^4.14.1 @types/node@^22.20.7
  ```

  Y los scripts en `package.json`:

  ```json
  "test:ci": "ng test --watch=false",
  "format": "prettier --write src e2e playwright.config.ts",
  "format:check": "prettier --check src e2e playwright.config.ts",
  "e2e": "playwright test",
  "e2e:tipos": "tsc -p e2e/tsconfig.json",
  "e2e:reporte": "playwright show-report"
  ```

- [ ] **G2.** `playwright.config.ts` en la raíz de `sales-frontend/`:

  ```typescript
  import { defineConfig } from '@playwright/test';

  const baseURL = process.env['E2E_BASE_URL'] ?? 'http://localhost:4200';

  export default defineConfig({
    testDir: './e2e',
    // Las pruebas comparten la base de datos (stock de productos): una a la vez, en orden.
    fullyParallel: false,
    workers: 1,
    retries: 0,
    timeout: 30_000,
    expect: { timeout: 7_000 },
    reporter: [['list'], ['html', { open: 'never', outputFolder: 'playwright-report' }]],
    use: {
      baseURL,
      channel: process.env['E2E_CHANNEL'] ?? 'chrome',
      headless: true,
      locale: 'es-PE',
      timezoneId: 'America/Lima',
      viewport: { width: 1280, height: 800 },
      // Evidencia SOLO cuando algo falla: captura y la traza (npx playwright show-trace ...), que ya trae
      // cada paso, el DOM y la red. Sin video: grabarlo exige descargar ffmpeg.
      screenshot: 'only-on-failure',
      trace: 'retain-on-failure',
    },
  });
  ```

  Y `e2e/tsconfig.json`, para que `npm run e2e:tipos` revise los tipos de las pruebas:

  ```json
  {
    "extends": "../tsconfig.json",
    "compilerOptions": {
      "noEmit": true,
      "module": "esnext",
      "moduleResolution": "bundler",
      "types": ["node"]
    },
    "include": ["./**/*.ts", "../playwright.config.ts"]
  }
  ```

  Agrega `/test-results` y `/playwright-report` al `.gitignore`, y `e2e/`, los reportes y `playwright.config.ts` al `.dockerignore` (no viajan a la imagen de nginx).

- [ ] **G3.** `e2e/utilidades.ts`: los usuarios, un login **por la pantalla** (como una persona) y un cliente de la API para **preparar y limpiar** datos sin pasar por la interfaz:

  ```typescript
  /** Usuarios de sales-backend/db/05_seguridad.sql. */
  export const USUARIOS = {
    admin: { clave: 'admin123', nombre: 'Ana Administradora' },
    supervisor: { clave: 'super123', nombre: 'Sergio Supervisor' },
    vendedor: { clave: 'vende123', nombre: 'Valeria Vendedora' },
  } as const;
  export type Usuario = keyof typeof USUARIOS;

  /** Inicia sesión por la pantalla de login, como lo haría una persona. */
  export async function iniciarSesion(page: Page, usuario: Usuario, destino = '/inicio'): Promise<void> {
    await page.goto(`/login?returnUrl=${encodeURIComponent(destino)}`);
    await page.getByLabel('Usuario o correo').fill(usuario);
    await page.getByLabel('Contraseña', { exact: true }).fill(USUARIOS[usuario].clave);
    await page.getByRole('button', { name: 'Ingresar' }).click();
    await expect(page).toHaveURL(destino);
    await expect(page.getByText(USUARIOS[usuario].nombre, { exact: true })).toBeVisible();
  }
  ```

  La clase `Api` (`comoUsuario`, `stock`, `anularVenta`) y `urlApi` están en la [rama](https://github.com/upeu271/271-LP2-corp-sales/blob/semana-14/sales-frontend/e2e/utilidades.ts). Fíjate en los `{ exact: true }`: los vas a entender en [¿Te atascaste?](#-te-atascaste).

- [ ] **G4.** `e2e/ventas.spec.ts`, el escenario del 409. El formulario **avisa** que no hay stock, pero deja enviar: quien decide es el backend (otro vendedor pudo vender antes):

  ```typescript
  test('pedir más que el stock muestra el 409 del backend y no registra nada', async ({ page }) => {
    const stockAntes = await supervisor.stock(GASEOSA.id);
    await iniciarSesion(page, 'vendedor', '/ventas/nueva');

    await elegirProducto(page, 'Gaseosa', GASEOSA.nombre);
    await page.getByLabel('Cantidad').fill(String(stockAntes + 1));
    await expect(page.getByText(`Solo hay ${stockAntes} en stock.`)).toBeVisible();

    const respuesta = page.waitForResponse(
      (r) => r.url().endsWith('/api/v1/ventas') && r.request().method() === 'POST',
    );
    await page.getByRole('button', { name: 'Registrar venta' }).click();
    expect((await respuesta).status()).toBe(409);

    await expect(page.getByRole('alert')).toHaveText(
      `Stock insuficiente para ${GASEOSA.nombre}: disponible ${stockAntes}, solicitado ${stockAntes + 1}`,
    );
    await expect(page).toHaveURL('/ventas/nueva');
    expect(await supervisor.stock(GASEOSA.id)).toBe(stockAntes);
  });
  ```

  El otro escenario registra una venta de 2 gaseosas y comprueba que el stock baja 2. El `afterEach` **anula** las ventas creadas con el `Api` del supervisor: el stock queda igual que antes. Así se ve el 409 en la pantalla:

  > ![Formulario Nueva venta con Gaseosa 1.5 L y cantidad 58; el aviso "Solo hay 57 en stock." bajo la cantidad y, arriba, la alerta roja "Stock insuficiente para Gaseosa 1.5 L: disponible 57, solicitado 58"](img/semana-14/03-venta-409-stock.png)

- [ ] **G5.** `e2e/permisos.spec.ts` y `e2e/autenticacion.spec.ts`: copia los de la [rama](https://github.com/upeu271/271-LP2-corp-sales/tree/semana-14/sales-frontend/e2e). Cubren el login con `returnUrl`, las credenciales incorrectas (`Usuario o contraseña incorrectos`), el menú por rol, el cierre de sesión (`sessionStorage` vacío), el `/sin-permiso` y la página no encontrada, que además vigila que **ninguna** petición lleve `NaN`:

  ```typescript
  const llamadasNaN: string[] = [];
  page.on('request', (r) => {
    if (r.url().includes('NaN')) llamadasNaN.push(r.url());
  });
  // ... /ventas/abc y /esto/no/existe muestran "Página no encontrada"
  expect(llamadasNaN).toEqual([]);
  ```

  > ![Pantalla "No tienes permiso" con un candado, para Valeria Vendedora, que escribió a mano /ventas/reporte](img/semana-14/04-sin-permiso.png)

- [ ] **G6.** `e2e/accesibilidad.spec.ts`: la revisión automática. `expect.soft` hace que, si una pantalla falla, la prueba siga y al final veas **todas** las violaciones:

  ```typescript
  async function revisar(page: Page, pantalla: string) {
    const resultado = await new AxeBuilder({ page })
      .withTags(['wcag2a', 'wcag2aa', 'wcag21a', 'wcag21aa', 'best-practice'])
      .analyze();
    const resumen = resultado.violations.map(
      (v) => `${v.id} (${v.impact}): ${v.help} -> ${v.nodes.map((n) => n.target.join(' ')).join(' | ')}`,
    );
    expect.soft(resumen, `violaciones de accesibilidad en ${pantalla}`).toEqual([]);
  }
  ```

  El quinto escenario prueba el teclado: Tab enfoca "Saltar al contenido", Enter lleva el foco a `#contenido` y al cambiar de página por el menú el foco vuelve a `#contenido` y el enlace tiene `aria-current="page"`.

- [ ] **G7.** Córrelas contra la **pila de producción** (salida real):

  ```bash
  cd ../deploy && docker compose up -d --build --wait
  cd ../sales-frontend && E2E_BASE_URL=http://localhost:8088 npm run e2e
  ```

  ```text
  Running 14 tests using 1 worker
    ✓   1 e2e/accesibilidad.spec.ts:25:3 › Accesibilidad (axe-core) › login, también con el mensaje de error (1.8s)
    ✓   2 e2e/accesibilidad.spec.ts:40:3 › Accesibilidad (axe-core) › inicio, productos y nueva venta (VENDEDOR) (2.1s)
    ✓   3 e2e/accesibilidad.spec.ts:54:3 › Accesibilidad (axe-core) › ventas, detalle y reporte (SUPERVISOR) (2.7s)
    ✓   4 e2e/accesibilidad.spec.ts:69:3 › Accesibilidad (axe-core) › catálogo de administración (ADMIN) (1.9s)
    ✓   5 e2e/accesibilidad.spec.ts:79:3 › Accesibilidad (axe-core) › teclado: "Saltar al contenido" y el foco va al contenido al cambiar de página (1.1s)
    ✓   6 e2e/autenticacion.spec.ts:5:3 › Inicio y cierre de sesión › sin sesión, una ruta protegida lleva al login y luego vuelve a ella (1.2s)
    ✓   7 e2e/autenticacion.spec.ts:18:3 › Inicio y cierre de sesión › credenciales incorrectas muestran el mensaje del backend (1.0s)
    ✓   8 e2e/autenticacion.spec.ts:28:3 › Inicio y cierre de sesión › el menú depende del rol (1.3s)
    ✓   9 e2e/autenticacion.spec.ts:40:3 › Inicio y cierre de sesión › cerrar sesión borra los tokens y vuelve a pedir login (1.1s)
    ✓  10 e2e/permisos.spec.ts:5:3 › Acceso denegado por rol › un VENDEDOR no entra al reporte ni a crear productos (1.1s)
    ✓  11 e2e/permisos.spec.ts:21:3 › Acceso denegado por rol › un SUPERVISOR sí ve el reporte (901ms)
    ✓  12 e2e/permisos.spec.ts:26:3 › Acceso denegado por rol › una URL inexistente o con un id inválido muestra "Página no encontrada" (1.4s)
    ✓  13 e2e/ventas.spec.ts:31:3 › Registrar ventas › un VENDEDOR registra una venta y el stock baja (2.6s)
    ✓  14 e2e/ventas.spec.ts:51:3 › Registrar ventas › pedir más que el stock muestra el 409 del backend y no registra nada (2.1s)
    14 passed (22.9s)
  ```

  Contra desarrollo funciona igual: `npm start` en otra terminal (con el backend en 8080) y `npm run e2e`. Si una falla, `npm run e2e:reporte` abre el reporte HTML con la captura y la traza.

> [!TIP]
> **Punto de control G.** `14 passed`. Corre de nuevo la suite **antes** de los arreglos del Bloque F (por ejemplo, con `git stash`) y verás fallar los escenarios de accesibilidad con las mismas reglas de la tabla del Bloque F: esa es la prueba de que axe-core sí mira.

### Bloque H · La prueba de humo de la pila desplegada

- [ ] **H1.** Crea `deploy/smoke.sh` copiando el [archivo de la rama](https://github.com/upeu271/271-LP2-corp-sales/blob/semana-14/deploy/smoke.sh) y dale permiso de ejecución (`chmod +x deploy/smoke.sh`). Solo usa bash, curl, grep y sed (sin `jq` ni Python), para que corra en cualquier servidor. Sus piezas clave:

  ```bash
  set -uo pipefail

  BASE_URL="${BASE_URL:-http://localhost:8088}"
  SMOKE_VENTA="${SMOKE_VENTA:-1}"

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
  ...
  echo "[4] La API exige token"
  http "$BASE_URL/api/v1/productos"
  [ "$CODIGO" = 401 ] && [[ "$CUERPO" == *'"status":401'* && "$CUERPO" == *'"message"'* ]] \
    && pasa "GET /api/v1/productos sin token -> 401 JSON" || falla "sin token -> $CODIGO $(corto)"
  ...
  echo "Resultado: $ok OK, $fallos con falla"
  [ "$fallos" -eq 0 ]          # código de salida: 0 si todo pasó, 1 si algo falló
  ```

  En el paso 6 registra una venta de 1 unidad como VENDEDOR y la anula como SUPERVISOR: el stock queda igual y la venta ANULADA queda como rastro (no hay DELETE de ventas, a propósito). Con `SMOKE_VENTA=0 ./smoke.sh` solo hace lecturas.

- [ ] **H2.** Ejecútala con la pila arriba (salida real):

  ```bash
  cd deploy && ./smoke.sh ; echo $?
  ```

  ```text
  Prueba de humo contra http://localhost:8088
  [1] Contenedores
    OK    oracle: healthy
    OK    redis: healthy
    OK    backend: healthy
    OK    frontend: healthy
  [2] Salud del backend (dentro de la red de compose)
    OK    readiness: {"status":"UP"}
  [3] Frontend
    OK    GET / -> 200 (index.html de la SPA)
    OK    GET /ventas/1 -> 200 (fallback de la SPA)
  [4] La API exige token
    OK    GET /api/v1/productos sin token -> 401 JSON
  [5] Login y lecturas
    OK    login vendedor -> 200 (token de 688 caracteres)
    OK    GET /api/v1/productos -> 200 (8 productos)
    OK    GET /api/v1/categorias -> 200
  [6] Venta de prueba y anulación
    OK    POST /api/v1/ventas -> 201 (venta N.º 13, stock antes: 116)
    OK    PATCH /api/v1/ventas/13/anular -> 200 ANULADA
    OK    stock del producto 1 repuesto (116)
  Resultado: 14 OK, 0 con falla
  0
  ```

- [ ] **H3.** Ahora **rómpela**: `docker compose stop backend` y vuelve a correrla (salida real):

  ```text
    FALLA backend: unhealthy
    FALLA readiness: sin respuesta
    OK    GET / -> 200 (index.html de la SPA)
    OK    GET /ventas/1 -> 200 (fallback de la SPA)
    FALLA sin token -> 503 {"timestamp":"2026-12-08T00:27:57+00:00","status":503,"error":"Service Unavailable","message":"El servidor no está disponible en este moment
    FALLA login vendedor -> 503 {…}
    FALLA GET /api/v1/productos -> 503
    FALLA categorías -> 503
    FALLA POST /api/v1/ventas -> 503 {…}
  Resultado: 5 OK, 7 con falla
  1
  ```

  El frontend sigue sirviendo la SPA (por eso 5 OK), pero la API no: **código 1**. Un pipeline de despliegue puede usar ese 1 para avisar o volver a la versión anterior. Vuelve a encender el backend: `docker compose start backend`.

> [!TIP]
> **Punto de control H.** `14 OK, 0 con falla` y `echo $?` → `0` con la pila sana; `echo $?` → `1` con el backend detenido. Agrega `./smoke.sh` al comentario de uso de `deploy/compose.yml` y cambia las imágenes a `:semana-14`.

### Bloque I · Integración continua con GitHub Actions

- [ ] **I1.** Crea `.github/workflows/ci.yml` en la **raíz** del repositorio, copiando el [archivo de la rama](https://github.com/upeu271/271-LP2-corp-sales/blob/semana-14/.github/workflows/ci.yml). Las decisiones importantes:

  ```yaml
  name: CI

  on:
    pull_request:
    workflow_dispatch:

  permissions:
    contents: read

  # Si llega otro commit al mismo PR, se cancela la ejecución anterior (ahorra minutos).
  concurrency:
    group: ci-${{ github.ref }}
    cancel-in-progress: true
  ```

  - **Solo `pull_request` y `workflow_dispatch`** (ejecución manual), no cada `push`: así las ramas semanales del curso no se marcan en rojo si algo del entorno de GitHub cambia. Lo que importa es que **nada entre a `main` sin pasar el CI**.
  - `permissions: contents: read`: el workflow solo puede **leer** el repositorio.

- [ ] **I2.** El job `backend` trae su propio Oracle como *service container*, con el mismo healthcheck que `compose-dev.yml`:

  ```yaml
    backend:
      name: Backend (Spring Boot + Oracle)
      runs-on: ubuntu-latest
      timeout-minutes: 30
      defaults:
        run:
          working-directory: sales-backend
      services:
        oracle:
          image: gvenzl/oracle-free:23-slim
          env:
            ORACLE_PASSWORD: 123456
            APP_USER: SALES_APP
            APP_USER_PASSWORD: 123456
          ports:
            - 1521:1521
          options: >-
            --health-cmd healthcheck.sh
            --health-interval 10s
            --health-timeout 5s
            --health-retries 30
            --health-start-period 30s
  ```

  Un *service container* **arranca antes del checkout**, así que no puede montar `sales-backend/db` como hacía compose. Los scripts se ejecutan después, con `sqlplus` dentro del contenedor:

  ```yaml
        - name: Crear tablas y datos de ejemplo (db/*.sql como SYS)
          run: |
            for script in db/*.sql; do
              echo "== $script"
              # WHENEVER SQLERROR: sin esto sqlplus sigue y termina con código 0 aunque un CREATE falle.
              { echo "WHENEVER SQLERROR EXIT SQL.SQLCODE"; cat "$script"; echo; echo "EXIT"; } \
                | docker exec -i "${{ job.services.oracle.id }}" sqlplus -s / as sysdba
            done

        - name: Compilar y probar (unitarias + integración + cobertura)
          run: ./mvnw -B -ntp verify
  ```

- [ ] **I3.** El paso que espera a Oracle. *healthy* llega **antes** de que el contenedor termine de crear `SALES_APP`, así que se espera su mensaje final:

  ```yaml
        - name: Esperar a que Oracle termine de crear SALES_APP
          # Ojo: no usar "grep -q" aquí; con pipefail, grep -q corta el pipe y docker logs muere con SIGPIPE (141).
          run: |
            for i in $(seq 1 60); do
              if docker logs "${{ job.services.oracle.id }}" 2>&1 | grep "DATABASE IS READY TO USE" >/dev/null; then
                echo "Oracle listo"; exit 0
              fi
              sleep 5
            done
            echo "Oracle no terminó de iniciar"; docker logs "${{ job.services.oracle.id }}" | tail -50; exit 1
  ```

  > [!WARNING]
  > Este es el bug del Reto de arranque. Con `grep -q`, `grep` sale en cuanto ve la línea y cierra el *pipe*; `docker logs`, que todavía estaba escribiendo, muere con **SIGPIPE (141)**. Con `pipefail`, el *pipe* entero "falla" y el `if` nunca entra. En la simulación de la rama el bucle agotó sus 60 intentos (5 min 28 s) aunque Oracle estaba listo. Con `grep ... >/dev/null`, `grep` lee hasta el final y no corta a nadie. (En GitHub el `run:` por defecto es `bash -e` **sin** `pipefail`; con `shell: bash` sí lo tiene. Mejor no depender de eso.)

- [ ] **I4.** El job `frontend`:

  ```yaml
    frontend:
      name: Frontend (Angular)
      runs-on: ubuntu-latest
      timeout-minutes: 20
      defaults:
        run:
          working-directory: sales-frontend
      steps:
        - uses: actions/checkout@v4
        - uses: actions/setup-node@v4
          with:
            node-version: '22'
            cache: npm
            cache-dependency-path: sales-frontend/package-lock.json
        - run: npm ci
        - run: npm run format:check
        - run: npm run e2e:tipos
        - run: npx ng test --watch=false
        - run: npx ng build
  ```

  Las E2E **no** corren en el CI: necesitan la pila completa (eso queda como reto 🥇).

- [ ] **I5.** **Simula el CI en tu PC** antes de subirlo: en un clon limpio (`git clone --branch semana-14 ...` en otra carpeta), ejecuta los mismos comandos de cada job. La rama lo hizo así:
  - **Frontend**: `npm ci` (301 paquetes) → `format:check` (`All matched files use Prettier code style!`) → `e2e:tipos` → `ng test` → `ng build` (`Initial total | 353.52 kB | 95.11 kB`).
  - **Backend**: un Oracle temporal con `docker run gvenzl/oracle-free:23-slim` en el puerto 1522 con las mismas variables, el bucle de espera (`Oracle listo (10s)`), los 6 scripts (todos `Commit complete.`) y `SPRING_DATASOURCE_URL=jdbc:oracle:thin:@localhost:1522/FREEPDB1 ./mvnw -B -ntp verify` → `Tests run: 104` + `Tests run: 20`, `All coverage checks have been met.`, `BUILD SUCCESS`, `Total time: 22.309 s`.

> [!CAUTION]
> **Lo que la rama no pudo verificar:** no se ejecutó `actionlint` (descargar su imagen Docker fue bloqueado) ni GitHub Actions de verdad. Quedan sin probar `${{ job.services.oracle.id }}`, `actions/setup-java` con `cache: maven`, `actions/upload-artifact@v4`, la red del runner hacia el `localhost:1521` del service y los tiempos reales. El YAML sí es válido (se cargó con `yaml.safe_load`). Tu primera ejecución en GitHub es parte de la evidencia de esta semana.

> [!TIP]
> **Punto de control I.** Abre un *pull request* de tu rama hacia `main` en tu repositorio: en la pestaña **Checks** deben aparecer **Backend (Spring Boot + Oracle)** y **Frontend (Angular)**. También puedes lanzarlo a mano desde **Actions → CI → Run workflow**. Si falla, el artefacto `backend-reportes` trae el reporte de JaCoCo y los de Surefire/Failsafe.

### Bloque J · El CHANGELOG y la lista de estabilización

- [ ] **J1.** Crea `CHANGELOG.md` en la raíz. Una sección por semana, de la más nueva a la más vieja, separando lo **agregado** de lo **corregido** (formato inspirado en [Keep a Changelog](https://keepachangelog.com/es-ES/1.1.0/)). La sección de esta semana en la rama empieza así:

  ```markdown
  ## Semana 14 · Integración, pruebas y estabilización

  ### Agregado
  - Pruebas de integración HTTP de punta a punta (`@SpringBootTest(webEnvironment = RANDOM_PORT)` +
    `RestTestClient`, contra Oracle): `FlujoVentaIT` (...) y `ErroresHttpIT` (401/403/404/405/409/415 con formato uniforme).
  - Separación de pruebas: `*Test` (unitarias, Surefire, `./mvnw test`, sin Oracle) y `*IT` (...).
  ...

  ### Corregido
  - `415 Unsupported Media Type` y errores inesperados (`500`) ahora usan el formato `{timestamp, status, error,
    message, path}`; el 500 ya no expone detalles internos y trae el código de traza.
  - `/ventas/abc` llamaba a `GET /api/v1/ventas/NaN` y mostraba un mensaje técnico.
  ...
  ```

  Escribe las secciones de las semanas 1 a 13 con **tus** palabras: es un buen repaso para la evaluación final.

- [ ] **J2.** Actualiza los README: en `sales-backend/README.md`, la sección de pruebas con la tabla `*Test`/`*IT`, JaCoCo y el formato de errores; en `sales-frontend/README.md`, cómo correr las E2E y la accesibilidad.

- [ ] **J3.** Pasa la **lista de estabilización** completa, en este orden (de lo más rápido a lo más lento):

  ```bash
  # Backend
  cd sales-backend
  ./mvnw test                         # 104 unitarias, sin Oracle
  ./mvnw clean verify                 # + 20 de integración + JaCoCo con umbral

  # Frontend
  cd ../sales-frontend
  npm run format:check && npm run e2e:tipos && npx ng test --watch=false && npx ng build

  # Pila de producción
  cd ../deploy && docker compose up -d --build --wait && ./smoke.sh
  cd ../sales-frontend && E2E_BASE_URL=http://localhost:8088 npm run e2e
  ```

> [!TIP]
> **Punto de control J.** Todo en verde: 104 + 20 en el backend, 126 en el frontend, Prettier y build OK, `14 OK, 0 con falla` en el humo y `14 passed` en Playwright. Y la base de datos de desarrollo queda **como estaba**: las IT se limpian solas en `@AfterEach` y las E2E anulan sus ventas en `afterEach`.

## 🆘 ¿Te atascaste?

<details>
<summary><b><code>expected ...text/plain no está... but was ...text/plain;charset=UTF-8...</code> en la prueba del 415</b></summary>

```text
java.lang.AssertionError: JSON path "$.message" expected:<El tipo de contenido text/plain no está soportado; envía application/json> but was:<El tipo de contenido text/plain;charset=UTF-8 no está soportado; envía application/json>
```

`MediaType.toString()` incluye los parámetros, y MockMvc agrega `charset=UTF-8` al `text/plain`. Arma el texto con `tipo.getType() + "/" + tipo.getSubtype()` (Bloque B1).
</details>

<details>
<summary><b><code>Response header 'WWW-Authenticate' expected:&lt;[Bearer]&gt; but was:&lt;[Bearer resource_metadata="..."]&gt;</code></b></summary>

```text
java.lang.AssertionError: Response header 'WWW-Authenticate' expected:<[Bearer]> but was:<[Bearer resource_metadata="http://localhost:63194/.well-known/oauth-protected-resource"]>
```

Spring Security 7 agrega `resource_metadata` a la cabecera (RFC 9728, metadatos del *resource server*); el puerto cambia en cada ejecución porque es aleatorio. No compares el valor exacto: `expectHeader().valueMatches(HttpHeaders.WWW_AUTHENTICATE, "Bearer.*")`. (`/.well-known/oauth-protected-resource` sí responde 200.)
</details>

<details>
<summary><b>Quise usar <code>@Transactional</code> en la IT para no tener que limpiar, y los datos igual quedan en la base</b></summary>

Con `RANDOM_PORT`, la prueba y el servidor corren en **hilos distintos**: la transacción que abre la prueba no es la que usa el controller cuando atiende la petición HTTP, así que el *rollback* no le alcanza. Anota lo que creas (`productoCreado`, `ventasCreadas`) y bórralo en `@AfterEach` con `JdbcTemplate`, **primero los hijos** (`DETALLE_VENTAS`, `VENTAS`) y luego el padre (`PRODUCTOS`), por las FK.
</details>

<details>
<summary><b><code>./mvnw test</code> sigue fallando sin Oracle</b></summary>

Alguna clase que levanta el contexto completo todavía se llama `...Test` o `...Tests`. Busca las que usan `@SpringBootTest` o `@DataJpaTest` (`grep -rl "SpringBootTest\|DataJpaTest" src/test`), renómbralas a `*IT` y agrégales `@Tag("integracion")`. El `excludedGroups=integracion` de Surefire es el doble seguro.
</details>

<details>
<summary><b>Todas las E2E fallan al abrir la página: <code>Executable doesn't exist at .../ms-playwright/ffmpeg-1013/ffmpeg-mac</code></b></summary>

```text
Error: browserContext.newPage: Executable doesn't exist at /Users/noe/Library/Caches/ms-playwright/ffmpeg-1013/ffmpeg-mac
║ Video rendering requires ffmpeg binary. ... npx playwright install ffmpeg
```

Tenías `video: 'retain-on-failure'`. `channel: 'chrome'` evita descargar el navegador, pero **grabar video** necesita ffmpeg. Quita el video: la traza (`trace: 'retain-on-failure'`) ya trae capturas, DOM y red de cada paso (`npx playwright show-trace ...`).
</details>

<details>
<summary><b><code>strict mode violation: getByText('Valeria Vendedora') resolved to 2 elements</code></b></summary>

```text
Error: strict mode violation: getByText('Valeria Vendedora') resolved to 2 elements:
    1) <span class="usuario-nombre">Valeria Vendedora</span>
    2) <h1>Bienvenido, Valeria Vendedora</h1>
```

Playwright exige que un localizador apunte a **un solo** elemento antes de actuar o afirmar. `getByText` busca por "contiene" y sin distinguir mayúsculas. En la rama pasó tres veces: el nombre del usuario (también estaba en el `h1`), `getByText('REGISTRADA')` (también encontraba el snackbar "Venta N.º 135 registrada.") y `getByLabel('Contraseña')` (también encontraba el botón "Mostrar contraseña"). Solución: `{ exact: true }` o, mejor, un localizador por rol: `getByRole('heading', { name: ... })`.
</details>

<details>
<summary><b><code>getByRole('status')</code> no encuentra el snackbar</b></summary>

El snackbar de Material se cierra a los 3 segundos y el rol `status` está en un contenedor interno, no en el elemento que tiene el texto. En la rama se buscó por texto: `page.getByText(\`Venta N.º ${ventaId} registrada.\`)`.
</details>

<details>
<summary><b>El Tab no enfoca "Saltar al contenido": <code>Received: inactive</code></b></summary>

Tras `page.goto('/inicio')`, el primer Tab llegó **antes** de que Angular pintara el layout. Espera algo visible antes de pulsar: `await expect(page.getByRole('heading', { name: /Bienvenido/ })).toBeVisible();` y luego `page.keyboard.press('Tab')`.
</details>

<details>
<summary><b>axe reporta <code>color-contrast (serious)</code> en el botón "Ingresar", pero el color cumple</b></summary>

```text
"color-contrast (serious): Elements must meet minimum color contrast ratio thresholds -> .mdc-button__label"
```

Contraste 4.05:1 (`#ffffff` sobre `#3a81ca`) **justo después del clic**: es la capa de *hover*/*ripple* de Material durante unos 0.5 s. Un segundo después, 0 violaciones. Pasó lo mismo con el diálogo de confirmación recién abierto (animación de entrada: contraste 2.2–2.5). Solución en la prueba: enviar el formulario con **Enter** y revisar cuando la animación terminó. Lección: axe mide lo que ve **en ese instante**.
</details>

<details>
<summary><b>El backend de desarrollo empieza a fallar con <code>NoClassDefFoundError: ch/qos/logback/classic/spi/ThrowableProxy</code></b></summary>

Estabas corriendo `java -jar target/sales-backend-0.0.1-SNAPSHOT.jar` y, en otra terminal, `./mvnw verify`, que **reescribe ese mismo jar**. La JVM perdió el archivo del que cargaba clases y una petición quedó colgada. No recompiles el jar que está en uso: copia el jar fuera de `target/` antes de arrancarlo, o usa `./mvnw spring-boot:run`.
</details>

<details>
<summary><b>CI: el paso "Esperar a que Oracle..." agota los 60 intentos aunque el log dice <code>DATABASE IS READY TO USE!</code></b></summary>

Es `grep -q` con `pipefail`: `grep -q` sale al primer *match*, `docker logs` muere con SIGPIPE (141) y el `if` ve un fallo. En la simulación de la rama, el bucle tardó 5 min 28 s sin decir "Oracle listo"; en GitHub, el paso habría terminado con `exit 1`. Usa `grep "..." >/dev/null` (Bloque I3).
</details>

<details>
<summary><b><code>smoke.sh</code> dice <code>backend: no existe</code> con el backend detenido, e imprime páginas HTML enteras</b></summary>

Era la primera versión: `docker compose ps` **sin** `--all` no lista los contenedores detenidos, así que no encontraba el del backend. Y con nginx devolviendo su página de error, cada `FALLA` imprimía todo el HTML. Solución: `docker compose ps --all --quiet "$servicio"` y la función `corto()`, que deja el cuerpo en una línea de 140 caracteres.
</details>

<details>
<summary><b>Se me coló un archivo de exploración en el commit</b></summary>

En la rama pasó con `e2e/zz-explora.spec.ts` (el script que recorría la SPA buscando errores). Si es el **último** commit y **no** lo subiste: `git rm --cached e2e/zz-explora.spec.ts` y `git commit --amend`. Si ya lo subiste, haz un commit nuevo que lo borre (no reescribas historia compartida).
</details>

<details>
<summary><b>Las E2E pasan una vez y la segunda fallan por stock</b></summary>

Las pruebas comparten la base: por eso `workers: 1` y por eso `ventas.spec.ts` **anula** sus ventas en `afterEach` (anular repone el stock). Si interrumpiste una ejecución a la mitad, puede quedar una venta sin anular: anúlala desde la SPA como supervisor. Las ventas ANULADAS quedan como historial porque no hay DELETE de ventas.
</details>

## 🏆 Retos por niveles

### 🥉 Básico · Dos errores más en `ErroresHttpIT`

`ErroresHttpIT` no cubre dos 400 que ya existen en la API: el reporte con fechas invertidas y el filtro de ventas con un estado inválido. Agrégalos como una prueba nueva, usando `formatoUniforme`.

<details>
<summary>Pista</summary>

Las respuestas reales están en la tabla de la Teoría: `GET /api/v1/ventas/reporte?desde=2026-12-07&hasta=2026-12-01` y `GET /api/v1/ventas?estado=X`. El reporte necesita un SUPERVISOR o ADMIN; la lista de ventas, cualquier usuario.
</details>

<details>
<summary>Solución</summary>

```java
@Test
void parametrosInvalidos_400() {
    String supervisor = login(cliente, "supervisor");

    String fechas = cliente.get().uri("/api/v1/ventas/reporte?desde=2026-12-07&hasta=2026-12-01")
            .header(HttpHeaders.AUTHORIZATION, bearer(supervisor))
            .exchange()
            .expectStatus().isBadRequest()
            .expectBody(String.class).returnResult().getResponseBody();
    formatoUniforme(fechas, 400, "/api/v1/ventas/reporte");
    assertThat((String) JsonPath.read(fechas, "$.message"))
            .isEqualTo("La fecha 'desde' (2026-12-07) no puede ser posterior a la fecha 'hasta' (2026-12-01)");

    String estado = cliente.get().uri("/api/v1/ventas?estado=X")
            .header(HttpHeaders.AUTHORIZATION, bearer(supervisor))
            .exchange()
            .expectStatus().isBadRequest()
            .expectBody(String.class).returnResult().getResponseBody();
    formatoUniforme(estado, 400, "/api/v1/ventas");
    assertThat((String) JsonPath.read(estado, "$.message"))
            .startsWith("El parámetro 'estado' tiene un valor inválido: X");
}
```

Corre `./mvnw verify -Dit.test=ErroresHttpIT`: deben pasar 7. (No está en la rama; los mensajes sí son los reales de la API.)
</details>

### 🥈 Intermedio · Subir las ramas de `seguridad.auth.service`

El paquete `seguridad.auth.service` tiene **0.0 % de ramas** (0/6) según JaCoCo. Escribe pruebas **unitarias** (`*Test`, con Mockito, sin Oracle) que cubran esas ramas, y sube `jacoco.ramas.minimo` hasta donde tu nueva cobertura lo permita.

<details>
<summary>Pista</summary>

Abre `target/site/jacoco/` → `pe.edu.upeu.sales.seguridad.auth.service` → `AuthServiceImpl`. JaCoCo pinta de **amarillo** las líneas con ramas a medias y de **rojo** las no ejecutadas; al pasar el cursor por el rombo de la izquierda te dice cuántas ramas faltan. Las notas de la rama dicen que faltan "el registro de usuarios y ramas de refresh".
</details>

<details>
<summary>Solución</summary>

Crea `AuthServiceImplTest` con `@ExtendWith(MockitoExtension.class)`: *mocks* del repositorio de usuarios, del `PasswordEncoder` y del servicio de JWT, y un caso por cada rama (refresh con un token válido, con uno de tipo equivocado, con un usuario que ya no existe o está inactivo, según lo que veas en tu código). Después:

```bash
./mvnw clean verify
./mvnw verify -Djacoco.ramas.minimo=0.65     # prueba el nuevo umbral antes de fijarlo en el pom
```

Si pasa, actualiza `<jacoco.ramas.minimo>` en el `pom.xml`. Explica en tu evidencia por qué **no** conviene fijar el umbral exactamente en tu cobertura actual (cualquier refactor que borre una línea cubierta rompería el build). No está en la rama: valida cada paso.
</details>

### 🥇 Avanzado · Las E2E y el humo en el CI

Agrega un tercer job a `ci.yml` que levante la pila de `deploy/` con `docker compose`, corra `smoke.sh` y luego las 14 E2E de Playwright.

<details>
<summary>Pista</summary>

En el runner de GitHub (Ubuntu) **no** hay Google Chrome garantizado: usa el Chromium de Playwright (`E2E_CHANNEL=chromium`, después de `npx playwright install --with-deps chromium`). La pila necesita `deploy/.env` y las claves del JWT: genéralas en el job (`cp .env.example .env` y `./generar-claves.sh`). `docker compose up -d --build --wait` espera a que todo esté *healthy*.
</details>

<details>
<summary>Solución</summary>

```yaml
  e2e:
    name: E2E (pila completa)
    runs-on: ubuntu-latest
    needs: [backend, frontend]       # solo si las pruebas rápidas pasaron
    timeout-minutes: 40
    steps:
      - uses: actions/checkout@v4
      - name: Levantar la pila
        working-directory: deploy
        run: |
          cp .env.example .env
          ./generar-claves.sh
          docker compose up -d --build --wait
      - name: Prueba de humo
        working-directory: deploy
        run: ./smoke.sh
      - uses: actions/setup-node@v4
        with:
          node-version: '22'
          cache: npm
          cache-dependency-path: sales-frontend/package-lock.json
      - name: Playwright con Chromium
        working-directory: sales-frontend
        env:
          E2E_BASE_URL: http://localhost:8088
          E2E_CHANNEL: chromium
        run: |
          npm ci
          npx playwright install --with-deps chromium
          npm run e2e
      - name: Reporte de Playwright
        if: failure()
        uses: actions/upload-artifact@v4
        with:
          name: playwright-report
          path: sales-frontend/playwright-report/
```

`needs` evita gastar 15 minutos de pila si una unitaria ya falló. Mide en tu evidencia cuánto tarda la primera ejecución (la construcción de las imágenes es lo más lento: en la semana 13, el backend tardó 487.7 s la primera vez). **No está en la rama ni se ejecutó en GitHub**: es tu oportunidad de ser el primero en verlo en verde.
</details>

## ✅ Autoevaluación

<details>
<summary><b>1. ¿Por qué se renombraron seis pruebas a <code>*IT</code> en lugar de solo agregarles <code>@Tag("integracion")</code>?</b></summary>

Porque el nombre decide **qué plugin** las ejecuta y **en qué fase**. Surefire (fase `test`) toma `*Test`/`*Tests`; Failsafe (fases `integration-test` + `verify`) toma `*IT`. Con solo la etiqueta, Surefire las excluiría, pero **nadie** las correría. Con el nombre, `./mvnw test` corre las 104 unitarias sin Oracle y `./mvnw verify` agrega las 20 de integración. La etiqueta queda como doble seguro por si alguien nombra mal una IT nueva.
</details>

<details>
<summary><b>2. <code>FlujoVentaIT</code> usa <code>RANDOM_PORT</code> y <code>RestTestClient</code>. ¿Qué prueba que una prueba con <code>MockMvc</code> no prueba, y qué precio paga?</b></summary>

Pasa por Tomcat y la red de verdad: filtros de Spring Security con un JWT **firmado por el propio backend** (login real de los tres roles), serialización JSON, controllers, services, la caché y Oracle, todo junto. El precio: necesita Oracle, es más lenta (6.9 s esa sola prueba) y **no puede usar `@Transactional`** para limpiar, porque el servidor atiende en otro hilo con su propia transacción. Por eso borra lo que creó en `@AfterEach`, hijos antes que padres.
</details>

<details>
<summary><b>3. La cobertura de líneas es 85.8 %. ¿Está bien probado el sistema? ¿Para qué sirve el umbral del 80 %?</b></summary>

Cobertura dice qué **se ejecutó**, no qué **se verificó**: una línea puede correr sin que ninguna aserción revise su resultado. Además, las ramas están en 60.3 % y `seguridad.auth.service` en 0 % de ramas. El umbral no certifica calidad: impide que la cobertura **baje sin que nadie lo note**. Que funcione lo demuestra `-Djacoco.lineas.minimo=0.90`: todas las pruebas pasan y aun así `BUILD FAILURE` con `lines covered ratio is 0.85, but expected minimum is 0.90`.
</details>

<details>
<summary><b>4. Agregaste <code>@ExceptionHandler(Exception.class)</code>. ¿Qué dos casos tienes que tratar para que no se conviertan en 500, y qué ve el cliente en un 500 de verdad?</b></summary>

(1) Las excepciones de Spring MVC que **ya saben su código** (implementan `ErrorResponse`, como el 406 de `Accept: application/xml`): se respeta ese código. (2) `AccessDeniedException` lanzado dentro de un controller o service: tiene su propio handler que responde 403 `No tienes permiso para esta operación`. En un 500 de verdad (un bug nuestro), el cliente solo ve `Error interno del servidor` más el código de traza; el *stack trace* y el `ORA-12345` van **solo al log**. Antes, el `/error` de Spring Boot podía devolver el *stack trace* en desarrollo.
</details>

<details>
<summary><b>5. Detienes el backend de la pila de producción. ¿Qué responde <code>/api/v1/productos</code>, qué muestra la SPA y qué hace <code>smoke.sh</code>?</b></summary>

nginx ya no devuelve su página HTML 502/504: el `error_page 502 503 504 = @api_no_disponible` responde en milisegundos (0.0079 s en la rama) un **503 JSON** con el formato de siempre, `Retry-After: 30` y `Cache-Control: no-store`. La SPA muestra `El servidor no está disponible en este momento. Intenta de nuevo en unos minutos.` (y lo mismo si un 502/503/504 llegara sin JSON, gracias a `mensajeDeError`). `smoke.sh` da `5 OK, 7 con falla` (la SPA sigue servida, la API no) y sale con **código 1**, que un pipeline puede usar para alertar o revertir.
</details>

## 🏠 Actividad autónoma (1.5 h)

**Demuestra que tu Sistema de Ventas es estable, con evidencia que cualquiera pueda repetir.**

Entrega en tu repositorio, en `deploy/EVIDENCIAS-semana-14.md`:

- [ ] **Pirámide:** una tabla con **tus** números: unitarias (`./mvnw test`), integración (`./mvnw verify`), frontend (`ng test`), E2E (`npm run e2e`) y humo (`./smoke.sh`), con el tiempo de cada uno. Demuestra que `./mvnw test` pasa **con Oracle detenido**.
- [ ] **Cobertura:** captura del `index.html` de JaCoCo, tus porcentajes de líneas y ramas, la salida de `-Djacoco.lineas.minimo=0.90` con `BUILD FAILURE` y un párrafo sobre la clase que más baja tu cobertura y por qué.
- [ ] **Bug bash propio:** recorre tu SPA "como usuario despistado" (URLs a mano, doble clic, Content-Type equivocado, backend apagado, solo teclado) y documenta **al menos dos** problemas que encuentres: síntoma (salida real), causa y corrección. Si no encuentras ninguno, documenta dos casos que **probaste** y por qué ya estaban bien.
- [ ] **Accesibilidad:** la salida de axe-core **antes** y **después** de tus arreglos (aunque sea de una sola pantalla) y la prueba con teclado de "Saltar al contenido".
- [ ] **Humo:** la salida de `./smoke.sh` con la pila sana (`echo $?` → 0) y con el backend detenido (`echo $?` → 1), y el `curl -i` del 503 JSON.
- [ ] **CI:** el enlace a la ejecución de tu workflow en GitHub (pestaña Actions) con los dos jobs. Si falla, documenta el error y cómo lo corregiste: recuerda que la rama **no** pudo probarlo en GitHub.
- [ ] **CHANGELOG:** tu `CHANGELOG.md` con las 14 semanas.

## 🏁 Cierre

**Ya sé hacer…**

- [ ] Explicar la pirámide de pruebas y elegir en qué piso va cada prueba.
- [ ] Separar pruebas unitarias e integración con Surefire, Failsafe, convenciones de nombre y `@Tag`.
- [ ] Escribir pruebas de integración por HTTP real con `RANDOM_PORT` y `RestTestClient`, con login real y limpieza en `@AfterEach`.
- [ ] Garantizar un formato de error uniforme (400–415, 500 y 503) y probarlo con `containsOnlyKeys`.
- [ ] Medir la cobertura con JaCoCo, leerla con honestidad y fijar un umbral que haga fallar el build.
- [ ] Escribir pruebas E2E con Playwright y localizadores robustos, y revisar la accesibilidad con axe-core.
- [ ] Hacer accesible una SPA: regiones, un `h1` por pantalla, "Saltar al contenido", foco al cambiar de ruta y nombres accesibles.
- [ ] Escribir una prueba de humo que sale con código 0 o 1, y un CI en GitHub Actions con Oracle como *service container*.
- [ ] Buscar bugs a propósito, documentarlos (síntoma → diagnóstico → corrección) y llevar un `CHANGELOG`.

**Guarda tu avance:**

```bash
git status                       # no deben aparecer test-results/ ni playwright-report/
git add .github CHANGELOG.md deploy sales-backend sales-frontend
git commit -m "Semana 14: pruebas de integración, E2E, cobertura, humo, CI y estabilización"
git push
```

Compara tu trabajo con la solución: `git fetch origin && git diff origin/semana-14 -- sales-backend/src sales-frontend/src sales-frontend/e2e deploy .github`.

**La próxima semana:** **Evaluación U3: demostración del Proyecto Integrador**. Vas a presentar el Proyecto Integrador funcionando de punta a punta. Esta semana dejaste lista la mitad de tu sustentación: llega con la pila levantando en un solo comando, todas las pruebas en verde y tu `EVIDENCIAS-semana-14.md` terminado.
