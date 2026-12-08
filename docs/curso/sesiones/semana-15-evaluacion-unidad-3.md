# Semana 15 · Evaluación U3: demostración del Proyecto Integrador

<!-- gen:encabezado -->
| Unidad | Semana | Fecha | Rama de inicio | Rama de llegada | Tiempo total |
|---|:---:|---|---|---|---|
| 3. Proyecto Integrador Full-Stack | 15 de 16 | 21-06-2027 | [`semana-14`](https://github.com/upeu271/271-LP2-corp-sales/tree/semana-14) | [`semana-15`](https://github.com/upeu271/271-LP2-corp-sales/tree/semana-15) | 4 h (2 h teoría + 2 h práctica) + 1.5 h autónomas |
<!-- /gen:encabezado -->

<!-- gen:meditacion -->
## 🙏 Meditación (3–5 min) · Solícito en su trabajo

> **Proverbios 22:29 (RVR1960).** «¿Has visto hombre solícito en su trabajo? Delante de los reyes estará; no estará delante de los de baja condición.»

El proverbio observa algo que se repite en la historia: la persona diligente y competente en su oficio termina siendo reconocida. José, Daniel y Nehemías sirvieron con excelencia en contextos difíciles, y su trabajo abrió puertas.

Hoy presentas el Proyecto Integrador: una aplicación Full-Stack completa, construida semana a semana. Es el momento de mostrar no solo que funciona, sino que está bien hecha: segura, probada, optimizada y explicada con claridad. La excelencia no es arrogancia; es respeto por el usuario, por el equipo y por quien te enseñó.

En la visión adventista de la educación, el trabajo bien hecho es una forma de adoración. No trabajas solo para una nota ni para impresionar a alguien importante, sino porque el talento recibido merece tu mejor esfuerzo. El reconocimiento, si llega, es una consecuencia, no la meta.

**Para dialogar:** ¿Qué diferencia hay entre buscar la excelencia y buscar la aprobación de los demás?

**Para esta semana:** Ensaya la demostración completa con tu equipo y cronométrala, incluido un plan B si algo falla en vivo.

<sub>Esta meditación forma parte de las [16 meditaciones del curso](../meditaciones.md).</sub>
<!-- /gen:meditacion -->

## 🎯 Objetivo de la evaluación

Hoy no aprendes algo nuevo: **demuestras que tu Sistema de Ventas está listo para producción**. En las semanas 13 y 14 le pusiste caché con Redis, un perfil `prod`, imágenes Docker, nginx, `deploy/compose.yml`, pruebas de integración, cobertura, E2E con Playwright, una prueba de humo y un pipeline de CI. Hoy usas todo eso para entregar una **mejora de producción con calidad comprobada**: una caché nueva para el catálogo de productos que **nunca** muestra un stock viejo, medida antes y después, vigilada desde el despliegue y protegida por pruebas en cada nivel.

Al terminar debes poder demostrar, con tu pila corriendo y tu propio código, que sabes:

- Cachear una lectura con `@Cacheable` y, sobre todo, **invalidarla en cada escritura** que la vuelve vieja, incluidas las que llegan desde otro módulo (`ventas`) o desde otra entidad (`Categoria`).
- **Medir** una optimización (consultas a Oracle, aciertos y fallos de la caché, peticiones por segundo) y decidir con números si vale la pena.
- Ajustar la configuración de **producción** sin abrir la seguridad: qué se expone, a quién y por dónde.
- Extender la **prueba de humo** del despliegue para que detecte el error que más daño hace con una caché: el dato viejo.
- Escribir pruebas que **fallan sin tu cambio**: unitaria sin Redis, integración por HTTP real (`*IT`) y E2E en el navegador.
- Llevar tu cambio por un **pull request con el CI en verde** y documentarlo con evidencias reales.

> [!IMPORTANT]
> Esta evaluación es el **Producto de la Unidad 3** y vale **30 %** de la nota final. El otro **10 %** de la unidad es la **evaluación final individual teórico-práctica** de la [semana 16](semana-16-evaluacion-final.md); según el sílabo, la Unidad 3 no tiene evaluación de sesiones. En total, la Unidad 3 pesa **40 %** del curso (ver [Evaluación en el README](../../../README.md#evaluación)). La nota mínima aprobatoria es **13**. Si hoy no alcanzas a sustentar, lo haces en la [semana 16](semana-16-evaluacion-final.md) con esta misma guía.

## 🔁 Repaso integrador

Antes de escribir una línea de código, explícale a tu compañero (2 minutos cada uno) qué pasó **pieza por pieza** en este registro real de la pila de producción de la semana 13. Tres `GET` de categorías, dos reportes y una venta:

```text
GET /api/v1/categorias -> 200 0.038619s
GET /api/v1/categorias -> 200 0.006845s
GET /api/v1/categorias -> 200 0.004397s
GET /api/v1/ventas/reporte?desde=2026-12-07&hasta=2026-12-07 -> 200 0.030277s
GET /api/v1/ventas/reporte?desde=2026-12-07&hasta=2026-12-07 -> 200 0.013006s
$ docker compose exec redis redis-cli --scan --pattern "sales::*"
sales::categorias::SimpleKey []
sales::reporte-ventas::SimpleKey [2026-12-07, 2026-12-07]
POST /api/v1/ventas (supervisor) -> 201
$ docker compose exec redis redis-cli --scan --pattern "sales::*"
sales::categorias::SimpleKey []
```

¿Por qué el primer `GET` tarda 38 ms y los otros dos menos de 7? ¿Cuántas veces aparece `Listando categorías - consulta real a la base` en `docker compose logs backend`? ¿Quién borró la clave del reporte y **en qué momento exacto** (antes o después del `COMMIT` de la venta)? ¿Por qué la clave de categorías **no** se borró con la venta?

Si puedes nombrar nginx como proxy de `/api`, el proxy de caché de Spring, `@Cacheable`, `@CacheEvict(allEntries = true)` en `VentaServiceImpl.crear`, `transactionAware()` de `CacheConfig`, el prefijo `sales::` y el TTL por caché de `VentaCacheConfig`, estás listo. Si no, abre la explicación interactiva de esta semana y recorre la U3 completa.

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
| Repaso integrador | Repaso en parejas y autochequeo de la explicación interactiva. |
| Verificación del producto | El docente revisa tu [checklist previo](#-checklist-previo): pila de producción **healthy**, `./smoke.sh` con `14 OK`, `./mvnw verify`, `npx ng test` y `npm run e2e` en verde. |
| Evaluación teórico-práctica | Resuelves el [caso práctico](#-caso-práctico-catálogo-rápido-sin-stock-viejo) en tu rama. |
| Sustentaciones | Pasas por turnos (7 min): demo de la pila, explicación del caso y preguntas. Mientras esperas, sigues avanzando. Último `git push`: al terminar este bloque. |
| Retroalimentación y cierre | Resultados generales y errores frecuentes. |

## 📚 Alcance evaluado: optimización, producción y calidad

Todo lo que se evalúa ya existe en la rama `semana-14` (y en `semana-15`, que es la misma más `EVALUACION-U3.md`). Lo construiste tú en estas semanas:

| Semana | Lo que aporta al producto | Lo que se evalúa hoy |
|:---:|---|---|
| 13 | Caché con Redis (`CacheConfig`, `CategoriaCacheConfig`, `VentaCacheConfig`), JSON del tipo exacto, TTL por caché, `transactionAware`, `CacheErrorHandler`; perfil `prod`; Dockerfile multi-etapa del backend y del frontend; nginx como proxy de `/api`; `deploy/compose.yml`; bundle inicial de 503 a 344 kB | Una caché nueva con invalidación correcta, medida antes y después; configuración de producción y despliegue en un comando |
| 14 | `*Test` (Surefire, sin Oracle) y `*IT` (Failsafe, con Oracle), `FlujoVentaIT` y `ErroresHttpIT` con `RestTestClient`, JaCoCo con umbral 80 % / 55 %, 415 y 500 uniformes, E2E con Playwright y axe-core, `idValidoGuard`, 503 JSON de nginx, `deploy/smoke.sh`, CI en GitHub Actions | Una `*IT` y un E2E nuevos que fallan sin el cambio; la prueba de humo ampliada; el pipeline en verde |

Tu punto de partida, medido en la rama `semana-14`:

| Suite | Comando | Resultado |
|---|---|---|
| Unitarias del backend | `./mvnw test` | `Tests run: 104, Failures: 0, Errors: 0, Skipped: 0` (sin Oracle) |
| Integración y cobertura | `./mvnw verify` | `Tests run: 20` en 8 clases `*IT`, `All coverage checks have been met`, `BUILD SUCCESS` (líneas 85.8 %, ramas 60.3 %) |
| Unitarias de la SPA | `npx ng test --watch=false` | 126 pruebas en 24 archivos |
| E2E | `E2E_BASE_URL=http://localhost:8088 npm run e2e` | `14 passed` |
| Prueba de humo | `cd deploy && ./smoke.sh` | `Resultado: 14 OK, 0 con falla` y código de salida 0 |

### Diagrama del despliegue y de la calidad

La pila de producción (arriba) y las redes de seguridad que la vigilan (abajo). Solo el puerto 8088 está publicado; el backend, Oracle y Redis viven en la red interna de Compose.

```mermaid
flowchart LR
    subgraph pila["deploy/compose.yml · proyecto sales-prod"]
        direction LR
        N["frontend · nginx:1.27-alpine<br/>SPA + proxy /api · 8088"]
        B["backend · Spring Boot<br/>perfil prod · usuario sales"]
        O[("oracle<br/>gvenzl/oracle-free:23-slim")]
        R[("redis:7.4-alpine<br/>64 MB · allkeys-lru")]
        S["secrets<br/>jwt-private.pem · jwt-public.pem"]
        N -->|"/api/ → http://backend:8080"| B
        B -->|"JDBC · Hikari sales-pool"| O
        B -->|"caché sales::*"| R
        S -.->|"/run/secrets"| B
    end
    U["Navegador"] -->|"http://localhost:8088"| N
    subgraph calidad["Redes de seguridad"]
        direction TB
        T["*Test · Surefire<br/>./mvnw test"]
        I["*IT · Failsafe + JaCoCo<br/>./mvnw verify"]
        E["E2E · Playwright + axe<br/>npm run e2e"]
        SM["deploy/smoke.sh<br/>después de cada despliegue"]
        CI["GitHub Actions · CI<br/>en cada pull request"]
    end
    CI --> T
    CI --> I
    E -->|"Chrome"| N
    SM -->|"curl + docker compose exec"| N
    SM -.->|"readiness · redis-cli"| B
```

El orden de arranque lo deciden los *healthchecks*: `oracle` y `redis` *healthy* → `backend` (listo cuando `/actuator/health/readiness` responde, es decir, la app arrancó y Oracle contesta; Redis **no** está en ese grupo) → `frontend`.

### Diagrama de clases del alcance de la U3

Las piezas de caché, errores y pruebas que vas a tocar o imitar hoy. Los controladores, DTO y mappers se omiten; están en los [diagramas globales](../diagramas.md#3-diagrama-de-clases--backend).

```mermaid
classDiagram
    direction LR
    namespace raiz {
        class CacheConfig {
            <<Configuration EnableCaching>>
            +reglasComunesDeCache() RedisCacheManagerBuilderCustomizer
            +errorHandler() CacheErrorHandler
        }
    }
    namespace catalogo {
        class CategoriaCacheConfig {
            <<Configuration>>
            +cachesDeCategoria(Duration ttlLista, Duration ttlPorId) RedisCacheManagerBuilderCustomizer
            ~json(JsonMapper m, JavaType t, Duration ttl)$ RedisCacheConfiguration
        }
        class CategoriaServiceImpl {
            <<Service>>
            +listar() List~CategoriaResponse~
            +obtener(Long id) CategoriaResponse
            +crear(CategoriaRequest r) CategoriaResponse
            +actualizar(Long id, CategoriaRequest r) CategoriaResponse
            +eliminar(Long id) void
        }
        class ProductoServiceImpl {
            <<Service>>
            +buscar(String q, Long categoriaId, Pageable p) PaginaResponse
            +obtener(Long id) ProductoResponse
            +listarStockBajo(int umbral) List~ProductoResponse~
            +descontarStock(Long id, Integer cantidad) void
            +reponerStock(Long id, Integer cantidad) void
        }
    }
    namespace ventas {
        class VentaCacheConfig {
            <<Configuration>>
            +cacheDelReporte(Duration ttl) RedisCacheManagerBuilderCustomizer
        }
        class VentaServiceImpl {
            <<Service>>
            +crear(VentaRequest r, String vendedor) VentaResponse
            +anular(Long id) VentaResponse
            +reporte(LocalDate desde, LocalDate hasta) VentaReporte
        }
    }
    namespace exception {
        class GlobalExceptionHandler {
            <<RestControllerAdvice>>
            +handleMediaType() 415
            +handleAccessDenied() 403
            +handleInesperado() 500 con traza
        }
    }
    namespace pruebas {
        class CategoriaCacheTest {
            <<SpringJUnitConfig>>
            ConcurrentMapCacheManager
        }
        class FlujoVentaIT {
            <<SpringBootTest RANDOM_PORT>>
            RestTestClient + JdbcTemplate
        }
        class ApiDePrueba {
            <<utilidad>>
            +login(RestTestClient c, String usuario)$ String
        }
    }
    class RedisCacheManager {
        <<Spring>>
        categorias · categoria · reporte-ventas
    }

    CacheConfig ..> RedisCacheManager : reglas comunes
    CategoriaCacheConfig ..> RedisCacheManager : 2 cachés
    VentaCacheConfig ..> RedisCacheManager : 1 caché
    CategoriaServiceImpl ..> RedisCacheManager : Cacheable y CacheEvict
    VentaServiceImpl ..> RedisCacheManager : reporte-ventas
    VentaServiceImpl --> ProductoServiceImpl : descontarStock y reponerStock
    CategoriaCacheTest ..> CategoriaServiceImpl : proxy con caché en memoria
    FlujoVentaIT ..> ApiDePrueba : login real
    FlujoVentaIT ..> GlobalExceptionHandler : 403 y 409 uniformes
```

Fíjate en la flecha `VentaServiceImpl --> ProductoServiceImpl`: el módulo `ventas` **cambia el stock** llamando a la API pública de `catalogo`. Esa es la puerta por la que hoy llegará la invalidación, sin que `ventas` sepa que existe una caché de productos.

### Diagrama de secuencia: una venta invalida la caché del producto (después del commit)

Es el flujo central del caso. El evict se **registra** cuando termina `descontarStock`, pero Redis solo lo **ejecuta** cuando la transacción de la venta hace `COMMIT` (`transactionAware()`). Si la venta termina en *rollback*, la caché no se toca, porque el dato tampoco cambió.

```mermaid
sequenceDiagram
    autonumber
    actor V as Vendedor (SPA)
    participant N as nginx
    participant VS as VentaServiceImpl
    participant PX as Proxy de caché
    participant PS as ProductoServiceImpl
    participant O as Oracle
    participant R as Redis

    Note over R: sales::producto::1 = {"stock":120,...}
    V->>N: POST /api/v1/ventas {"detalles":[{"productoId":1,"cantidad":2}]}
    N->>VS: crear(request, "vendedor")  (BEGIN)
    VS->>PX: descontarStock(1, 2)
    PX->>PS: descontarStock(1, 2)
    PS->>O: SELECT producto 1
    alt stock suficiente
        PS-->>PX: ok (stock 118 en memoria)
        PX->>PX: registra evict producto[1] y stock-bajo (afterCommit)
        VS->>O: INSERT VENTAS y DETALLE_VENTAS, UPDATE PRODUCTOS (COMMIT)
        PX->>R: DEL sales::producto::1 y sales::stock-bajo::*
        VS-->>V: 201 Venta N.º ...
        V->>N: GET /api/v1/productos/1
        N->>PX: obtener(1): fallo en Redis
        PX->>PS: consulta real a la base
        PS->>O: SELECT
        PX->>R: SET sales::producto::1 {"stock":118,...}
        PX-->>V: 200 stock 118
    else stock insuficiente
        PS-->>VS: StockInsuficienteException
        VS->>O: ROLLBACK
        Note over PX,R: no hay evict: la clave sigue y el stock tampoco cambió
        VS-->>V: 409 "Stock insuficiente para Agua mineral 625 ml: disponible 120, solicitado 999"
    end
```

<!-- gen:enlaces -->
> [!TIP]
> **Explicación interactiva de la semana 15:** [ábrela en GitHub Pages](https://upeu271.github.io/271-LP2-corp-sales/interactivo/semana-15/)
> o, si clonaste el repositorio, con doble clic en [`docs/interactivo/semana-15/index.html`](../../interactivo/semana-15/index.html).
<!-- /gen:enlaces -->

## 🧩 Caso práctico: catálogo rápido sin stock viejo

### Contexto

El minimarket abrió una segunda caja y la pantalla de productos se volvió la más usada del sistema: cada vez que una cajera elige un producto o el administrador lo revisa, el backend va a Oracle por `GET /api/v1/productos/{id}`, y cada pantalla de productos pide además `GET /api/v1/productos/stock-bajo`. La gerencia te pide:

1. Que esas dos lecturas salgan de **Redis**, como ya salen las categorías y el reporte.
2. Una condición innegociable: **ningún** cliente puede ver un **stock o un precio viejo** después de una venta, una anulación, una edición del producto o un cambio de nombre de su categoría.
3. Pruebas de que la mejora sirve (mediciones) y de que no rompe nada (pruebas automáticas, prueba de humo y CI), listas para que el equipo de operaciones las repita después de cada despliegue.

El trabajo principal está en `sales-backend` (caché e invalidación), en `deploy/` (producción y prueba de humo) y en `sales-frontend/e2e/` (E2E). **No hay endpoints nuevos ni pantallas nuevas.**

### Punto de partida

La rama `semana-15` es la `semana-14` sin cambios en el código, más el archivo `EVALUACION-U3.md`. Parte de ella:

```bash
git fetch origin
git switch -c evaluacion-u3-<tu-codigo> origin/semana-15

# Desarrollo
cd sales-backend
docker compose -f compose-dev.yml up -d          # sales-oracle (healthy) + sales-redis
./mvnw verify                                    # 104 unitarias + 20 de integración, JaCoCo en verde
./mvnw spring-boot:run                           # en otra terminal: queda en el 8080

cd ../sales-frontend
npm ci
npx ng test --watch=false                        # 126 pruebas en 24 archivos

# Producción (deja las imágenes construidas ANTES de la sesión: la primera vez tarda varios minutos)
cd ../deploy
cp .env.example .env && ./generar-claves.sh      # solo la primera vez
docker compose up -d --build --wait              # los cuatro contenedores healthy
./smoke.sh                                       # Resultado: 14 OK, 0 con falla
cd ../sales-frontend && E2E_BASE_URL=http://localhost:8088 npm run e2e   # 14 passed
```

> [!WARNING]
> Si alguna suite o la prueba de humo no están en verde **antes** de empezar, avisa al docente en el bloque de verificación. No empieces el caso sobre una base rota: no podrás distinguir tus errores de los que ya estaban. La primera construcción de las imágenes tardó **487.7 s** (backend) y **231.6 s** (frontend) en la máquina de referencia: hazla en casa.

### Datos de prueba

No necesitas scripts nuevos. Los datos son los de `db/02_producto_categoria.sql` y `db/05_seguridad.sql`:

| Id | Producto | Precio | Categoría (id) |
|:---:|---|---:|---|
| 1 | Agua mineral 625 ml | 1.50 | Bebidas (1) |
| 2 | Gaseosa 1.5 L | 6.90 | Bebidas (1) |
| 3 | Arroz extra 5 kg | 22.50 | Abarrotes (2) |

Categorías: 1 Bebidas, 2 Abarrotes (`Arroz, azúcar, aceite y menestras`), 3 Limpieza, 4 Lácteos. Usuarios: `admin/admin123`, `supervisor/super123`, `vendedor/vende123`. El **stock** depende de cuántas ventas tenga tu base (las E2E y la prueba de humo dejan ventas ANULADAS como historial): por eso los criterios comparan **antes y después**, nunca un número fijo.

### Requisitos

Cada requisito tiene un código (R1…R10) que usarás en tus commits, en el README y en las evidencias.

**Caché e invalidación** (módulo `catalogo`, sin dependencias nuevas)

- **R1. Cachés de lectura del producto.** En `ProductoServiceImpl`:
  - `obtener(id)` con `@Cacheable` en la caché **`producto`** (clave = `id`). Un 404 no se guarda (la excepción corta antes).
  - `listarStockBajo(umbral)` con `@Cacheable` en la caché **`stock-bajo`** (clave = `umbral`).
  - Cada método deja un log `INFO` cuando va a la base, con el mismo estilo de categorías: `Obteniendo producto id={} - consulta real a la base` y `Listando stock bajo umbral={} - consulta real a la base`.
  - `buscar(...)` (la lista paginada) **no** se cachea. Lo justificas en el README (ver R4).
  - Un `ProductoCacheConfig` en `catalogo/producto/service/` declara las dos cachés con su `RedisCacheManagerBuilderCustomizer`, prefijo `sales::`, sin `null`, JSON del **tipo exacto** (`ProductoResponse` y `List<ProductoResponse>`) y TTL configurable: `sales.cache.ttl.producto` (10 min) y `sales.cache.ttl.stock-bajo` (1 min) en `application.yml`. Recuerda que `CacheConfig` tiene `disableCreateOnMissingCache()`: una caché sin declarar es un error.
- **R2. Invalidación correcta.** Toda escritura que cambia lo que devuelven esas lecturas las invalida, **dentro del módulo dueño del dato**:
  - `crear` → vacía `stock-bajo`.
  - `actualizar(id, ...)` y `eliminar(id)` → quitan `producto[id]` y vacían `stock-bajo`.
  - `descontarStock(id, ...)` y `reponerStock(id, ...)` (los llama `ventas` al registrar y anular) → quitan `producto[id]` y vacían `stock-bajo`. `VentaServiceImpl` **no** se modifica.
  - `CategoriaServiceImpl.actualizar` → además de lo que ya hace, vacía `producto` y `stock-bajo`, porque cada `ProductoResponse` lleva **el nombre de su categoría**.
  - Una venta que termina en 409 **no** invalida nada (gracias a `transactionAware()`); lo compruebas en CA-04.
- **R3. Pruebas de la caché sin Redis.** `./mvnw test` sigue corriendo sin Redis ni Oracle:
  - `ProductoCacheTest` (al estilo de `CategoriaCacheTest`, con `ConcurrentMapCacheManager`): `obtener` dos veces → un solo `findById`; `listarStockBajo(10)` dos veces → una sola consulta; tras `descontarStock` y tras `actualizar`, la siguiente lectura vuelve al repositorio; `buscar` no se cachea.
  - `ProductoCacheSerializacionTest` (al estilo de `CategoriaCacheSerializacionTest`): un `ProductoResponse` con precio `22.50` y su `categoria` ida y vuelta por el serializador de `ProductoCacheConfig` sin perder el tipo ni los decimales.
  - `CategoriaCacheTest` +1 caso: actualizar una categoría vacía la caché `producto`.
  - `ModularityTests` en verde.

**Medición**

- **R4. Antes y después, con números.** Con el mismo jar en desarrollo (`--spring.cache.type=none` frente a Redis), mide para `GET /api/v1/productos/1` y `GET /api/v1/productos/stock-bajo?umbral=50`:
  - Sentencias SQL (líneas `Hibernate:` del log con `show-sql: true`) y líneas `consulta real a la base` en 10 peticiones seguidas.
  - Carga con `ab -n 2000 -c 20` (o `hey`/`oha`): peticiones por segundo, p50, p95, p99 y `Failed requests`.
  - En la pila de producción, tras correr la prueba de humo y las E2E: aciertos y fallos de `cache.gets` para `producto` y `stock-bajo` (ver R5).
  - Una conclusión **honesta** en el README: ¿vale la pena cachear `stock-bajo` si cada venta la invalida? ¿Por qué no cacheaste `buscar`? Si un número no mejora, dilo y explica por qué.

**Producción**

- **R5. Configuración de producción.** Sin abrir nada al público:
  - `application-prod.yml`: expón `metrics` además de `health,info`. Sigue protegido por la regla `/actuator/**` → `hasRole("ADMIN")` de `SecurityConfig` y **no** es accesible desde fuera: nginx solo reenvía `/api/`.
  - `deploy/compose.yml`: las variables `SALES_CACHE_TTL_PRODUCTO` y `SALES_CACHE_TTL_STOCKBAJO` con sus valores por defecto (`10m` y `1m`), igual que la que ya existe para categorías.
  - La pila se levanta con **un solo comando** (`docker compose up -d --build --wait`) y con **Redis detenido** la API sigue respondiendo (`CacheErrorHandler`): lo demuestras en CA-12.
- **R6. Prueba de humo ampliada.** En `deploy/smoke.sh`, sin agregar dependencias (solo `bash`, `curl`, `grep`, `sed` y `docker compose`):
  - En `[6]`, entre la venta y la anulación, un control nuevo: el stock del producto **bajó exactamente 1** tras la venta. Con el stock leído **antes** de la venta (que deja el producto en la caché), este control falla si la venta no invalidó la caché.
  - Una sección `[7] Caché de productos` (solo si hay `docker compose`): tras un `GET /api/v1/productos/{id}`, la clave `sales::producto::{id}` existe en Redis con un TTL positivo (`docker compose exec -T redis redis-cli TTL ...`), y `cache.gets` con `name:producto` y `result:hit` es mayor que 0 (consultado **dentro** de la red con `docker compose exec -T backend wget -qO- --header "Authorization: Bearer ..."` y un login de ADMIN configurable con `SMOKE_ADMIN` y `SMOKE_CLAVE_ADMIN`).
  - Sigue saliendo con código 0 si todo pasa y 1 si algo falla.

**Calidad**

- **R7. Prueba de integración.** `integracion/ProductoCacheIT` (`@Tag("integracion")`, `RANDOM_PORT`, `RestTestClient`, `ApiDePrueba`), con limpieza en `@AfterEach` como `FlujoVentaIT`:
  - **Stock:** ADMIN crea un producto con stock 8 → se lee su detalle y el stock bajo con umbral 10 (quedan en caché) → VENDEDOR vende 3 → el detalle dice 5 y el stock bajo también.
  - **Categoría:** se lee un producto → ADMIN renombra su categoría → el detalle del producto trae el nombre nuevo. El `@AfterEach` devuelve el nombre original.
  - Las dos pruebas **fallan** si quitas el `@CacheEvict` correspondiente (lo demuestras en tus evidencias). `./mvnw verify` en verde, sin bajar los umbrales de JaCoCo.
- **R8. Prueba E2E.** `sales-frontend/e2e/catalogo-cache.spec.ts`, reutilizando `iniciarSesion`, `Api` y `urlApi` de `e2e/utilidades.ts` (agrega a `Api` lo que te falte: leer un producto, actualizarlo y registrar una venta):
  - **Precio:** el ADMIN abre `/catalogo/productos/3/editar`, cambia el precio, guarda, vuelve a abrir el formulario y ve el precio nuevo. El `afterEach` devuelve el precio original por la API.
  - **Stock:** el ADMIN abre el formulario del producto 1 (el detalle queda en caché), una venta de 2 unidades se registra **por la API**, el ADMIN recarga la página y el campo Stock muestra 2 menos. El `afterEach` anula la venta.
  - Selectores por rol y etiqueta (`getByLabel('Precio')`, `getByRole('button', { name: 'Guardar' })`), sin `waitForTimeout`. `npm run e2e` en verde **dos veces seguidas** contra la pila de producción.
- **R9. Pipeline.** Abre un *pull request* de `evaluacion-u3-<tu-codigo>` hacia la rama principal de **tu** repositorio. El *workflow* `CI` (jobs `Backend (Spring Boot + Oracle)` y `Frontend (Angular)`) termina en verde. Descarga el artefacto `backend-reportes` y cita la cobertura total de líneas y ramas de JaCoCo.
- **R10. Documentación y evidencias.** Sección "Caché de productos (evaluación U3)" en `sales-backend/README.md` (cachés, claves, TTL, qué invalida cada escritura y por qué no se cachea `buscar`), la sección `[7]` en la ayuda de `deploy/smoke.sh`, una entrada en `CHANGELOG.md` y el archivo de evidencias según [Entregables](#-entregables).

> [!TIP]
> **Orden sugerido para los 90 minutos:** R1–R2 (25 min, compruébalos con `curl` y `redis-cli` antes de seguir) → R3 (15 min) → R7 (15 min) → R5–R6 (15 min, con la pila reconstruida) → R8 (15 min) → R4, R9 y R10 (lo que quede y el bloque de sustentaciones). Si no te alcanza el tiempo, **una caché con invalidación correcta y su prueba que falla sin el evict** vale más que todos los requisitos a medias. Una caché rápida que muestra stock viejo es un defecto, no una optimización.

### Diagrama de clases esperado de la solución

Lo nuevo está marcado como `nuevo`; lo que cambia, como `cambia`. `VentaServiceImpl` y los controladores no cambian.

```mermaid
classDiagram
    direction LR
    namespace catalogo_producto {
        class ProductoServiceImpl {
            <<Service cambia>>
            ~CACHE_POR_ID$ String = producto
            ~CACHE_STOCK_BAJO$ String = stock-bajo
            +obtener(Long id) ProductoResponse
            +listarStockBajo(int umbral) List~ProductoResponse~
            +crear(ProductoRequest r) ProductoResponse
            +actualizar(Long id, ProductoRequest r) ProductoResponse
            +eliminar(Long id) void
            +descontarStock(Long id, Integer cantidad) void
            +reponerStock(Long id, Integer cantidad) void
        }
        class ProductoCacheConfig {
            <<Configuration nuevo>>
            +cachesDeProducto(Duration ttlProducto, Duration ttlStockBajo) RedisCacheManagerBuilderCustomizer
        }
    }
    namespace catalogo_categoria {
        class CategoriaServiceImpl {
            <<Service cambia>>
            +actualizar(Long id, CategoriaRequest r) CategoriaResponse
        }
    }
    namespace ventas {
        class VentaServiceImpl {
            <<Service sin cambios>>
            +crear(VentaRequest r, String vendedor) VentaResponse
            +anular(Long id) VentaResponse
        }
    }
    namespace pruebas {
        class ProductoCacheTest {
            <<nuevo>>
            ConcurrentMapCacheManager producto, stock-bajo
        }
        class ProductoCacheSerializacionTest {
            <<nuevo>>
        }
        class ProductoCacheIT {
            <<nuevo SpringBootTest>>
            +ventaActualizaDetalleYStockBajo() void
            +renombrarCategoriaActualizaProducto() void
        }
        class catalogo_cache_spec {
            <<nuevo Playwright>>
            precio y stock en el formulario
        }
        class smoke_sh {
            <<cambia>>
            control 6: el stock baja 1
            seccion 7: Redis y cache.gets
        }
    }
    class RedisCacheManager {
        <<Spring>>
        + producto · stock-bajo
    }

    ProductoCacheConfig ..> RedisCacheManager : declara 2 cachés
    ProductoServiceImpl ..> RedisCacheManager : Cacheable y CacheEvict
    CategoriaServiceImpl ..> RedisCacheManager : evict producto y stock-bajo
    VentaServiceImpl --> ProductoServiceImpl : descontarStock y reponerStock
    ProductoCacheTest ..> ProductoServiceImpl
    ProductoCacheSerializacionTest ..> ProductoCacheConfig
    ProductoCacheIT ..> VentaServiceImpl : POST /ventas
    ProductoCacheIT ..> CategoriaServiceImpl : PUT /categorias
    catalogo_cache_spec ..> ProductoServiceImpl : GET y PUT /productos/id
    smoke_sh ..> RedisCacheManager : redis-cli TTL
```

### Criterios de aceptación

Ejecútalos **en este orden**. CA-01 a CA-07 en desarrollo (backend en el 8080 con `sales-redis` arriba); CA-08 a CA-16 con la pila de producción en el 8088. Los `timestamp`, los tiempos y los stocks cambian; el resto debe coincidir.

> [!TIP]
> Guárdalos en tu archivo de evidencias a medida que los compruebas (ver [Entregables](#-entregables)). Para los `curl`, obtén los tokens una sola vez con el login (comandos al final de la tabla).

| # | Requisito | Dónde | Acción | Resultado esperado |
|---|:---:|---|---|---|
| CA-01 | R1 | dev | `GET /api/v1/productos/1` dos veces como `vendedor` | 200 las dos; **un solo** `Obteniendo producto id=1 - consulta real a la base` en el log; `redis-cli --scan --pattern 'sales::producto*'` → `sales::producto::1`, con `TTL` entre 1 y 600. |
| CA-02 | R1 | dev | `GET /api/v1/productos/stock-bajo?umbral=50` dos veces | Un solo `Listando stock bajo umbral=50 - consulta real a la base`; existe `sales::stock-bajo::50` con `TTL` entre 1 y 60. |
| CA-03 | R2 | dev | Con las dos claves en Redis: venta de 2 unidades del producto 1 como `vendedor` | 201; las claves `sales::producto::1` y `sales::stock-bajo::50` **desaparecen**; `GET /productos/1` → stock = antes − 2 y otra `consulta real` en el log. |
| CA-04 | R2 | dev | `GET /productos/1` (vuelve a la caché) y luego una venta de dos líneas: producto 1 × 1 y producto 3 × 999 | 409 `Stock insuficiente para Arroz extra 5 kg: disponible …, solicitado 999`; `sales::producto::1` **sigue** en Redis (el *rollback* no invalida) y su stock no cambió. |
| CA-05 | R2 | dev | `GET /productos/3`; `PUT /productos/3` como `admin` con precio `23.50`; `GET /productos/3` | El segundo `GET` devuelve `"precio":23.5`. Devuelve el precio a `22.50` al terminar. |
| CA-06 | R2 | dev | `GET /productos/3`; `PUT /categorias/2` con nombre `Abarrotes y menestras`; `GET /productos/3` | `"categoria":{"id":2,"nombre":"Abarrotes y menestras"}`. Devuelve el nombre `Abarrotes` al terminar. |
| CA-07 | R3, R7 | terminal | `./mvnw clean verify` | Más de 104 unitarias y más de 20 de integración, 0 fallos; `ModularityTests` pasa; `All coverage checks have been met`; `BUILD SUCCESS`. |
| CA-08 | R5 | `deploy/` | `docker compose up -d --build --wait` y `docker compose ps` | Los cuatro servicios `(healthy)`; solo `0.0.0.0:8088->80/tcp` publicado. |
| CA-09 | R5 | `deploy/` | `cache.gets` de `producto` desde dentro de la red, con y sin token de ADMIN | Con token: 200 y un JSON con `"name":"cache.gets"` y `measurements`. Sin token: 401. Desde fuera, `curl -s http://localhost:8088/actuator/metrics` devuelve el `index.html` de la SPA, **no** métricas. |
| CA-10 | R6 | `deploy/` | `./smoke.sh; echo $?` | `Resultado: 17 OK, 0 con falla` y `0`. |
| CA-11 | R6, R7 | rama de práctica | Comenta el `@CacheEvict` de `descontarStock`, reconstruye y repite `./smoke.sh` y `./mvnw verify -Dit.test=ProductoCacheIT` | El control nuevo de `[6]` dice `FALLA` y el script sale con `1`; `ProductoCacheIT` falla con el stock viejo. Vuelve a poner el evict. |
| CA-12 | R5 | `deploy/` | `docker compose stop redis`; `GET /api/v1/productos/1` por el 8088; `docker compose start redis` | 200 (más lento); en `docker compose logs backend`, el `WARN` `Caché 'producto' no disponible al leer 1: ... Se consulta la base.` El smoke marca `redis` y `[7]` con `FALLA`, pero `[3]` a `[6]` pasan. |
| CA-13 | R8 | terminal | `E2E_BASE_URL=http://localhost:8088 npm run e2e`, dos veces seguidas | `16 passed` las dos veces; el precio del producto 3 y el stock del producto 1 quedan como estaban. |
| CA-14 | R8 | rama de práctica | Cambia el evict de `actualizar` por `@CacheEvict(CACHE_POR_ID)` **sin** `key`, reconstruye y corre solo `catalogo-cache.spec.ts` | La prueba del precio falla: el formulario muestra el precio viejo. Explica por qué (ver [¿Te atascaste?](#-te-atascaste)). Vuelve a poner `key = "#id"`. |
| CA-15 | R4 | dev y `deploy/` | Tu script de medición y `cache.gets` tras CA-10 y CA-13 | Una tabla con SQL, `consulta real`, req/s y percentiles, sin y con caché, y los aciertos/fallos de producción. |
| CA-16 | R9 | GitHub | *Pull request* de tu rama | Los dos jobs de `CI` en verde; el artefacto `backend-reportes` con el `index.html` de JaCoCo. |

<details>
<summary><b>Comandos de los criterios con <code>curl</code>, <code>redis-cli</code> y <code>docker compose</code></b></summary>

```bash
API=http://localhost:8080          # CA-01 a CA-07; en producción: API=http://localhost:8088
login() {   # login <usuario> <contraseña>  -> imprime el accessToken
  curl -s -X POST $API/api/v1/auth/login -H 'Content-Type: application/json' \
    -d "{\"username\":\"$1\",\"password\":\"$2\"}" | jq -r .accessToken
}
TOKEN_V=$(login vendedor vende123)
TOKEN_A=$(login admin admin123)

# CA-01
curl -s $API/api/v1/productos/1 -H "Authorization: Bearer $TOKEN_V"
curl -s $API/api/v1/productos/1 -H "Authorization: Bearer $TOKEN_V"
docker exec sales-redis redis-cli --scan --pattern 'sales::producto*'
docker exec sales-redis redis-cli TTL 'sales::producto::1'

# CA-02
curl -s "$API/api/v1/productos/stock-bajo?umbral=50" -H "Authorization: Bearer $TOKEN_V"
docker exec sales-redis redis-cli TTL 'sales::stock-bajo::50'

# CA-03
curl -s -w '\nHTTP %{http_code}\n' -X POST $API/api/v1/ventas -H "Authorization: Bearer $TOKEN_V" \
  -H 'Content-Type: application/json' -d '{"detalles":[{"productoId":1,"cantidad":2}]}'
docker exec sales-redis redis-cli --scan --pattern 'sales::*'

# CA-04
curl -s $API/api/v1/productos/1 -H "Authorization: Bearer $TOKEN_V" > /dev/null
curl -s -w '\nHTTP %{http_code}\n' -X POST $API/api/v1/ventas -H "Authorization: Bearer $TOKEN_V" \
  -H 'Content-Type: application/json' \
  -d '{"detalles":[{"productoId":1,"cantidad":1},{"productoId":3,"cantidad":999}]}'
docker exec sales-redis redis-cli --scan --pattern 'sales::producto*'     # sales::producto::1 sigue

# CA-06 (y deshacerlo)
curl -s -X PUT $API/api/v1/categorias/2 -H "Authorization: Bearer $TOKEN_A" -H 'Content-Type: application/json' \
  -d '{"nombre":"Abarrotes y menestras","descripcion":"Arroz, azúcar, aceite y menestras"}'
curl -s $API/api/v1/productos/3 -H "Authorization: Bearer $TOKEN_V"
curl -s -X PUT $API/api/v1/categorias/2 -H "Authorization: Bearer $TOKEN_A" -H 'Content-Type: application/json' \
  -d '{"nombre":"Abarrotes","descripcion":"Arroz, azúcar, aceite y menestras"}'
```

En la pila de producción (desde `deploy/`, con `API=http://localhost:8088` y los tokens obtenidos de nuevo):

```bash
# CA-09: dentro de la red de compose (el backend no tiene puerto publicado)
docker compose exec -T backend wget -qO- --header "Authorization: Bearer $TOKEN_A" \
  'http://localhost:8080/actuator/metrics/cache.gets?tag=name:producto&tag=result:hit'
docker compose exec -T backend wget -qO- 'http://localhost:8080/actuator/metrics'; echo $?   # error 401 y salida 1
curl -s http://localhost:8088/actuator/metrics | grep -o '<title>.*</title>'                       # la SPA

# CA-12
docker compose stop redis
curl -s -o /dev/null -w '%{http_code} %{time_total}s\n' $API/api/v1/productos/1 -H "Authorization: Bearer $TOKEN_V"
docker compose logs backend | grep "no disponible"
docker compose start redis
```

En la semana 13, `cache.gets` respondió así para categorías (9 aciertos y 1 fallo en 10 `GET`); el tuyo tendrá la misma forma con `producto`:

```json
{"availableTags":[{"tag":"cache.manager","values":["cacheManager"]},{"tag":"cache","values":["categorias"]}],"description":"The number of times cache lookup methods have returned a cached (hit) or uncached (newly loaded or null) value (miss).","measurements":[{"statistic":"COUNT","value":9.0}],"name":"cache.gets"}
```

El filtro de la URL es `tag=name:...`, aunque la respuesta liste la etiqueta como `cache`. Con `tag=cache:producto` no encuentra nada.

</details>

> [!NOTE]
> Fíjate por qué la prueba de humo de la semana 14 **no** detectaba el error de CA-11: lee el stock antes de la venta y después de la **anulación**. Si ninguna de las dos operaciones invalida, lee dos veces el mismo valor cacheado y "pasa"; si solo falta el evict de `descontarStock`, la anulación limpia la clave y el número final vuelve a coincidir. Con lo mismo se explica que `FlujoVentaIT` tampoco lo detecte: su primer `GET` del producto ocurre **después** de la venta. Una prueba de caché tiene que **calentar** la caché antes de escribir.

## 📦 Entregables

Todo va en **tu repositorio**, en la rama `evaluacion-u3-<tu-codigo>`, con el último `git push` antes de que termine el bloque de sustentaciones, y un *pull request* abierto (R9).

- [ ] **Código**: `ProductoServiceImpl`, `ProductoCacheConfig`, `CategoriaServiceImpl`, `application.yml`, `application-prod.yml` y `deploy/compose.yml` (R1, R2, R5).
- [ ] **Pruebas** nuevas en verde: `ProductoCacheTest`, `ProductoCacheSerializacionTest`, el caso nuevo de `CategoriaCacheTest`, `ProductoCacheIT` y `e2e/catalogo-cache.spec.ts` (R3, R7, R8).
- [ ] **Prueba de humo** ampliada: `deploy/smoke.sh` con el control nuevo de `[6]` y la sección `[7]` (R6).
- [ ] **Script de medición** en `sales-backend/scripts/medir-cache.sh` (o el nombre que elijas, citado en el README) que cualquiera pueda repetir (R4).
- [ ] **Commits pequeños y descriptivos**, al menos uno por grupo de requisitos, con el código del requisito. Ejemplo: `R2: invalida producto y stock-bajo al descontar y reponer stock`. Un único commit al final con todo **no** cuenta como evidencia de proceso.
- [ ] **README y CHANGELOG** según R10.
- [ ] **Evidencias** en `EVIDENCIAS-evaluacion-u3.md` (raíz del repositorio):
  - Resumen de `./mvnw verify` (`Tests run` de Surefire y de Failsafe, `All coverage checks have been met`, `BUILD SUCCESS`) y la cobertura total de líneas y ramas.
  - Salida real de CA-01, CA-03, CA-04, CA-06 y CA-09.
  - La tabla de mediciones de R4 (CA-15) con tu conclusión.
  - Salida completa de `./smoke.sh` en verde (CA-10) y de la versión que falla sin el evict (CA-11).
  - Salida de `npm run e2e` (CA-13) y de la prueba que falla en CA-14.
  - Captura de los *checks* del *pull request* y enlace a la ejecución de GitHub Actions (CA-16).
  - Si algo no funciona, **dilo**: qué falla, qué intentaste y qué harías. Vale más que esconderlo.

## 📊 Rúbrica

Cada criterio se califica en un nivel (A = 20, B = 15, C = 10, D = 5 puntos; 0 si no se presenta). La nota es la suma de `peso / 100 × puntos del nivel`, sobre 20. La columna **Máx.** muestra cuánto aporta cada criterio si alcanzas el nivel A.

| Criterio | Peso | Máx. | A · 20 | B · 15 | C · 10 | D · 5 |
|---|---:|---:|---|---|---|---|
| 1. Caché e invalidación correcta (R1, R2) | 20 | 4.0 | Dos cachés declaradas en su módulo con JSON del tipo exacto y TTL configurable. Todas las escrituras invalidan lo que corresponde, incluida la categoría; el 409 no invalida. Pasan CA-01 a CA-06. | Funciona, pero falta invalidar en un caso secundario (crear, eliminar o la categoría). | Falta el evict de `descontarStock` o `reponerStock` (hay stock viejo visible), o la caché se declaró fuera de su módulo. | Solo anotaciones sin declarar la caché, o la API falla con la caché activa. |
| 2. Medición y decisión (R4) | 10 | 2.0 | Script repetible; SQL, `consulta real`, req/s y percentiles con y sin caché; aciertos y fallos en producción; conclusión honesta sobre `stock-bajo` y `buscar`. | Mediciones correctas, pero sin carga concurrente o sin los datos de producción. | Un solo número (por ejemplo, el tiempo de una petición) sin interpretación. | Afirma que "es más rápido" sin medir. |
| 3. Producción y prueba de humo (R5, R6) | 15 | 3.0 | `metrics` expuesto solo a ADMIN y solo en la red interna; TTL por variable de entorno; pila en un comando; Redis caído no tumba la API. Smoke con `17 OK` que falla sin el evict. Pasan CA-08 a CA-12. | Funciona, pero falta una variable de entorno o el control de `[7]` con `cache.gets`. | El smoke no detecta el stock viejo, o se publicó el puerto del backend o Actuator al público. | La pila no arranca o el smoke está en rojo. |
| 4. Pruebas del backend (R3, R7) | 15 | 3.0 | `ProductoCacheTest`, la serialización, el caso de categoría y `ProductoCacheIT` con sus dos escenarios; la IT calienta la caché antes de escribir y falla sin el evict; JaCoCo sin bajar el umbral. Pasa CA-07. | Falta una de las pruebas pedidas o la IT no se demostró fallando. | Pruebas que pasan con o sin el cambio (no calientan la caché), o se bajó el umbral. | Sin pruebas nuevas o `./mvnw verify` en rojo. |
| 5. Prueba E2E (R8) | 10 | 2.0 | Dos escenarios con datos por API y acciones por la pantalla, selectores accesibles, limpieza en `afterEach`; verde dos veces seguidas; falla sin el `key`. Pasan CA-13 y CA-14. | Un escenario completo o los dos sin la demostración de CA-14. | Usa `waitForTimeout`, selectores CSS o deja la base cambiada. | No corre o rompe las 14 E2E anteriores. |
| 6. Pipeline, documentación y evidencias (R9, R10) | 10 | 2.0 | *Pull request* con el CI en verde y cobertura citada; README, CHANGELOG y evidencias completas con salidas reales; commits por requisito. | Falta una parte de las evidencias o el CI tiene un job en rojo que explica. | Evidencias sin salidas reales o un solo commit. | Sin README ni evidencias. |
| 7. Demostración del Proyecto Integrador y sustentación | 20 | 4.0 | En 2 minutos, demo sobre la pila de producción (ver guion). Explica y diagnostica en vivo con lenguaje técnico preciso; responde con su código abierto y muestra en su producto lo que el caso no ejercita: la carga diferida, la paginación en el servidor y la auditoría de la venta (vendedor y `X-Trace-ID`). | Explica bien con pequeñas imprecisiones o la demo es en desarrollo. | Explica parcialmente; duda en partes centrales de su propio código. | No puede explicar lo que entregó. |
| **Total** | **100** | **20.0** | | | | |

**Correspondencia con los criterios del [sílabo](../../silabo_lp2_2026_2.md)** (Unidad 3; detalle en el [producto de la U3](../../proyecto-sello/u3-producto.md)):

| Criterio del sílabo | Se califica en |
|---|---|
| 1. Lazy Loading, Code Splitting, caché del navegador y Redis, logging, monitoreo y despliegue | Criterios 1, 2 y 3 (la carga diferida, en el 7) |
| 2. Paginación de listados de alto volumen e integración funcional de los módulos | Criterios 3 y 7 |
| 3. Auditoría, pruebas end-to-end, corrección de errores y estabilización | Criterios 4, 5 y 6 (la auditoría, en el 7) |
| 4. Sustentación del Proyecto Integrador con demostración funcional y defensa técnica | Criterio 7 |

**Guion del turno de sustentación (7 minutos):**

1. **Demo (2 min).** `docker compose ps` con los cuatro *healthy* → `./smoke.sh` en verde → en el navegador (`http://localhost:8088`), login como ADMIN, abre un producto, registra una venta en otra pestaña y recarga: el stock cambió.
2. **Caso (2 min).** Tu tabla de mediciones y tu conclusión; qué escritura invalida qué y por qué.
3. **Preguntas y diagnóstico (3 min).** El docente elige 2 o 3 [preguntas](#-preguntas-de-sustentación) y un diagnóstico en vivo.

**Subaspectos que el docente observa en la sustentación** (criterio 7):

| Subaspecto | Qué se observa |
|---|---|
| Aporte individual | Demuestras que **tú** escribiste lo que entregas: lo navegas, lo explicas y lo cambias. |
| Comunicación y orden | Claridad, estructura, tiempo y lenguaje técnico. |
| Presentación personal y actitud | Puntualidad, vestimenta adecuada, actitud profesional, honestidad y coherencia con los valores institucionales. |
| Repositorio y estándares | Rama, commits por requisito, *pull request*, README, CHANGELOG y topics académicos del repositorio ([guía del Proyecto Sello](../../proyecto-sello/index.md)). |
| Documentación | README navegable y alineado con lo que muestras; la pila se levanta siguiendo solo el README. |
| Pitch o demo ejecutiva | En 30 segundos, qué problema resuelve el Sistema de Ventas y qué mejoró en esta unidad, antes de la demo. |

> [!NOTE]
> El umbral de logro de la competencia en esta unidad es **70 % de los estudiantes en nivel B o superior** en cada criterio técnico ([matriz de competencias](../../proyecto-sello/matriz-competencias.md)). Las actividades autónomas y los quizzes de las semanas 13 y 14 no tienen peso propio en la U3: son tu preparación para este producto y para la evaluación final individual de la semana 16.

## ✅ Checklist previo

Hazlo **antes** de la sesión (en casa) y otra vez al llegar. El docente lo revisa en el bloque "Verificación del producto". En la explicación interactiva tienes este mismo checklist con casillas que se guardan en tu navegador.

**Ambiente**

- [ ] `java -version` dice 21, `node -v` dice 22, `docker ps` funciona y `docker compose version` responde.
- [ ] `docker compose -f compose-dev.yml up -d` deja `sales-oracle` **(healthy)** y `sales-redis`; `docker exec sales-redis redis-cli ping` responde `PONG`.
- [ ] Tienes `jq` y `ab` (viene con Apache; en macOS ya está instalado) o una alternativa como `hey` u `oha`.
- [ ] Si el 8080 está ocupado, sabes arrancar el backend en otro puerto y apuntar ahí tus `curl` y `E2E_API_URL`.

**Pila de producción**

- [ ] `deploy/.env` y `deploy/secrets/` existen (`cp .env.example .env && ./generar-claves.sh`) y **no** están en git.
- [ ] Las imágenes ya están construidas: `docker compose up -d --build --wait` termina en menos de un minuto y los cuatro contenedores quedan **healthy**.
- [ ] `./smoke.sh` termina con `Resultado: 14 OK, 0 con falla` y `echo $?` dice `0`.
- [ ] Sabes que cambiar código **exige** `--build`: sin él corres la imagen anterior.

**Pruebas en verde**

- [ ] `./mvnw test` (104, sin Oracle) y `./mvnw verify` (+20 `*IT`, JaCoCo) dan `BUILD SUCCESS`.
- [ ] `npx ng test --watch=false` da 126 pruebas en verde y `npx ng build` no avisa por presupuesto.
- [ ] `E2E_BASE_URL=http://localhost:8088 npm run e2e` da `14 passed`.
- [ ] El *workflow* `CI` de tu repositorio corrió al menos una vez en verde (pruébalo con `workflow_dispatch`).

**Conceptos** (si dudas en alguno, repasa la guía de esa semana)

- [ ] Sabes qué hace `@Cacheable`, qué clave usa por defecto y por qué no funciona en una llamada `this.metodo()` (semana 13).
- [ ] Sabes cuándo se aplica un `@CacheEvict` con `transactionAware()` y qué pasa si hay *rollback* (semana 13).
- [ ] Sabes por qué cada módulo declara sus cachés y por qué se guarda JSON del tipo exacto (semana 13).
- [ ] Sabes qué devuelve `/actuator/health/readiness` y por qué Redis no está en ese grupo (semana 13).
- [ ] Sabes la diferencia entre `*Test` y `*IT`, quién corre cada una y por qué las IT no son `@Transactional` (semana 14).
- [ ] Sabes leer el reporte de JaCoCo y qué significa el umbral 80 % / 55 % (semana 14).
- [ ] Sabes qué revisa cada sección de `smoke.sh` y por qué sale con código 1 si algo falla (semana 14).

**Entrega**

- [ ] Tu repositorio remoto acepta `git push` y puedes abrir un *pull request* hacia tu rama principal.

## 🎤 Preguntas de sustentación

El docente elige 2 o 3 preguntas y un **diagnóstico en vivo**. Responde con tu código, la pila y el navegador abiertos.

**Caché y rendimiento**

1. ¿Qué clave usa `@Cacheable` en `obtener(Long id)`? ¿Y en `actualizar(Long id, ProductoRequest r)` si pones `@CacheEvict("producto")` sin `key`? Muéstralo en `redis-cli`.
2. La caché `stock-bajo` se vacía con **cada** venta. Con tus mediciones de producción (aciertos y fallos), ¿vale la pena? ¿Qué cambiarías: el TTL, la clave o no cachearla?
3. ¿Por qué no cacheaste `GET /api/v1/productos?page=…&q=…`? ¿Cuántas claves distintas podría haber y qué tendrías que invalidar en cada venta?
4. Haces un `UPDATE PRODUCTOS SET PRECIO = 2 WHERE ID = 1` directamente en Oracle. ¿Cuándo lo ve la SPA? ¿Qué te protege y qué no?
5. Tus mediciones muestran que una sola petición casi no baja de tiempo. ¿Por qué igual mejoran las peticiones por segundo y el p99 con 20 clientes a la vez? ¿Qué tiene que ver el pool de Hikari?

**Producción y seguridad**

6. Expusiste `metrics` en producción. ¿Quién puede leerlo y por qué camino? Demuestra que desde `http://localhost:8088/actuator/metrics` no se ve.
7. Detén Redis (`docker compose stop redis`). ¿Qué pasa con la API, con `/actuator/health/readiness` y con el *healthcheck* del contenedor? ¿Por qué Redis no está en el grupo `readiness`?
8. ¿Por qué el backend no publica su puerto? ¿Qué ganarías y qué perderías si publicaras el 8080?
9. Redis guarda `ProductoResponse` en JSON del tipo exacto y no con `@class`. ¿Qué riesgo de seguridad evitas y qué error real de la semana 13 lo motivó?
10. ¿Por qué la clave privada del JWT llega por `/run/secrets` y no está en la imagen ni en el repositorio? ¿Qué pasa si falta?

**Pruebas y calidad**

11. Tu `ProductoCacheIT` pasa. ¿Cómo sabes que **prueba** la caché? Quita el evict y muéstrala fallar.
12. ¿Por qué `ProductoCacheTest` no necesita Redis ni Oracle, y `ProductoCacheIT` sí necesita Oracle pero no Redis? ¿Qué caché usa el perfil `test`?
13. La prueba de humo de la semana 14 pasaba aunque faltara el evict de `descontarStock`. ¿Por qué? ¿Qué cambiaste para que lo detecte?
14. Tu E2E corre dos veces seguidas en verde. ¿Qué hace para dejar la base como la encontró? ¿Qué pasaría con `workers: 2`?
15. El CI no corre las E2E ni la prueba de humo. ¿Por qué? ¿Dónde las correrías en un pipeline de despliegue real?

**Diagnósticos en vivo** (el docente elige uno)

- Comenta el `@CacheEvict` de `reponerStock`, reconstruye y encuentra **qué prueba o qué control** lo detecta primero.
- Cambia el TTL de `producto` a `30s` solo con una variable de entorno de `deploy/compose.yml` y demuestra el cambio con `redis-cli TTL`.
- Quita `producto` de `ProductoCacheConfig` y explica por qué `./mvnw verify` sigue en verde, pero la pila de producción falla.
- Muestra en el reporte de JaCoCo qué líneas de `CacheConfig` no cubre ninguna prueba y explica por qué.

## ⚖️ Integridad académica

- La evaluación es **individual**. Si tu docente organizó equipos para el Proyecto Integrador, cada integrante resuelve el caso en **su propia rama** y sustenta su propio código. Puedes consultar tus guías, la documentación oficial (Spring, Redis, Playwright, Docker) y **tu propio** repositorio.
- No está permitido copiar código de compañeros ni compartir el tuyo durante la sesión. Tampoco puedes pedirle a un asistente de IA que resuelva el caso. Si el docente autoriza alguna herramienta, decláralo en el README con lo que te ayudó a hacer.
- Reutilizar tu propio código de las semanas 13 y 14 (por ejemplo, `CategoriaCacheConfig` como base de `ProductoCacheConfig`, o `FlujoVentaIT` como base de `ProductoCacheIT`) **está permitido y se espera**: es tu código. Debes poder explicar cada línea que conserves.
- **Las mediciones son evidencia**: inventar o "redondear a favor" un número es tan grave como copiar código. Si tu caché no mejoró algo, repórtalo así.
- Tus commits son tu evidencia de proceso. Un repositorio con un solo commit al final, o con código que no puedes explicar, se califica en **D** en los criterios afectados, aunque funcione.
- Dos entregas con la misma estructura no trivial (nombres, comentarios, errores idénticos) se revisan en una sustentación ampliada. Se aplica el Reglamento de Estudios de la UPeU.

> [!TIP]
> Una caché que a veces miente es peor que no tener caché: el cliente confía en lo que ve. Que tus pruebas y tus mediciones digan la verdad, aunque no sea la que esperabas.

## 🆘 ¿Te atascaste?

<details>
<summary><b>La pila de producción responde 500: <i>Cannot find cache named 'producto'</i></b></summary>

`CacheConfig` tiene `disableCreateOnMissingCache()`: `RedisCacheManager` solo conoce las cachés que algún módulo declaró. Si pusiste `@Cacheable("producto")` pero no lo declaraste en `ProductoCacheConfig` (o escribiste otro nombre, como `productos`), la primera lectura falla y `GlobalExceptionHandler` responde `500` con `Error interno del servidor. Código de traza: …`. Lo engañoso: **`./mvnw verify` sigue en verde**, porque el perfil `test` usa `spring.cache.type: simple`, que crea cualquier caché al vuelo. Solo lo detecta la pila real: por eso existe la prueba de humo. Usa constantes (`CACHE_POR_ID`) en las anotaciones **y** en la configuración.
</details>

<details>
<summary><b><code>CategoriaCacheTest</code> falla después de tocar <code>CategoriaServiceImpl</code></b></summary>

El contexto de la prueba crea `new ConcurrentMapCacheManager("categorias", "categoria")`: con nombres fijos **no** crea cachés nuevas. Al agregar el evict de `producto` en `actualizar`, Spring busca esa caché y lanza `IllegalArgumentException: Cannot find cache named 'producto' ...`. Agrega `"producto"` y `"stock-bajo"` al `ConcurrentMapCacheManager` de la prueba. Es la misma regla de producción, en miniatura.
</details>

<details>
<summary><b><code>ModularityTests</code> falla: <i>depends on non-exposed type ... ProductoResponse</i></b></summary>

Es el error 1 de la semana 13: pusiste la configuración de la caché en el paquete raíz (`pe.edu.upeu.sales`) y referencia un DTO interno de `catalogo`. Cada módulo declara **sus** cachés: `ProductoCacheConfig` va en `catalogo/producto/service/`, junto a `ProductoServiceImpl`. El helper `json(...)` de `CategoriaCacheConfig` es de paquete; cópialo o muévelo a una clase del módulo `catalogo` que usen las dos.
</details>

<details>
<summary><b>Al leer de Redis: <i>ClassCastException ... LinkedHashMap cannot be cast to ... ProductoResponse</i></b></summary>

Es el error 2 de la semana 13: usaste un serializador genérico sin tipos y Jackson leyó un mapa. Con `enableUnsafeDefaultTyping()` falla de otra forma (`Unexpected token (START_OBJECT), expected VALUE_STRING`) y además es inseguro. Usa `JacksonJsonRedisSerializer` con el `JavaType` exacto: `constructType(ProductoResponse.class)` para `producto` y `constructCollectionType(List.class, ProductoResponse.class)` para `stock-bajo`. `ProductoCacheSerializacionTest` existe para atrapar esto sin levantar la pila.
</details>

<details>
<summary><b>Edito el precio y el formulario sigue mostrando el viejo (pero la venta sí invalida)</b></summary>

Pusiste `@CacheEvict(CACHE_POR_ID)` sin `key` en `actualizar(Long id, ProductoRequest request)`. Sin `key`, Spring arma la clave con **todos** los parámetros: `SimpleKey [3, ProductoRequest[...]]`, que no coincide con la clave `3` que guardó `obtener(3)`. No se borra nada y no hay ningún error: solo un dato viejo durante 10 minutos. En `descontarStock(Long id, Integer cantidad)` pasa lo mismo. Usa `key = "#id"` en todos los evicts por id. Es lo que comprueba CA-14.
</details>

<details>
<summary><b>Mi <code>ProductoCacheIT</code> pasa incluso sin el evict</b></summary>

Tu prueba no **calentó** la caché: si el primer `GET` del producto ocurre después de la venta, es un fallo de caché y siempre trae el dato fresco. El orden correcto es leer → escribir → leer. Lo mismo le pasa a `FlujoVentaIT` con `descontarStock`. Otro motivo posible: corriste `./mvnw test`, que excluye las `*IT`; usa `./mvnw verify -Dit.test=ProductoCacheIT`.
</details>

<details>
<summary><b>La venta con 409 de CA-04 borró la clave del producto 1</b></summary>

El evict solo espera al `COMMIT` si la caché es *transaction-aware*. Revisa que `ProductoCacheConfig` no cree su propio `RedisCacheManager` (debe ser un `RedisCacheManagerBuilderCustomizer`, para que se apliquen también las reglas comunes de `CacheConfig`) y que `descontarStock` corra dentro de la transacción de `VentaServiceImpl.crear` (propagación `REQUIRED`, la de siempre). En el perfil `test` la caché `simple` **no** es *transaction-aware*: allí el evict es inmediato, y por eso este criterio se comprueba con Redis.
</details>

<details>
<summary><b><code>redis-cli TTL</code> responde <code>-2</code> aunque la clave existe</b></summary>

`-2` significa "no existe". Copia la clave exacta de `redis-cli --scan --pattern 'sales::*'`: en la semana 13, la del reporte llevaba un **espacio** tras la coma (`SimpleKey [2026-11-01, 2026-11-30]`) y sin él respondía `-2`. Las de hoy son más simples (`sales::producto::1`, `sales::stock-bajo::50`), pero el prefijo `sales::` sí cuenta. `-1` significaría "sin TTL": revisa `entryTtl`.
</details>

<details>
<summary><b>Cambié el código, pero la pila de producción se comporta igual</b></summary>

`docker compose up -d` sin `--build` reutiliza la imagen anterior. Usa `docker compose up -d --build --wait`. Para comprobar qué versión corre, mira `build.time` en `/actuator/info` (como ADMIN, desde dentro de la red). Si cambiaste solo `application-prod.yml`, también hay que reconstruir: va dentro del jar.
</details>

<details>
<summary><b>El smoke dice <code>FALLA</code> en <code>cache.gets</code> aunque la clave está en Redis</b></summary>

Revisa tres cosas: el token es de **ADMIN** (con el del vendedor, `/actuator/**` responde 403); expusiste `metrics` en `application-prod.yml` y reconstruiste la imagen (si no, 404); y el filtro de la URL es `tag=name:producto`, no `tag=cache:producto`. Recuerda poner la URL entre comillas: el `&` sin comillas manda el comando al fondo en `bash`.
</details>

<details>
<summary><b>Las E2E fallan en <i>strict mode violation</i> o no encuentran el campo</b></summary>

Es el error 8 de la semana 14. `getByLabel('Precio')` es único en el formulario de producto, pero `getByText('22.5')` no lo sería. Lee el valor con `await expect(page.getByLabel('Precio')).toHaveValue('23.5')`: un `input type="number"` guarda `23.5`, no `23.50`. Espera la respuesta del `PUT` con `page.waitForResponse(...)` en lugar de un `waitForTimeout`.
</details>

<details>
<summary><b><code>ab</code> responde <i>Failed requests</i> o todos 401</b></summary>

`ab` no hace login: pásale el token con `-H "Authorization: Bearer $TOKEN"`. El token dura 15 minutos; si la medición es larga, obtén uno nuevo antes de cada corrida. Usa `127.0.0.1` en vez de `localhost` si `ab` intenta IPv6 y no conecta. Las diferencias de longitud de respuesta cuentan como *Failed (Length)* en `ab`: con `stock-bajo` no debería pasar si nadie vende durante la medición.
</details>

## 👩‍🏫 Para el docente: solución de referencia y bugs sembrables

<details>
<summary><b>Estructura de la solución, invalidaciones, pruebas y bugs para el diagnóstico en vivo (resumen, sin código completo)</b></summary>

**Backend** (bajo `sales-backend/src/main/java/pe/edu/upeu/sales/catalogo/`):

```text
producto/service/ProductoServiceImpl.java
  static final String CACHE_POR_ID = "producto";  static final String CACHE_STOCK_BAJO = "stock-bajo";
  obtener(id)               @Cacheable(CACHE_POR_ID)            log "Obteniendo producto id={} - consulta real a la base"
  listarStockBajo(umbral)   @Cacheable(CACHE_STOCK_BAJO)        log "Listando stock bajo umbral={} - consulta real a la base"
  crear                     @CacheEvict(CACHE_STOCK_BAJO, allEntries = true)
  actualizar / eliminar     @Caching(evict = { @CacheEvict(value = CACHE_POR_ID, key = "#id"),
  descontarStock / reponer                     @CacheEvict(value = CACHE_STOCK_BAJO, allEntries = true) })
producto/service/ProductoCacheConfig.java
  RedisCacheManagerBuilderCustomizer cachesDeProducto(
      @Value("${sales.cache.ttl.producto:${sales.cache.ttl-por-defecto:10m}}") Duration,
      @Value("${sales.cache.ttl.stock-bajo:${sales.cache.ttl-por-defecto:10m}}") Duration)
  JavaType ProductoResponse y List<ProductoResponse>; prefijo sales::; disableCachingNullValues
categoria/service/CategoriaServiceImpl.java
  actualizar: + @CacheEvict(value = "producto", allEntries = true) + @CacheEvict(value = "stock-bajo", allEntries = true)
```

> Se acepta (y suma en el criterio 1) una clase `CachesDeCatalogo` con las cuatro constantes y el helper `json(...)`, usada por `CategoriaCacheConfig` y `ProductoCacheConfig`. `eliminar` de categoría no necesita invalidar productos: una categoría con productos no se puede eliminar (409).

**Configuración:** `application.yml` → `sales.cache.ttl.producto: 10m` y `stock-bajo: 1m`; `application-prod.yml` → `include: health,info,metrics`; `deploy/compose.yml` → `SALES_CACHE_TTL_PRODUCTO: ${SALES_CACHE_TTL_PRODUCTO:-10m}` y `SALES_CACHE_TTL_STOCKBAJO: ${SALES_CACHE_TTL_STOCKBAJO:-1m}` (enlace relajado de Spring Boot: `@Value` con el nombre canónico en kebab-case encuentra la variable sin guiones).

**Prueba de humo** (`deploy/smoke.sh`): en `[6]`, después del `POST` y antes del `PATCH`, `http GET /productos/$PRODUCTO_ID` y `[ "$(campo stock)" = $((stock_antes - 1)) ]`. Sección `[7]` dentro del bloque de `docker compose`: login de `SMOKE_ADMIN`, `GET` del producto, `redis-cli TTL "sales::producto::$PRODUCTO_ID"` mayor que 0, y `docker compose exec -T backend wget -qO- --header "Authorization: Bearer $TOKEN_ADMIN" "http://localhost:8080/actuator/metrics/cache.gets?tag=name:producto&tag=result:hit"` con un `COUNT` mayor que 0. Total esperado: 14 + 1 + 2 = **17 OK**.

**Secuencia de la prueba de humo ampliada** (lo que debe hacer el script, en orden):

```mermaid
sequenceDiagram
    autonumber
    participant S as smoke.sh
    participant N as nginx (8088)
    participant B as backend
    participant R as Redis
    S->>N: GET /api/v1/productos/1 (vendedor)
    N->>B: obtener(1)
    B->>R: SET sales::producto::1
    N-->>S: 200 stock_antes
    S->>N: POST /api/v1/ventas (1 unidad)
    N-->>S: 201 venta N
    Note over B,R: tras el COMMIT, DEL sales::producto::1
    S->>N: GET /api/v1/productos/1
    alt evict correcto
        N-->>S: 200 stock_antes - 1 (OK)
    else falta el evict
        N-->>S: 200 stock_antes desde Redis
        S->>S: FALLA "stock no bajó tras la venta" (salida 1)
    end
    S->>N: PATCH /api/v1/ventas/N/anular (supervisor)
    N-->>S: 200 ANULADA
    S->>R: docker compose exec redis redis-cli TTL sales::producto::1
    R-->>S: TTL mayor que 0 (OK)
    S->>B: docker compose exec backend wget cache.gets (token ADMIN)
    B-->>S: COUNT mayor que 0 (OK)
```

**Pruebas de referencia** (además de las 104 + 20 del backend, las 126 de Vitest y las 14 E2E):

- `ProductoCacheTest` (5): `obtener` cachea por id; `listarStockBajo` cachea por umbral; `descontarStock` invalida el detalle y el stock bajo; `actualizar` invalida el detalle; `buscar` llama al repositorio cada vez.
- `ProductoCacheSerializacionTest` (1) y `CategoriaCacheTest` (+1).
- `ProductoCacheIT` (2): venta con caché caliente; renombrar la categoría.
- `catalogo-cache.spec.ts` (2): precio y stock en el formulario. Total E2E: **16**.

**Bugs sembrables para el diagnóstico en vivo** (prepara un parche por bug; aplícalo en la rama del estudiante con `git apply` y pídele que lo encuentre con sus herramientas):

| Bug | Cambio que siembras | Qué lo detecta | Qué no lo detecta (y es parte de la pregunta) |
|---|---|---|---|
| B1 · Stock viejo tras vender | Quitar el `@CacheEvict` de `descontarStock` | `ProductoCacheIT`, el control nuevo de `[6]` del smoke y la E2E `ventas.spec.ts` (lee el stock antes y después por la API) | `FlujoVentaIT` (su primer `GET` es posterior a la venta) y el smoke de la semana 14 |
| B2 · Clave equivocada | `@CacheEvict(CACHE_POR_ID)` **sin** `key` en `actualizar` | La E2E del precio y CA-05 | Las pruebas que solo verifican que el método se llamó |
| B3 · Caché sin declarar | Quitar `producto` de `ProductoCacheConfig` | La prueba de humo (500 en `[6]` y `[7]`) y las E2E contra el 8088 | `./mvnw verify` y el CI (el perfil `test` usa caché `simple`) |
| B4 · Categoría vieja (opcional) | Quitar el evict de `producto` en `CategoriaServiceImpl.actualizar` | El segundo caso de `ProductoCacheIT` y CA-06 | Todo lo demás: ninguna prueba previa renombra categorías |

**Señales de alerta al corregir:** `@CacheEvict` en `VentaServiceImpl` (acopla `ventas` con la caché de `catalogo`), un `RedisCacheManager` propio que pisa las reglas comunes, `GenericJacksonJsonRedisSerializer` con tipos por defecto, `buscar` cacheado sin invalidación, umbral de JaCoCo rebajado, `ports` publicados para el backend o Redis, mediciones sin script o con números imposibles (todas las filas iguales, p99 menor que p50), y E2E con `waitForTimeout`.

</details>

## 🏁 Cierre

**Ya sé hacer…**

- [ ] Cachear una lectura con Redis y declarar la caché en el módulo dueño del dato.
- [ ] Encontrar **todas** las escrituras que vuelven viejo un dato cacheado, incluidas las que llegan desde otro módulo o desde otra entidad, e invalidarlas después del commit.
- [ ] Medir una optimización con consultas, carga concurrente y métricas de aciertos, y decidir con esos números.
- [ ] Configurar producción sin abrir lo que no debe verse y demostrar que la API sobrevive a la caída de Redis.
- [ ] Escribir pruebas que fallan sin mi cambio en cada nivel: unitaria, integración, E2E y prueba de humo.
- [ ] Llevar un cambio por un *pull request* con el CI en verde y documentarlo con evidencias reales.

**Entrega final:**

```bash
git add sales-backend sales-frontend deploy CHANGELOG.md EVIDENCIAS-evaluacion-u3.md
git commit -m "R10: README, CHANGELOG y evidencias de la evaluación U3"
git push -u origin evaluacion-u3-<tu-codigo>
gh pr create --title "Evaluación U3: caché de productos sin stock viejo" --body "Ver EVIDENCIAS-evaluacion-u3.md"
```

**La próxima semana** es la [evaluación final individual](semana-16-evaluacion-final.md): sorteas un cambio pequeño de punta a punta sobre **tu** sistema y lo sustentas solo. Todo lo que hoy dejaste en verde (la pila, el smoke, las tres suites y el CI) es tu punto de partida: llega con él funcionando.
