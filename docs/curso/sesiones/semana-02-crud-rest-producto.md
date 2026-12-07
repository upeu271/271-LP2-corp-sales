# Semana 2 · CRUD REST completo de Producto

<!-- gen:encabezado -->
| Unidad | Semana | Fecha | Rama de inicio | Rama de llegada | Tiempo total |
|---|:---:|---|---|---|---|
| 1. Backend REST empresarial | 2 de 16 | 22-03-2027 | [`semana-01`](https://github.com/upeu271/271-LP2-corp-sales/tree/semana-01) | [`semana-02`](https://github.com/upeu271/271-LP2-corp-sales/tree/semana-02) | 4 h (2 h teoría + 2 h práctica) + 1.5 h autónomas |
<!-- /gen:encabezado -->

<!-- gen:meditacion -->
## 🙏 Meditación (3–5 min) · La pesa cabal

> **Proverbios 11:1 (RVR1960).** «El peso falso es abominación a Jehová; mas la pesa cabal le agrada.»

En los mercados antiguos el comerciante deshonesto tenía dos pesas: una para comprar y otra para vender. El cliente confiaba en una medida que no podía verificar. Dios dice que esa doble medida le desagrada, y que la pesa exacta, la que dice la verdad, le agrada.

Esta semana construyes validaciones y un manejo global de errores. Una validación es una pesa cabal: no deja pasar un precio negativo, un nombre vacío o un stock inventado. Y un buen mensaje de error dice la verdad sin exponer lo que no corresponde. Un sistema de ventas que acepta datos falsos termina engañando a alguien: al cliente, al cajero o al dueño.

La integridad no se nota cuando todo sale bien; se nota en los casos límite, cuando sería más fácil mirar a otro lado. Por eso escribimos pruebas para los datos inválidos, no solo para los válidos. Ser íntegro en el código es una forma concreta de amar al prójimo que usará el sistema.

**Para dialogar:** ¿En qué situaciones de la vida estudiantil es tentador usar "dos pesas"? ¿Qué nos ayuda a mantener una sola?

**Para esta semana:** Por cada validación que escribas, agrega una prueba que demuestre que rechaza el dato incorrecto.

<sub>Esta meditación forma parte de las [16 meditaciones del curso](../meditaciones.md).</sub>
<!-- /gen:meditacion -->

## 🎯 Meta de hoy

Al terminar, `/api/v1/productos` va a ser un **CRUD completo**: listar, consultar por id, crear, actualizar y eliminar, con los códigos HTTP correctos (`200`, `201`, `204`, `400`, `404`). Los datos de entrada se **validan** antes de llegar al servicio, el mapeo entre entidad y DTO lo genera **MapStruct** y todos los errores salen con **un mismo formato JSON**, sin trazas de Java. Además, cada petición va a llevar un **identificador de traza** (`X-Trace-ID`) que aparece en los logs.

Partes de la rama `semana-01` y llegas a la rama `semana-02`. Con esto, el recurso `Producto` queda listo para que la SPA de la semana 7 lo consuma.

## 🔥 Reto de arranque

La semana pasada terminaste con un backend que solo sabe **leer**. Hoy le vas a enseñar a escribir. Antes de tocar el código, predice en parejas (3 minutos) qué código HTTP **debería** devolver una API REST bien diseñada en cada caso. La base tiene los productos 1 a 5.

| # | Petición | ¿Código? |
|:-:|---|:-:|
| 1 | `POST /api/v1/productos` con `{"nombre":"Yogurt fresa 1 L","precio":7.20,"stock":30}` | ? |
| 2 | `POST /api/v1/productos` con `{"nombre":"","precio":-1,"stock":null}` | ? |
| 3 | `GET /api/v1/productos/999` | ? |
| 4 | `DELETE /api/v1/productos/6` (el que acabas de crear) | ? |
| 5 | El mismo `DELETE /api/v1/productos/6`, otra vez | ? |

Y una pregunta más: en el caso 2, ¿qué debería decir el cuerpo de la respuesta para que el frontend pueda pintar en rojo **cada campo** con su propio mensaje?

> [!NOTE]
> Al final del Bloque E vas a ejecutar estas cinco peticiones con `curl` y comparar con tu predicción. Spoiler parcial: la traza de Java que viste en el reto de la semana 1 **desaparece hoy**.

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

**CRUD sobre HTTP: el verbo dice la intención y el código dice el resultado.** Un recurso REST se maneja con cinco operaciones y cada una tiene su respuesta de éxito:

| Operación | Verbo y ruta | Éxito | Errores típicos |
|---|---|:-:|---|
| Listar | `GET /api/v1/productos` | `200` + lista | — |
| Consultar | `GET /api/v1/productos/{id}` | `200` + objeto | `404` no existe, `400` id no numérico |
| Crear | `POST /api/v1/productos` | **`201 Created`** + objeto creado | `400` datos inválidos o JSON mal formado |
| Actualizar | `PUT /api/v1/productos/{id}` | `200` + objeto actualizado | `400`, `404` |
| Eliminar | `DELETE /api/v1/productos/{id}` | **`204 No Content`** (sin cuerpo) | `404` |

**Un DTO para entrar y otro para salir.** `ProductoRequest` es lo que el cliente **puede** enviar: no trae `id`, porque el id lo asigna Oracle. `ProductoResponse` es lo que el cliente **recibe**. Ambos son `record`. Así nadie puede "colar" un `id` al crear ni ver columnas internas al consultar.

**Validar en la frontera.** Las reglas de entrada se escriben como anotaciones de *Bean Validation* (`@NotBlank`, `@NotNull`, `@DecimalMin`, `@PositiveOrZero`, `@Size`) sobre el `record`, y `@Valid` en el controlador las ejecuta **antes** de llamar al servicio. Si algo falla, Spring lanza `MethodArgumentNotValidException` y el servicio ni se entera. La base de datos repite las reglas críticas con `CHECK (PRECIO >= 0)` y `CHECK (STOCK >= 0)`: es la última línea de defensa, no la primera.

**Mapear sin escribir a mano.** **MapStruct** lee la interfaz `ProductoMapper` y **genera en tiempo de compilación** la clase `ProductoMapperImpl`, que copia campo por campo. Es código Java normal (puedes abrirlo en `target/generated-sources/annotations`), sin reflexión en tiempo de ejecución.

**Un solo lugar para los errores.** Una clase con `@RestControllerAdvice` atrapa las excepciones de **todos** los controladores y las convierte en un JSON uniforme: `timestamp`, `status`, `error`, `message`, `path` y, si es validación, `errores` por campo. El servicio solo lanza `ResourceNotFoundException("Producto no encontrado: 999")`; decidir que eso es un `404` es trabajo del manejador.

**Trazabilidad.** Un filtro (`CorrelationIdFilter`) le pone a cada petición un identificador. Si el cliente envía `X-Trace-ID`, lo reutiliza; si no, genera un UUID. Lo guarda en el **MDC** de SLF4J para que salga en cada línea de log y lo devuelve en la respuesta. Cuando un usuario reporte un error, te dará ese id y lo encontrarás en `logs/sales.log`.

> [!NOTE]
> `exception` y `filter` son paquetes directos bajo `pe.edu.upeu.sales`, así que Spring Modulith los trata como **módulos** nuevos. `catalogo` puede usar `ResourceNotFoundException` porque está en el paquete raíz de su módulo (es su API pública). `ModularityTests` sigue en verde.

Así se relacionan las clases que vas a construir hoy:

```mermaid
classDiagram
    direction TB

    class ProductoController {
        <<RestController>>
        -ProductoService productoService
        +listar() ResponseEntity
        +obtener(Long id) ResponseEntity
        +crear(ProductoRequest request) ProductoResponse
        +actualizar(Long id, ProductoRequest request) ResponseEntity
        +eliminar(Long id) void
    }

    class ProductoService {
        <<interface>>
        +listar() List~ProductoResponse~
        +obtener(Long id) ProductoResponse
        +crear(ProductoRequest request) ProductoResponse
        +actualizar(Long id, ProductoRequest request) ProductoResponse
        +eliminar(Long id) void
    }

    class ProductoServiceImpl {
        <<Service>>
        -ProductoRepository productoRepository
        -ProductoMapper productoMapper
        -buscarOFallar(Long id) Producto
    }

    class ProductoMapper {
        <<interface>>
        +toEntity(ProductoRequest request) Producto
        +toResponse(Producto producto) ProductoResponse
        +actualizar(ProductoRequest request, Producto producto) void
    }

    class ProductoMapperImpl {
        <<MapStruct>>
    }

    class ProductoRepository {
        <<interface>>
        +findAll() List~Producto~
        +findById(Long id) Optional~Producto~
        +save(Producto producto) Producto
        +delete(Producto producto) void
    }

    class ProductoRequest {
        <<record>>
        +String nombre
        +BigDecimal precio
        +Integer stock
    }

    class ProductoResponse {
        <<record>>
        +Long id
        +String nombre
        +BigDecimal precio
        +Integer stock
    }

    class Producto {
        <<Entity>>
        -Long id
        -String nombre
        -BigDecimal precio
        -Integer stock
    }

    class ResourceNotFoundException {
        +ResourceNotFoundException(String mensaje)
    }

    class RuntimeException

    class GlobalExceptionHandler {
        <<RestControllerAdvice>>
        +handleNotFound(ex, request) ResponseEntity
        +handleValidation(ex, request) ResponseEntity
        +handleTypeMismatch(ex, request) ResponseEntity
        +handleNotReadable(ex, request) ResponseEntity
        -construir(status, mensaje, request) ResponseEntity
    }

    ProductoController "1" --> "1" ProductoService : delega
    ProductoController ..> ProductoRequest : recibe
    ProductoController ..> ProductoResponse : devuelve
    ProductoService <|.. ProductoServiceImpl
    ProductoServiceImpl "1" --> "1" ProductoRepository : usa
    ProductoServiceImpl "1" --> "1" ProductoMapper : usa
    ProductoMapper <|.. ProductoMapperImpl
    ProductoMapper ..> Producto : crea y actualiza
    ProductoMapper ..> ProductoResponse : crea
    ProductoRepository "1" --> "0..*" Producto : persiste
    ProductoServiceImpl ..> ResourceNotFoundException : lanza
    RuntimeException <|-- ResourceNotFoundException
    GlobalExceptionHandler ..> ResourceNotFoundException : convierte en 404
```

Y este es el viaje de un `POST`, con la rama de error de validación:

```mermaid
sequenceDiagram
    autonumber
    actor C as Cliente
    participant F as CorrelationIdFilter
    participant D as DispatcherServlet + Jackson
    participant CT as ProductoController
    participant S as ProductoServiceImpl
    participant M as ProductoMapper
    participant R as ProductoRepository
    participant DB as Oracle
    participant H as GlobalExceptionHandler

    C->>F: POST /api/v1/productos (JSON)
    F->>F: traceId en MDC y header X-Trace-ID
    F->>D: doFilter(request, response)
    D->>D: JSON a ProductoRequest y @Valid
    alt datos inválidos
        D->>H: MethodArgumentNotValidException
        H-->>C: 400 Bad Request con message y errores por campo
        Note over S: el servicio nunca se llama
    else datos válidos
        D->>CT: crear(request)
        CT->>S: crear(request)
        Note over S: @Transactional
        S->>M: toEntity(request)
        M-->>S: Producto sin id
        S->>R: save(producto)
        R->>DB: INSERT INTO PRODUCTOS
        DB-->>R: ID generado por IDENTITY (6)
        R-->>S: Producto id=6
        S->>M: toResponse(producto)
        M-->>S: ProductoResponse
        S-->>CT: ProductoResponse
        CT-->>C: 201 Created con el producto
    end
```

El `404` sigue otro camino: el servicio busca, no encuentra y lanza una excepción que el manejador traduce.

```mermaid
sequenceDiagram
    autonumber
    actor C as Cliente
    participant CT as ProductoController
    participant S as ProductoServiceImpl
    participant R as ProductoRepository
    participant H as GlobalExceptionHandler

    C->>CT: GET /api/v1/productos/999
    CT->>S: obtener(999)
    S->>R: findById(999)
    R-->>S: Optional vacío
    S-->>H: ResourceNotFoundException("Producto no encontrado: 999")
    H-->>C: 404 Not Found con message y path
```

<!-- gen:enlaces -->
> [!TIP]
> **Explicación interactiva de la semana 2:** [ábrela en GitHub Pages](https://upeu271.github.io/271-LP2-corp-sales/interactivo/semana-02/)
> o, si clonaste el repositorio, con doble clic en [`docs/interactivo/semana-02/index.html`](../../interactivo/semana-02/index.html).
<!-- /gen:enlaces -->

## 🛠️ Práctica guiada

> [!IMPORTANT]
> Parte de tu trabajo de la semana 1 (o de la rama `semana-01`). Antes de empezar: `docker ps` muestra `sales-oracle` como **`(healthy)`** y `curl http://localhost:8080/api/v1/productos` devuelve los 5 productos. Si tienes datos de prueba viejos, empieza limpio con `docker compose -f compose-dev.yml down -v && docker compose -f compose-dev.yml up -d`.

### Bloque A · MapStruct en el `pom.xml`

- [ ] **A1.** Agrega las versiones en `<properties>`:

  ```xml
  <mapstruct.version>1.6.3</mapstruct.version>
  <lombok-mapstruct-binding.version>0.2.0</lombok-mapstruct-binding.version>
  ```

- [ ] **A2.** Agrega la dependencia en `<dependencies>`:

  ```xml
  <dependency>
      <groupId>org.mapstruct</groupId>
      <artifactId>mapstruct</artifactId>
      <version>${mapstruct.version}</version>
  </dependency>
  ```

- [ ] **A3.** En `maven-compiler-plugin` ya tienes `annotationProcessorPaths` con Lombok. Agrega **después de Lombok** el procesador de MapStruct y el "puente" entre ambos, y hazlo en **las dos** ejecuciones: `default-compile` y `default-testCompile`.

  ```xml
  <path>
      <groupId>org.projectlombok</groupId>
      <artifactId>lombok</artifactId>
  </path>
  <path>
      <groupId>org.mapstruct</groupId>
      <artifactId>mapstruct-processor</artifactId>
      <version>${mapstruct.version}</version>
  </path>
  <path>
      <groupId>org.projectlombok</groupId>
      <artifactId>lombok-mapstruct-binding</artifactId>
      <version>${lombok-mapstruct-binding.version}</version>
  </path>
  ```

> [!WARNING]
> Cuando el `pom` declara procesadores de anotaciones explícitos, Maven **ignora** los que haya en el classpath. Si te olvidas de `mapstruct-processor` aquí, todo compila, pero `ProductoMapperImpl` nunca se genera y la app no arranca. Mira [¿Te atascaste?](#-te-atascaste).

> [!TIP]
> **Punto de control A.** `./mvnw -q compile` (en Windows: `.\mvnw.cmd -q compile`) termina sin errores.

### Bloque B · DTO de entrada y mapper

- [ ] **B1.** Crea `catalogo/producto/dto/ProductoRequest.java`. Los mensajes van en español **dentro de cada anotación**, así no dependen del idioma de la JVM:

  ```java
  public record ProductoRequest(
          @NotBlank(message = "El nombre es obligatorio")
          @Size(max = 120, message = "El nombre no debe superar los 120 caracteres")
          String nombre,

          @NotNull(message = "El precio es obligatorio")
          @DecimalMin(value = "0.0", inclusive = true, message = "El precio no puede ser negativo")
          BigDecimal precio,

          @NotNull(message = "El stock es obligatorio")
          @PositiveOrZero(message = "El stock no puede ser negativo")
          Integer stock) {
  }
  ```

- [ ] **B2.** Crea `catalogo/producto/mapper/ProductoMapper.java`:

  ```java
  @Mapper(componentModel = "spring")
  public interface ProductoMapper {

      @Mapping(target = "id", ignore = true)
      Producto toEntity(ProductoRequest request);

      ProductoResponse toResponse(Producto producto);

      /** Copia los datos del request sobre una entidad ya cargada (se usa al actualizar). */
      @Mapping(target = "id", ignore = true)
      void actualizar(ProductoRequest request, @MappingTarget Producto producto);
  }
  ```

  `componentModel = "spring"` convierte la clase generada en un bean que puedes inyectar. `@Mapping(target = "id", ignore = true)` documenta que el `id` **nunca** viene del cliente.

> [!TIP]
> **Punto de control B.** Después de `./mvnw -q compile` existe `target/generated-sources/annotations/pe/edu/upeu/sales/catalogo/producto/mapper/ProductoMapperImpl.java`. Ábrelo: es Java común y corriente, con `producto.setNombre(request.nombre())`, etc.

### Bloque C · Excepción de negocio y servicio CRUD

- [ ] **C1.** Crea el paquete `pe.edu.upeu.sales.exception` y dentro `ResourceNotFoundException.java`:

  ```java
  /** Se lanza cuando se pide un recurso (por id) que no existe; el handler global la convierte en 404. */
  public class ResourceNotFoundException extends RuntimeException {
      public ResourceNotFoundException(String mensaje) {
          super(mensaje);
      }
  }
  ```

- [ ] **C2.** Amplía la interfaz `ProductoService`:

  ```java
  public interface ProductoService {
      List<ProductoResponse> listar();
      ProductoResponse obtener(Long id);
      ProductoResponse crear(ProductoRequest request);
      ProductoResponse actualizar(Long id, ProductoRequest request);
      void eliminar(Long id);
  }
  ```

- [ ] **C3.** Reescribe `ProductoServiceImpl`. Borra el `toResponse` manual de la semana 1: ahora lo hace el mapper.

  ```java
  @Slf4j
  @Service
  @RequiredArgsConstructor
  public class ProductoServiceImpl implements ProductoService {
      private final ProductoRepository productoRepository;
      private final ProductoMapper productoMapper;

      @Override
      @Transactional(readOnly = true)
      public List<ProductoResponse> listar() {
          return productoRepository.findAll().stream().map(productoMapper::toResponse).toList();
      }

      @Override
      @Transactional(readOnly = true)
      public ProductoResponse obtener(Long id) {
          return productoMapper.toResponse(buscarOFallar(id));
      }

      @Override
      @Transactional
      public ProductoResponse crear(ProductoRequest request) {
          Producto producto = productoRepository.save(productoMapper.toEntity(request));
          log.info("Producto creado id={} nombre={}", producto.getId(), producto.getNombre());
          return productoMapper.toResponse(producto);
      }

      @Override
      @Transactional
      public ProductoResponse actualizar(Long id, ProductoRequest request) {
          Producto producto = buscarOFallar(id);
          productoMapper.actualizar(request, producto);
          return productoMapper.toResponse(productoRepository.save(producto));
      }

      @Override
      @Transactional
      public void eliminar(Long id) {
          productoRepository.delete(buscarOFallar(id));
          log.info("Producto eliminado id={}", id);
      }

      private Producto buscarOFallar(Long id) {
          return productoRepository.findById(id)
                  .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado: " + id));
      }
  }
  ```

> [!NOTE]
> `buscarOFallar` concentra la regla "si no existe, es un 404" en **un solo lugar**: `obtener`, `actualizar` y `eliminar` la reutilizan. Las operaciones que escriben llevan `@Transactional` (sin `readOnly`).

### Bloque D · Controlador con los cinco endpoints

- [ ] **D1.** Completa `ProductoController`. Fíjate en `@Valid`, `@ResponseStatus` y en las anotaciones de OpenAPI que documentan cada código:

  ```java
  @Tag(name = "Productos", description = "CRUD del catálogo de productos")
  @RestController
  @RequestMapping("/api/v1/productos")
  @RequiredArgsConstructor
  public class ProductoController {
      private final ProductoService productoService;

      @Operation(summary = "Lista los productos registrados")
      @ApiResponse(responseCode = "200", description = "Lista de productos")
      @GetMapping
      public ResponseEntity<List<ProductoResponse>> listar() {
          return ResponseEntity.ok(productoService.listar());
      }

      @Operation(summary = "Consulta un producto por id")
      @ApiResponse(responseCode = "200", description = "Producto encontrado")
      @ApiResponse(responseCode = "404", description = "No existe un producto con ese id")
      @GetMapping("/{id}")
      public ResponseEntity<ProductoResponse> obtener(@PathVariable Long id) {
          return ResponseEntity.ok(productoService.obtener(id));
      }

      @Operation(summary = "Registra un producto nuevo")
      @ApiResponse(responseCode = "201", description = "Producto creado")
      @ApiResponse(responseCode = "400", description = "Datos inválidos")
      @PostMapping
      @ResponseStatus(HttpStatus.CREATED)
      public ProductoResponse crear(@Valid @RequestBody ProductoRequest request) {
          return productoService.crear(request);
      }

      @Operation(summary = "Actualiza un producto existente")
      @ApiResponse(responseCode = "200", description = "Producto actualizado")
      @ApiResponse(responseCode = "400", description = "Datos inválidos")
      @ApiResponse(responseCode = "404", description = "No existe un producto con ese id")
      @PutMapping("/{id}")
      public ResponseEntity<ProductoResponse> actualizar(@PathVariable Long id,
                                                         @Valid @RequestBody ProductoRequest request) {
          return ResponseEntity.ok(productoService.actualizar(id, request));
      }

      @Operation(summary = "Elimina un producto")
      @ApiResponse(responseCode = "204", description = "Producto eliminado")
      @ApiResponse(responseCode = "404", description = "No existe un producto con ese id")
      @DeleteMapping("/{id}")
      @ResponseStatus(HttpStatus.NO_CONTENT)
      public void eliminar(@PathVariable Long id) {
          productoService.eliminar(id);
      }
  }
  ```

> [!TIP]
> **Punto de control D.** Con la app corriendo (`./mvnw spring-boot:run`):
>
> ```bash
> curl -s -w '\nHTTP %{http_code}\n' -X POST http://localhost:8080/api/v1/productos \
>   -H 'Content-Type: application/json' \
>   -d '{"nombre":"Yogurt fresa 1 L","precio":7.20,"stock":30}'
> ```
>
> ```text
> {"id":6,"nombre":"Yogurt fresa 1 L","precio":7.20,"stock":30}
> HTTP 201
> ```
>
> Si la base está recién creada, el id es **6**: Oracle lo asigna con `IDENTITY` y no reutiliza los ids eliminados. Prueba ahora `GET /api/v1/productos/999`: todavía **no** obtienes un `404` limpio, porque nadie traduce la `ResourceNotFoundException` y Spring responde con su error genérico. Eso lo arreglas en el bloque E.

### Bloque E · Manejo global de errores

- [ ] **E1.** Crea `exception/GlobalExceptionHandler.java`. Usa `LinkedHashMap` para que los campos salgan siempre en el mismo orden:

  ```java
  @RestControllerAdvice
  public class GlobalExceptionHandler {

      @ExceptionHandler(ResourceNotFoundException.class)
      public ResponseEntity<Map<String, Object>> handleNotFound(ResourceNotFoundException ex,
                                                                HttpServletRequest request) {
          return construir(HttpStatus.NOT_FOUND, ex.getMessage(), request);
      }

      @ExceptionHandler(MethodArgumentNotValidException.class)
      public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex,
                                                                  HttpServletRequest request) {
          Map<String, String> errores = new LinkedHashMap<>();
          ex.getBindingResult().getFieldErrors()
                  .forEach(error -> errores.putIfAbsent(error.getField(), error.getDefaultMessage()));

          ResponseEntity<Map<String, Object>> respuesta =
                  construir(HttpStatus.BAD_REQUEST, "Error de validación en los datos enviados", request);
          respuesta.getBody().put("errores", errores);
          return respuesta;
      }

      @ExceptionHandler(MethodArgumentTypeMismatchException.class)
      public ResponseEntity<Map<String, Object>> handleTypeMismatch(MethodArgumentTypeMismatchException ex,
                                                                    HttpServletRequest request) {
          String mensaje = "El parámetro '" + ex.getName() + "' tiene un valor inválido: " + ex.getValue();
          return construir(HttpStatus.BAD_REQUEST, mensaje, request);
      }

      @ExceptionHandler(HttpMessageNotReadableException.class)
      public ResponseEntity<Map<String, Object>> handleNotReadable(HttpMessageNotReadableException ex,
                                                                   HttpServletRequest request) {
          return construir(HttpStatus.BAD_REQUEST, "El cuerpo de la petición no es un JSON válido", request);
      }

      private ResponseEntity<Map<String, Object>> construir(HttpStatus status, String mensaje,
                                                            HttpServletRequest request) {
          Map<String, Object> body = new LinkedHashMap<>();
          body.put("timestamp", Instant.now().toString());
          body.put("status", status.value());
          body.put("error", status.getReasonPhrase());
          body.put("message", mensaje);
          body.put("path", request.getRequestURI());
          return ResponseEntity.status(status).body(body);
      }
  }
  ```

  | Excepción | ¿Quién la lanza? | Respuesta |
  |---|---|:-:|
  | `ResourceNotFoundException` | Tu servicio (`buscarOFallar`) | `404` |
  | `MethodArgumentNotValidException` | Spring, cuando `@Valid` falla | `400` + `errores` |
  | `MethodArgumentTypeMismatchException` | Spring, cuando `{id}` no es un número (`/productos/abc`) | `400` |
  | `HttpMessageNotReadableException` | Jackson, cuando el JSON no se puede leer (`"precio":"abc"`) | `400` |

> [!TIP]
> **Punto de control E.** Ejecuta las peticiones del reto de arranque y compara con tu predicción. Estas son las respuestas reales de la rama `semana-02`:
>
> ```text
> $ curl -s -w '\nHTTP %{http_code}\n' -X POST http://localhost:8080/api/v1/productos -H 'Content-Type: application/json' -d '{"nombre":"","precio":-1,"stock":null}'
> {"timestamp":"2026-12-07T21:28:03.298485Z","status":400,"error":"Bad Request","message":"Error de validación en los datos enviados","path":"/api/v1/productos","errores":{"nombre":"El nombre es obligatorio","precio":"El precio no puede ser negativo","stock":"El stock es obligatorio"}}
> HTTP 400
>
> $ curl -s -w '\nHTTP %{http_code}\n' http://localhost:8080/api/v1/productos/999
> {"timestamp":"2026-12-07T21:28:03.212269Z","status":404,"error":"Not Found","message":"Producto no encontrado: 999","path":"/api/v1/productos/999"}
> HTTP 404
>
> $ curl -s -w 'HTTP %{http_code}\n' -X DELETE http://localhost:8080/api/v1/productos/6
> HTTP 204
>
> $ curl -s -w '\nHTTP %{http_code}\n' -X DELETE http://localhost:8080/api/v1/productos/6
> {"timestamp":"2026-12-07T21:28:03.357768Z","status":404,"error":"Not Found","message":"Producto no encontrado: 6","path":"/api/v1/productos/6"}
> HTTP 404
> ```
>
> El `DELETE` exitoso devuelve `204` **sin cuerpo**. Ninguna respuesta trae `trace`.

- [ ] **E2.** Prueba también el `PUT` (actualizar) y los dos `400` "raros". Crea antes otra vez el producto si lo eliminaste (tendrá otro id; usa el que te devuelva):

  ```text
  $ curl -s -w '\nHTTP %{http_code}\n' -X PUT http://localhost:8080/api/v1/productos/6 -H 'Content-Type: application/json' -d '{"nombre":"Yogurt fresa 1 L","precio":6.90,"stock":28}'
  {"id":6,"nombre":"Yogurt fresa 1 L","precio":6.90,"stock":28}
  HTTP 200

  $ curl -s -w '\nHTTP %{http_code}\n' -X PUT http://localhost:8080/api/v1/productos/6 -H 'Content-Type: application/json' -d '{"nombre":"Yogurt fresa 1 L","precio":6.90,"stock":-5}'
  {"timestamp":"2026-12-07T21:28:03.334231Z","status":400,"error":"Bad Request","message":"Error de validación en los datos enviados","path":"/api/v1/productos/6","errores":{"stock":"El stock no puede ser negativo"}}
  HTTP 400

  $ curl -s -w '\nHTTP %{http_code}\n' http://localhost:8080/api/v1/productos/abc
  {"timestamp":"2026-12-07T21:28:03.223124Z","status":400,"error":"Bad Request","message":"El parámetro 'id' tiene un valor inválido: abc","path":"/api/v1/productos/abc"}
  HTTP 400

  $ curl -s -w '\nHTTP %{http_code}\n' -X POST http://localhost:8080/api/v1/productos -H 'Content-Type: application/json' -d '{"nombre":"Yogurt","precio":"abc","stock":1}'
  {"timestamp":"2026-12-07T21:28:51.408129Z","status":400,"error":"Bad Request","message":"El cuerpo de la petición no es un JSON válido","path":"/api/v1/productos"}
  HTTP 400
  ```

> [!NOTE]
> ¿Por qué el listado muestra `"precio":1.5` y el producto creado muestra `"precio":7.20`? Es el **mismo tipo** (`BigDecimal`) y el mismo valor numérico. El valor que lee el driver de Oracle no conserva la escala de `NUMBER(10,2)`, mientras que el recién creado conserva la escala del JSON que enviaste.

### Bloque F · Trazabilidad con `X-Trace-ID`

- [ ] **F1.** Crea el paquete `pe.edu.upeu.sales.filter` y dentro `CorrelationIdFilter.java`:

  ```java
  @Component
  public class CorrelationIdFilter extends OncePerRequestFilter {

      public static final String TRACE_ID_HEADER = "X-Trace-ID";
      public static final String MDC_KEY = "traceId";

      @Override
      protected void doFilterInternal(HttpServletRequest request,
                                      HttpServletResponse response,
                                      FilterChain filterChain) throws ServletException, IOException {
          String traceId = request.getHeader(TRACE_ID_HEADER);
          if (traceId == null || traceId.isBlank()) {
              traceId = UUID.randomUUID().toString();
          }
          try {
              MDC.put(MDC_KEY, traceId);
              response.setHeader(TRACE_ID_HEADER, traceId);
              filterChain.doFilter(request, response);
          } finally {
              MDC.remove(MDC_KEY);
          }
      }
  }
  ```

> [!CAUTION]
> El `MDC.remove` en el `finally` **no es opcional**. Tomcat reutiliza los hilos: si no limpias el MDC, la siguiente petición atendida por ese hilo podría heredar el `traceId` de otra persona.

- [ ] **F2.** Crea `src/main/resources/logback-spring.xml`. `%X{traceId}` imprime lo que el filtro dejó en el MDC:

  ```xml
  <?xml version="1.0" encoding="UTF-8"?>
  <configuration>
      <include resource="org/springframework/boot/logging/logback/defaults.xml"/>

      <property name="LOG_PATTERN"
                value="%d{yyyy-MM-dd HH:mm:ss.SSS} [%X{traceId}] %-5level %logger{36} - %msg%n"/>

      <appender name="CONSOLE" class="ch.qos.logback.core.ConsoleAppender">
          <encoder><pattern>${LOG_PATTERN}</pattern></encoder>
      </appender>

      <appender name="FILE" class="ch.qos.logback.core.rolling.RollingFileAppender">
          <file>logs/sales.log</file>
          <encoder><pattern>${LOG_PATTERN}</pattern></encoder>
          <rollingPolicy class="ch.qos.logback.core.rolling.TimeBasedRollingPolicy">
              <fileNamePattern>logs/sales-%d{yyyy-MM-dd}.log</fileNamePattern>
              <maxHistory>7</maxHistory>
          </rollingPolicy>
      </appender>

      <root level="INFO">
          <appender-ref ref="CONSOLE"/>
          <appender-ref ref="FILE"/>
      </root>
  </configuration>
  ```

- [ ] **F3.** Agrega `logs/` al `.gitignore` de `sales-backend`: los logs no se versionan.

> [!TIP]
> **Punto de control F.** Reinicia la app y envía tu propio id:
>
> ```text
> $ curl -s -D - -o /dev/null -H 'X-Trace-ID: demo-123' http://localhost:8080/api/v1/productos/1
> HTTP/1.1 200
> X-Trace-ID: demo-123
> Content-Type: application/json
> ```
>
> Sin el header, el filtro genera uno (por ejemplo `X-Trace-ID: 65b20eb3-4572-48dd-8199-3550f33177dd`). Después de crear y eliminar un producto, en la consola y en `logs/sales.log` verás líneas así:
>
> ```text
> 2026-12-07 16:28:03.284 [500a6012-9696-4509-9da0-80c1dbdcfdd5] INFO  p.e.u.s.c.p.s.ProductoServiceImpl - Producto creado id=6 nombre=Yogurt fresa 1 L
> 2026-12-07 16:28:03.344 [093b4a75-464e-4c89-8c0f-31b2e0b4f4c7] INFO  p.e.u.s.c.p.s.ProductoServiceImpl - Producto eliminado id=6
> ```

### Bloque G · Pruebas de la capa web y contrato

- [ ] **G1.** Amplía `ProductoControllerTest`. `@WebMvcTest` carga el controlador **y** los `@RestControllerAdvice`, pero no el servicio real (es un `@MockitoBean`), así que no necesita Oracle. Esta prueba verifica que la validación corta **antes** del servicio:

  ```java
  @Test
  void crear_conDatosInvalidos_devuelve400ConErroresPorCampo() throws Exception {
      ProductoRequest request = new ProductoRequest("", new BigDecimal("-1"), null);

      mockMvc.perform(post("/api/v1/productos")
                      .contentType(MediaType.APPLICATION_JSON)
                      .content(objectMapper.writeValueAsString(request)))
              .andExpect(status().isBadRequest())
              .andExpect(jsonPath("$.message").value("Error de validación en los datos enviados"))
              .andExpect(jsonPath("$.errores.nombre").value("El nombre es obligatorio"))
              .andExpect(jsonPath("$.errores.precio").value("El precio no puede ser negativo"))
              .andExpect(jsonPath("$.errores.stock").value("El stock es obligatorio"));

      verifyNoInteractions(productoService);   // la validación corta antes del service
  }
  ```

  Escribe también las demás hasta llegar a **10 pruebas**: listar `200`; obtener `200` y `404`; crear `201`, `400` por campo y `400` por JSON mal formado (verifica que `$.trace` **no exista**); actualizar `200` y `404`; eliminar `204` y `404`. Para simular el `404` usa `when(productoService.obtener(999L)).thenThrow(new ResourceNotFoundException("Producto no encontrado: 999"))`.

> [!NOTE]
> En Spring Boot 4, el `ObjectMapper` que inyectas en la prueba es el de Jackson 3: `tools.jackson.databind.ObjectMapper`.

- [ ] **G2.** Corre todo:

  ```bash
  ./mvnw clean verify
  ```

- [ ] **G3.** Abre <http://localhost:8080/swagger-ui.html>: en **Productos** aparecen los 5 endpoints con sus códigos 200/201/204/400/404. Comprueba el contrato:

  ```text
  $ curl -s http://localhost:8080/v3/api-docs | jq '.paths | keys'
  ```

  Debe listar `/api/v1/productos` (`get`, `post`), `/api/v1/productos/{id}` (`get`, `put`, `delete`), `/api/v1/hello` y `/api/v1/categorias`.

> [!TIP]
> **Punto de control G.** `BUILD SUCCESS` con **15 pruebas, 0 fallos**: `ProductoControllerTest` (10), `CategoriaControllerTest` (1), `HelloControllerTest` (1), `ModularityTests` (2) y `SalesBackendApplicationTests` (1, necesita Oracle encendido).

## 🆘 ¿Te atascaste?

<details>
<summary><b>El <code>POST</code> con <code>"precio":"abc"</code> responde 400 pero con un <code>trace</code> enorme</b></summary>

Te pasó lo mismo que en la rama de referencia: el manejador solo cubría `MethodArgumentNotValidException`, que se lanza **después** de convertir el JSON. Si Jackson ni siquiera puede convertir `"abc"` a `BigDecimal`, lo que se lanza es `HttpMessageNotReadableException` (causada por `InvalidFormatException`). Nadie la atrapa, Spring usa su error por defecto y, con DevTools activo, incluye ~60 líneas de stacktrace en el campo `trace`.

Solución: agrega el `@ExceptionHandler(HttpMessageNotReadableException.class)` del paso E1, que responde `"El cuerpo de la petición no es un JSON válido"`. En la rama hay una prueba que verifica que `$.trace` no existe.
</details>

<details>
<summary><b><code>/api/v1/productos/abc</code> devuelve el error genérico de Spring</b></summary>

`abc` no se puede convertir al `Long` del `@PathVariable`, así que Spring lanza `MethodArgumentTypeMismatchException` antes de entrar a tu método. Sin un handler para ella, sale el error genérico. Agrega el handler del paso E1 y obtendrás `400` con `"El parámetro 'id' tiene un valor inválido: abc"`.
</details>

<details>
<summary><b>La app no arranca: <i>No qualifying bean of type ProductoMapper</i></b></summary>

MapStruct no generó `ProductoMapperImpl`. Revisa que `mapstruct-processor` esté en `annotationProcessorPaths` en **las dos** ejecuciones (`default-compile` y `default-testCompile`); como el `pom` ya declara procesadores explícitos para Lombok, no basta con tenerlo como dependencia. Después: `./mvnw clean compile` y busca el archivo en `target/generated-sources/annotations`.

Agrega también `lombok-mapstruct-binding`: sin él, MapStruct puede procesar tus clases antes de que Lombok genere los getters y setters, y el mapeo sale incompleto (con avisos de propiedades sin mapear).
</details>

<details>
<summary><b>Advertencia al compilar: <i>Unmapped target property: "id"</i></b></summary>

Al mapear `ProductoRequest → Producto`, el request no trae `id` y MapStruct te avisa de que un campo del destino queda sin asignar. Es intencional: el id lo genera Oracle. Silénciala y documéntala con `@Mapping(target = "id", ignore = true)` en `toEntity` y en `actualizar`.
</details>

<details>
<summary><b><code>Web server failed to start. Port 8080 was already in use.</code></b></summary>

Otro proceso (otra instancia de la app que quedó abierta en otra terminal, u otra aplicación) usa el puerto. Averigua cuál es:

```bash
lsof -nP -iTCP:8080 -sTCP:LISTEN          # macOS / Linux
netstat -ano | findstr :8080              # Windows
```

Ciérralo y vuelve a arrancar. Si no puedes cerrarlo, arranca en otro puerto con `./mvnw spring-boot:run -Dspring-boot.run.arguments=--server.port=8081`, pero recuerda que entonces **todas** las URL de esta guía cambian de `8080` a `8081`.
</details>

<details>
<summary><b>El <code>POST</code> devuelve 200 en lugar de 201</b></summary>

Falta `@ResponseStatus(HttpStatus.CREATED)` en `crear`. Sin esa anotación, un método que devuelve un objeto responde `200` por defecto. Lo mismo pasa con `DELETE`: sin `@ResponseStatus(HttpStatus.NO_CONTENT)` responde `200`.
</details>

## 🏆 Retos por niveles

### 🥉 Básico · La prueba que falta

La rama tiene 10 pruebas del controlador, pero ninguna cubre `GET /api/v1/productos/abc`. Escribe una que verifique el `400` y el mensaje exacto.

<details>
<summary>Pista</summary>

No necesitas configurar el mock: Spring falla al convertir `abc` a `Long` antes de llamar al servicio. Usa `verifyNoInteractions(productoService)`.
</details>

<details>
<summary>Solución</summary>

```java
@Test
void obtener_conIdNoNumerico_devuelve400() throws Exception {
    mockMvc.perform(get("/api/v1/productos/abc"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value("El parámetro 'id' tiene un valor inválido: abc"))
            .andExpect(jsonPath("$.path").value("/api/v1/productos/abc"));

    verifyNoInteractions(productoService);
}
```
</details>

### 🥈 Intermedio · Buscar por nombre

Agrega un filtro opcional: `GET /api/v1/productos?nombre=agua` devuelve solo los productos cuyo nombre contiene ese texto, sin importar mayúsculas. Sin el parámetro, el endpoint sigue listando todo.

<details>
<summary>Pista</summary>

Spring Data deriva la consulta del nombre del método: `findByNombreContainingIgnoreCase`. En el controlador, `@RequestParam(required = false)`.
</details>

<details>
<summary>Solución</summary>

```java
// ProductoRepository
List<Producto> findByNombreContainingIgnoreCase(String nombre);

// ProductoService / ProductoServiceImpl
@Override
@Transactional(readOnly = true)
public List<ProductoResponse> listar(String nombre) {
    List<Producto> productos = (nombre == null || nombre.isBlank())
            ? productoRepository.findAll()
            : productoRepository.findByNombreContainingIgnoreCase(nombre);
    return productos.stream().map(productoMapper::toResponse).toList();
}

// ProductoController
@GetMapping
public ResponseEntity<List<ProductoResponse>> listar(@RequestParam(required = false) String nombre) {
    return ResponseEntity.ok(productoService.listar(nombre));
}
```

Actualiza también la prueba `listar_devuelve200ConLosProductos` (ahora el mock es `productoService.listar(null)`).
</details>

### 🥇 Avanzado · Ningún error sin control

Haz que **cualquier** excepción no prevista responda `500` con el mismo formato JSON y el mensaje `"Error interno del servidor"`, sin `trace`, y que el detalle completo quede en el log **con el `traceId`**.

<details>
<summary>Pista</summary>

Un `@ExceptionHandler(Exception.class)` es el más genérico: Spring siempre elige el handler más específico, así que los otros cuatro siguen funcionando. Usa `log.error(mensaje, ex)` para que el stacktrace vaya al log y no al cliente.
</details>

<details>
<summary>Solución</summary>

```java
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    // ... handlers anteriores ...

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNoResource(NoResourceFoundException ex,
                                                                HttpServletRequest request) {
        return construir(HttpStatus.NOT_FOUND, "Recurso no encontrado", request);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGeneral(Exception ex, HttpServletRequest request) {
        log.error("Error no controlado en {}", request.getRequestURI(), ex);
        return construir(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno del servidor", request);
    }
}
```

Ojo con el primer handler: una ruta inexistente (`/api/v1/clientes`) lanza `NoResourceFoundException`. Si solo agregas el genérico, esa ruta pasaría de `404` a `500`. Por eso se atrapa antes con su propio `404`. Pruébalo apagando Oracle con la app corriendo (`docker stop sales-oracle`) y pidiendo `/api/v1/productos`: el cliente recibe el JSON limpio y el log muestra el stacktrace con el mismo `traceId` del header.
</details>

## ✅ Autoevaluación

<details>
<summary><b>1. ¿Por qué <code>ProductoRequest</code> no tiene <code>id</code> y <code>ProductoResponse</code> sí?</b></summary>

Porque el id lo asigna Oracle (`IDENTITY`), no el cliente. Si el request trajera `id`, alguien podría intentar crear con un id elegido o sobrescribir otro producto. En la actualización, el id viaja en la ruta (`PUT /{id}`), no en el cuerpo. La respuesta sí lo trae porque el cliente lo necesita para las siguientes operaciones.
</details>

<details>
<summary><b>2. En un <code>POST</code> con datos inválidos, ¿llega la petición a <code>ProductoServiceImpl</code>? ¿Cómo lo compruebas?</b></summary>

No. `@Valid` se ejecuta al resolver los argumentos del controlador; si falla, Spring lanza `MethodArgumentNotValidException` y ni siquiera entra a `crear`. La prueba lo comprueba con `verifyNoInteractions(productoService)`.
</details>

<details>
<summary><b>3. ¿Por qué el servicio lanza <code>ResourceNotFoundException</code> en lugar de devolver <code>ResponseEntity.notFound()</code>?</b></summary>

Porque el servicio no debe saber de HTTP. Expresa el problema de negocio ("no existe") y el `GlobalExceptionHandler` decide cómo se traduce (`404` con un JSON uniforme). Así, el mismo servicio podría usarse desde otro canal (un job, un evento) sin cambiar.
</details>

<details>
<summary><b>4. ¿Qué diferencia hay entre <code>"precio":-1</code> y <code>"precio":"abc"</code> en cuanto a la excepción y al cuerpo de respuesta?</b></summary>

`-1` es un número válido para Jackson: se crea el `ProductoRequest` y falla `@DecimalMin` → `MethodArgumentNotValidException` → `400` con `errores.precio`. `"abc"` no se puede convertir a `BigDecimal`: falla Jackson antes de validar → `HttpMessageNotReadableException` → `400` con `"El cuerpo de la petición no es un JSON válido"` y **sin** `errores`.
</details>

<details>
<summary><b>5. Un usuario te dice que "a las 4:28 p. m. falló algo". ¿Cómo te ayuda el <code>X-Trace-ID</code>?</b></summary>

Si te pasa el `X-Trace-ID` de la respuesta (el frontend puede mostrarlo en el mensaje de error), buscas ese id en `logs/sales.log` y obtienes **todas** las líneas de esa petición, aunque en ese segundo hubiera cientos de peticiones mezcladas.
</details>

## 🏠 Actividad autónoma (1.5 h)

**Documenta y prueba el contrato completo del recurso Producto.**

Entrega en tu repositorio, en `sales-backend/EVIDENCIAS-semana-02.md`:

- [ ] **Tabla de endpoints:** `Método | Ruta | Cuerpo de entrada | Éxito | Errores posibles` para los 5 endpoints, con un ejemplo real de respuesta para cada código (`200`, `201`, `204`, `400`, `404`).
- [ ] **Script de pruebas manuales:** un archivo `sales-backend/http/productos.http` (o una colección de Postman exportada) con todas las peticiones del Bloque E, incluidas las que fallan.
- [ ] **Trazabilidad:** una petición con `-H 'X-Trace-ID: <tu-codigo>'` y las líneas de `logs/sales.log` donde aparece tu código.
- [ ] **Pruebas:** la salida final de `./mvnw clean verify` (`Tests run: 15, Failures: 0`) y, si hiciste el reto básico, 16.
- [ ] **Captura** de Swagger UI con los 5 endpoints de Productos desplegados.

## 🏁 Cierre

**Ya sé hacer…**

- [ ] Implementar un CRUD REST con los verbos y códigos HTTP correctos (`200`, `201`, `204`, `400`, `404`).
- [ ] Separar DTO de entrada (`Request`) y de salida (`Response`) y validar la entrada con Bean Validation.
- [ ] Generar el mapeo entidad ↔ DTO con MapStruct y entender por qué necesita su procesador de anotaciones.
- [ ] Centralizar los errores en un `@RestControllerAdvice` con un formato JSON uniforme y sin trazas.
- [ ] Seguir una petición en los logs con un identificador de traza (`X-Trace-ID` + MDC).
- [ ] Probar la capa web con `@WebMvcTest` y un servicio simulado.

**Guarda tu avance:**

```bash
git add sales-backend
git commit -m "Semana 2: CRUD de productos con validación, errores globales y trazabilidad"
git push
```

Compara tu trabajo con la solución: `git fetch origin && git diff origin/semana-02 -- sales-backend/src`.

**La próxima semana:** objetos relacionados, **Categoría–Producto**. Esa columna `ID_CATEGORIA` que hasta hoy ignorabas pasa a ser una relación `@ManyToOne`, y vas a ver por qué devolver entidades en lugar de DTO habría sido un problema.
