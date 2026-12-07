# Semana 3 · Objetos relacionados: Categoría–Producto

<!-- gen:encabezado -->
| Unidad | Semana | Fecha | Rama de inicio | Rama de llegada | Tiempo total |
|---|:---:|---|---|---|---|
| 1. Backend REST empresarial | 3 de 16 | 29-03-2027 | [`semana-02`](https://github.com/upeu271/271-LP2-corp-sales/tree/semana-02) | [`semana-03`](https://github.com/upeu271/271-LP2-corp-sales/tree/semana-03) | 4 h (2 h teoría + 2 h práctica) + 1.5 h autónomas |
<!-- /gen:encabezado -->

<!-- gen:meditacion -->
## 🙏 Meditación (3–5 min) · Muchos miembros, un solo cuerpo

> **1 Corintios 12:12 (RVR1960).** «Porque así como el cuerpo es uno, y tiene muchos miembros, pero todos los miembros del cuerpo, siendo muchos, son un solo cuerpo, así también Cristo.»

Pablo describe a la iglesia como un cuerpo: cada miembro es distinto, ninguno es independiente y todos se necesitan. Un ojo no puede decirle a la mano "no te necesito". La unidad no borra las diferencias; las pone a trabajar juntas.

Esta semana relacionas entidades: un producto pertenece a una categoría, y esa relación tiene reglas. Una referencia a una categoría que no existe rompe la integridad del conjunto, y una relación mal diseñada puede generar un ciclo infinito al serializar. Las relaciones sanas, en el código y en la vida, tienen límites claros: cada parte sabe qué le corresponde y no invade a la otra.

Lo mismo vale para tu equipo de proyecto. Cada integrante aporta algo distinto, y el producto final solo funciona si las partes se integran con respeto. Nadie es "el que sabe" y los demás "los que miran": todos son miembros del mismo cuerpo.

**Para dialogar:** ¿Qué hace que una relación (de amistad, de equipo, de trabajo) sea sana y no "circular" o dependiente en exceso?

**Para esta semana:** Identifica un aporte de un compañero de equipo que no se ve en el código y agradécelo en voz alta.

<sub>Esta meditación forma parte de las [16 meditaciones del curso](../meditaciones.md).</sub>
<!-- /gen:meditacion -->

## 🎯 Meta de hoy

Al terminar, cada `Producto` va a **pertenecer a una `Categoria`** mediante una relación `@ManyToOne` sobre la columna `ID_CATEGORIA`, que existe desde la semana 1 pero hasta hoy nadie usaba. La respuesta de un producto va a llevar su categoría **anidada** (`"categoria":{"id":1,"nombre":"Bebidas"}`), vas a poder filtrar productos por categoría y `/api/v1/categorias` pasa a ser un **CRUD completo**.

También vas a cuidar la **integridad**: crear un producto con una categoría inexistente responde `404`, eliminar una categoría que todavía tiene productos o repetir un nombre responde **`409 Conflict`** con un mensaje que el usuario entiende, y el listado de productos sale en **un solo `SELECT` con `JOIN`** en lugar de caer en el problema **N+1**.

Partes de la rama `semana-02` y llegas a la rama `semana-03`.

## 🔥 Reto de arranque

La base tiene 3 categorías (Bebidas, Abarrotes, Limpieza) y 5 productos. **Bebidas tiene productos.** Un compañero ejecuta esto directamente en Oracle:

```text
SQL> DELETE FROM CATEGORIAS WHERE ID = 1;
ORA-02292: integrity constraint (SALES_APP.FK_PRODUCTOS_CATEGORIA) violated - child record found
```

Piensa en parejas durante 3 minutos:

1. ¿Qué intentó proteger Oracle? ¿Qué habría pasado con los productos de Bebidas si el `DELETE` hubiera funcionado?
2. Si `DELETE /api/v1/categorias/1` llega a la API, ¿qué código HTTP debería responder? ¿`400`, `404`, `409` o `500`? ¿Y qué **mensaje** le sirve al usuario?
3. Listas 8 productos que pertenecen a 3 categorías y quieres mostrar el nombre de la categoría de cada uno. ¿Cuántas consultas a Oracle crees que hacen falta? ¿Cuántas crees que hará Hibernate si no le dices nada?

> [!NOTE]
> La pregunta 2 la respondes con `curl` en el Bloque F. La pregunta 3 tiene una respuesta incómoda que vas a **ver** en la consola en el Bloque G: se llama *problema N+1*.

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

**Una relación entre tablas es una relación entre objetos.** En Oracle, `PRODUCTOS.ID_CATEGORIA` es una clave foránea (`FK_PRODUCTOS_CATEGORIA`) hacia `CATEGORIAS.ID`. En Java, en vez de guardar un `Long idCategoria`, el `Producto` guarda **el objeto** `Categoria`:

```java
@ManyToOne(fetch = FetchType.LAZY, optional = false)
@JoinColumn(name = "ID_CATEGORIA", nullable = false)
private Categoria categoria;
```

- `@ManyToOne`: **muchos** productos, **una** categoría. El lado "muchos" es el que tiene la FK, así que ahí va la anotación.
- `@JoinColumn(name = "ID_CATEGORIA")`: la columna FK. Hibernate la llena con el id de la categoría que asignes.
- **Unidireccional**: `Categoria` **no** tiene una lista de productos. Para preguntar "¿qué productos tiene la categoría 2?" usas el repositorio (`findByCategoriaId`). Es más simple y evita ciclos al serializar.
- `optional = false`: todo producto tiene categoría. Por eso Hibernate puede usar `JOIN` (inner) y no `LEFT JOIN`. El script `02_producto_categoria.sql` hace que la base diga lo mismo (`ID_CATEGORIA NOT NULL`).

**LAZY: la categoría se carga cuando alguien la toca.** Con `fetch = LAZY`, al leer un producto Hibernate pone en `categoria` un **proxy**: un objeto "vacío" que solo conoce el id. La primera vez que alguien llama `producto.getCategoria().getNombre()`, el proxy hace un `SELECT` a `CATEGORIAS`. Eso tiene dos consecuencias:

1. Si el proxy se toca **fuera de la transacción** (con `open-in-view: false`, en el controlador ya no hay sesión), falla con `LazyInitializationException`. Por eso el mapeo a DTO se hace **dentro** del servicio `@Transactional`.
2. Si recorres una lista de N productos y tocas la categoría de cada uno, puedes terminar con **1 consulta para la lista + 1 por cada categoría**: el **problema N+1**.

**N+1 y `@EntityGraph`.** La solución es pedirle al repositorio que traiga la relación **en la misma consulta**:

```java
@Override
@EntityGraph(attributePaths = "categoria")
List<Producto> findAll(Sort sort);
```

Hibernate genera entonces un único `SELECT ... FROM productos JOIN categorias ...`. El `@EntityGraph` va **en el método del repositorio** que usas para listar; si lo pones en otro método, el N+1 vuelve.

**La entidad no sale; sale un DTO anidado.** `ProductoResponse` no lleva la entidad `Categoria` (con su proxy de Hibernate) sino un `CategoriaResumen(id, nombre)`: lo mínimo que el cliente necesita para mostrar el producto. MapStruct lo arma reutilizando `CategoriaMapper` (`uses = CategoriaMapper.class`).

**Al entrar, el cliente manda un id; al salir, recibe un objeto.** `ProductoRequest` trae `categoriaId` (`@NotNull`). El servicio busca esa categoría y, si no existe, lanza `ResourceNotFoundException` → `404`. Nunca confíes en que el id que envía el cliente existe.

**`404` y `409` no son lo mismo.**

| Situación | Código | Quién lo decide |
|---|:-:|---|
| Falta `categoriaId` o el nombre está vacío | `400 Bad Request` | Bean Validation (`@Valid`), antes del servicio |
| La categoría (o el producto) del id indicado no existe | `404 Not Found` | Servicio → `ResourceNotFoundException` |
| La petición es válida, pero choca con el **estado actual** de los datos: eliminar una categoría con productos o repetir un nombre | `409 Conflict` | Servicio → `ConflictException` (nueva) |
| Una restricción de Oracle (FK, UNIQUE) rechaza algo que el servicio no previó | `409 Conflict` genérico | `GlobalExceptionHandler` atrapa `DataIntegrityViolationException` |

**Preguntar antes, y además tener una red.** La FK ya impediría borrar Bebidas, pero el cliente recibiría un `ORA-02292` traducido a un `500`. Por eso el servicio **pregunta primero** (`countByCategoriaId`) y lanza un `ConflictException` con un mensaje útil: *"No se puede eliminar la categoría 'Bebidas' porque tiene 3 producto(s) asociado(s)"*. Si aun así Oracle rechaza algo (por ejemplo, dos peticiones simultáneas), el manejador convierte la `DataIntegrityViolationException` en un `409` genérico **sin** filtrar el `ORA-xxxxx` al cliente.

**Métodos derivados.** Spring Data arma el SQL a partir del **nombre** del método. Estos son los SQL reales que generaron en `show-sql`:

| Método | SQL generado |
|---|---|
| `existsByNombreIgnoreCase(nombre)` | `select c1_0.id from categorias c1_0 where upper(c1_0.nombre)=upper(?) fetch first ? rows only` |
| `existsByNombreIgnoreCaseAndIdNot(nombre, id)` | `... where upper(c1_0.nombre)=upper(?) and c1_0.id<>? fetch first ? rows only` |
| `countByCategoriaId(id)` | `select count(p1_0.id) from productos p1_0 where p1_0.id_categoria=?` |

Así quedan las tablas:

```mermaid
erDiagram
    CATEGORIAS ||--o{ PRODUCTOS : "agrupa (FK_PRODUCTOS_CATEGORIA)"
    CATEGORIAS {
        NUMBER ID PK "IDENTITY"
        VARCHAR2 NOMBRE UK "80, UK_CATEGORIAS_NOMBRE"
        VARCHAR2 DESCRIPCION "200"
    }
    PRODUCTOS {
        NUMBER ID PK "IDENTITY"
        VARCHAR2 NOMBRE "120"
        NUMBER PRECIO "10,2 CHECK mayor o igual a 0"
        NUMBER STOCK "CHECK mayor o igual a 0"
        NUMBER ID_CATEGORIA FK "NOT NULL desde 02"
    }
```

Y así queda el código que construyes hoy (los métodos de la semana 2 que no cambian se omiten):

```mermaid
classDiagram
    direction LR
    class Categoria {
        <<Entity>>
        -Long id
        -String nombre
        -String descripcion
    }
    class Producto {
        <<Entity>>
        -Long id
        -String nombre
        -BigDecimal precio
        -Integer stock
        -Categoria categoria
    }
    class CategoriaRequest {
        <<record>>
        +String nombre
        +String descripcion
    }
    class CategoriaResponse {
        <<record>>
        +Long id
        +String nombre
        +String descripcion
    }
    class CategoriaResumen {
        <<record>>
        +Long id
        +String nombre
    }
    class ProductoRequest {
        <<record>>
        +String nombre
        +BigDecimal precio
        +Integer stock
        +Long categoriaId
    }
    class ProductoResponse {
        <<record>>
        +Long id
        +String nombre
        +BigDecimal precio
        +Integer stock
        +CategoriaResumen categoria
    }
    class CategoriaMapper {
        <<MapStruct>>
        +toEntity(CategoriaRequest) Categoria
        +toResponse(Categoria) CategoriaResponse
        +toResumen(Categoria) CategoriaResumen
        +actualizar(CategoriaRequest, Categoria) void
    }
    class ProductoMapper {
        <<MapStruct>>
        +toEntity(ProductoRequest) Producto
        +toResponse(Producto) ProductoResponse
    }
    class CategoriaRepository {
        <<interface>>
        +existsByNombreIgnoreCase(String) boolean
        +existsByNombreIgnoreCaseAndIdNot(String, Long) boolean
    }
    class ProductoRepository {
        <<interface>>
        +findAll(Sort) List~Producto~
        +findByCategoriaId(Long, Sort) List~Producto~
        +countByCategoriaId(Long) long
    }
    class CategoriaServiceImpl {
        +listar() List~CategoriaResponse~
        +obtener(Long) CategoriaResponse
        +crear(CategoriaRequest) CategoriaResponse
        +actualizar(Long, CategoriaRequest) CategoriaResponse
        +eliminar(Long) void
    }
    class ProductoServiceImpl {
        +listar() List~ProductoResponse~
        +listarPorCategoria(Long) List~ProductoResponse~
        +crear(ProductoRequest) ProductoResponse
        +actualizar(Long, ProductoRequest) ProductoResponse
    }
    class CategoriaController {
        <<RestController>>
        +listarProductos(Long) ResponseEntity
    }
    class ProductoController {
        <<RestController>>
        +listar(Long categoriaId) ResponseEntity
    }
    class ConflictException {
        <<RuntimeException>>
    }
    class ResourceNotFoundException {
        <<RuntimeException>>
    }
    class GlobalExceptionHandler {
        <<RestControllerAdvice>>
        +handleConflict(ConflictException) 409
        +handleDataIntegrity(DataIntegrityViolationException) 409
    }

    Producto "*" --> "1" Categoria : ManyToOne LAZY, ID_CATEGORIA
    ProductoResponse *-- "1" CategoriaResumen : categoria
    ProductoMapper ..> CategoriaMapper : uses
    CategoriaController --> CategoriaServiceImpl
    CategoriaController --> ProductoServiceImpl : subrecurso
    ProductoController --> ProductoServiceImpl
    CategoriaServiceImpl --> CategoriaRepository
    CategoriaServiceImpl --> ProductoRepository : countByCategoriaId
    CategoriaServiceImpl --> CategoriaMapper
    ProductoServiceImpl --> ProductoRepository
    ProductoServiceImpl --> CategoriaRepository : findById
    ProductoServiceImpl --> ProductoMapper
    CategoriaServiceImpl ..> ConflictException : lanza
    CategoriaServiceImpl ..> ResourceNotFoundException : lanza
    ProductoServiceImpl ..> ResourceNotFoundException : lanza
    GlobalExceptionHandler ..> ConflictException : convierte en 409
```

> [!NOTE]
> En el diagrama los controladores apuntan a las implementaciones para no duplicar cajas; en el código dependen de las **interfaces** `CategoriaService` y `ProductoService`, igual que en la semana 2.

Este es el flujo del `DELETE` de una categoría, con sus tres salidas posibles:

```mermaid
sequenceDiagram
    autonumber
    actor C as Cliente
    participant CT as CategoriaController
    participant S as CategoriaServiceImpl
    participant CR as CategoriaRepository
    participant PR as ProductoRepository
    participant DB as Oracle
    participant H as GlobalExceptionHandler

    C->>CT: DELETE /api/v1/categorias/1
    CT->>S: eliminar(1)
    Note over S: @Transactional
    S->>CR: findById(1)
    CR->>DB: SELECT ... FROM categorias WHERE id = ?
    alt la categoría no existe
        DB-->>CR: sin filas
        S-->>H: ResourceNotFoundException("Categoría no encontrada: 1")
        H-->>C: 404 Not Found
    else existe (Bebidas)
        DB-->>CR: Bebidas
        S->>PR: countByCategoriaId(1)
        PR->>DB: SELECT count(p1_0.id) FROM productos WHERE id_categoria = ?
        DB-->>PR: 3
        alt tiene productos (3 mayor que 0)
            S-->>H: ConflictException("No se puede eliminar la categoría 'Bebidas'...")
            H-->>C: 409 Conflict con message y path
            Note over DB: nunca se envió el DELETE, así que no hay ORA-02292
        else sin productos
            S->>CR: delete(categoria)
            CR->>DB: DELETE FROM categorias WHERE id = ?
            CT-->>C: 204 No Content
        end
    end
```

Y el listado de productos con `@EntityGraph`: **una sola consulta**, y MapStruct ya no dispara más `SELECT` al leer la categoría.

```mermaid
sequenceDiagram
    autonumber
    actor C as Cliente
    participant CT as ProductoController
    participant S as ProductoServiceImpl
    participant R as ProductoRepository
    participant DB as Oracle
    participant M as ProductoMapper + CategoriaMapper

    C->>CT: GET /api/v1/productos
    CT->>S: listar() (categoriaId es null)
    Note over S: @Transactional(readOnly = true)
    S->>R: findAll(Sort.by("id"))
    Note over R: @EntityGraph(attributePaths = "categoria")
    R->>DB: SELECT p.*, c.* FROM productos p JOIN categorias c ON c.id = p.id_categoria ORDER BY p.id
    DB-->>R: 8 filas (producto + categoría)
    R-->>S: List de Producto con Categoria ya cargada
    loop por cada producto
        S->>M: toResponse(producto)
        M->>M: toResumen(producto.getCategoria())
        Note over M: sin SELECT extra: la categoría ya está en memoria
    end
    S-->>CT: List de ProductoResponse
    CT-->>C: 200 OK con categoria anidada
    Note over R,DB: Sin @EntityGraph serían 4 SELECT: 1 de productos + 1 por cada categoría distinta (N+1)
```

<!-- gen:enlaces -->
> [!TIP]
> **Explicación interactiva de la semana 3:** [ábrela en GitHub Pages](https://upeu271.github.io/271-LP2-corp-sales/interactivo/semana-03/)
> o, si clonaste el repositorio, con doble clic en [`docs/interactivo/semana-03/index.html`](../../interactivo/semana-03/index.html).
<!-- /gen:enlaces -->

## 🛠️ Práctica guiada

> [!IMPORTANT]
> Parte de tu trabajo de la semana 2 (o de la rama `semana-02`). Antes de empezar: `docker ps` muestra `sales-oracle` como **`(healthy)`** y `./mvnw clean test` termina en `BUILD SUCCESS`. Hoy vas a **recrear el volumen** de Oracle, así que perderás los productos que hayas creado a mano.

### Bloque A · La base dice lo mismo que la entidad

- [ ] **A1.** Crea `sales-backend/db/02_producto_categoria.sql`. El contenedor ejecuta los scripts de `db/` en orden alfabético, así que corre después de `01_catalogo.sql`:

  ```sql
  -- Semana 3: todo producto pertenece a una categoría.
  -- La relación @ManyToOne(optional = false) de Producto se refuerza en la base de datos:
  -- ID_CATEGORIA pasa a ser obligatoria (la FK FK_PRODUCTOS_CATEGORIA ya existía desde 01_catalogo.sql).
  ALTER SESSION SET CONTAINER = FREEPDB1;

  ALTER TABLE SALES_APP.PRODUCTOS MODIFY (ID_CATEGORIA NOT NULL);

  -- Una categoría sin productos, para probar que sí se puede eliminar (DELETE -> 204).
  INSERT INTO SALES_APP.CATEGORIAS (NOMBRE, DESCRIPCION) VALUES ('Lácteos', 'Leche, yogurt y quesos');

  -- Más productos de ejemplo, repartidos entre las categorías existentes.
  INSERT INTO SALES_APP.PRODUCTOS (NOMBRE, PRECIO, STOCK, ID_CATEGORIA) VALUES ('Jugo de naranja 1 L', 5.40, 45, 1);
  INSERT INTO SALES_APP.PRODUCTOS (NOMBRE, PRECIO, STOCK, ID_CATEGORIA) VALUES ('Azúcar rubia 1 kg', 4.20, 80, 2);
  INSERT INTO SALES_APP.PRODUCTOS (NOMBRE, PRECIO, STOCK, ID_CATEGORIA) VALUES ('Lejía 1 L', 3.50, 50, 3);

  COMMIT;
  ```

- [ ] **A2.** Los scripts **solo corren al crear el volumen**. Recréalo:

  ```bash
  cd sales-backend
  docker compose -f compose-dev.yml down -v
  docker compose -f compose-dev.yml up -d
  ```

> [!TIP]
> **Punto de control A.** Cuando `docker inspect -f '{{.State.Health.Status}}' sales-oracle` diga `healthy`, `docker logs sales-oracle 2>&1 | grep 'running /container'` debe mostrar **los dos** scripts: `01_catalogo.sql` y `02_producto_categoria.sql`. La base queda con **4 categorías** (Lácteos sin productos) y **8 productos**.

### Bloque B · La relación en la entidad y los repositorios

- [ ] **B1.** En `catalogo/producto/entity/Producto.java` agrega la relación (importa `Categoria` desde `catalogo.categoria.entity`):

  ```java
  /**
   * Muchos productos pertenecen a una categoría. LAZY: Hibernate no trae la categoría
   * hasta que alguien la usa (por eso el repositorio pide un join con @EntityGraph al listar).
   */
  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "ID_CATEGORIA", nullable = false)
  private Categoria categoria;
  ```

> [!WARNING]
> `@ManyToOne` es **EAGER por defecto**. Escribe siempre `fetch = FetchType.LAZY` y decide en cada consulta qué necesitas cargar. Un EAGER olvidado trae datos que nadie pidió en todas las consultas.

- [ ] **B2.** Reemplaza `catalogo/producto/repository/ProductoRepository.java`:

  ```java
  public interface ProductoRepository extends JpaRepository<Producto, Long> {

      /**
       * Se redefine findAll(Sort) solo para agregarle @EntityGraph: Hibernate trae productos y categorías
       * en UN solo SELECT con JOIN, en vez de 1 consulta de productos + 1 por cada categoría (N+1).
       */
      @Override
      @EntityGraph(attributePaths = "categoria")
      List<Producto> findAll(Sort sort);

      /** Método derivado: ... WHERE ID_CATEGORIA = ?. También con la categoría cargada en el mismo SELECT. */
      @EntityGraph(attributePaths = "categoria")
      List<Producto> findByCategoriaId(Long categoriaId, Sort sort);

      /** Método derivado: SELECT COUNT(...) WHERE ID_CATEGORIA = ?. Lo usa CategoriaService antes de eliminar. */
      long countByCategoriaId(Long categoriaId);
  }
  ```

  `findByCategoriaId` se lee como "busca por `categoria` → `id`": Spring Data navega la relación y genera `WHERE p1_0.id_categoria=?` sin `JOIN` extra.

- [ ] **B3.** En `catalogo/categoria/repository/CategoriaRepository.java` agrega los dos métodos derivados para detectar nombres repetidos:

  ```java
  public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

      /** Métodos derivados: Spring Data arma el SELECT a partir del nombre del método. */
      boolean existsByNombreIgnoreCase(String nombre);

      boolean existsByNombreIgnoreCaseAndIdNot(String nombre, Long id);
  }
  ```

> [!NOTE]
> `existsByNombreIgnoreCase` es **más estricta** que la restricción `UK_CATEGORIAS_NOMBRE` de Oracle, que distingue mayúsculas: para Oracle, `bebidas` y `Bebidas` son distintos; para tu regla de negocio, no. `...AndIdNot` sirve al **actualizar**: la categoría 5 puede conservar su propio nombre, pero no tomar el de otra.

### Bloque C · DTO y mappers

- [ ] **C1.** Crea `catalogo/categoria/dto/CategoriaResumen.java`, la vista mínima que se anida en otros recursos:

  ```java
  /**
   * Vista mínima de una categoría para anidarla dentro de otros recursos (p. ej. ProductoResponse).
   * Solo id y nombre: el cliente no necesita la descripción completa en cada producto.
   */
  public record CategoriaResumen(Long id, String nombre) {
  }
  ```

- [ ] **C2.** Crea `catalogo/categoria/dto/CategoriaRequest.java`:

  ```java
  /** Datos que el cliente envía para registrar o actualizar una categoría. */
  public record CategoriaRequest(
          @NotBlank(message = "El nombre es obligatorio")
          @Size(max = 80, message = "El nombre no debe superar los 80 caracteres")
          String nombre,

          @Size(max = 200, message = "La descripción no debe superar los 200 caracteres")
          String descripcion) {
  }
  ```

- [ ] **C3.** En `ProductoRequest` agrega un último componente, y en `ProductoResponse` la categoría anidada:

  ```java
          @NotNull(message = "El stock es obligatorio")
          @PositiveOrZero(message = "El stock no puede ser negativo")
          Integer stock,

          @NotNull(message = "La categoría es obligatoria")
          Long categoriaId) {
  }
  ```

  ```java
  public record ProductoResponse(Long id, String nombre, BigDecimal precio, Integer stock,
                                 CategoriaResumen categoria) {
  }
  ```

- [ ] **C4.** Crea `catalogo/categoria/mapper/CategoriaMapper.java`:

  ```java
  @Mapper(componentModel = "spring")
  public interface CategoriaMapper {

      @Mapping(target = "id", ignore = true)
      Categoria toEntity(CategoriaRequest request);

      CategoriaResponse toResponse(Categoria categoria);

      /** La usa ProductoMapper (uses = CategoriaMapper.class) para anidar la categoría en el producto. */
      CategoriaResumen toResumen(Categoria categoria);

      @Mapping(target = "id", ignore = true)
      void actualizar(CategoriaRequest request, @MappingTarget Categoria categoria);
  }
  ```

- [ ] **C5.** Actualiza `ProductoMapper`: que **use** `CategoriaMapper` y que **ignore** `categoria` al convertir el request, porque el request solo trae un id:

  ```java
  @Mapper(componentModel = "spring", uses = CategoriaMapper.class)
  public interface ProductoMapper {

      /** La categoría no sale del request (solo trae categoriaId): el service la busca y la asigna. */
      @Mapping(target = "id", ignore = true)
      @Mapping(target = "categoria", ignore = true)
      Producto toEntity(ProductoRequest request);

      ProductoResponse toResponse(Producto producto);   // categoria -> CategoriaMapper.toResumen(...)

      /** Copia los datos del request sobre una entidad ya cargada (se usa al actualizar). */
      @Mapping(target = "id", ignore = true)
      @Mapping(target = "categoria", ignore = true)
      void actualizar(ProductoRequest request, @MappingTarget Producto producto);
  }
  ```

> [!TIP]
> **Punto de control C.** `./mvnw -q compile` sin advertencias de MapStruct. Abre `target/generated-sources/annotations/.../ProductoMapperImpl.java`: ahora inyecta `CategoriaMapper` y, dentro de `toResponse`, llama `categoriaMapper.toResumen( producto.getCategoria() )`. Esa llamada es la que toca el proxy LAZY.

### Bloque D · Una excepción para los conflictos

- [ ] **D1.** Crea `exception/ConflictException.java`:

  ```java
  /**
   * Se lanza cuando la operación es válida en forma pero choca con el estado actual de los datos
   * (p. ej. eliminar una categoría que todavía tiene productos). El handler global la convierte en 409.
   */
  public class ConflictException extends RuntimeException {
      public ConflictException(String mensaje) {
          super(mensaje);
      }
  }
  ```

- [ ] **D2.** En `GlobalExceptionHandler` (anótalo con `@Slf4j`) agrega dos manejadores. Reutilizan el método `construir(...)` de la semana 2, así que el JSON tiene el mismo formato que el `404`:

  ```java
  @ExceptionHandler(ConflictException.class)
  public ResponseEntity<Map<String, Object>> handleConflict(ConflictException ex,
                                                            HttpServletRequest request) {
      return construir(HttpStatus.CONFLICT, ex.getMessage(), request);
  }

  /**
   * Red de seguridad: si una restricción de Oracle (UNIQUE, FK, CHECK) rechaza la operación
   * sin que el service lo haya previsto, se responde 409 sin exponer el ORA-xxxxx al cliente.
   */
  @ExceptionHandler(DataIntegrityViolationException.class)
  public ResponseEntity<Map<String, Object>> handleDataIntegrity(DataIntegrityViolationException ex,
                                                                 HttpServletRequest request) {
      log.warn("Restricción de base de datos violada: {}", ex.getMostSpecificCause().getMessage());
      return construir(HttpStatus.CONFLICT,
              "La operación entra en conflicto con los datos existentes", request);
  }
  ```

> [!NOTE]
> El detalle técnico (`ORA-02292 ... child record found`) queda en **tu** log con `log.warn`, que además lleva el `traceId` de la semana 2. Al cliente solo le llega un mensaje genérico.

### Bloque E · Las reglas viven en los servicios

- [ ] **E1.** En `ProductoServiceImpl` inyecta `CategoriaRepository`, ordena los listados por id y asigna la categoría al crear y al actualizar:

  ```java
  private static final Sort POR_ID = Sort.by("id");

  private final ProductoRepository productoRepository;
  private final CategoriaRepository categoriaRepository;
  private final ProductoMapper productoMapper;

  @Override
  @Transactional(readOnly = true)
  public List<ProductoResponse> listar() {
      return productoRepository.findAll(POR_ID).stream().map(productoMapper::toResponse).toList();
  }

  @Override
  @Transactional(readOnly = true)
  public List<ProductoResponse> listarPorCategoria(Long categoriaId) {
      buscarCategoriaOFallar(categoriaId);   // 404 si la categoría no existe (y no una lista vacía engañosa)
      return productoRepository.findByCategoriaId(categoriaId, POR_ID).stream().map(productoMapper::toResponse).toList();
  }

  @Override
  @Transactional
  public ProductoResponse crear(ProductoRequest request) {
      Producto producto = productoMapper.toEntity(request);
      producto.setCategoria(buscarCategoriaOFallar(request.categoriaId()));
      producto = productoRepository.save(producto);
      log.info("Producto creado id={} nombre={} categoriaId={}",
              producto.getId(), producto.getNombre(), request.categoriaId());
      return productoMapper.toResponse(producto);
  }

  @Override
  @Transactional
  public ProductoResponse actualizar(Long id, ProductoRequest request) {
      Producto producto = buscarOFallar(id);
      Categoria categoria = buscarCategoriaOFallar(request.categoriaId());
      productoMapper.actualizar(request, producto);
      producto.setCategoria(categoria);
      return productoMapper.toResponse(productoRepository.save(producto));
  }

  private Categoria buscarCategoriaOFallar(Long categoriaId) {
      return categoriaRepository.findById(categoriaId)
              .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada: " + categoriaId));
  }
  ```

  Agrega `List<ProductoResponse> listarPorCategoria(Long categoriaId);` a la interfaz `ProductoService`.

- [ ] **E2.** Completa `CategoriaService` con `obtener`, `crear`, `actualizar` y `eliminar`, y reescribe `CategoriaServiceImpl` (el `toResponse` manual de la semana 1 desaparece: ahora lo hace `CategoriaMapper`):

  ```java
  @Slf4j
  @Service
  @RequiredArgsConstructor
  public class CategoriaServiceImpl implements CategoriaService {
      private final CategoriaRepository categoriaRepository;
      private final ProductoRepository productoRepository;
      private final CategoriaMapper categoriaMapper;

      @Override
      @Transactional(readOnly = true)
      public List<CategoriaResponse> listar() {
          return categoriaRepository.findAll(Sort.by("id")).stream().map(categoriaMapper::toResponse).toList();
      }

      @Override
      @Transactional(readOnly = true)
      public CategoriaResponse obtener(Long id) {
          return categoriaMapper.toResponse(buscarOFallar(id));
      }

      @Override
      @Transactional
      public CategoriaResponse crear(CategoriaRequest request) {
          if (categoriaRepository.existsByNombreIgnoreCase(request.nombre())) {
              throw new ConflictException("Ya existe una categoría con el nombre '" + request.nombre() + "'");
          }
          Categoria categoria = categoriaRepository.save(categoriaMapper.toEntity(request));
          log.info("Categoría creada id={} nombre={}", categoria.getId(), categoria.getNombre());
          return categoriaMapper.toResponse(categoria);
      }

      @Override
      @Transactional
      public CategoriaResponse actualizar(Long id, CategoriaRequest request) {
          Categoria categoria = buscarOFallar(id);
          if (categoriaRepository.existsByNombreIgnoreCaseAndIdNot(request.nombre(), id)) {
              throw new ConflictException("Ya existe una categoría con el nombre '" + request.nombre() + "'");
          }
          categoriaMapper.actualizar(request, categoria);
          return categoriaMapper.toResponse(categoriaRepository.save(categoria));
      }

      /**
       * Regla de negocio explícita: no se elimina una categoría que todavía agrupa productos.
       * La FK FK_PRODUCTOS_CATEGORIA también lo impediría, pero preguntar antes permite
       * responder 409 con un mensaje que el usuario entiende (en vez de un ORA-02292).
       */
      @Override
      @Transactional
      public void eliminar(Long id) {
          Categoria categoria = buscarOFallar(id);
          long productos = productoRepository.countByCategoriaId(id);
          if (productos > 0) {
              throw new ConflictException("No se puede eliminar la categoría '" + categoria.getNombre()
                      + "' porque tiene " + productos + " producto(s) asociado(s)");
          }
          categoriaRepository.delete(categoria);
          log.info("Categoría eliminada id={}", id);
      }

      private Categoria buscarOFallar(Long id) {
          return categoriaRepository.findById(id)
                  .orElseThrow(() -> new ResourceNotFoundException("Categoría no encontrada: " + id));
      }
  }
  ```

> [!IMPORTANT]
> Fíjate en **dónde** ocurre `productoMapper.toResponse(...)`: dentro de un método `@Transactional` del servicio. Con `open-in-view: false` (lo pusiste en la semana 1), la sesión de Hibernate se cierra al salir del servicio. Si mapearas en el controlador, el proxy LAZY ya no podría cargarse.

### Bloque F · Controladores y pruebas con `curl`

- [ ] **F1.** En `ProductoController`, el `GET` de la colección acepta un filtro opcional:

  ```java
  @Operation(summary = "Lista los productos registrados, opcionalmente filtrados por categoría")
  @ApiResponse(responseCode = "200", description = "Lista de productos")
  @ApiResponse(responseCode = "404", description = "Se filtró por una categoría que no existe")
  @GetMapping
  public ResponseEntity<List<ProductoResponse>> listar(
          @Parameter(description = "Id de la categoría para filtrar (opcional)")
          @RequestParam(required = false) Long categoriaId) {
      if (categoriaId != null) {
          return ResponseEntity.ok(productoService.listarPorCategoria(categoriaId));
      }
      return ResponseEntity.ok(productoService.listar());
  }
  ```

  Agrega también `@ApiResponse(responseCode = "404", description = "La categoría indicada no existe")` a `crear`, y en `actualizar` cambia la descripción del `404` a `"No existe el producto o la categoría indicada"`.

- [ ] **F2.** Completa `CategoriaController`. Ahora inyecta **dos** servicios: el suyo y `ProductoService`, para el subrecurso `/{id}/productos`:

  ```java
  @Tag(name = "Categorías", description = "CRUD de categorías y sus productos")
  @RestController
  @RequestMapping("/api/v1/categorias")
  @RequiredArgsConstructor
  public class CategoriaController {
      private final CategoriaService categoriaService;
      private final ProductoService productoService;

      // listar() de la semana 1 se queda igual

      @Operation(summary = "Consulta una categoría por id")
      @ApiResponse(responseCode = "200", description = "Categoría encontrada")
      @ApiResponse(responseCode = "404", description = "No existe una categoría con ese id")
      @GetMapping("/{id}")
      public ResponseEntity<CategoriaResponse> obtener(@PathVariable Long id) {
          return ResponseEntity.ok(categoriaService.obtener(id));
      }

      @Operation(summary = "Lista los productos de una categoría (subrecurso)")
      @ApiResponse(responseCode = "200", description = "Productos de la categoría (puede estar vacía)")
      @ApiResponse(responseCode = "404", description = "No existe una categoría con ese id")
      @GetMapping("/{id}/productos")
      public ResponseEntity<List<ProductoResponse>> listarProductos(@PathVariable Long id) {
          return ResponseEntity.ok(productoService.listarPorCategoria(id));
      }

      @Operation(summary = "Registra una categoría nueva")
      @ApiResponse(responseCode = "201", description = "Categoría creada")
      @ApiResponse(responseCode = "400", description = "Datos inválidos")
      @ApiResponse(responseCode = "409", description = "Ya existe una categoría con ese nombre")
      @PostMapping
      @ResponseStatus(HttpStatus.CREATED)
      public CategoriaResponse crear(@Valid @RequestBody CategoriaRequest request) {
          return categoriaService.crear(request);
      }

      @Operation(summary = "Actualiza una categoría existente")
      @ApiResponse(responseCode = "200", description = "Categoría actualizada")
      @ApiResponse(responseCode = "400", description = "Datos inválidos")
      @ApiResponse(responseCode = "404", description = "No existe una categoría con ese id")
      @PutMapping("/{id}")
      public ResponseEntity<CategoriaResponse> actualizar(@PathVariable Long id,
                                                          @Valid @RequestBody CategoriaRequest request) {
          return ResponseEntity.ok(categoriaService.actualizar(id, request));
      }

      @Operation(summary = "Elimina una categoría sin productos")
      @ApiResponse(responseCode = "204", description = "Categoría eliminada")
      @ApiResponse(responseCode = "404", description = "No existe una categoría con ese id")
      @ApiResponse(responseCode = "409", description = "La categoría tiene productos asociados")
      @DeleteMapping("/{id}")
      @ResponseStatus(HttpStatus.NO_CONTENT)
      public void eliminar(@PathVariable Long id) {
          categoriaService.eliminar(id);
      }
  }
  ```

- [ ] **F3.** Arranca la app (`./mvnw spring-boot:run`) y prueba **en este orden** sobre la base recién creada. Para no repetir, define un alias:

  ```bash
  alias c="curl -s -w '\nHTTP %{http_code}\n'"
  ```

  **Productos con su categoría:**

  ```bash
  c http://localhost:8080/api/v1/productos
  ```

  ```text
  [{"id":1,"nombre":"Agua mineral 625 ml","precio":1.5,"stock":120,"categoria":{"id":1,"nombre":"Bebidas"}},{"id":2,"nombre":"Gaseosa 1.5 L","precio":6.9,"stock":60,"categoria":{"id":1,"nombre":"Bebidas"}},{"id":3,"nombre":"Arroz extra 5 kg","precio":22.5,"stock":40,"categoria":{"id":2,"nombre":"Abarrotes"}},{"id":4,"nombre":"Aceite vegetal 1 L","precio":9.8,"stock":35,"categoria":{"id":2,"nombre":"Abarrotes"}},{"id":5,"nombre":"Detergente 2 kg","precio":18.9,"stock":25,"categoria":{"id":3,"nombre":"Limpieza"}},{"id":6,"nombre":"Jugo de naranja 1 L","precio":5.4,"stock":45,"categoria":{"id":1,"nombre":"Bebidas"}},{"id":7,"nombre":"Azúcar rubia 1 kg","precio":4.2,"stock":80,"categoria":{"id":2,"nombre":"Abarrotes"}},{"id":8,"nombre":"Lejía 1 L","precio":3.5,"stock":50,"categoria":{"id":3,"nombre":"Limpieza"}}]
  HTTP 200
  ```

  **Filtrar: "vacío" no es lo mismo que "no existe":**

  ```bash
  c 'http://localhost:8080/api/v1/productos?categoriaId=1'    # 3 productos de Bebidas (ids 1, 2 y 6)
  c 'http://localhost:8080/api/v1/productos?categoriaId=4'    # Lácteos existe pero no tiene productos
  c 'http://localhost:8080/api/v1/productos?categoriaId=99'   # la categoría no existe
  ```

  ```text
  []
  HTTP 200
  {"timestamp":"2026-12-07T21:35:37.813699Z","status":404,"error":"Not Found","message":"Categoría no encontrada: 99","path":"/api/v1/productos"}
  HTTP 404
  ```

  El subrecurso `c http://localhost:8080/api/v1/categorias/2/productos` devuelve los 3 productos de Abarrotes (ids 3, 4 y 7), y `.../categorias/99/productos` responde el mismo `404`.

  **Crear un producto: `201`, `404` o `400` según el `categoriaId`:**

  ```bash
  c -X POST http://localhost:8080/api/v1/productos -H 'Content-Type: application/json' \
    -d '{"nombre":"Yogurt fresa 1 L","precio":7.20,"stock":30,"categoriaId":4}'
  c -X POST http://localhost:8080/api/v1/productos -H 'Content-Type: application/json' \
    -d '{"nombre":"Yogurt fresa 1 L","precio":7.20,"stock":30,"categoriaId":99}'
  c -X POST http://localhost:8080/api/v1/productos -H 'Content-Type: application/json' \
    -d '{"nombre":"Yogurt fresa 1 L","precio":7.20,"stock":30}'
  ```

  ```text
  {"id":9,"nombre":"Yogurt fresa 1 L","precio":7.20,"stock":30,"categoria":{"id":4,"nombre":"Lácteos"}}
  HTTP 201
  {"timestamp":"2026-12-07T21:35:37.897881Z","status":404,"error":"Not Found","message":"Categoría no encontrada: 99","path":"/api/v1/productos"}
  HTTP 404
  {"timestamp":"2026-12-07T21:35:37.907724Z","status":400,"error":"Bad Request","message":"Error de validación en los datos enviados","path":"/api/v1/productos","errores":{"categoriaId":"La categoría es obligatoria"}}
  HTTP 400
  ```

  Si **falta** `categoriaId`, corta Bean Validation (`400`) y el servicio ni se entera. Si **viene** pero no existe, el que responde es el servicio (`404`).

  **El CRUD de categorías y sus `409`:**

  ```bash
  c -X POST http://localhost:8080/api/v1/categorias -H 'Content-Type: application/json' \
    -d '{"nombre":"Panadería","descripcion":"Pan, galletas y queques"}'
  c -X POST http://localhost:8080/api/v1/categorias -H 'Content-Type: application/json' -d '{"nombre":"bebidas"}'
  c -X PUT  http://localhost:8080/api/v1/categorias/5 -H 'Content-Type: application/json' \
    -d '{"nombre":"Panadería","descripcion":"Pan del día, galletas y queques"}'
  c -X PUT  http://localhost:8080/api/v1/categorias/5 -H 'Content-Type: application/json' \
    -d '{"nombre":"Limpieza","descripcion":"x"}'
  ```

  ```text
  {"id":5,"nombre":"Panadería","descripcion":"Pan, galletas y queques"}
  HTTP 201
  {"timestamp":"2026-12-07T21:35:37.682441Z","status":409,"error":"Conflict","message":"Ya existe una categoría con el nombre 'bebidas'","path":"/api/v1/categorias"}
  HTTP 409
  {"id":5,"nombre":"Panadería","descripcion":"Pan del día, galletas y queques"}
  HTTP 200
  {"timestamp":"2026-12-07T21:35:37.729754Z","status":409,"error":"Conflict","message":"Ya existe una categoría con el nombre 'Limpieza'","path":"/api/v1/categorias/5"}
  HTTP 409
  ```

  `"bebidas"` en minúsculas también choca (*ignore case*). El `PUT` de la categoría 5 con **su mismo** nombre funciona gracias a `...AndIdNot`.

  **Eliminar una categoría con productos (la pregunta 2 del reto):**

  ```bash
  c -X DELETE http://localhost:8080/api/v1/categorias/1
  c -X DELETE http://localhost:8080/api/v1/categorias/4    # Lácteos ya tiene el Yogurt (id 9)
  c -X DELETE http://localhost:8080/api/v1/productos/9
  c -X DELETE http://localhost:8080/api/v1/categorias/4    # ahora sí
  ```

  ```text
  {"timestamp":"2026-12-07T21:35:37.995161Z","status":409,"error":"Conflict","message":"No se puede eliminar la categoría 'Bebidas' porque tiene 3 producto(s) asociado(s)","path":"/api/v1/categorias/1"}
  HTTP 409
  {"timestamp":"2026-12-07T21:35:38.011254Z","status":409,"error":"Conflict","message":"No se puede eliminar la categoría 'Lácteos' porque tiene 1 producto(s) asociado(s)","path":"/api/v1/categorias/4"}
  HTTP 409

  HTTP 204

  HTTP 204
  ```

> [!TIP]
> **Punto de control F.** Obtuviste exactamente esos códigos (los `timestamp` serán otros). En `logs/sales.log` aparecen, cada una con su traceId, líneas como:
>
> ```text
> INFO  p.e.u.s.c.p.s.ProductoServiceImpl - Producto creado id=9 nombre=Yogurt fresa 1 L categoriaId=4
> WARN  o.s.w.s.m.m.a.ExceptionHandlerExceptionResolver - Resolved [pe.edu.upeu.sales.exception.ConflictException: No se puede eliminar la categoría 'Bebidas' porque tiene 3 producto(s) asociado(s)]
> INFO  p.e.u.s.c.c.s.CategoriaServiceImpl - Categoría eliminada id=4
> ```

### Bloque G · Ver el problema N+1 con tus propios ojos

Con `show-sql: true` y `format_sql: true` (perfil `dev`), cada consulta aparece en la consola de `spring-boot:run` precedida de `Hibernate:`.

- [ ] **G1.** Recrea el volumen para volver a los 8 productos (`down -v` y `up -d`). Luego, **comenta temporalmente** el `@EntityGraph` de `findAll(Sort)` en `ProductoRepository`, reinicia y ejecuta `curl -s http://localhost:8080/api/v1/productos > /dev/null`. Cuenta los `SELECT`. Salen **4**: uno de productos y uno por cada categoría distinta.

  ```sql
  Hibernate:
      select
          p1_0.id,
          p1_0.id_categoria,
          p1_0.nombre,
          p1_0.precio,
          p1_0.stock
      from
          productos p1_0
  Hibernate:
      select
          c1_0.id,
          c1_0.descripcion,
          c1_0.nombre
      from
          categorias c1_0
      where
          c1_0.id=?
  Hibernate:
      select ... from categorias c1_0 where c1_0.id=?     -- (idéntico, 2.ª categoría)
  Hibernate:
      select ... from categorias c1_0 where c1_0.id=?     -- (idéntico, 3.ª categoría)
  ```

  ¿Por qué 3 y no 8 consultas de categorías? Dentro de la misma transacción, el **contexto de persistencia** (caché de primer nivel) reutiliza la categoría que ya cargó. Pero con 100 productos de 30 categorías serían **31** consultas, y con cada categoría nueva que alguien registre, el listado se vuelve más lento. Las consultas se disparan desde `ProductoMapperImpl`, cuando `toResumen` lee `getNombre()` del proxy.

- [ ] **G2.** Descomenta el `@EntityGraph`, reinicia y repite. Ahora sale **un solo** `SELECT`:

  ```sql
  Hibernate:
      select
          p1_0.id,
          p1_0.id_categoria,
          c1_0.id,
          c1_0.descripcion,
          c1_0.nombre,
          p1_0.nombre,
          p1_0.precio,
          p1_0.stock
      from
          productos p1_0
      join
          categorias c1_0
              on c1_0.id=p1_0.id_categoria
      order by
          p1_0.id
  ```

  Fíjate en que es `join` (inner) y no `left join`: lo permite `optional = false`.

- [ ] **G3.** Compara con los otros dos caminos:
  - `GET /api/v1/productos?categoriaId=1` → **2** `SELECT`: uno para validar que la categoría existe y otro con el mismo `join ... where p1_0.id_categoria=? order by p1_0.id`.
  - `GET /api/v1/productos/1` → **2** `SELECT` (producto y luego su categoría). Es "1+1", no N+1: `findById` no tiene `@EntityGraph` y se dejó así a propósito para que compares. Mejorarlo es el reto 🥈.

> [!TIP]
> **Punto de control G.** Puedes explicarle a un compañero, con la consola delante, por qué el listado bajó de 4 consultas a 1 y qué pasaría con 1000 productos de 200 categorías **sin** `@EntityGraph` (201 consultas).

### Bloque H · Pruebas de la capa web

- [ ] **H1.** En `CategoriaControllerTest` agrega un **segundo** `@MockitoBean`, porque el controlador ahora depende de `ProductoService` (subrecurso):

  ```java
  @WebMvcTest(CategoriaController.class)
  class CategoriaControllerTest {

      @Autowired
      private MockMvc mockMvc;

      @Autowired
      private ObjectMapper objectMapper;

      @MockitoBean
      private CategoriaService categoriaService;

      @MockitoBean
      private ProductoService productoService;
  ```

- [ ] **H2.** Escribe la prueba del `409`. El servicio es un mock, así que le ordenas lanzar la excepción y verificas que el manejador la convierte bien:

  ```java
  @Test
  void eliminar_conProductosAsociados_devuelve409() throws Exception {
      doThrow(new ConflictException(
              "No se puede eliminar la categoría 'Bebidas' porque tiene 3 producto(s) asociado(s)"))
              .when(categoriaService).eliminar(1L);

      mockMvc.perform(delete("/api/v1/categorias/1"))
              .andExpect(status().isConflict())
              .andExpect(jsonPath("$.message")
                      .value("No se puede eliminar la categoría 'Bebidas' porque tiene 3 producto(s) asociado(s)"));
  }
  ```

  Con `void` no se puede usar `when(...).thenThrow(...)`: se usa `doThrow(...).when(mock).metodo(...)`.

- [ ] **H3.** En `ProductoControllerTest`, todos los `ProductoRequest` llevan ahora un cuarto argumento, `categoriaId` (por ejemplo `new ProductoRequest("Yogurt fresa 1 L", new BigDecimal("7.20"), 30, 4L)`), y los `ProductoResponse` un quinto: `new CategoriaResumen(1L, "Bebidas")`. Verifica el JSON anidado con `jsonPath("$[0].categoria.nombre").value("Bebidas")`.

- [ ] **H4.** Corre todo con Oracle encendido:

  ```bash
  ./mvnw clean verify
  ```

> [!TIP]
> **Punto de control H.** `BUILD SUCCESS` con **27 pruebas, 0 fallos**: `CategoriaControllerTest` (10), `ProductoControllerTest` (13), `HelloControllerTest` (1), `ModularityTests` (2) y `SalesBackendApplicationTests` (1). Esta última levanta el contexto completo: con `ddl-auto: validate` confirma que el `@ManyToOne` coincide con la columna `ID_CATEGORIA` real.

- [ ] **H5.** Abre <http://localhost:8080/swagger-ui.html>. En **Categorías** hay 6 operaciones (incluido `GET /api/v1/categorias/{id}/productos`) y el esquema `ProductoResponse` tiene `categoria` como referencia a `CategoriaResumen`.

## 🆘 ¿Te atascaste?

<details>
<summary><b>El listado de productos dispara un <code>SELECT</code> a <code>categorias</code> por cada categoría (N+1)</b></summary>

Es lo que viste en el Bloque G1, y pasó de verdad al construir la rama: con la relación LAZY, cada `producto.getCategoria().getNombre()` que hace MapStruct dispara una consulta. Revisa que el método **que realmente usas** tenga `@EntityGraph(attributePaths = "categoria")`. El servicio llama `findAll(POR_ID)`, es decir, `findAll(Sort)`. Si redefiniste `findAll()` sin parámetros, el `@EntityGraph` está en un método que nadie llama y el N+1 sigue ahí. Lo mismo para `findByCategoriaId(..., Sort)`.
</details>

<details>
<summary><b>El listado sale desordenado: ids 6, 7, 8, 1, 2…</b></summary>

También pasó de verdad: después de insertar productos con el script `02`, Oracle devolvió las filas en otro orden. Un `SELECT` **sin** `ORDER BY` no garantiza ningún orden. Usa `findAll(Sort.by("id"))` y verás `order by p1_0.id` en el SQL.
</details>

<details>
<summary><b><code>LazyInitializationException: could not initialize proxy [Categoria#1] - no Session</code></b></summary>

Tocaste el proxy LAZY cuando la sesión de Hibernate ya estaba cerrada. Con `open-in-view: false`, la sesión vive solo mientras dura el método `@Transactional` del servicio. Pasa si mapeas a DTO en el controlador, o si quitaste `@Transactional(readOnly = true)` del método de listar. Solución: mapea **dentro** del servicio transaccional (como en el Bloque E) y usa `@EntityGraph` cuando sepas que vas a necesitar la relación.
</details>

<details>
<summary><b>Devolví la entidad <code>Producto</code> en el controlador y Jackson falla con <code>hibernateLazyInitializer</code></b></summary>

Jackson intenta serializar el **proxy** de Hibernate que está en `categoria`, con sus campos internos, y no sabe cómo. Es exactamente la razón por la que, desde la semana 1, la entidad nunca sale por la API: devuelve `ProductoResponse` con `CategoriaResumen`. (Con relaciones bidireccionales es peor: `Categoria → productos → categoria → ...` produce un ciclo infinito.)
</details>

<details>
<summary><b><code>CategoriaControllerTest</code> no arranca: <i>No qualifying bean of type 'ProductoService'</i></b></summary>

`@WebMvcTest(CategoriaController.class)` solo crea el controlador; **todas** sus dependencias deben ser mocks. Ahora `CategoriaController` también usa `ProductoService` para el subrecurso, así que agrega `@MockitoBean private ProductoService productoService;` (paso H1).
</details>

<details>
<summary><b>MapStruct avisa: <i>Unmapped target property: "categoria"</i></b></summary>

En `toEntity` y en `actualizar`, el destino (`Producto`) tiene `categoria` pero el origen (`ProductoRequest`) solo trae `categoriaId`, así que MapStruct no sabe con qué llenarla. Es correcto: la categoría la busca y la asigna el servicio. Decláralo con `@Mapping(target = "categoria", ignore = true)` (paso C5).
</details>

<details>
<summary><b>Productos con <code>ID_CATEGORIA</code> nulo desaparecen del listado</b></summary>

`ddl-auto: validate` revisa que la columna exista, pero **no** que sea `NOT NULL`. Si tu base tiene filas viejas sin categoría, el `join` (inner) que genera `optional = false` las deja fuera del listado sin avisar. Por eso el script `02` vuelve la columna `NOT NULL`: la base y la entidad dicen lo mismo. Si el script no se aplicó, revisa `docker logs sales-oracle 2>&1 | grep 'running /container'` y recrea el volumen (`down -v` y `up -d`).
</details>

<details>
<summary><b>El <code>DELETE</code> de una categoría con productos responde <code>500</code> con un <code>ORA-02292</code></b></summary>

El servicio no está preguntando antes de borrar (falta `countByCategoriaId`) **y** el manejador no tiene el handler de `DataIntegrityViolationException`. Con el paso E2, el cliente recibe el `409` con el mensaje claro. Con el paso D2, aunque algo se escape, recibe un `409` genérico y el `ORA` queda solo en tu log.
</details>

<details>
<summary><b><code>Port 8080 was already in use</code></b></summary>

Otro proceso usa el puerto (`lsof -nP -iTCP:8080 -sTCP:LISTEN` en macOS/Linux, `netstat -ano | findstr :8080` en Windows). Si no puedes cerrarlo, arranca con `./mvnw spring-boot:run -Dspring-boot.run.arguments=--server.port=8081` y cambia `8080` por `8081` en todos los `curl` de esta guía. Las respuestas son idénticas.
</details>

## 🏆 Retos por niveles

### 🥉 Básico · La prueba del subrecurso que no existe

`CategoriaControllerTest` prueba el subrecurso `/{id}/productos` solo en el camino feliz. Escribe una prueba que verifique que `GET /api/v1/categorias/99/productos` responde `404` con el mensaje `"Categoría no encontrada: 99"`.

<details>
<summary>Pista</summary>

El método que debe fallar es del **otro** mock: `productoService.listarPorCategoria(99L)`.
</details>

<details>
<summary>Solución</summary>

```java
@Test
void listarProductos_conCategoriaInexistente_devuelve404() throws Exception {
    when(productoService.listarPorCategoria(99L))
            .thenThrow(new ResourceNotFoundException("Categoría no encontrada: 99"));

    mockMvc.perform(get("/api/v1/categorias/99/productos"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.message").value("Categoría no encontrada: 99"))
            .andExpect(jsonPath("$.path").value("/api/v1/categorias/99/productos"));
}
```

Ahora son 28 pruebas.
</details>

### 🥈 Intermedio · De "1+1" a una sola consulta

`GET /api/v1/productos/1` hace 2 `SELECT` (Bloque G3). Haz que haga **uno solo**, sin tocar el servicio.

<details>
<summary>Pista</summary>

`findById` también es un método de `JpaRepository` que puedes redefinir en tu interfaz, igual que hiciste con `findAll(Sort)`.
</details>

<details>
<summary>Solución</summary>

En `ProductoRepository`:

```java
@Override
@EntityGraph(attributePaths = "categoria")
Optional<Producto> findById(Long id);
```

En la consola debe aparecer un solo `select ... from productos p1_0 join categorias c1_0 on c1_0.id=p1_0.id_categoria where p1_0.id=?`. Ojo: `actualizar` y `eliminar` también usan `findById`, así que ellos también traerán la categoría en el mismo `SELECT`. Aquí es barato (una fila), pero piensa siempre **qué** métodos afecta un `@EntityGraph`.
</details>

### 🥇 Avanzado · Resumen de categorías sin N+1

Crea `GET /api/v1/categorias/resumen`, que devuelva cada categoría con su cantidad de productos, ordenada por id, **con una sola consulta**, incluidas las categorías con `0` productos:

```json
[{"id":1,"nombre":"Bebidas","cantidadProductos":3}, ... ,{"id":4,"nombre":"Lácteos","cantidadProductos":0}]
```

<details>
<summary>Pista</summary>

`Categoria` no tiene lista de productos (la relación es unidireccional), pero en JPQL puedes hacer `left join` entre dos entidades con una condición `on`. Una *constructor expression* (`select new ...`) crea el DTO directamente desde la consulta. No uses `countByCategoriaId` en un bucle: eso sería otra vez N+1.
</details>

<details>
<summary>Solución</summary>

DTO en `catalogo/categoria/dto/CategoriaConProductos.java`:

```java
public record CategoriaConProductos(Long id, String nombre, Long cantidadProductos) {
}
```

En `CategoriaRepository`:

```java
@Query("""
        select new pe.edu.upeu.sales.catalogo.categoria.dto.CategoriaConProductos(c.id, c.nombre, count(p.id))
        from Categoria c
        left join Producto p on p.categoria = c
        group by c.id, c.nombre
        order by c.id
        """)
List<CategoriaConProductos> resumen();
```

En el servicio, un método `@Transactional(readOnly = true)` que devuelve `categoriaRepository.resumen()`, y en el controlador:

```java
@Operation(summary = "Lista las categorías con su cantidad de productos")
@GetMapping("/resumen")
public ResponseEntity<List<CategoriaConProductos>> resumen() {
    return ResponseEntity.ok(categoriaService.resumen());
}
```

Con la base recién creada: Bebidas 3, Abarrotes 3, Limpieza 2, Lácteos 0. Con `left join` aparece Lácteos; con `join` desaparecería. `count(p.id)` cuenta `0` cuando no hay productos (en cambio, `count(*)` contaría la fila de la categoría y daría `1`).

> [!NOTE]
> `/resumen` no choca con `/{id}`: Spring prefiere la ruta literal. Sin embargo, `/{id}` espera un `Long`, así que si escribes mal `/resumn` recibirás el `400` de `MethodArgumentTypeMismatchException` de la semana 2.
</details>

## ✅ Autoevaluación

<details>
<summary><b>1. ¿Por qué <code>@ManyToOne</code> va en <code>Producto</code> y no en <code>Categoria</code>?</b></summary>

Porque la FK (`ID_CATEGORIA`) está en la tabla `PRODUCTOS`: cada producto apunta a **una** categoría. El lado que tiene la FK es el dueño de la relación. Si quisieras navegar al revés, agregarías un `@OneToMany(mappedBy = "categoria")` en `Categoria`, pero aquí no hace falta: `findByCategoriaId` resuelve esa consulta sin crear ciclos.
</details>

<details>
<summary><b>2. ¿Qué es el problema N+1 y cómo lo resolviste?</b></summary>

Es 1 consulta para traer N filas, más 1 consulta por cada fila (o, como viste, por cada categoría distinta) para cargar una relación LAZY cuando alguien la toca. Se resuelve trayendo la relación en la misma consulta con `@EntityGraph(attributePaths = "categoria")` en el método del repositorio que usas para listar. El listado pasó de 4 `SELECT` a 1 con `JOIN`.
</details>

<details>
<summary><b>3. <code>?categoriaId=4</code> responde <code>[]</code> y <code>?categoriaId=99</code> responde <code>404</code>. ¿Por qué no devolver <code>[]</code> en los dos casos?</b></summary>

Porque significan cosas distintas: "Lácteos existe y no tiene productos" frente a "esa categoría no existe". Una lista vacía para un id inexistente engañaría al cliente (por ejemplo, a un frontend con un id mal escrito). Por eso `listarPorCategoria` llama primero a `buscarCategoriaOFallar`.
</details>

<details>
<summary><b>4. La FK de Oracle ya impide borrar una categoría con productos. ¿Para qué el <code>countByCategoriaId</code> y la <code>ConflictException</code>?</b></summary>

Para que la regla de negocio sea **visible** en el código y el cliente reciba un `409` con un mensaje útil ("tiene 3 producto(s) asociado(s)") en vez de un `ORA-02292` convertido en `500`. La FK sigue siendo la última defensa, y el handler de `DataIntegrityViolationException` evita que, si algo se escapa (dos peticiones simultáneas), el `ORA` llegue al cliente.
</details>

<details>
<summary><b>5. ¿Por qué <code>ProductoResponse</code> lleva <code>CategoriaResumen</code> y no <code>CategoriaResponse</code> ni la entidad?</b></summary>

La entidad no sale nunca: es un proxy de Hibernate que Jackson no sabe serializar y que expone la tabla. `CategoriaResponse` traería la descripción repetida en cada producto, y el cliente no la necesita para pintar una lista. `CategoriaResumen(id, nombre)` es lo mínimo: el id para enlazar y el nombre para mostrar.
</details>

## 🏠 Actividad autónoma (1.5 h)

**Documenta la relación y las reglas de integridad del catálogo.**

Entrega en tu repositorio, en `sales-backend/EVIDENCIAS-semana-03.md`:

- [ ] **Modelo:** el diagrama entidad-relación de `CATEGORIAS` y `PRODUCTOS` (puedes copiar y adaptar el `erDiagram` de esta guía) y una explicación, en tus palabras, de `fetch = LAZY` y `optional = false`.
- [ ] **Tabla de endpoints de categorías:** `Método | Ruta | Cuerpo | Éxito | Errores posibles` para los 6 endpoints, con un ejemplo real de `201`, `204`, `400`, `404` y los **dos** `409` (nombre duplicado y categoría con productos).
- [ ] **N+1:** el SQL de la consola **antes** y **después** del `@EntityGraph` (Bloque G) y el número de `SELECT` de cada caso.
- [ ] **Script de pruebas manuales:** `sales-backend/http/categorias.http` (o una colección de Postman) con todas las peticiones del Bloque F, en el orden de la guía.
- [ ] **Pruebas:** la salida final de `./mvnw clean verify` (`Tests run: 27, Failures: 0`) y, si hiciste el reto básico, 28.

## 🏁 Cierre

**Ya sé hacer…**

- [ ] Mapear una clave foránea como relación `@ManyToOne` LAZY y explicar qué es el proxy.
- [ ] Reconocer el problema N+1 en el SQL de la consola y resolverlo con `@EntityGraph`.
- [ ] Anidar un DTO resumido (`CategoriaResumen`) en otra respuesta con MapStruct (`uses`).
- [ ] Validar que el id de una relación existe y responder `404` si no.
- [ ] Distinguir `400`, `404` y `409`, y responder `409` con `ConflictException` cuando una operación choca con los datos.
- [ ] Escribir métodos derivados de Spring Data (`existsBy...`, `countBy...`, `findBy...`) y leer el SQL que generan.

**Guarda tu avance:**

```bash
git add sales-backend
git commit -m "Semana 3: relación producto-categoría, CRUD de categorías y conflictos 409"
git push
```

Compara tu trabajo con la solución: `git fetch origin && git diff origin/semana-03 -- sales-backend/src`.

**La próxima semana:** operación **cabecera–detalle**, `Venta` y `DetalleVenta`. Ahí la relación va en los dos sentidos (una venta **tiene** muchos detalles), y vas a guardar la cabecera y sus detalles en **una sola transacción**: o se guarda todo, o nada.
