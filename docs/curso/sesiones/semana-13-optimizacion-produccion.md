# Semana 13 · Optimización y preparación para producción

<!-- gen:encabezado -->
| Unidad | Semana | Fecha | Rama de inicio | Rama de llegada | Tiempo total |
|---|:---:|---|---|---|---|
| 3. Proyecto Integrador Full-Stack | 13 de 16 | 07-06-2027 | [`semana-12`](https://github.com/upeu271/271-LP2-corp-sales/tree/semana-12) | [`semana-13`](https://github.com/upeu271/271-LP2-corp-sales/tree/semana-13) | 4 h (2 h teoría + 2 h práctica) + 1.5 h autónomas |
<!-- /gen:encabezado -->

<!-- gen:meditacion -->
## 🙏 Meditación (3–5 min) · Aprovechar bien el tiempo

> **Efesios 5:15-16 (RVR1960).** «Mirad, pues, con diligencia cómo andéis, no como necios sino como sabios, aprovechando bien el tiempo, porque los días son malos.»

Pablo invita a vivir con atención y sabiduría, y a "aprovechar bien el tiempo", que también se ha entendido como redimir cada oportunidad. El tiempo es un recurso que no se recupera.

Esta semana optimizas: carga diferida, caché del navegador, Redis, logs y monitoreo. Cada milisegundo ahorrado se multiplica por cada usuario y cada petición. Una aplicación lenta le roba tiempo a la gente; una optimizada se lo devuelve. Pero la sabiduría también evita optimizar por optimizar: primero se mide, luego se mejora lo que de verdad importa.

Lo mismo vale para tu vida. Aprovechar el tiempo no es llenar cada minuto de actividad; es invertirlo en lo que tiene valor. El descanso, el sábado, la familia y la oración no son tiempo perdido: son la "caché" que nos permite servir mejor el resto de la semana.

**Para dialogar:** Si midieras tu semana como mides el rendimiento de una aplicación, ¿dónde estaría tu "cuello de botella"?

**Para esta semana:** Mide el tiempo de una consulta antes y después de activar la caché, y registra ambas cifras como evidencia.

<sub>Esta meditación forma parte de las [16 meditaciones del curso](../meditaciones.md).</sub>
<!-- /gen:meditacion -->

## 🎯 Meta de hoy

Hasta la semana 12 el Sistema de Ventas funcionaba **en tu laptop**: `./mvnw spring-boot:run`, `npx ng serve`, Swagger abierto, logs con colores y la clave del JWT guardada en el repositorio. Esta semana lo preparas para vivir en un servidor: **más rápido donde se nota, más cerrado donde importa y fácil de levantar con un solo comando**.

Al terminar vas a tener:

- Una **caché con Redis** en el backend: `@Cacheable` en la lista y el detalle de categorías y en el **reporte de ventas**, y `@CacheEvict` en cada escritura que podría dejar datos viejos. Cada módulo declara **sus** cachés (así lo exige Spring Modulith), con un **TTL propio** (30 min, 30 min y 2 min) y guardando **JSON del tipo exacto** con Jackson 3.
- Una API que **sigue respondiendo con Redis caído** (`CacheErrorHandler`) y unas pruebas que **no necesitan Redis** (perfil `test` con `spring.cache.type: simple`).
- **Mediciones reales** del antes y el después: de **10 a 1** consulta a Oracle por cada 10 `GET /categorias`, de **20 a 2** en el reporte, y con carga (`ab`, 20 clientes a la vez) de **2304 a 4249 peticiones por segundo**, con el p99 de **34 a 10 ms**. También vas a entender por qué el tiempo de **una** petición casi no baja.
- Un **perfil `prod`**: todo lo sensible llega por variables de entorno, Swagger apagado, Actuator mínimo, compresión gzip, pool Hikari dimensionado, cierre ordenado y **logs JSON** de una línea.
- Dos **Dockerfile multi-etapa**: backend (JDK → JRE en capas, usuario no root, **468 MB** frente a 1.27 GB de la etapa de build) y frontend (Node → nginx, **77.4 MB** frente a 1.06 GB).
- Un **nginx** que sirve la SPA (con *fallback* para `/ventas/10`), guarda en caché del navegador los archivos con hash y hace de **proxy inverso** de `/api`: SPA y API en el **mismo origen**, sin CORS.
- Un bundle inicial que baja de **503 a 344 kB** cargando el snackbar con `import()`, y la lección de un experimento que **empeoró** el tamaño (`@defer`).
- `deploy/compose.yml`: **Oracle + Redis + backend + frontend** con healthchecks, orden de arranque, secretos del JWT fuera de la imagen y **un solo puerto publicado** (8088).

Partes de la rama `semana-12` y llegas a la rama `semana-13`. Esta semana tocas los dos proyectos y creas una carpeta nueva, `deploy/`. **No hay endpoints nuevos**: lo nuevo es **cómo** responden (caché) y **dónde** corren (Docker).

## 🔥 Reto de arranque

Un compañero te muestra con orgullo tres "logros" de su pase a producción:

```text
1) "Puse caché y medí 10 GET /api/v1/categorias seguidos":
   sin caché  -> promedio 6.5 ms
   con Redis  -> promedio 5.5 ms          "solo 1 ms... la caché no sirve para nada"

2) "Swagger sigue funcionando en producción, mira":
   $ curl -s -o /dev/null -w '%{http_code}' http://mi-servidor:8088/swagger-ui.html
   200

3) "Como nginx sirve todo en el mismo origen, puse apiBaseUrl: '' y el interceptor sigue igual":
   if (!req.url.startsWith(environment.apiBaseUrl)) return next(req);   // sin token a otros dominios
```

Piensa en parejas durante 3 minutos:

1. ¿Qué **otro** número deberías mirar antes de decir que la caché "no sirve"? ¿Y qué pasa con 20 usuarios a la vez?
2. ¿Ese `200` demuestra que Swagger está publicado? ¿Qué cabecera o qué parte del cuerpo revisarías?
3. ¿Qué devuelve `'https://cdn.otro.com/x.js'.startsWith('')`? ¿A dónde viajaría el token?

> [!NOTE]
> Las tres situaciones pasaron de verdad mientras se construía la rama `semana-13`. La 1 se responde en el Bloque D (consultas a Oracle y prueba de carga con `ab`). La 2 está en [¿Te atascaste?](#-te-atascaste): ese 200 es el `index.html` de la SPA. La 3 es la función `rutaDelBackend` del Bloque H.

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

**Optimizar empieza por medir.** Antes de tocar nada, decide qué número quieres mover y mídelo. En esta semana hay tres optimizaciones, y cada una tiene su evidencia:

| Qué optimizas | Cómo lo mides | Antes → después (rama `semana-13`) |
|---|---|---|
| Lecturas repetidas a Oracle | Líneas `Hibernate:` en el log por cada 10 GET | Categorías: 10 → **1** · Reporte: 20 → **2** |
| Capacidad bajo carga | `ab -n 2000 -c 20` | 2304 → **4249** req/s · p99 34 → **10** ms |
| Descarga inicial de la SPA | `npx ng build` (Initial total) | 512.35 → **352.75 kB** (main 503.73 → 344.13 kB) |
| Peso de lo que se despliega | `docker images` | backend 1.27 GB → **468 MB** · frontend 1.06 GB → **77.4 MB** |

Y una que **no** se aplicó porque la medición dijo que empeoraba: `@defer` en el reporte subió `main` de 344.07 a **374.17 kB**. Si no mides, no te enteras.

### La caché: guardar una respuesta para no recalcularla

El patrón se llama ***cache-aside***: antes de ejecutar el método, se busca el resultado en la caché. Si está (**acierto**, *hit*), se devuelve sin tocar Oracle. Si no está (**fallo**, *miss*), se ejecuta el método, se guarda el resultado y se devuelve. Spring lo implementa con un **proxy** alrededor del service: `@EnableCaching` lo activa y las anotaciones dicen qué hacer.

| Anotación | Qué hace | Dónde se usa en la rama |
|---|---|---|
| `@Cacheable("categorias")` | Busca; si no está, ejecuta y guarda | `listar()`, `obtener(id)`, `reporte(desde, hasta)` |
| `@CacheEvict(value = "categorias", allEntries = true)` | Borra **todas** las entradas de esa caché | `crear` de categoría; `crear` y `anular` de venta |
| `@CacheEvict(value = "categoria", key = "#id")` | Borra **una** entrada | `actualizar`, `eliminar` de categoría |
| `@Caching(evict = {...})` | Agrupa varias en un mismo método | `actualizar` y `eliminar` (lista + por id) |

**La clave sale de los parámetros.** Sin parámetros, la clave es `SimpleKey []`. Con uno (`obtener(1)`), es el valor (`1`). Con dos (`reporte(desde, hasta)`), es `SimpleKey [2026-11-01, 2026-11-30]`. En Redis se ven así, con el prefijo `sales::` y el nombre de la caché:

```text
sales::categorias::SimpleKey []
sales::categoria::1
sales::reporte-ventas::SimpleKey [2026-11-01, 2026-11-30]
```

**Qué cachear (y qué no).** Lo que se lee mucho, cambia poco y es igual para todos. Las **categorías** aparecen en cada filtro y formulario y casi nunca cambian: TTL de **30 min**. El **reporte de ventas** hace 2 consultas de agregación y el supervisor lo recarga con el mismo rango: TTL **corto, 2 min**, y además se vacía cuando se registra o anula una venta. Los **productos no se cachean**: su `stock` cambia con cada venta y una lista vieja haría que el vendedor viera stock que ya no existe.

**El TTL (*time to live*) es la red de seguridad.** La regla principal es invalidar en cada escritura. Pero si una invalidación falla (Redis no respondió justo en ese momento) o alguien cambia la tabla por fuera de la API, el TTL garantiza que el dato viejo **muere solo**.

**`transactionAware()`: invalidar después del commit.** `actualizar()` corre dentro de una transacción. Si la entrada se borrara **antes** del commit, otro hilo podría leer de Oracle el valor viejo (todavía no confirmado) y volver a guardarlo en la caché. Con `transactionAware()`, los `put` y `evict` esperan al commit.

**JSON del tipo exacto.** Redis guarda bytes, así que hay que decidir cómo serializar. El serializador "genérico" de Spring Data Redis falla con los `record` y con las listas de `Stream.toList()` (lo verás en [¿Te atascaste?](#-te-atascaste)). La rama usa `JacksonJsonRedisSerializer` con el **`JavaType` exacto** de cada caché (`List<CategoriaResponse>`, `CategoriaResponse`, `VentaReporte`). Se lee igual de bien con `redis-cli` y nadie puede colar en Redis un JSON que instancie una clase arbitraria.

**La caché es una copia, no la fuente de verdad.** Si Redis se cae, la API debe seguir respondiendo desde Oracle, más lenta pero correcta. Eso lo hace un `CacheErrorHandler` que registra un `WARN` y deja continuar. Por la misma razón, Redis no tiene volumen ni persistencia en disco.

> [!WARNING]
> `@Cacheable` solo funciona cuando la llamada **pasa por el proxy**. Si dentro de `CategoriaServiceImpl` escribes `this.listar()`, la llamada no sale del objeto y la caché no interviene. Tampoco se cachea un `obtener(99)` que lanza `ResourceNotFoundException`: la excepción corta antes de guardar.

### Producción: la misma imagen, otra configuración

La aplicación que corre en producción es **el mismo código** que en desarrollo. Lo que cambia es la configuración, y esa llega desde **afuera** (variables de entorno y secretos), nunca dentro del repositorio:

| Tema | Perfil `dev` | Perfil `prod` |
|---|---|---|
| Conexión a Oracle | `localhost:1521`, clave en el YAML | `${DB_HOST}`, `${DB_USERNAME}`, `${DB_PASSWORD}` (sin valor por defecto: si falta, no arranca) |
| Pool Hikari | Valores por defecto | `sales-pool`, máximo 10, mínimo 2, tiempos en **milisegundos** |
| Esquema | `ddl-auto: validate` | `validate` (nunca `update` en producción) |
| SQL en el log | `show-sql: true` | `show-sql: false` |
| Swagger y `/v3/api-docs` | Abiertos | **Deshabilitados** (revelan toda la API) |
| Actuator | `health,info,metrics`, `show-details: always` | Solo `health,info`, `show-details: never`, sondas `liveness`/`readiness` |
| Clave del JWT | `classpath:keys/dev-private.pem` (en el repo) | `file:/run/secrets/jwt-private.pem` (secreto de Docker) |
| Logs | Texto legible + `logs/sales.log` | **JSON (ECS)**, una línea por evento, solo a la consola |
| Respuestas | Sin comprimir | `server.compression` (gzip desde 1 KB) |
| Al detenerse | Se corta | `shutdown: graceful` (termina lo que está en curso, máximo 20 s) |

### Docker: construir en una etapa, ejecutar en otra

Para compilar necesitas el JDK, Maven y el código fuente (o Node y `node_modules`). Para **ejecutar** solo necesitas el JRE y el jar (o nginx y los archivos de `dist/`). Un **Dockerfile multi-etapa** compila en una imagen grande (`AS build`) y copia **solo el resultado** a una imagen pequeña. Lo que no viaja tampoco se puede atacar.

Dos detalles más del backend: el jar se "desarma" en **capas** (dependencias, que casi nunca cambian, y la aplicación, que cambia siempre), y el proceso corre como el usuario **`sales`**, no como `root`.

### nginx: una sola puerta

En producción el navegador habla con **un solo servidor**, nginx en el puerto 8088:

- `/` y las rutas de la SPA (`/ventas/10`) → `index.html` (*fallback*), que **no** se cachea.
- `/main-J5APWYWE.js` y los demás archivos con hash → se cachean **un año** (`immutable`): si el contenido cambia, cambia el nombre.
- `/api/**` → se reenvía a `http://backend:8080` (proxy inverso).

Como la SPA y la API comparten origen (`http://localhost:8088`), **CORS no interviene** y el frontend se compila con `apiBaseUrl: ''`. Oracle, Redis y el backend quedan en la red interna de compose, **sin puertos publicados**.

### Los diagramas de la semana

**Las clases de la caché.** La raíz solo pone las reglas comunes; cada módulo registra sus cachés con su propio `RedisCacheManagerBuilderCustomizer`, y Spring Boot aplica todos al `RedisCacheManager` que autoconfigura:

```mermaid
classDiagram
  direction LR
  class CachingConfigurer {
    <<interface>>
    +errorHandler() CacheErrorHandler
  }
  class CacheConfig {
    <<Configuration, EnableCaching>>
    +reglasComunesDeCache() RedisCacheManagerBuilderCustomizer
    +errorHandler() CacheErrorHandler
  }
  class CategoriaCacheConfig {
    <<Configuration · módulo catalogo>>
    +cachesDeCategoria(Duration ttlLista, Duration ttlPorId) RedisCacheManagerBuilderCustomizer
    ~json(JsonMapper mapper, JavaType tipo, Duration ttl) RedisCacheConfiguration
  }
  class VentaCacheConfig {
    <<Configuration · módulo ventas>>
    +cacheDelReporte(Duration ttl) RedisCacheManagerBuilderCustomizer
  }
  class RedisCacheManager {
    <<autoconfigurado por Spring Boot>>
    disableCreateOnMissingCache
    transactionAware
    enableStatistics
  }
  class RedisCache {
    String nombre
    String prefijo sales::
    Duration ttl
    JacksonJsonRedisSerializer~T~ valores
  }
  class CategoriaService {
    <<interface>>
  }
  class CategoriaServiceImpl {
    +listar() List~CategoriaResponse~
    +obtener(Long id) CategoriaResponse
    +crear(CategoriaRequest request) CategoriaResponse
    +actualizar(Long id, CategoriaRequest request) CategoriaResponse
    +eliminar(Long id) void
  }
  class VentaServiceImpl {
    +reporte(LocalDate desde, LocalDate hasta) VentaReporte
    +crear(VentaRequest request, String vendedor) VentaResponse
    +anular(Long id) VentaResponse
  }
  class CategoriaController
  class CategoriaRepository {
    <<interface>>
  }
  class VentaRepository {
    <<interface>>
  }
  CacheConfig ..|> CachingConfigurer
  CacheConfig ..> RedisCacheManager : reglas comunes
  CategoriaCacheConfig ..> RedisCacheManager : categorias, categoria
  VentaCacheConfig ..> RedisCacheManager : reporte-ventas
  RedisCacheManager "1" *-- "3" RedisCache : administra
  CategoriaController --> CategoriaService : recibe el proxy
  CategoriaServiceImpl ..|> CategoriaService
  CategoriaServiceImpl --> "1" CategoriaRepository
  VentaServiceImpl --> "1" VentaRepository
  CategoriaServiceImpl ..> RedisCache : vía proxy
  VentaServiceImpl ..> RedisCache : vía proxy
  note for CategoriaServiceImpl "listar: @Cacheable categorias\nobtener: @Cacheable categoria (clave = id)\ncrear: @CacheEvict categorias, allEntries\nactualizar, eliminar: @Caching con evict de\ncategorias (todas) y categoria (ese id)"
  note for VentaServiceImpl "reporte: @Cacheable reporte-ventas\n(clave = desde, hasta · TTL 2 min)\ncrear, anular: @CacheEvict reporte-ventas, allEntries"
```

**Una lectura con caché: fallo, acierto, Redis caído e invalidación.** Fíjate en que, en el acierto, `CategoriaServiceImpl` ni se entera:

```mermaid
sequenceDiagram
  autonumber
  actor U as Navegador (SPA)
  participant N as nginx (frontend)
  participant C as CategoriaController
  participant P as Proxy de caché
  participant S as CategoriaServiceImpl
  participant R as Redis
  participant O as Oracle
  U->>N: GET /api/v1/categorias (Bearer)
  N->>C: proxy_pass a http://backend:8080
  C->>P: listar()
  P->>R: GET sales::categorias::SimpleKey []
  alt Fallo (miss): la clave no existe o venció su TTL
    R-->>P: nil
    P->>S: listar()
    Note over S: log "Listando categorías - consulta real a la base"
    S->>O: select ... from categorias order by id
    O-->>S: 4 filas
    S-->>P: lista de CategoriaResponse
    P->>R: SET clave con el JSON y TTL 30 min (tras el commit)
  else Acierto (hit)
    R-->>P: JSON de la lista
    Note over P,S: el método NO se ejecuta, 0 consultas SQL
  else Redis no responde
    R--xP: Redis command timed out (500 ms)
    P->>P: CacheErrorHandler registra WARN y sigue
    P->>S: listar()
    S->>O: select ... from categorias order by id
    O-->>S: 4 filas
    S-->>P: lista de CategoriaResponse
  end
  P-->>C: lista de CategoriaResponse
  C-->>N: 200 + JSON
  N-->>U: 200 + JSON
  U->>N: PUT /api/v1/categorias/4
  N->>C: proxy_pass
  C->>P: actualizar(4, request)
  P->>S: actualizar(4, request)
  S->>O: findById, existsByNombreIgnoreCaseAndIdNot y commit
  S-->>P: CategoriaResponse
  P->>R: DEL todas las de categorias y sales::categoria::4 (después del commit)
  P-->>C: CategoriaResponse
  C-->>U: 200 (el siguiente GET será un fallo)
```

**El despliegue.** Solo el frontend publica un puerto. Todo lo demás vive en la red interna que crea compose:

```mermaid
flowchart LR
  B["Navegador<br/>http://localhost:8088"]
  subgraph HOST["Tu PC (host de Docker)"]
    PUERTO(["puerto 8088 publicado"])
    subgraph RED["Red interna de compose · proyecto sales-prod"]
      F["frontend<br/>nginx:1.27-alpine · :80<br/>SPA estática + proxy /api/"]
      K["backend<br/>sales-backend:semana-13 · :8080<br/>perfil prod · usuario sales"]
      O[("oracle<br/>gvenzl/oracle-free:23-slim · :1521<br/>volumen oracle-data")]
      R[("redis<br/>redis:7.4-alpine · :6379<br/>64 MB, LRU, sin disco")]
      S[/"secretos<br/>/run/secrets/jwt-private.pem<br/>/run/secrets/jwt-public.pem"/]
    end
  end
  B -->|"GET /, /ventas/10, /main-J5APWYWE.js, /api/..."| PUERTO
  PUERTO --> F
  F -->|"/api/** hacia http://backend:8080"| K
  K -->|"JDBC · Hikari sales-pool (máx. 10)"| O
  K -->|"Lettuce · timeout 500 ms"| R
  S -.->|"montados solo en el backend"| K
  B -.-x|"8080, 1521 y 6379 no están publicados"| K
```

<!-- gen:enlaces -->
> [!TIP]
> **Explicación interactiva de la semana 13:** [ábrela en GitHub Pages](https://upeu271.github.io/271-LP2-corp-sales/interactivo/semana-13/)
> o, si clonaste el repositorio, con doble clic en [`docs/interactivo/semana-13/index.html`](../../interactivo/semana-13/index.html).
<!-- /gen:enlaces -->

## 🛠️ Práctica guiada

> [!IMPORTANT]
> Requisitos: lo mismo que la semana 12 (**Java 21**, **Node.js 22**, Oracle de desarrollo **healthy** con `db/01..06`) y **Docker con al menos 4 GB de memoria libres** (solo Oracle ocupa unos 2 GB en la pila completa). Para la prueba de carga necesitas `ab` (Apache Bench): viene con macOS; en Ubuntu, `sudo apt install apache2-utils`. Es opcional.

> [!TIP]
> La **primera** construcción de las imágenes descarga mucho: en la rama, el backend tardó **487.7 s** (≈133 s la imagen del JDK y 315.6 s `dependency:go-offline`) y el frontend **231.6 s** (`npm ci` 130.8 s). Si la red del laboratorio es lenta, lanza `docker pull eclipse-temurin:21-jdk-alpine eclipse-temurin:21-jre-alpine node:22-alpine nginx:1.27-alpine redis:7.4-alpine` al empezar la sesión y sigue con los bloques A–C mientras tanto.

Lo nuevo de la semana, de un vistazo:

```text
deploy/                                   (NUEVO) compose.yml, .env.example, generar-claves.sh, .gitignore
sales-backend/
├── Dockerfile, .dockerignore             (NUEVO)
├── compose-dev.yml                       + servicio redis
└── src/
    ├── main/java/pe/edu/upeu/sales/
    │   ├── CacheConfig.java              (NUEVO) reglas comunes + CacheErrorHandler
    │   ├── catalogo/categoria/service/   CategoriaCacheConfig.java (NUEVO), CategoriaServiceImpl.java
    │   └── ventas/venta/service/         VentaCacheConfig.java (NUEVO), VentaServiceImpl.java
    ├── main/resources/                   application.yml, application-dev.yml, application-prod.yml (NUEVO), logback-spring.xml
    └── test/resources/                   config/application.yml (NUEVO), application-test.yml (NUEVO)
sales-frontend/
├── Dockerfile, nginx.conf, .dockerignore (NUEVO)
├── angular.json                          presupuesto 400 kB / 500 kB
└── src/                                  environment.ts, auth-interceptor.ts, notificacion-service.ts
```

### Bloque A · Redis en desarrollo

- [ ] **A1.** Agrega Redis a `sales-backend/compose-dev.yml`, debajo del servicio `oracle`:

  ```yaml
    # Semana 13: caché de categorías y del reporte (@Cacheable). Sin volumen: si se reinicia, la caché
    # empieza vacía y se vuelve a llenar desde Oracle (es una copia, no la fuente de verdad).
    redis:
      image: redis:7.4-alpine
      container_name: sales-redis
      restart: unless-stopped
      ports:
        - "6379:6379"
      healthcheck:
        test: ["CMD", "redis-cli", "ping"]
        interval: 5s
        timeout: 3s
        retries: 5
  ```

  ```bash
  cd sales-backend
  docker compose -f compose-dev.yml up -d
  docker exec sales-redis redis-cli ping        # PONG
  ```

- [ ] **A2.** Dependencias en el `pom.xml`. `starter-cache` trae la abstracción (`@Cacheable`, `@CacheEvict`) y `starter-data-redis`, el cliente Lettuce y el `RedisCacheManager`:

  ```xml
  <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-starter-cache</artifactId>
  </dependency>
  <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-starter-data-redis</artifactId>
  </dependency>
  ```

- [ ] **A3.** En `application.yml` (lo común a todos los perfiles):

  ```yaml
  spring:
    data:
      redis:
        repositories:
          # Redis solo se usa como caché. Sin esto, Spring Data Redis revisa cada JpaRepository
          # al arrancar ("Could not safely identify store assignment...").
          enabled: false
    cache:
      # @Cacheable guarda en Redis (dev y prod). Las pruebas usan "simple" (application-test.yml).
      type: redis

  sales:
    cache:
      # Vida de cada entrada en Redis. Lo que no aparece en "ttl" usa el valor por defecto.
      ttl-por-defecto: 10m
      ttl:
        categorias: 30m       # cambia poco
        categoria: 30m
        reporte-ventas: 2m    # cambia con cada venta (además se invalida al registrar/anular)
  ```

  > [!NOTE]
  > `spring.data` ya existe (lo agregaste en la semana 5 para `web.pageable`). Pon `redis:` **dentro** del mismo `data:`. Dos claves `data:` en el mismo nivel son un YAML inválido, y Spring lo rechaza (te pasará con `health:` en el Bloque F).

- [ ] **A4.** En `application-dev.yml`, dentro de `spring:`:

  ```yaml
    data:
      redis:
        host: localhost
        port: 6379
        # Si Redis no responde, se espera poco y se consulta la base (CacheConfig.errorHandler).
        connect-timeout: 1s
        timeout: 500ms
  ```

> [!TIP]
> **Punto de control A.** `docker ps` muestra `sales-oracle` y `sales-redis` **(healthy)**, y `./mvnw -q compile` termina sin errores. Todavía no se cachea nada: falta `@EnableCaching`.

### Bloque B · Las cachés de cada módulo

Primero lo común, en el paquete raíz. Después, cada módulo declara **sus** cachés.

- [ ] **B1.** `pe/edu/upeu/sales/CacheConfig.java`:

  ```java
  @Slf4j
  @Configuration
  @EnableCaching
  public class CacheConfig implements CachingConfigurer {

      @Bean
      RedisCacheManagerBuilderCustomizer reglasComunesDeCache() {
          return builder -> builder
                  .disableCreateOnMissingCache()  // @Cacheable("x") sin declarar "x" en un módulo -> error claro
                  .transactionAware()            // put/evict se aplican DESPUÉS del commit de la transacción
                  .enableStatistics();           // métricas cache.gets{result=hit|miss} en /actuator/metrics
      }

      /**
       * Si Redis se cae, la caché NO debe tumbar la API: se registra el problema y el método se ejecuta
       * contra la base (más lento, pero responde). Sin esto, cada GET /categorias daría 500.
       */
      @Override
      public CacheErrorHandler errorHandler() {
          return new CacheErrorHandler() {
              @Override
              public void handleCacheGetError(RuntimeException e, Cache cache, Object key) {
                  log.warn("Caché '{}' no disponible al leer {}: {}. Se consulta la base.", cache.getName(), key, e.getMessage());
              }

              @Override
              public void handleCachePutError(RuntimeException e, Cache cache, Object key, Object value) {
                  log.warn("Caché '{}' no disponible al guardar {}: {}", cache.getName(), key, e.getMessage());
              }

              @Override
              public void handleCacheEvictError(RuntimeException e, Cache cache, Object key) {
                  log.warn("Caché '{}' no disponible al invalidar {}: {}", cache.getName(), key, e.getMessage());
              }

              @Override
              public void handleCacheClearError(RuntimeException e, Cache cache) {
                  log.warn("Caché '{}' no disponible al vaciarla: {}", cache.getName(), e.getMessage());
              }
          };
      }
  }
  ```

  > [!NOTE]
  > En Spring Boot 4, `RedisCacheManagerBuilderCustomizer` se importa de `org.springframework.boot.cache.autoconfigure`.

- [ ] **B2.** `catalogo/categoria/service/CategoriaCacheConfig.java`. Va en el **mismo paquete** que el service (puede ser `package-private`) y usa **Jackson 3** (`tools.jackson.databind`):

  ```java
  @Configuration
  class CategoriaCacheConfig {

      @Bean
      RedisCacheManagerBuilderCustomizer cachesDeCategoria(
              @Value("${sales.cache.ttl.categorias:${sales.cache.ttl-por-defecto:10m}}") Duration ttlLista,
              @Value("${sales.cache.ttl.categoria:${sales.cache.ttl-por-defecto:10m}}") Duration ttlPorId) {
          JsonMapper mapper = JsonMapper.builder().build();   // Jackson 3: java.time ya viene incluido
          JavaType lista = mapper.getTypeFactory().constructCollectionType(List.class, CategoriaResponse.class);
          JavaType una = mapper.getTypeFactory().constructType(CategoriaResponse.class);
          return builder -> builder
                  .withCacheConfiguration(CACHE_LISTA, json(mapper, lista, ttlLista))
                  .withCacheConfiguration(CACHE_POR_ID, json(mapper, una, ttlPorId));
      }

      /** Claves "sales::categorias::SimpleKey []", valores JSON del tipo indicado, sin cachear null. */
      static RedisCacheConfiguration json(JsonMapper mapper, JavaType tipo, Duration ttl) {
          return RedisCacheConfiguration.defaultCacheConfig()
                  .prefixCacheNameWith("sales::")
                  .entryTtl(ttl)
                  .disableCachingNullValues()
                  .serializeValuesWith(SerializationPair.fromSerializer(new JacksonJsonRedisSerializer<>(mapper, tipo)));
      }
  }
  ```

  `CACHE_LISTA` y `CACHE_POR_ID` son constantes de `CategoriaServiceImpl` (paso C1), importadas con `import static`.

- [ ] **B3.** `ventas/venta/service/VentaCacheConfig.java`, igual pero con un solo tipo:

  ```java
  /** Caché "reporte-ventas" en Redis (semana 13): un VentaReporte por rango (desde, hasta), TTL corto. */
  @Configuration
  class VentaCacheConfig {

      @Bean
      RedisCacheManagerBuilderCustomizer cacheDelReporte(
              @Value("${sales.cache.ttl.reporte-ventas:${sales.cache.ttl-por-defecto:10m}}") Duration ttl) {
          JsonMapper mapper = JsonMapper.builder().build();
          RedisCacheConfiguration config = RedisCacheConfiguration.defaultCacheConfig()
                  .prefixCacheNameWith("sales::")
                  .entryTtl(ttl)
                  .disableCachingNullValues()
                  .serializeValuesWith(SerializationPair.fromSerializer(
                          new JacksonJsonRedisSerializer<>(mapper, VentaReporte.class)));
          return builder -> builder.withCacheConfiguration(VentaServiceImpl.REPORTE, config);
      }
  }
  ```

> [!IMPORTANT]
> ¿Por qué no un solo `CacheConfig` con las tres cachés? Porque la rama lo intentó y **`ModularityTests` falló**: la raíz `pe.edu.upeu.sales` quedaba dependiendo de `CategoriaResponse` (módulo `catalogo`) y de `VentaReporte` (módulo `ventas`), que no son tipos expuestos. El mensaje completo está en [¿Te atascaste?](#-te-atascaste). Que cada módulo registre lo suyo es la misma idea de siempre: **cada módulo es dueño de sus datos**.

### Bloque C · `@Cacheable` y `@CacheEvict` en los services

- [ ] **C1.** `CategoriaServiceImpl`. Agrega las constantes, las anotaciones y un log que **solo** aparece cuando el método se ejecuta de verdad:

  ```java
  static final String CACHE_LISTA = "categorias";
  static final String CACHE_POR_ID = "categoria";

  @Override
  @Cacheable(CACHE_LISTA)
  @Transactional(readOnly = true)
  public List<CategoriaResponse> listar() {
      // Si ves este mensaje, NO hubo acierto en la caché: la lista sale de Oracle.
      log.info("Listando categorías - consulta real a la base");
      return categoriaRepository.findAll(Sort.by("id")).stream().map(categoriaMapper::toResponse).toList();
  }

  @Override
  @Cacheable(CACHE_POR_ID)   // clave = id; un 404 lanza excepción y no se guarda nada
  @Transactional(readOnly = true)
  public CategoriaResponse obtener(Long id) {
      log.info("Obteniendo categoría id={} - consulta real a la base", id);
      return categoriaMapper.toResponse(buscarOFallar(id));
  }

  @Override
  @CacheEvict(value = CACHE_LISTA, allEntries = true)
  @Transactional
  public CategoriaResponse crear(CategoriaRequest request) { /* igual que antes */ }

  @Override
  @Caching(evict = {
          @CacheEvict(value = CACHE_LISTA, allEntries = true),
          @CacheEvict(value = CACHE_POR_ID, key = "#id")})
  @Transactional
  public CategoriaResponse actualizar(Long id, CategoriaRequest request) { /* igual que antes */ }
  ```

  Pon el mismo `@Caching(evict = {...})` en `eliminar(Long id)`. ¿Por qué `crear` no toca la caché `categoria`? Porque una categoría nueva no puede estar cacheada por id todavía.

- [ ] **C2.** `VentaServiceImpl`. El reporte se cachea por `(desde, hasta)` y cualquier venta nueva o anulada lo vuelve viejo:

  ```java
  /** Caché del reporte: su TTL y su serializador están en VentaCacheConfig. */
  static final String REPORTE = "reporte-ventas";

  @Override
  @Cacheable(REPORTE)
  @Transactional(readOnly = true)
  public VentaReporte reporte(LocalDate desde, LocalDate hasta) {
      validarRango(desde, hasta);
      log.info("Reporte de ventas {}..{} - consulta real a la base", desde, hasta);
      // ... igual que en la semana 5
  }

  @Override
  @CacheEvict(value = REPORTE, allEntries = true)
  @Transactional
  public VentaResponse crear(VentaRequest request, String vendedor) { /* igual */ }

  @Override
  @CacheEvict(value = REPORTE, allEntries = true)
  @Transactional
  public VentaResponse anular(Long id) { /* igual */ }
  ```

  > [!NOTE]
  > `allEntries = true` porque una venta del 20 de noviembre afecta **cualquier** rango que incluya ese día (`[11-01, 11-30]`, `[11-15, 11-20]`, …). Calcular cuáles exactamente no vale la pena con un TTL de 2 minutos.

- [ ] **C3.** Arranca el backend y comprueba que no hay errores de arranque:

  ```bash
  export JAVA_HOME=$(/usr/libexec/java_home -v 21)   # macOS; en Windows/Linux, el JDK 21 en JAVA_HOME
  ./mvnw spring-boot:run
  ```

> [!TIP]
> **Punto de control C.** Con un token de `admin` (`POST /api/v1/auth/login`, como en la semana 10), pide dos veces la lista:
>
> ```bash
> TOKEN=$(curl -s -X POST http://localhost:8080/api/v1/auth/login -H 'Content-Type: application/json' \
>   -d '{"username":"admin","password":"admin123"}' | python3 -c 'import sys,json;print(json.load(sys.stdin)["accessToken"])')
> curl -s -H "Authorization: Bearer $TOKEN" http://localhost:8080/api/v1/categorias > /dev/null
> curl -s -H "Authorization: Bearer $TOKEN" http://localhost:8080/api/v1/categorias > /dev/null
> ```
>
> En el log, `Listando categorías - consulta real a la base` aparece **una sola vez**, seguido de un solo `Hibernate: select ...`.

### Bloque D · Ver la caché por dentro y medir

- [ ] **D1.** Mira qué guardó Redis (salida real de la rama, después de pedir la lista, la categoría 1 y el reporte de noviembre):

  ```bash
  docker exec sales-redis redis-cli --scan --pattern "sales::*"
  ```

  ```text
  sales::categoria::1
  sales::categorias::SimpleKey []
  sales::reporte-ventas::SimpleKey [2026-11-01, 2026-11-30]
  ```

  ```bash
  docker exec sales-redis redis-cli GET "sales::categorias::SimpleKey []"
  docker exec sales-redis redis-cli TTL "sales::categorias::SimpleKey []"
  docker exec sales-redis redis-cli TTL "sales::reporte-ventas::SimpleKey [2026-11-01, 2026-11-30]"
  ```

  ```text
  [{"id":1,"nombre":"Bebidas","descripcion":"Gaseosas, jugos y agua"},{"id":2,"nombre":"Abarrotes","descripcion":"Arroz, azúcar, aceite y menestras"},{"id":3,"nombre":"Limpieza","descripcion":"Detergentes y artículos de aseo"},{"id":4,"nombre":"Lácteos","descripcion":"Leche, yogurt y quesos"}]
  1788
  103
  ```

  JSON limpio, sin `@class`, y los TTL en segundos: quedan 1788 de los 1800 (30 min) y 103 de los 120 (2 min).

  > [!WARNING]
  > La clave del reporte lleva un **espacio** después de la coma: `SimpleKey [2026-11-01, 2026-11-30]`. Si escribes `[2026-11-01,2026-11-30]`, `TTL` responde `-2` (la clave no existe). Le pasó a la rama.

- [ ] **D2.** Invalidación. Actualiza la categoría 4 (con los mismos datos, para no cambiar nada) y vuelve a listar las claves:

  ```bash
  curl -s -X PUT http://localhost:8080/api/v1/categorias/4 -H "Authorization: Bearer $TOKEN" \
    -H "Content-Type: application/json" -d '{"nombre":"Lácteos","descripcion":"Leche, yogurt y quesos"}'
  docker exec sales-redis redis-cli --scan --pattern "sales::categ*"
  ```

  ```text
  {"id":4,"nombre":"Lácteos","descripcion":"Leche, yogurt y quesos"}
  sales::categoria::1
  ```

  `categorias` desapareció (`allEntries`), pero `categoria::1` sigue: actualizaste la 4. El siguiente `GET /categorias` vuelve a Oracle (`Listando categorías - consulta real a la base`) y la clave reaparece.

- [ ] **D3.** Las métricas de aciertos y fallos (gracias a `enableStatistics()`). Ojo: el *tag* se llama `name`, no `cache`:

  ```bash
  curl -s -H "Authorization: Bearer $TOKEN" "http://localhost:8080/actuator/metrics/cache.gets?tag=name:categorias&tag=result:hit"
  ```

  Tras los 10 GET de la medición del paso D4, la rama obtuvo `"measurements":[{"statistic":"COUNT","value":9.0}]` con `result:hit` y `1.0` con `result:miss`: **9 aciertos y 1 fallo**.

- [ ] **D4.** Mide el antes y el después **con el mismo jar**. Con `--spring.cache.type=none` las anotaciones se ignoran: es el "antes".

  ```bash
  ./mvnw -q -DskipTests package
  java -jar target/sales-backend-0.0.1-SNAPSHOT.jar --spring.cache.type=none > sin-cache.log   # en otra terminal
  ```

  Guarda este script como `medir.sh` (cuenta las líneas `Hibernate:` del log, una por sentencia SQL):

  ```bash
  #!/bin/bash
  # uso: ./medir.sh <log> <etiqueta>
  LOG=$1; ET=$2
  TOKEN=$(curl -s -X POST http://localhost:8080/api/v1/auth/login -H 'Content-Type: application/json' \
    -d '{"username":"admin","password":"admin123"}' | python3 -c 'import sys,json;print(json.load(sys.stdin)["accessToken"])')
  medir() {
    local url=$1 antes=$(grep -c "Hibernate:" $LOG)
    for i in $(seq 1 10); do
      curl -s -o /dev/null -w '%{time_total}\n' -H "Authorization: Bearer $TOKEN" "http://localhost:8080$url"
    done
    sleep 0.5
    echo "[$ET] GET $url x10 -> sentencias SQL: $(( $(grep -c "Hibernate:" $LOG) - antes ))"
  }
  medir /api/v1/categorias
  medir /api/v1/categorias/1
  medir "/api/v1/ventas/reporte?desde=2026-11-01&hasta=2026-11-30"
  ```

  Ejecútalo, detén el jar, vuelve a arrancarlo **sin** el argumento (`> con-cache.log`) y repite. Resultado real de la rama (los tiempos se resumieron):

  ```text
  [sin caché] GET /api/v1/categorias x10 -> sentencias SQL: 10 | primera: 22.0 ms | promedio(2..10): 6.5 ms
  [sin caché] GET /api/v1/categorias/1 x10 -> sentencias SQL: 10 | primera: 16.9 ms | promedio(2..10): 5.5 ms
  [sin caché] GET /api/v1/ventas/reporte?desde=2026-11-01&hasta=2026-11-30 x10 -> sentencias SQL: 20 | primera: 23.9 ms | promedio(2..10): 7.3 ms

  [con Redis] GET /api/v1/categorias x10 -> sentencias SQL: 1 | primera: 47.1 ms | promedio(2..10): 5.5 ms
  [con Redis] GET /api/v1/categorias/1 x10 -> sentencias SQL: 1 | primera: 14.9 ms | promedio(2..10): 4.1 ms
  [con Redis] GET /api/v1/ventas/reporte?desde=2026-11-01&hasta=2026-11-30 x10 -> sentencias SQL: 2 | primera: 28.2 ms | promedio(2..10): 5.4 ms
  ```

  **Léelo con honestidad.** Las consultas a Oracle bajan de **10 a 1** (y de **20 a 2** en el reporte, que hace 2 consultas por llamada). El tiempo de **una** petición casi no cambia (≈6.5 → 5.5 ms) porque Oracle está en tu misma máquina y la tabla tiene 4 filas: ir a Redis también cuesta un viaje por la red. La primera llamada con Redis es incluso **más lenta** (47 ms): abre la conexión a Redis y además guarda el valor. El beneficio aparece cuando la base está **lejos u ocupada**, y con **carga**.

- [ ] **D5.** (Opcional, con `ab`) La carga. 2000 peticiones, 20 a la vez:

  ```bash
  ab -n 2000 -c 20 -H "Authorization: Bearer $TOKEN" http://127.0.0.1:8080/api/v1/categorias
  ```

  | | Requests per second | Time per request | p50 | p95 | p99 | Failed |
  |---|---:|---:|---:|---:|---:|---:|
  | Sin caché | 2304.27 | 8.680 ms | 7 ms | 17 ms | **34 ms** | 0 |
  | Con Redis | **4249.32** | 4.707 ms | 4 ms | 7 ms | **10 ms** | 0 |

  Con 20 clientes a la vez, sin caché cada petición compite por una de las **10 conexiones** del pool de Hikari y algunas esperan en cola. Con la caché, casi no se usa el pool: el throughput **casi se duplica** y la cola larga (p99) se recorta a menos de un tercio.

  > [!TIP]
  > El accessToken dura 15 minutos (semana 10). Si `ab` empieza a contar `Non-2xx responses`, vuelve a pedir el token.

- [ ] **D6.** ¿Y si Redis se cae? Detenlo y pide la lista dos veces:

  ```bash
  docker stop sales-redis
  curl -s -o /dev/null -w "%{http_code} %{time_total}s\n" -H "Authorization: Bearer $TOKEN" http://localhost:8080/api/v1/categorias
  ```

  ```text
  200 0.533350s
  200 0.528219s
  ```

  ```text
  WARN  pe.edu.upeu.sales.CacheConfig - Caché 'categorias' no disponible al leer SimpleKey []: Redis command timed out. Se consulta la base.
  INFO  p.e.u.s.c.c.s.CategoriaServiceImpl - Listando categorías - consulta real a la base
  WARN  o.s.b.d.r.h.DataRedisReactiveHealthIndicator - Redis health check failed
  ```

  La API **sigue respondiendo 200**, pero cada petición paga el `timeout: 500ms` de Lettuce (por eso tarda 0.53 s). Sin ese `timeout`, Lettuce esperaría **60 s**. `/actuator/health` muestra `"redis":{"details":{"error":"org.springframework.dao.QueryTimeoutException: Redis command timed out"},"status":"DOWN"}` y `"db"` sigue `UP`. Vuelve a encenderlo: `docker start sales-redis` (la rama midió `200 0.008717s` después).

> [!TIP]
> **Punto de control D.** Tienes las tres claves en Redis, viste desaparecer `categorias` con un PUT y tu tabla de medición muestra **10 → 1** y **20 → 2** consultas. Con Redis detenido, la API respondió 200.

### Bloque E · Pruebas que no necesitan Redis

Si las pruebas dependieran de Redis, cualquiera que clone el repo sin Docker vería fallar el build. La solución tiene dos partes.

- [ ] **E1.** Un perfil `test` que cambia Redis por un mapa en memoria. `src/test/resources/application-test.yml`:

  ```yaml
  spring:
    cache:
      # ConcurrentMapCacheManager: @Cacheable/@CacheEvict funcionan igual, pero en un mapa en memoria.
      type: simple
  management:
    health:
      redis:
        enabled: false   # sin Redis en las pruebas: /actuator/health no debe quedar DOWN por él
  ```

  Y `src/test/resources/config/application.yml`, que activa `dev` + `test` **solo en las pruebas** (lo que está en `config/` gana a la raíz del classpath):

  ```yaml
  spring:
    profiles:
      active: dev,test
  ```

- [ ] **E2.** `CategoriaCacheTest`: demuestra que la caché funciona **sin Redis ni Oracle**. Lo que importa es el **proxy**, no dónde se guarda:

  ```java
  @SpringJUnitConfig(CategoriaCacheTest.Config.class)
  class CategoriaCacheTest {

      @Configuration
      @EnableCaching
      static class Config {
          @Bean CategoriaRepository categoriaRepository() { return mock(CategoriaRepository.class); }
          @Bean ProductoRepository productoRepository() { return mock(ProductoRepository.class); }
          @Bean CacheManager cacheManager() { return new ConcurrentMapCacheManager("categorias", "categoria"); }

          @Bean
          CategoriaService categoriaService(CategoriaRepository categorias, ProductoRepository productos) {
              return new CategoriaServiceImpl(categorias, productos, new CategoriaMapperImpl());
          }
      }

      @Autowired private CategoriaService service;          // es el proxy con la caché
      @Autowired private CategoriaRepository categoriaRepository;

      @Test
      void listar_laSegundaLlamadaNoConsultaElRepositorio() {
          List<CategoriaResponse> primera = service.listar();    // fallo (miss): va a la base
          List<CategoriaResponse> segunda = service.listar();    // acierto (hit): sale de la caché

          verify(categoriaRepository, times(1)).findAll(any(Sort.class));
          assertThat(segunda).isEqualTo(primera).extracting(CategoriaResponse::nombre).containsExactly("Bebidas");
      }
      // + obtener_cacheaPorId, crear_vaciaLaListaYLaSiguienteLecturaVuelveALaBase,
      //   actualizar_quitaLaCategoriaDeLaCacheYTambienLaLista (en la rama)
  }
  ```

  Copia la clase completa de la [rama `semana-13`](https://github.com/upeu271/271-LP2-corp-sales/blob/semana-13/sales-backend/src/test/java/pe/edu/upeu/sales/catalogo/categoria/service/CategoriaCacheTest.java): el `@BeforeEach` limpia las cachés y prepara los mocks.

- [ ] **E3.** `CategoriaCacheSerializacionTest` y `VentaCacheSerializacionTest`: escriben y leen con la **misma** configuración que usa Redis y comprueban que vuelve el mismo `record` (no un `LinkedHashMap`). El núcleo de la primera:

  ```java
  RedisCacheConfiguration config = CategoriaCacheConfig.json(mapper,
          mapper.getTypeFactory().constructCollectionType(List.class, CategoriaResponse.class),
          Duration.ofMinutes(30));
  // Stream.toList() devuelve una lista inmutable interna de Java: el caso que rompe al serializador genérico.
  List<CategoriaResponse> lista = Stream.of(new CategoriaResponse(1L, "Bebidas", "Gaseosas, jugos y agua")).toList();

  ByteBuffer bytes = config.getValueSerializationPair().write(lista);
  String json = StandardCharsets.UTF_8.decode(bytes.duplicate()).toString();
  Object leida = config.getValueSerializationPair().read(bytes);

  assertThat(json).isEqualTo("[{\"id\":1,\"nombre\":\"Bebidas\",\"descripcion\":\"Gaseosas, jugos y agua\"}]");
  assertThat(((List<?>) leida).getFirst()).isInstanceOf(CategoriaResponse.class);   // no un LinkedHashMap
  assertThat(config.getKeyPrefixFor("categorias")).isEqualTo("sales::categorias::");
  ```

- [ ] **E4.** Corre todo **con Redis detenido**, para demostrar que no hace falta:

  ```bash
  docker stop sales-redis
  ./mvnw -q clean verify
  docker start sales-redis
  ```

> [!TIP]
> **Punto de control E.** `BUILD SUCCESS` con **113 pruebas en 19 clases** (107 de las semanas anteriores + 6 nuevas: `CategoriaCacheTest` 4, `CategoriaCacheSerializacionTest` 1, `VentaCacheSerializacionTest` 1), `ModularityTests` incluida. En el log: `The following 2 profiles are active: "dev", "test"`. Las pruebas de contexto completo **siguen necesitando Oracle**.

### Bloque F · El perfil `prod`

- [ ] **F1.** Crea `src/main/resources/application-prod.yml`. Copia el [archivo completo de la rama](https://github.com/upeu271/271-LP2-corp-sales/blob/semana-13/sales-backend/src/main/resources/application-prod.yml); estas son sus partes clave:

  ```yaml
  # Regla: aquí NO hay contraseñas ni hosts reales; todo llega por variables de entorno. Si falta una
  # obligatoria (DB_USERNAME, DB_PASSWORD) la aplicación NO arranca: mejor fallar al inicio que a medias.
  spring:
    datasource:
      url: jdbc:oracle:thin:@${DB_HOST:oracle}:${DB_PORT:1521}/${DB_NAME:FREEPDB1}
      username: ${DB_USERNAME}
      password: ${DB_PASSWORD}
      hikari:
        pool-name: sales-pool
        maximum-pool-size: ${DB_POOL_MAX:10}
        minimum-idle: ${DB_POOL_MIN:2}
        # Hikari recibe MILISEGUNDOS (long): "5s" aquí no arranca (NumberFormatException).
        connection-timeout: 5000   # si no hay conexión libre en 5 s, error (no colgar la petición)
        idle-timeout: 300000       # 5 min
        max-lifetime: 1500000      # 25 min
    jpa:
      open-in-view: false
      show-sql: false
      hibernate:
        ddl-auto: validate
    data:
      redis:
        host: ${REDIS_HOST:redis}
        port: ${REDIS_PORT:6379}
        password: ${REDIS_PASSWORD:}
        connect-timeout: 1s
        timeout: 500ms
    lifecycle:
      timeout-per-shutdown-phase: 20s

  server:
    compression:
      enabled: true
      mime-types: application/json,application/problem+json,text/plain
      min-response-size: 1KB
    forward-headers-strategy: framework   # detrás de nginx: respeta X-Forwarded-*
    shutdown: graceful
    error:
      include-stacktrace: never

  springdoc:
    api-docs:
      enabled: false
    swagger-ui:
      enabled: false

  management:
    endpoints:
      web:
        exposure:
          include: health,info
    endpoint:
      health:
        show-details: never
        probes:
          enabled: true
        group:
          readiness:
            # "Listo" = la app arrancó y Oracle responde. Redis NO está: si cae, la API sigue (más lenta).
            include: readinessState,db

  logging:
    structured:
      format:
        console: ecs
  ```

  > [!WARNING]
  > `endpoint:` → `health:` aparece **una sola vez**. Si agregas el `group.readiness` en un segundo bloque `health:`, el contenedor no arranca (`found duplicate key health`). Le pasó a la rama; está en [¿Te atascaste?](#-te-atascaste).

- [ ] **F2.** `logback-spring.xml`: en `prod`, **solo** consola y en JSON. Con un `logback-spring.xml` propio, `logging.structured.format.console: ecs` no se aplica sola: hay que incluir el *appender* estructurado de Spring Boot.

  ```xml
  <configuration>
      <include resource="org/springframework/boot/logging/logback/defaults.xml"/>

      <!-- PRODUCCIÓN: una línea JSON por evento en la consola. En un contenedor los logs van a stdout. -->
      <springProfile name="prod">
          <include resource="org/springframework/boot/logging/logback/structured-console-appender.xml"/>
          <root level="INFO">
              <appender-ref ref="CONSOLE"/>
          </root>
      </springProfile>

      <!-- Desarrollo y pruebas: lo de siempre (consola legible + logs/sales.log de la semana 5). -->
      <springProfile name="!prod">
          <!-- ... el contenido anterior, sin cambios ... -->
      </springProfile>
  </configuration>
  ```

- [ ] **F3.** Versión y fecha de build en `/actuator/info`: en el `pom.xml`, dentro del `spring-boot-maven-plugin`:

  ```xml
  <executions>
      <execution>
          <goals>
              <goal>build-info</goal>
          </goals>
      </execution>
  </executions>
  ```

> [!TIP]
> **Punto de control F.** `./mvnw -q -DskipTests package` termina bien y el jar trae `META-INF/build-info.properties`. El perfil `prod` lo vas a probar dentro de Docker en el Bloque J.

### Bloque G · La imagen del backend

- [ ] **G1.** `sales-backend/.dockerignore`, para no enviar a `docker build` basura ni secretos:

  ```text
  target/
  logs/
  db/
  .idea/
  .vscode/
  *.iml
  .git
  compose-dev.yml
  Dockerfile
  README.md
  HELP.md
  .mvn/wrapper/maven-wrapper.jar
  ```

- [ ] **G2.** `sales-backend/Dockerfile`:

  ```dockerfile
  # syntax=docker/dockerfile:1
  ############################ 1) build ############################
  FROM eclipse-temurin:21-jdk-alpine AS build
  WORKDIR /workspace

  # Primero solo lo que define las dependencias: si cambia el código pero no el pom.xml, Docker reutiliza
  # esta capa y no vuelve a descargar medio internet.
  COPY mvnw pom.xml ./
  COPY .mvn .mvn
  RUN chmod +x mvnw && ./mvnw -B -q dependency:go-offline

  COPY src src
  RUN ./mvnw -B -q package -DskipTests \
   && mkdir extraido \
   && java -Djarmode=tools -jar target/sales-backend-*.jar extract --layers --launcher --destination extraido

  ############################ 2) runtime ############################
  FROM eclipse-temurin:21-jre-alpine
  WORKDIR /app

  # Nunca como root.
  RUN addgroup -S sales && adduser -S -G sales sales

  # Una capa por grupo, de la que menos cambia a la que más cambia.
  COPY --from=build /workspace/extraido/dependencies/ ./
  COPY --from=build /workspace/extraido/spring-boot-loader/ ./
  COPY --from=build /workspace/extraido/snapshot-dependencies/ ./
  COPY --from=build /workspace/extraido/application/ ./

  USER sales
  EXPOSE 8080
  ENV SPRING_PROFILES_ACTIVE=prod \
      JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75 -XX:+ExitOnOutOfMemoryError"

  # wget viene en Alpine (curl no). readiness = la app arrancó y Oracle responde.
  HEALTHCHECK --interval=10s --timeout=3s --start-period=60s --retries=5 \
    CMD wget -qO- http://localhost:8080/actuator/health/readiness || exit 1

  ENTRYPOINT ["java", "org.springframework.boot.loader.launch.JarLauncher"]
  ```

  ¿Por qué `-DskipTests`? Las pruebas necesitan Oracle, que no existe dentro de `docker build`. Las corres **antes**, en el Bloque E (o en el CI).

- [ ] **G3.** Constrúyela (la primera vez tarda varios minutos):

  ```bash
  docker build -t sales-backend:semana-13 .
  ```

> [!TIP]
> **Punto de control G.** `docker images` muestra `sales-backend:semana-13` con unos **468 MB** (JRE 21 Alpine + capas: dependencias 90.2 MB, `spring-boot-loader` 696 kB, `snapshot-dependencies` 4 kB, `application` 680 kB). La etapa de build, medida aparte con `--target build`, pesaba **1.27 GB**: eso es lo que **no** viaja. Si cambias una línea de Java y reconstruyes, solo se rehace la última capa.

### Bloque H · El frontend listo para producción

- [ ] **H1.** Mide el punto de partida con `npx ng build` (rama `semana-12`):

  ```text
  Initial chunk files | Names         |  Raw size | Estimated transfer size
  main-KYTAIKEC.js    | main          | 503.73 kB |               123.63 kB
  styles-T666RWVS.css | styles        |   8.62 kB |                 1.41 kB
                      | Initial total | 512.35 kB |               125.04 kB
  ```

  ¿Qué hay en esos 503 kB? Con `npx ng build --stats-json` y `dist/sales-frontend/browser-stats.json` la rama encontró `@angular/core` 187.5 kB, **`@angular/cdk` 116.0 kB**, **`@angular/material` 95.7 kB**, router 95.5 kB… Las rutas ya eran todas *lazy* (`loadComponent`), así que ¿por qué CDK y Material en el bundle **inicial**? La cadena: `authInterceptor`/`errorInterceptor` → `NotificacionService` → `MatSnackBar` (overlay de CDK, portal, a11y…). Los interceptores se registran en `app.config.ts`, así que todo lo que importan se descarga **antes de mostrar incluso el login**.

- [ ] **H2.** `shared/notificacion/notificacion-service.ts`: el snackbar se carga con `import()` **la primera vez que hay algo que avisar**:

  ```ts
  import { Injectable, Injector, inject } from '@angular/core';
  import type { MatSnackBar, MatSnackBarConfig } from '@angular/material/snack-bar';

  @Injectable({ providedIn: 'root' })
  export class NotificacionService {
    private readonly injector = inject(Injector);
    private snackBar?: Promise<MatSnackBar>;

    exito(mensaje: string): void {
      this.abrir(mensaje, 'OK', { duration: 3000 });
    }

    error(mensaje: string): void {
      this.abrir(mensaje, 'Cerrar', { duration: 8000, panelClass: 'snack-error' });
    }

    private abrir(mensaje: string, accion: string, config: MatSnackBarConfig): void {
      this.snackBar ??= import('@angular/material/snack-bar').then((m) =>
        this.injector.get(m.MatSnackBar),
      );
      void this.snackBar.then((snackBar) => snackBar.open(mensaje, accion, config));
    }
  }
  ```

  `import type` solo trae los **tipos** (se borra al compilar). `??=` hace que el `import()` ocurra **una vez**: las siguientes llamadas reutilizan la misma promesa. La API pública (`exito`, `error`) no cambia, así que ningún componente se entera.

- [ ] **H3.** Baja el presupuesto en `angular.json` para que **nadie** vuelva a engordar el bundle sin darse cuenta:

  ```json
  {
    "type": "initial",
    "maximumWarning": "400kB",
    "maximumError": "500kB"
  }
  ```

- [ ] **H4.** `src/environments/environment.ts` (producción): mismo origen.

  ```ts
  // Semana 13: apiBaseUrl vacía = MISMO origen que la SPA. nginx sirve la SPA en http://localhost:8088
  // y reenvía /api/** al backend, así que el navegador llama a "/api/v1/..." sin CORS.
  export const environment = {
    production: true,
    apiBaseUrl: '',
  };
  ```

- [ ] **H5.** **Cuidado con el interceptor.** El `necesitaToken` de la semana 11 hacía `req.url.startsWith(environment.apiBaseUrl)`. Con `apiBaseUrl: ''`, `startsWith('')` es **siempre `true`**: el Bearer viajaría a **cualquier** dominio (un CDN, una API de terceros). La rama lo arregló con una función pura y probada, en `core/interceptors/auth-interceptor.ts`:

  ```ts
  /**
   * Ruta de la petición dentro de NUESTRO backend, o null si va a otro sitio.
   * - apiBaseUrl = 'http://localhost:8080' (desarrollo): la URL debe empezar con esa base.
   * - apiBaseUrl = '' (producción): solo rutas relativas '/api/...' ('//cdn...' tampoco es relativa).
   */
  export function rutaDelBackend(url: string, base = environment.apiBaseUrl): string | null {
    if (base) {
      return url.startsWith(base) ? url.slice(base.length) : null;
    }
    return url.startsWith('/') && !url.startsWith('//') ? url : null;
  }

  function necesitaToken(req: HttpRequest<unknown>): boolean {
    // Solo a NUESTRO backend: el token no debe viajar a otros dominios (CDN, APIs de terceros).
    const ruta = rutaDelBackend(req.url)?.split('?')[0];
    return ruta !== undefined && !SIN_TOKEN.includes(ruta);
  }
  ```

  Y sus pruebas en `auth-interceptor.spec.ts`:

  ```ts
  describe('rutaDelBackend (semana 13)', () => {
    it('con apiBaseUrl absoluta (desarrollo) solo reconoce URLs de esa base', () => {
      const base = 'http://localhost:8080';
      expect(rutaDelBackend('http://localhost:8080/api/v1/productos?page=0', base)).toBe('/api/v1/productos?page=0');
      expect(rutaDelBackend('https://cdn.ejemplo.com/x.json', base)).toBeNull();
    });

    it('con apiBaseUrl vacía (producción detrás de nginx) solo reconoce rutas relativas', () => {
      expect(rutaDelBackend('/api/v1/productos', '')).toBe('/api/v1/productos');
      expect(rutaDelBackend('https://cdn.ejemplo.com/x.json', '')).toBeNull();
      expect(rutaDelBackend('//cdn.ejemplo.com/x.json', '')).toBeNull();
    });
  });
  ```

  ¿`//cdn.ejemplo.com/x.json`? Es una URL **relativa al protocolo**: el navegador la convierte en `https://cdn.ejemplo.com/x.json`. Empieza con `/`, pero no es tuya.

- [ ] **H6.** Agrega `notificacion-service.spec.ts` (en la rama): comprueba que `open` **no** se llama de inmediato (el `import()` todavía no termina) y que después se llama con `'OK', { duration: 3000 }`. Luego mide otra vez:

  ```bash
  npx ng test --watch=false
  npx ng build
  ```

Así queda el frontend de esta semana:

```mermaid
classDiagram
  direction LR
  class authInterceptor {
    <<HttpInterceptorFn>>
    -necesitaToken(HttpRequest req) boolean
  }
  class rutaDelBackend {
    <<función pura>>
    +rutaDelBackend(string url, string base) string o null
  }
  class environment {
    production = true
    apiBaseUrl = ''
  }
  class NotificacionService {
    -Injector injector
    -Promise~MatSnackBar~ snackBar
    +exito(string mensaje) void
    +error(string mensaje) void
    -abrir(string mensaje, string accion, MatSnackBarConfig config) void
  }
  class MatSnackBar {
    <<chunk snack-bar, carga diferida>>
    +open(string mensaje, string accion, MatSnackBarConfig config)
  }
  class errorInterceptor {
    <<HttpInterceptorFn>>
  }
  authInterceptor --> rutaDelBackend : decide si va el Bearer
  rutaDelBackend ..> environment : base por defecto
  authInterceptor --> NotificacionService : 401 y 403
  errorInterceptor --> NotificacionService
  NotificacionService ..> MatSnackBar : import() la primera vez
```

> [!TIP]
> **Punto de control H.** **117 pruebas** en verde (114 de la semana 11 + `rutaDelBackend` ×2 + `NotificacionService` ×1) y el build sin avisos con el presupuesto nuevo:
>
> ```text
> Initial chunk files | Names         |  Raw size | Estimated transfer size
> main-J5APWYWE.js    | main          | 344.13 kB |                93.46 kB
> styles-T666RWVS.css | styles        |   8.62 kB |                 1.41 kB
>                     | Initial total | 352.75 kB |                94.87 kB
> ```
>
> **−160 kB** de `main`. Después del cambio, CDK quedó en 2.9 kB y Material en 15.1 kB dentro de `main` (lo que queda es el token `MAT_ICON_DEFAULT_OPTIONS` de `app.config.ts`). El snackbar aparece como un chunk aparte.

> [!CAUTION]
> **Mide antes de "optimizar".** La rama probó también `@defer (on idle)` alrededor de las tablas del reporte (`venta-reporte.html`). Resultado: `main` **subió** de 344.07 kB a **374.17 kB** por el runtime de `@defer`, y el chunk `venta-reporte` quedó igual (9.11 kB) porque `MatTable` ya vivía en un chunk compartido con las otras listas. No aportaba nada: se revirtió.

### Bloque I · La imagen del frontend con nginx

- [ ] **I1.** `sales-frontend/.dockerignore`:

  ```text
  node_modules/
  dist/
  .angular/
  coverage/
  .git
  .vscode/
  .idea/
  Dockerfile
  README.md
  ```

- [ ] **I2.** `sales-frontend/Dockerfile`:

  ```dockerfile
  # syntax=docker/dockerfile:1
  ############################ 1) build ############################
  FROM node:22-alpine AS build
  WORKDIR /app

  # Primero solo package*.json: si no cambian las dependencias, Docker reutiliza la capa de npm ci.
  COPY package.json package-lock.json ./
  RUN npm ci --no-audit --no-fund

  COPY . .
  RUN npx ng build --configuration production

  ############################ 2) runtime ############################
  FROM nginx:1.27-alpine

  # La imagen oficial procesa /etc/nginx/templates/*.template con envsubst al arrancar:
  # ${BACKEND_URL} se reemplaza por el valor de la variable de entorno (las variables de nginx como $uri no).
  COPY nginx.conf /etc/nginx/templates/default.conf.template
  COPY --from=build /app/dist/sales-frontend/browser /usr/share/nginx/html

  ENV BACKEND_URL=http://backend:8080
  EXPOSE 80

  HEALTHCHECK --interval=10s --timeout=3s --retries=3 \
    CMD wget -qO /dev/null http://127.0.0.1/ || exit 1
  ```

- [ ] **I3.** `sales-frontend/nginx.conf` (completo en la [rama](https://github.com/upeu271/271-LP2-corp-sales/blob/semana-13/sales-frontend/nginx.conf)). Las cuatro decisiones importantes:

  ```nginx
  server {
      listen 80;
      root /usr/share/nginx/html;
      server_tokens off;

      add_header X-Content-Type-Options "nosniff" always;
      add_header X-Frame-Options "DENY" always;
      add_header Referrer-Policy "strict-origin-when-cross-origin" always;

      gzip on;
      gzip_vary on;
      gzip_comp_level 6;
      gzip_min_length 1024;
      gzip_proxied any;   # también comprime las respuestas que vienen del backend
      gzip_types text/plain text/css application/javascript application/json application/problem+json image/svg+xml;

      # 1) Proxy inverso. Con proxy_pass a una VARIABLE, nginx vuelve a resolver "backend" cada 10 s
      #    con el DNS interno de Docker; con la URL fija la resolvería UNA vez al arrancar.
      resolver 127.0.0.11 valid=10s ipv6=off;
      location /api/ {
          set $backend ${BACKEND_URL};
          proxy_pass $backend;   # sin ruta al final: se reenvía la URI original (/api/v1/...)
          proxy_set_header Host $host;
          proxy_set_header X-Real-IP $remote_addr;
          proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
          proxy_set_header X-Forwarded-Proto $scheme;
          proxy_connect_timeout 5s;
          proxy_read_timeout 30s;
          client_max_body_size 1m;
      }

      # 2) Archivos con hash: un año en la caché del navegador. Si no existen, 404 (no index.html).
      location ~* "-[A-Za-z0-9_-]{8}\.(js|css)$" {
          add_header Cache-Control "public, max-age=31536000, immutable";
          add_header X-Content-Type-Options "nosniff" always;
          try_files $uri =404;
      }

      # 3) index.html NUNCA se cachea: siempre se pide de nuevo para descubrir los hash de la versión nueva.
      location = /index.html {
          add_header Cache-Control "no-cache";
          add_header X-Content-Type-Options "nosniff" always;
          add_header X-Frame-Options "DENY" always;
      }

      # 4) Fallback de la SPA: /ventas/7 no es un archivo; responde index.html y Angular resuelve la ruta.
      location / {
          try_files $uri $uri/ /index.html;
      }
  }
  ```

  > [!WARNING]
  > Un `add_header` dentro de un `location` **anula todos** los `add_header` del `server`. Por eso `X-Content-Type-Options` y `X-Frame-Options` se repiten en los `location` que agregan su propio `Cache-Control`.

- [ ] **I4.** Constrúyela: `docker build -t sales-frontend:semana-13 .`

> [!TIP]
> **Punto de control I.** `sales-frontend:semana-13` pesa **77.4 MB**: nginx Alpine + **1.24 MB** de la SPA + 20 kB de `nginx.conf`. La etapa de build (Node + `node_modules` + fuentes) pesaba **1.06 GB**.

### Bloque J · Toda la pila con `docker compose`

- [ ] **J1.** Crea la carpeta `deploy/` en la raíz del repositorio con su `.gitignore` (los secretos **nunca** van al repo):

  ```text
  .env
  secrets/
  ```

  `deploy/.env.example` (este sí va al repo, como plantilla):

  ```text
  # Copia este archivo como .env (git lo ignora) y cambia los valores.
  ORACLE_PASSWORD=CambiaEstaClave_2026
  DB_PASSWORD=CambiaEstaClave_2026
  # Opcional: TTL de la caché de categorías (30m por defecto)
  # SALES_CACHE_TTL_CATEGORIAS=1h
  ```

  `deploy/generar-claves.sh` (el par RSA del JWT de **este** servidor):

  ```sh
  #!/bin/sh
  set -e
  cd "$(dirname "$0")"
  mkdir -p secrets
  if [ -f secrets/jwt-private.pem ]; then
    echo "secrets/jwt-private.pem ya existe: no se sobrescribe (borrarlo invalida todas las sesiones)."
    exit 0
  fi
  openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:2048 -out secrets/jwt-private.pem   # PKCS#8
  openssl pkey -in secrets/jwt-private.pem -pubout -out secrets/jwt-public.pem                 # X.509
  chmod 644 secrets/jwt-private.pem secrets/jwt-public.pem   # el usuario "sales" del contenedor debe leerlas
  echo "Listo: secrets/jwt-private.pem y secrets/jwt-public.pem"
  ```

  > [!NOTE]
  > `chmod 644` es para que el usuario `sales` del contenedor pueda leer la clave en Docker Desktop. En un servidor real se ajustaría el dueño o el grupo, o se usaría un gestor de secretos.

- [ ] **J2.** `deploy/compose.yml`. Copia el [archivo completo](https://github.com/upeu271/271-LP2-corp-sales/blob/semana-13/deploy/compose.yml); estas son las partes que importan:

  ```yaml
  name: sales-prod

  services:
    oracle:
      image: gvenzl/oracle-free:23-slim
      restart: unless-stopped
      environment:
        ORACLE_PASSWORD: ${ORACLE_PASSWORD:?Define ORACLE_PASSWORD en deploy/.env}
        APP_USER: SALES_APP
        APP_USER_PASSWORD: ${DB_PASSWORD:?Define DB_PASSWORD en deploy/.env}
        TZ: America/Lima
      volumes:
        - oracle-data:/opt/oracle/oradata
        - ../sales-backend/db:/container-entrypoint-initdb.d:ro   # mismos scripts de desarrollo
      healthcheck:
        test: ["CMD", "healthcheck.sh"]
        interval: 10s
        timeout: 5s
        retries: 30
        start_period: 90s

    redis:
      image: redis:7.4-alpine
      restart: unless-stopped
      # Es solo una caché: sin persistencia en disco y con tope de memoria; al llenarse descarta lo menos usado.
      command: ["redis-server", "--save", "", "--appendonly", "no",
                "--maxmemory", "64mb", "--maxmemory-policy", "allkeys-lru"]
      healthcheck:
        test: ["CMD", "redis-cli", "ping"]
        interval: 5s
        timeout: 3s
        retries: 5

    backend:
      build: ../sales-backend
      image: sales-backend:semana-13
      restart: unless-stopped
      depends_on:
        oracle:
          condition: service_healthy
        redis:
          condition: service_healthy
      environment:
        SPRING_PROFILES_ACTIVE: prod
        TZ: America/Lima
        DB_HOST: oracle
        DB_USERNAME: SALES_APP
        DB_PASSWORD: ${DB_PASSWORD}
        REDIS_HOST: redis
        SALES_CORS_ALLOWED_ORIGINS: http://localhost:8088
        SALES_JWT_CLAVEPRIVADA: file:/run/secrets/jwt-private.pem
        SALES_JWT_CLAVEPUBLICA: file:/run/secrets/jwt-public.pem
        SALES_CACHE_TTL_CATEGORIAS: ${SALES_CACHE_TTL_CATEGORIAS:-30m}
      secrets:
        - jwt-private.pem
        - jwt-public.pem
      # Sin "ports": el backend solo es accesible dentro de la red de compose (desde nginx).
      deploy:
        resources:
          limits:
            memory: 768m
      healthcheck:
        test: ["CMD-SHELL", "wget -qO- http://localhost:8080/actuator/health/readiness || exit 1"]
        interval: 10s
        timeout: 3s
        retries: 10
        start_period: 60s

    frontend:
      build: ../sales-frontend
      image: sales-frontend:semana-13
      restart: unless-stopped
      depends_on:
        backend:
          condition: service_healthy
      environment:
        BACKEND_URL: http://backend:8080
      ports:
        - "8088:80"

  secrets:
    jwt-private.pem:
      file: ./secrets/jwt-private.pem
    jwt-public.pem:
      file: ./secrets/jwt-public.pem

  volumes:
    oracle-data:
  ```

  El orden de arranque **no** lo decide el orden del archivo: lo deciden los `depends_on` con `condition: service_healthy`, y cada `healthcheck` dice qué significa "sano":

  ```mermaid
  flowchart LR
    O["oracle<br/>healthcheck.sh"] -->|"service_healthy"| K["backend<br/>wget /actuator/health/readiness<br/>(app arrancó + Oracle responde)"]
    R["redis<br/>redis-cli ping"] -->|"service_healthy"| K
    K -->|"service_healthy"| F["frontend<br/>wget http://127.0.0.1/"]
    F --> U(["http://localhost:8088"])
  ```

- [ ] **J3.** Levanta todo:

  ```bash
  cd deploy
  cp .env.example .env          # y cambia las contraseñas
  ./generar-claves.sh
  docker compose up -d --build
  docker compose ps
  ```

  ```text
  NAME                    IMAGE                        SERVICE    STATUS                     PORTS
  sales-prod-backend-1    sales-backend:semana-13      backend    Up 10 seconds (healthy)    8080/tcp
  sales-prod-frontend-1   sales-frontend:semana-13     frontend   Up (health: starting)      0.0.0.0:8088->80/tcp
  sales-prod-oracle-1     gvenzl/oracle-free:23-slim   oracle     Up 4 minutes (healthy)
  sales-prod-redis-1      redis:7.4-alpine             redis      Up 4 minutes (healthy)     6379/tcp
  ```

  Fíjate en la columna **PORTS**: solo el frontend tiene `0.0.0.0:8088->80`. `8080/tcp` y `6379/tcp` son puertos **internos**. En la rama, el backend arrancó en el contenedor en `Started SalesBackendApplication in 4.901 seconds`, y con la pila detenida y el volumen de Oracle ya creado, `time docker compose up -d --wait` tardó **27.25 s** hasta tener todo `healthy`.

- [ ] **J4.** Prueba por **nginx** (puerto 8088), como lo haría el navegador:

  ```bash
  curl -s -X POST http://localhost:8088/api/v1/auth/login -H "Content-Type: application/json" \
    -d '{"username":"vendedor","password":"vende123"}'
  ```

  ```text
  {"accessToken": "eyJraWQiOiItU3Rqampr…", "tokenType": "Bearer", "expiresIn": 900, "refreshToken": "eyJraWQiOiItU3Rqampr…", "usuario": {"id": 3, "username": "vendedor", "email": "vendedor@minimarket.pe", "nombre": "Valeria Vendedora", "activo": true, "roles": ["VENDEDOR"]}}
  ```

  Una venta y un error de stock (salidas reales):

  ```text
  POST /api/v1/ventas {"detalles":[{"productoId":1,"cantidad":2},{"productoId":3,"cantidad":1}]}
  HTTP 201 {"id":8,"fecha":"2026-12-07T18:54:24.546650969","estado":"REGISTRADA","total":25.5,"vendedor":"vendedor",...}

  POST /api/v1/ventas {"detalles":[{"productoId":3,"cantidad":999}]}
  HTTP 409 {"status":409,"error":"Conflict","message":"Stock insuficiente para Arroz extra 5 kg: disponible 38, solicitado 999","path":"/api/v1/ventas"}
  ```

- [ ] **J5.** Abre <http://localhost:8088/ventas> **sin sesión**: el guard te lleva a `/login?returnUrl=%2Fventas`. Inicia sesión como `vendedor` y registra una venta. Así se ve la SPA servida por nginx en la rama:

  > ![Lista de ventas de Valeria Vendedora en la SPA servida por nginx: ventas 9, 8 y 7 del 07/12/2026 a las 18:55, 18:54 y 18:52, todas REGISTRADAS, y más abajo la venta 3 ANULADA](img/semana-13/01-ventas-tras-login.png)

  > ![Formulario Nueva venta con Gaseosa 1.5 L, precio S/ 6.90, cantidad 2, subtotal S/ 13.80 y total S/ 13.80](img/semana-13/03-nueva-venta.png)

  > ![Detalle de la Venta N.º 10, 07/12/2026 18:56, REGISTRADA, Gaseosa 1.5 L por 2 a S/ 13.80, con el snackbar "Venta N.º 10 registrada." abajo](img/semana-13/04-venta-registrada.png)

  Ese snackbar **ya no venía en `main`**: se descargó como chunk aparte en el momento de mostrarlo. Abre DevTools → Network: todas las peticiones son `http://localhost:8088/api/...`, mismo origen que la SPA, **sin preflight** `OPTIONS`. Y la consola, vacía.

- [ ] **J6.** La caché en producción y los logs JSON:

  ```bash
  docker compose exec redis redis-cli --scan --pattern "sales::*"
  docker compose logs backend | grep "consulta real"
  ```

  ```text
  sales::categorias::SimpleKey []
  sales::reporte-ventas::SimpleKey [2026-12-07, 2026-12-07]
  {"@timestamp":"2026-12-07T23:55:25.601354553Z","log":{"level":"INFO","logger":"pe.edu.upeu.sales.catalogo.categoria.service.CategoriaServiceImpl"},"process":{"pid":1,"thread":{"name":"http-nio-8080-exec-2"}},"service":{"name":"sales-backend","version":"0.0.1-SNAPSHOT","node":{}},"message":"Listando categorías - consulta real a la base","traceId":"16eb91c2-d2b8-44ac-b493-ffbf043a4d75","ecs":{"version":"8.11"}}
  ```

  Una línea JSON por evento, con el `traceId` de la semana 5 como un campo más: fácil de filtrar con `jq`. Después de registrar una venta, la clave `reporte-ventas` desaparece de Redis.

- [ ] **J7.** Comprueba qué **no** se publica. Desde tu PC y desde dentro de la red de compose:

  | Petición | Resultado real | Por qué |
  |---|---|---|
  | `curl localhost:8088/swagger-ui.html` | `200`, pero `Content-Type: text/html` y `<title>Sistema de Ventas</title>` | Es el `index.html` de la SPA (fallback de nginx), **no** Swagger |
  | `curl localhost:8088/actuator/health` | `200` con `Server: nginx` (otra vez `index.html`) | nginx solo reenvía `/api/` |
  | `curl -m 2 localhost:8082/actuator/health` | Sin respuesta (exit 7) | El backend no tiene puerto publicado |
  | `docker compose exec backend wget -qO- http://localhost:8080/actuator/health` | `{"groups":["liveness","readiness"],"status":"UP"}` | `show-details: never` |
  | `.../actuator/info` sin token / con ADMIN | `401` / `{"app":{"nombre":"Sistema de Ventas","ambiente":"produccion"},"build":{...,"version":"0.0.1-SNAPSHOT",...}}` | `build-info` del pom |
  | `.../actuator/metrics` o `/actuator/env` con ADMIN | `404` | No están en `exposure.include` |
  | `.../swagger-ui.html` y `.../v3/api-docs` en el backend | `404` | `springdoc` deshabilitado |

- [ ] **J8.** Las cabeceras de nginx:

  ```bash
  curl -s -I http://localhost:8088/
  curl -s -I -H 'Accept-Encoding: gzip' http://localhost:8088/main-J5APWYWE.js   # usa el nombre de TU build
  ```

  ```text
  HTTP/1.1 200 OK | Content-Type: text/html | Cache-Control: no-cache | X-Content-Type-Options: nosniff | X-Frame-Options: DENY
  HTTP/1.1 200 OK | Cache-Control: public, max-age=31536000, immutable | Content-Encoding: gzip
  ```

  `main-J5APWYWE.js` pesa **344128 bytes** sin comprimir y **106943** con gzip. `/ventas/8` responde `200` con `index.html` (fallback), pero `/main-NOEXISTE.js` responde `404`: un archivo con hash que no existe **no** debe caer en `index.html`. El JSON de `/api/v1/productos?size=50` baja de 909 a 354 bytes con gzip.

  > [!NOTE]
  > ¿Por qué 107 kB y no los 93 kB que estimó `ng build`? Angular estima con la compresión máxima; nginx usa `gzip_comp_level 6`, que gasta menos CPU por petición.

- [ ] **J9.** Apaga la pila **sin** borrar la base: `docker compose down`. Con `down -v` también borrarías el volumen `sales-prod_oracle-data` y todas las ventas de "producción". En la rama, tras reiniciar la pila, las ventas seguían: `ventas tras reiniciar la pila: 10 [10, 9, 8, 7, 6]`.

> [!TIP]
> **Punto de control J.** `docker compose ps` muestra los 4 servicios `(healthy)`, la SPA funciona en <http://localhost:8088> con los tres usuarios, `docker stats` muestra el backend dentro de su límite (en la rama, `440.3MiB / 768MiB`), y `docker exec sales-prod-backend-1 id` responde `uid=100(sales) gid=101(sales) groups=101(sales)`: no es root.

## 🆘 ¿Te atascaste?

<details>
<summary><b><code>ModularityTests</code>: <i>Module 'root:pe.edu.upeu.sales' depends on non-exposed type ...CategoriaResponse within module 'catalogo'!</i></b></summary>

Es el primer error de la rama. La primera versión tenía **un solo** `CacheConfig` en el paquete raíz, con los `JavaType` de `CategoriaResponse` y `VentaReporte`:

```text
- Module 'root:pe.edu.upeu.sales' depends on non-exposed type pe.edu.upeu.sales.catalogo.categoria.dto.CategoriaResponse within module 'catalogo'!
Method <pe.edu.upeu.sales.CacheConfig.cachesSales(...)> references class object <...CategoriaResponse> in (CacheConfig.java:60)
- Module 'root:pe.edu.upeu.sales' depends on non-exposed type pe.edu.upeu.sales.ventas.venta.dto.VentaReporte within module 'ventas'!
```

Solución: cada módulo registra **sus** cachés con su propio `RedisCacheManagerBuilderCustomizer` (`CategoriaCacheConfig`, `VentaCacheConfig`) y la raíz solo deja las reglas comunes. Spring Boot aplica **todos** los customizers que encuentre.
</details>

<details>
<summary><b><code>SerializationException: Could not read JSON: Unexpected token (START_OBJECT), expected VALUE_STRING</code>, o <code>ClassCastException</code> con <code>LinkedHashMap</code></b></summary>

Estás usando el serializador "genérico" (`GenericJacksonJsonRedisSerializer`). La rama lo probó de dos formas con Jackson 3:

- **Con** `enableUnsafeDefaultTyping()`: guarda `[{"@class":"pe.edu.upeu.sales.catalogo.categoria.dto.CategoriaResponse",...}]` y al leer falla con `Unexpected token (START_OBJECT), expected VALUE_STRING: need String, Number of Boolean value that contains type id (for subtype of java.lang.Object)`. La lista raíz que crea `Stream.toList()` no lleva tipo.
- **Sin** tipos: lee `[{id=1, nombre=Bebidas, ...}]` como `LinkedHashMap`, y el controller fallaría con `ClassCastException`.

Solución: `JacksonJsonRedisSerializer` con el `JavaType` exacto de cada caché (Bloque B). Además es más seguro: el JSON de Redis no decide qué clase se instancia.
</details>

<details>
<summary><b>Al arrancar: <code>Spring Data Redis - Could not safely identify store assignment for repository candidate interface ...CategoriaRepository</code> (varias veces)</b></summary>

Con dos módulos de Spring Data en el classpath (JPA y Redis), Spring entra en modo estricto y revisa cada repositorio para saber de cuál es. En la rama salió ×5. No es un error, pero ensucia el log. Como Redis solo se usa como caché, apaga sus repositorios: `spring.data.redis.repositories.enabled: false` (Bloque A3).
</details>

<details>
<summary><b>El contenedor del backend se reinicia en bucle: <code>found duplicate key health</code></b></summary>

```text
ERROR org.springframework.boot.SpringApplication -- Application run failed
while constructing a mapping in 'reader', line 67, column 5:  health:
found duplicate key health  in 'reader', line 71, column 5:  health:
```

En `application-prod.yml` se había agregado `management.endpoint.health.group.readiness` en un **segundo** bloque `health:`. Dato curioso: un validador de YAML en Python (PyYAML) lo aceptó en silencio y se quedó con el último; SnakeYAML, el de Spring, lo rechaza. Solución: un solo `health:` con `show-details`, `probes` y `group` adentro. Para ver el error: `docker compose logs backend`.
</details>

<details>
<summary><b><code>Failed to create parent directories for [/app/logs/sales.log]</code> en el contenedor</b></summary>

```text
ERROR in ch.qos.logback.core.rolling.RollingFileAppender[FILE] - Failed to create parent directories for [/app/logs/sales.log]
... openFile(logs/sales.log,true) call failed. java.io.FileNotFoundException: logs/sales.log (No such file or directory)
```

El `logback-spring.xml` de la semana 5 escribe `logs/sales.log`, pero en la imagen el proceso corre como `sales`, sin permiso de escritura en `/app`. Además, en un contenedor los logs **no** van a archivos: van a stdout y Docker los guarda (`docker compose logs`). Y hay un segundo problema escondido: con un `logback-spring.xml` propio, `logging.structured.format.console: ecs` **no se aplica**. Solución: `<springProfile name="prod">` con `structured-console-appender.xml` y `<springProfile name="!prod">` con lo de siempre (Bloque F2).
</details>

<details>
<summary><b><code>Failed to bind properties under 'spring.datasource.hikari.connection-timeout' to long: Value: "5s"</code></b></summary>

```text
Failed to bind properties under 'spring.datasource.hikari.connection-timeout' to long:
    Value: "5s"   Origin: class path resource [application-prod.yml] - 16:27
    Reason: failed to convert java.lang.String to long (caused by java.lang.NumberFormatException: For input string: "5s")
```

Las propiedades de Hikari se enlazan directo a los *setters* de `HikariDataSource`, que reciben **milisegundos** (`long`), no un `Duration` como las de Spring (`timeout: 500ms` de Redis sí funciona). Solución: `5000`, `300000`, `1500000`.
</details>

<details>
<summary><b>Las ventas de Docker salen con 5 horas de más y el reporte "de hoy" no las muestra</b></summary>

La primera venta en Docker se guardó con `"fecha":"2026-12-07T23:52:41"` cuando en Lima eran las 18:52. El contenedor corre en **UTC** y `LocalDateTime.now()` usa la zona de la JVM, que la toma del sistema. Solución: `TZ: America/Lima` en `backend` (y en `oracle`) de `deploy/compose.yml`. La rama corrigió la venta afectada con `UPDATE ... SET FECHA = FECHA - INTERVAL '5' HOUR WHERE ID = 7`.
</details>

<details>
<summary><b>Los <code>.js</code> salen con dos cabeceras <code>Cache-Control</code></b></summary>

```text
Expires: Tue, 07 Dec 2027 23:54:53 GMT
Cache-Control: max-age=31536000
Cache-Control: public, max-age=31536000, immutable
```

Se había usado `expires 1y;` **y** `add_header Cache-Control ...` en el mismo `location`. `expires` genera su propio `Cache-Control`. Solución: solo `add_header`. Y recuerda que un `add_header` dentro de un `location` anula los del `server`.
</details>

<details>
<summary><b><code>/swagger-ui.html</code> "responde 200" en producción</b></summary>

Mira el `Content-Type` (`text/html`) y el `<title>Sistema de Ventas</title>`: es el `index.html` de la SPA. nginx solo reenvía `/api/`; cualquier otra ruta que no sea un archivo cae en el fallback. Para saber la verdad, pregúntale al backend desde dentro de la red: `docker compose exec backend wget -qO- http://localhost:8080/swagger-ui.html` → `404`.
</details>

<details>
<summary><b>Con <code>apiBaseUrl: ''</code>, ¿el token viaja a otros dominios?</b></summary>

Con el `necesitaToken` de la semana 11, **sí**: `req.url.startsWith('')` es siempre `true`. Lo detectó la rama al revisar el interceptor después de cambiar el `environment`. Solución: `rutaDelBackend` (Bloque H5): con base vacía solo acepta rutas que empiezan con `/` y no con `//`. Las dos pruebas nuevas lo dejan fijo.
</details>

<details>
<summary><b>La primera <code>docker compose up --build</code> tarda muchísimo</b></summary>

Es normal la primera vez: en la rama, el backend tardó 487.7 s (casi todo `dependency:go-offline`) y el frontend 231.6 s (`npm ci`). Las siguientes son rápidas porque esas capas quedan en caché: con cambios solo de código o configuración, `docker compose up -d --build` completo tardó entre 15.5 y 20.3 s. Si cada build vuelve a descargar todo, revisa que en el Dockerfile copies `pom.xml` (o `package*.json`) **antes** que `src/`.
</details>

<details>
<summary><b>nginx responde <code>502 Bad Gateway</code> en <code>/api</code></b></summary>

nginx no puede hablar con el backend. Revisa en este orden: `docker compose ps` (¿el backend está `healthy`?), `docker compose logs backend` (¿arrancó?) y que `BACKEND_URL` sea `http://backend:8080`. Si `proxy_pass` tuviera la URL fija, nginx resolvería `backend` **una sola vez** al arrancar, y si el contenedor del backend se recreara con otra IP respondería 502 hasta reiniciar nginx. Por eso la rama usa `resolver 127.0.0.11` + una variable. (En la rama no se llegó a reproducir: al recrear el backend, Docker le volvió a dar la misma IP.)
</details>

## 🏆 Retos por niveles

### 🥉 Básico · El TTL se configura desde afuera

Haz que en producción las categorías duren **1 hora** en Redis **sin recompilar** y demuéstralo con `redis-cli TTL`.

<details>
<summary>Pista</summary>

`deploy/compose.yml` ya pasa `SALES_CACHE_TTL_CATEGORIAS` al backend, y Spring traduce esa variable de entorno a `sales.cache.ttl.categorias` (*relaxed binding*). Mira `deploy/.env.example`.
</details>

<details>
<summary>Solución</summary>

En `deploy/.env`, descomenta `SALES_CACHE_TTL_CATEGORIAS=1h`. Luego:

```bash
docker compose up -d                      # recrea solo el backend (cambió su entorno)
# inicia sesión y pide GET /api/v1/categorias por http://localhost:8088
docker compose exec redis redis-cli TTL "sales::categorias::SimpleKey []"
```

Debe responder un número cercano a **3600** en vez de 1800. La imagen es la misma: solo cambió la configuración. (Este reto no se ejecutó en la rama; si ves 1800, revisa que la variable llegue con `docker compose exec backend env | grep SALES_CACHE`.)
</details>

### 🥈 Intermedio · Redis con contraseña

En la pila de producción, cualquier contenedor de la red interna puede leer y borrar la caché. Ponle contraseña a Redis.

<details>
<summary>Pista</summary>

`application-prod.yml` ya lee `password: ${REDIS_PASSWORD:}`. Faltan tres cosas: que `redis-server` exija la clave, que el backend la reciba y que el **healthcheck** de Redis también la use.
</details>

<details>
<summary>Solución</summary>

En `deploy/.env`: `REDIS_PASSWORD=OtraClave_2026`. En `deploy/compose.yml`:

```yaml
  redis:
    command: ["redis-server", "--save", "", "--appendonly", "no",
              "--maxmemory", "64mb", "--maxmemory-policy", "allkeys-lru",
              "--requirepass", "${REDIS_PASSWORD:?Define REDIS_PASSWORD en deploy/.env}"]
    healthcheck:
      test: ["CMD-SHELL", "redis-cli -a \"$$REDIS_PASSWORD\" --no-auth-warning ping | grep PONG"]
    environment:
      REDIS_PASSWORD: ${REDIS_PASSWORD}

  backend:
    environment:
      REDIS_PASSWORD: ${REDIS_PASSWORD}
```

`$$` escapa el `$` para que lo expanda el shell del contenedor y no compose. Comprueba que `docker compose exec redis redis-cli --scan` ahora responde `NOAUTH Authentication required.` y que la caché sigue funcionando desde el backend (`Listando categorías - consulta real a la base` una sola vez). Si el backend no tuviera la clave, la API **seguiría respondiendo** gracias al `CacheErrorHandler`, pero sin caché: revisa los `WARN`. (No está en la rama; valida cada paso.)
</details>

### 🥇 Avanzado · Cachear el stock bajo sin mostrar datos viejos

`GET /api/v1/productos/stock-bajo` se pide en cada pantalla de productos. Cachéalo, pero con una condición: **ninguna** venta, anulación o edición de producto puede dejar visible un stock viejo.

<details>
<summary>Pista</summary>

¿Quién cambia el stock? `ProductoServiceImpl.crear/actualizar/eliminar` y también `descontarStock`/`reponerStock`, que llama el módulo **ventas**. Si pones el `@CacheEvict` en esos dos métodos (módulo `catalogo`), la invalidación queda dentro del módulo dueño del dato y no hace falta que `ventas` conozca la caché. Declara la caché en un `ProductoCacheConfig` (recuerda `disableCreateOnMissingCache`).
</details>

<details>
<summary>Solución</summary>

```java
// catalogo/producto/service/ProductoServiceImpl.java
static final String STOCK_BAJO = "stock-bajo";

@Override
@Cacheable(STOCK_BAJO)                     // clave = umbral
@Transactional(readOnly = true)
public List<ProductoResponse> listarStockBajo(int umbral) { ... }

@Override
@CacheEvict(value = STOCK_BAJO, allEntries = true)
@Transactional
public void descontarStock(Long id, Integer cantidad) { ... }
// lo mismo en reponerStock, crear, actualizar y eliminar
```

```java
// catalogo/producto/service/ProductoCacheConfig.java
@Configuration
class ProductoCacheConfig {
    @Bean
    RedisCacheManagerBuilderCustomizer cacheDeStockBajo(
            @Value("${sales.cache.ttl.stock-bajo:1m}") Duration ttl) {
        JsonMapper mapper = JsonMapper.builder().build();
        JavaType lista = mapper.getTypeFactory().constructCollectionType(List.class, ProductoResponse.class);
        RedisCacheConfiguration config = RedisCacheConfiguration.defaultCacheConfig()
                .prefixCacheNameWith("sales::").entryTtl(ttl).disableCachingNullValues()
                .serializeValuesWith(SerializationPair.fromSerializer(new JacksonJsonRedisSerializer<>(mapper, lista)));
        return builder -> builder.withCacheConfiguration(ProductoServiceImpl.STOCK_BAJO, config);
    }
}
```

`descontarStock` corre dentro de la transacción de `VentaServiceImpl.crear` (se une a ella). Gracias a `transactionAware()`, el evict se aplica **después del commit de la venta**: si la venta falla con 409 y se hace *rollback*, la caché no se toca. Agrega una prueba al estilo de `CategoriaCacheTest`: `listarStockBajo(10)` dos veces → 1 consulta; `descontarStock` → la siguiente vuelve al repositorio. Discute en tu evidencia: ¿vale la pena cachear algo que se invalida **en cada venta**? (Mídelo con la técnica del Bloque D. No está en la rama.)
</details>

## ✅ Autoevaluación

<details>
<summary><b>1. Con la caché, las consultas a Oracle bajaron de 10 a 1, pero el tiempo promedio solo pasó de 6.5 a 5.5 ms. ¿Valió la pena?</b></summary>

Sí, pero hay que mirar el número correcto. En tu laptop, Oracle está a centímetros y la tabla tiene 4 filas: una consulta cuesta casi lo mismo que un viaje a Redis. Lo que la caché quita es **carga a la base**, y eso se nota cuando hay concurrencia o la base está lejos u ocupada. Con 20 clientes a la vez (`ab`), el throughput pasó de 2304 a 4249 req/s y el p99 de 34 a 10 ms, porque las peticiones ya no hacen cola por las 10 conexiones del pool.
</details>

<details>
<summary><b>2. ¿Por qué <code>actualizar</code> borra <code>categorias</code> completa pero solo <code>categoria::{id}</code> de la otra caché? ¿Y qué aporta <code>transactionAware()</code>?</b></summary>

La lista contiene **todas** las categorías, así que cualquier cambio la deja vieja: se borra entera (`allEntries = true`). En la caché por id, solo la entrada de **esa** categoría cambió (`key = "#id"`); las demás siguen siendo correctas. `transactionAware()` retrasa el evict hasta **después del commit**: si se borrara antes, otro hilo podría leer de Oracle el valor viejo (aún sin confirmar) y volver a cachearlo, y quedaría viejo hasta que venza el TTL.
</details>

<details>
<summary><b>3. Redis se cae a media mañana. ¿Qué pasa con la API, con <code>/actuator/health/readiness</code> y con las pruebas?</b></summary>

La API sigue respondiendo **200** desde Oracle, porque el `CacheErrorHandler` registra un `WARN` y deja ejecutar el método. Cada petición paga el `timeout` de 500 ms (en la rama, 0.53 s). `readiness` sigue `UP` porque su grupo es `readinessState,db`, sin Redis: el backend sigue "listo para recibir tráfico" y Docker no lo marca como `unhealthy`. Las pruebas no se enteran: usan `spring.cache.type: simple` (un mapa en memoria) y `management.health.redis.enabled: false`.
</details>

<details>
<summary><b>4. ¿Qué gana el Dockerfile multi-etapa, por qué se copian primero <code>pom.xml</code>/<code>package*.json</code> y por qué <code>USER sales</code>?</b></summary>

El multi-etapa compila con el JDK (o Node) y copia **solo** el resultado a una imagen con el JRE (o nginx): 468 MB en lugar de 1.27 GB, y 77.4 MB en lugar de 1.06 GB. Lo que no viaja no ocupa espacio ni se puede atacar. Copiar primero lo que define las dependencias hace que Docker reutilice la capa de `dependency:go-offline` / `npm ci` mientras esos archivos no cambien. `USER sales` hace que, si alguien explota una falla de la aplicación, quede encerrado en un usuario sin privilegios (en la rama: `uid=100(sales)`).
</details>

<details>
<summary><b>5. ¿Por qué nginx cachea <code>main-J5APWYWE.js</code> un año pero <code>index.html</code> nunca? ¿Y qué se rompe si <code>/main-NOEXISTE.js</code> devolviera <code>index.html</code>?</b></summary>

El nombre del JS lleva un hash de su contenido: si el código cambia, cambia el nombre, así que una copia vieja nunca se confunde con la nueva (`immutable`). `index.html` es el que dice **qué** nombres cargar; si se cacheara, el navegador seguiría pidiendo los JS de la versión anterior después de un despliegue. Si un JS inexistente devolviera `index.html` (HTML con status 200), el navegador intentaría ejecutarlo como JavaScript y la SPA fallaría con un error confuso. Con `try_files $uri =404` se ve un 404 claro.
</details>

## 🏠 Actividad autónoma (1.5 h)

**Demuestra con números que tu sistema está listo para producción.**

Entrega en tu repositorio, en `deploy/EVIDENCIAS-semana-13.md`:

- [ ] **Medición de la caché:** tu tabla `Endpoint | SQL sin caché | SQL con Redis | promedio sin | promedio con` para los tres GET del Bloque D, y (si tienes `ab`) los `Requests per second` y el p99 de ambos casos. Escribe **un párrafo** que explique tus números, no los de la rama.
- [ ] **Redis por dentro:** la salida de `redis-cli --scan --pattern "sales::*"`, un `TTL` de cada clave y la secuencia "GET → PUT → la clave desaparece → GET → reaparece".
- [ ] **Resiliencia:** la salida de `curl` con Redis detenido (código y tiempo) y la línea `WARN` del log.
- [ ] **Bundle:** las dos tablas *Initial chunk files* (antes y después) y una frase sobre qué se movió a un chunk aparte y por qué estaba en `main`.
- [ ] **Imágenes:** `docker images` con tus dos imágenes y el tamaño de la etapa de build (`docker build --target build -t sales-backend:etapa-build .`). Bórrala después (`docker rmi sales-backend:etapa-build`).
- [ ] **Pila de producción:** `docker compose ps` con los 4 servicios `(healthy)`, la tabla del paso J7 con **tus** resultados y una captura de la SPA en `http://localhost:8088` con una venta registrada.
- [ ] **Checklist de producción** (marca y justifica cada punto): sin contraseñas en el repo · Swagger apagado · Actuator mínimo · solo un puerto publicado · secretos fuera de la imagen · usuario no root · zona horaria correcta · logs a stdout.

## 🏁 Cierre

**Ya sé hacer…**

- [ ] Decidir qué cachear (y qué no) según cuánto se lee, cuánto cambia y quién lo ve.
- [ ] Usar `@Cacheable`, `@CacheEvict` y `@Caching`, y explicar cómo se forma la clave.
- [ ] Configurar cachés por módulo, con TTL propio y JSON del tipo exacto, respetando los límites de Spring Modulith.
- [ ] Hacer que la API sobreviva a una caída de Redis y que las pruebas no lo necesiten.
- [ ] Medir antes y después (consultas SQL, `ab`, `ng build`) y explicar por qué una mejora no siempre se ve en el tiempo de una sola petición.
- [ ] Escribir un perfil `prod` que lee todo de variables de entorno y publica lo mínimo.
- [ ] Construir imágenes Docker multi-etapa, en capas y sin root.
- [ ] Configurar nginx como servidor de la SPA y proxy inverso de la API en el mismo origen.
- [ ] Levantar una pila completa con `docker compose`, healthchecks, orden de arranque y secretos.

**Guarda tu avance** (`deploy/.env` y `deploy/secrets/` **no** se suben: revisa que `git status` no los muestre):

```bash
git status
git add deploy sales-backend sales-frontend
git commit -m "Semana 13: caché con Redis, perfil prod y despliegue con docker compose"
git push
```

Compara tu trabajo con la solución: `git fetch origin && git diff origin/semana-13 -- sales-backend/src sales-frontend/src deploy`.

**La próxima semana:** **integración y estabilización**. Con todo el sistema corriendo como en producción, vas a cazar los errores que solo aparecen cuando las piezas trabajan juntas y a dejar el Proyecto Integrador estable para la evaluación final. Llega con tu pila levantando en un solo comando y tu `EVIDENCIAS-semana-13.md` terminado.
