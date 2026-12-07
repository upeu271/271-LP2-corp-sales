# Semana 4 · Operación cabecera–detalle: Venta y DetalleVenta

<!-- gen:encabezado -->
| Unidad | Semana | Fecha | Rama de inicio | Rama de llegada | Tiempo total |
|---|:---:|---|---|---|---|
| 1. Backend REST empresarial | 4 de 16 | 05-04-2027 | [`semana-03`](https://github.com/upeu271/271-LP2-corp-sales/tree/semana-03) | [`semana-04`](https://github.com/upeu271/271-LP2-corp-sales/tree/semana-04) | 4 h (2 h teoría + 2 h práctica) + 1.5 h autónomas |
<!-- /gen:encabezado -->

<!-- gen:meditacion -->
## 🙏 Meditación (3–5 min) · Calcular antes de edificar

> **Lucas 14:28 (RVR1960).** «Porque ¿quién de vosotros, queriendo edificar una torre, no se sienta primero y calcula los gastos, a ver si tiene lo que necesita para acabarla?»

Jesús habla de alguien que empieza una torre y no la puede terminar, y de la vergüenza de dejar la obra a medias. Su punto es el compromiso: seguirle es una decisión completa, pensada, no un entusiasmo pasajero.

Una venta con sus detalles funciona igual. Antes de confirmarla, el sistema "se sienta y calcula": ¿hay stock suficiente para cada producto? ¿el total cuadra? Si algo falla, la transacción hace *rollback* y todo vuelve a como estaba; no queda una venta a medias ni un stock descontado a medias. Todo o nada. Esa es la integridad que esperamos de una base de datos, y también de una persona: que sus compromisos se cumplan completos o no se asuman a la ligera.

A veces la madurez consiste en reconocer a tiempo que no tenemos lo necesario para terminar algo, y decirlo con honestidad en vez de dejar torres a medio construir.

**Para dialogar:** ¿Qué compromiso de este ciclo necesitas "calcular" mejor antes de asumirlo, o cumplir completo ahora que lo asumiste?

**Para esta semana:** Prueba a propósito el caso de stock insuficiente y comprueba que no quede nada a medias en la base de datos.

<sub>Esta meditación forma parte de las [16 meditaciones del curso](../meditaciones.md).</sub>
<!-- /gen:meditacion -->

## 🎯 Meta de hoy

Hasta hoy, cada petición tocaba **una sola tabla**: crear un producto, borrar una categoría. Hoy construyes la primera **operación** del Sistema de Ventas: `POST /api/v1/ventas` registra una venta con **varias líneas**, toma el precio vigente de cada producto, calcula subtotales y total, y **descuenta el stock** de cada producto. Todo eso ocurre en **una sola transacción**: o se guarda todo, o no se guarda nada.

Al terminar vas a tener:

- Un módulo nuevo de Spring Modulith, **`ventas`**, que usa el catálogo **solo** a través de su API pública (`ProductoService` y `ProductoResponse`), declarada con `@NamedInterface`.
- La relación **bidireccional** `Venta 1 —— * DetalleVenta` con `cascade = ALL`, `orphanRemoval = true` y un método `agregarDetalle` que mantiene sincronizados los dos lados.
- Una venta que, si una línea no tiene stock, responde **`409 Conflict`** y hace **rollback**: el stock de las líneas anteriores **no cambia**. Lo vas a comprobar en Oracle y con una prueba automática (`VentaRollbackTest`).

Partes de la rama `semana-03` y llegas a la rama `semana-04`.

## 🔥 Reto de arranque

En la bodega hay **118** botellas de agua y **25** detergentes. Un cliente lleva a la caja **5 aguas y 100 detergentes**. Un sistema hecho a la rápida procesa la compra así, línea por línea:

```text
Línea 1: agua x 5        -> UPDATE PRODUCTOS SET STOCK = 113 WHERE ID = 1      ✔
Línea 2: detergente x 100 -> ¡solo hay 25!                                     ✘ error
```

Piensa en parejas durante 3 minutos:

1. Después del error, ¿cuántas aguas dice el sistema que hay? ¿Cuántas hay **de verdad** en el estante?
2. ¿Debería quedar registrada una venta "a medias", solo con el agua? ¿Quién la pagaría?
3. ¿Qué código HTTP debería recibir la caja: `400`, `404`, `409` o `500`? ¿Qué **mensaje** le sirve al cajero?

> [!NOTE]
> Vas a enviar exactamente esta venta en el Bloque F y vas a mirar el stock en Oracle **antes** y **después**. Spoiler: el agua seguirá en 118. Entender **por qué** es el corazón de la sesión.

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

**Cabecera–detalle.** Una venta es un documento con dos partes: la **cabecera** (`VENTAS`: fecha, estado, total) y sus **líneas** (`DETALLE_VENTAS`: qué producto, cuántas unidades, a qué precio, subtotal). Es el mismo patrón de una factura, una orden de compra o una guía de remisión. Una línea no tiene sentido sin su cabecera: si se borra la venta, se borran sus líneas. Eso es una **composición**.

**Relación bidireccional: un lado manda.** En Java la venta conoce sus líneas y cada línea conoce su venta:

```java
// Venta (lado inverso)
@OneToMany(mappedBy = "venta", cascade = CascadeType.ALL, orphanRemoval = true)
private List<DetalleVenta> detalles = new ArrayList<>();

// DetalleVenta (lado dueño: aquí vive la FK ID_VENTA)
@ManyToOne(fetch = FetchType.LAZY, optional = false)
@JoinColumn(name = "ID_VENTA", nullable = false)
private Venta venta;
```

- **`mappedBy = "venta"`** le dice a Hibernate: *"la FK no es mía; la maneja el campo `venta` de `DetalleVenta`"*. Lo que Hibernate escribe en `ID_VENTA` sale del lado **dueño** (`detalle.getVenta()`), **no** de la lista.
- **`cascade = CascadeType.ALL`**: lo que le haces a la venta se lo hace a sus detalles. Un solo `ventaRepository.save(venta)` inserta la cabecera **y** todas sus líneas.
- **`orphanRemoval = true`**: si sacas un detalle de la lista, Hibernate borra esa fila. Un detalle "huérfano" no puede existir.

**`agregarDetalle`: sincroniza los dos lados.** Si solo haces `venta.getDetalles().add(detalle)`, la lista tiene el detalle pero `detalle.venta` sigue en `null`, y Hibernate intentaría insertar `ID_VENTA = NULL`. Por eso la entidad tiene un método que hace las dos cosas a la vez:

```java
public void agregarDetalle(DetalleVenta detalle) {
    detalles.add(detalle);
    detalle.setVenta(this);
}
```

**El precio lo pone el servidor.** El cliente solo envía `productoId` y `cantidad`. Si aceptaras el precio del JSON, cualquiera podría comprarse un televisor a S/ 0.01. El servicio toma el **precio vigente** del catálogo y lo **copia** en el detalle (`PRECIO_UNITARIO`), junto con el nombre (`NOMBRE_PRODUCTO`). Es una **foto** del momento de la venta: si mañana el agua sube a S/ 2.00, la venta de hoy debe seguir diciendo S/ 1.50.

**`@Transactional`: todo o nada.** `VentaServiceImpl.crear` está anotado con `@Transactional`. Spring abre una transacción al entrar al método y, al salir:

| Cómo termina `crear` | Qué hace Spring | Qué queda en Oracle |
|---|---|---|
| Normalmente (devuelve el `VentaResponse`) | **COMMIT** | La venta, sus detalles y el stock descontado |
| Lanza una `RuntimeException` (p. ej. `StockInsuficienteException`) | **ROLLBACK** | **Nada**: ni venta, ni detalles, ni descuentos de stock |

Dos detalles que hacen que esto funcione:

1. **Propagación `REQUIRED` (la de siempre).** `ProductoServiceImpl.descontarStock` también es `@Transactional`, pero como ya hay una transacción abierta, **se une a ella** en lugar de abrir otra. Por eso el descuento del agua y el error del detergente viven en la misma transacción y se deshacen juntos.
2. **Solo las excepciones no verificadas.** Por defecto, Spring hace rollback con `RuntimeException` y `Error`, **no** con excepciones *checked* (`extends Exception`). `StockInsuficienteException extends ConflictException extends RuntimeException`, así que sí dispara el rollback.

**Dirty checking: el `UPDATE` llega al final.** `descontarStock` no llama a `save()`. Hace `producto.setStock(stock - cantidad)` sobre una entidad **managed** (cargada dentro de la transacción), y Hibernate recuerda el cambio. El `UPDATE PRODUCTOS` recién se envía a Oracle en el **flush**, justo antes del commit. Si la transacción termina en rollback, ese `UPDATE` **nunca sale**. Lo vas a ver en el log en el Bloque G: el agua baja a 113 **en memoria**, pero en Oracle sigue en 118.

**Un módulo nuevo y sus fronteras.** Spring Modulith trata cada paquete directo bajo `pe.edu.upeu.sales` como un módulo. Ahora hay cuatro: `catalogo`, `exception`, `filter` y **`ventas`**. Por defecto, la **API pública** de un módulo es solo su **paquete raíz** (`pe.edu.upeu.sales.catalogo`); todos los subpaquetes (`producto.service`, `producto.dto`, `producto.entity`, `producto.repository`) son **internos**. `ventas` necesita leer productos y descontar stock, pero **no** debe tocar la entidad `Producto` ni `ProductoRepository`. La solución es abrir **dos puertas con nombre**:

| Archivo | Anotación | Qué expone |
|---|---|---|
| `catalogo/producto/service/package-info.java` | `@NamedInterface("producto-service")` | `ProductoService` (con el método nuevo `descontarStock`) |
| `catalogo/producto/dto/package-info.java` | `@NamedInterface("producto-dto")` | `ProductoResponse` y los demás DTO de producto |
| `ventas/package-info.java` | `@ApplicationModule(allowedDependencies = {...})` | Nada: es la **lista blanca** de lo que `ventas` puede usar |

Por eso `DetalleVenta` guarda el producto como `Long productoId` y **no** como `@ManyToOne Producto`: la entidad `Producto` es interna del catálogo. La integridad la sigue garantizando Oracle con la FK `FK_DETALLE_VENTAS_PRODUCTO`.

```mermaid
flowchart LR
    subgraph VENTAS["módulo ventas"]
        VS["VentaServiceImpl"]
    end
    subgraph CATALOGO["módulo catalogo"]
        PSV["producto.service<br/>@NamedInterface producto-service"]
        PDT["producto.dto<br/>@NamedInterface producto-dto"]
        PRE["producto.repository<br/>interno"]
        PEN["producto.entity<br/>interno"]
        PSV --> PRE
        PRE --> PEN
    end
    EXC["exception<br/>paquete raíz = API pública"]
    VS -->|"obtener y descontarStock"| PSV
    VS -->|"ProductoResponse"| PDT
    VS -->|"StockInsuficienteException"| EXC
    VS -.->|"PROHIBIDO: ModularityTests falla"| PRE
    linkStyle 5 stroke:#b42318,stroke-width:2px,stroke-dasharray:5 5
```

**Los códigos de esta operación.**

| Situación | Código | Quién lo decide |
|---|:-:|---|
| Venta registrada | `201 Created` | `@ResponseStatus(HttpStatus.CREATED)` en el controlador |
| Sin detalles (`[]` o falta la lista), `cantidad <= 0`, falta `productoId` | `400 Bad Request` | `@Valid` (también **dentro** de la lista), antes del servicio |
| Algún `productoId` no existe | `404 Not Found` + rollback | `ProductoService.obtener` → `ResourceNotFoundException` |
| Alguna línea pide más de lo que hay | `409 Conflict` + rollback | `descontarStock` → `StockInsuficienteException` |

Así quedan las tablas (el script nuevo es `db/03_ventas.sql`):

```mermaid
erDiagram
    VENTAS ||--|{ DETALLE_VENTAS : "tiene (FK_DETALLE_VENTAS_VENTA)"
    PRODUCTOS ||--o{ DETALLE_VENTAS : "se vende en (FK_DETALLE_VENTAS_PRODUCTO)"
    VENTAS {
        NUMBER ID PK "IDENTITY"
        TIMESTAMP FECHA "NOT NULL"
        VARCHAR2 ESTADO "20, CK_VENTAS_ESTADO: REGISTRADA o ANULADA"
        NUMBER TOTAL "12,2 CHECK mayor o igual a 0"
    }
    DETALLE_VENTAS {
        NUMBER ID PK "IDENTITY"
        NUMBER ID_VENTA FK "NOT NULL"
        NUMBER ID_PRODUCTO FK "NOT NULL"
        VARCHAR2 NOMBRE_PRODUCTO "120, foto del nombre"
        NUMBER CANTIDAD "CK_DETALLE_VENTAS_CANTIDAD mayor que 0"
        NUMBER PRECIO_UNITARIO "10,2 foto del precio"
        NUMBER SUBTOTAL "12,2"
    }
    PRODUCTOS {
        NUMBER ID PK "IDENTITY"
        VARCHAR2 NOMBRE "120"
        NUMBER PRECIO "10,2"
        NUMBER STOCK "se descuenta al vender"
        NUMBER ID_CATEGORIA FK "NOT NULL"
    }
```

Y así queda el código que construyes hoy:

```mermaid
classDiagram
    direction LR
    class Venta {
        <<Entity>>
        -Long id
        -LocalDateTime fecha
        -EstadoVenta estado
        -BigDecimal total
        -List~DetalleVenta~ detalles
        +agregarDetalle(DetalleVenta detalle) void
    }
    class DetalleVenta {
        <<Entity>>
        -Long id
        -Venta venta
        -Long productoId
        -String nombreProducto
        -Integer cantidad
        -BigDecimal precioUnitario
        -BigDecimal subtotal
    }
    class EstadoVenta {
        <<enumeration>>
        REGISTRADA
        ANULADA
    }
    class VentaRequest {
        <<record>>
        +List~DetalleVentaRequest~ detalles
    }
    class DetalleVentaRequest {
        <<record>>
        +Long productoId
        +Integer cantidad
    }
    class VentaResponse {
        <<record>>
        +Long id
        +LocalDateTime fecha
        +EstadoVenta estado
        +BigDecimal total
        +List~DetalleVentaResponse~ detalles
    }
    class DetalleVentaResponse {
        <<record>>
        +Long productoId
        +String nombreProducto
        +Integer cantidad
        +BigDecimal precioUnitario
        +BigDecimal subtotal
    }
    class VentaController {
        <<RestController>>
        +listar() List~VentaResponse~
        +obtener(Long id) VentaResponse
        +crear(VentaRequest request) VentaResponse
    }
    class VentaService {
        <<interface>>
        +listar() List~VentaResponse~
        +obtener(Long id) VentaResponse
        +crear(VentaRequest request) VentaResponse
    }
    class VentaServiceImpl {
        <<Service>>
        -VentaRepository ventaRepository
        -ProductoService productoService
        -VentaMapper ventaMapper
        +crear(VentaRequest request) VentaResponse
    }
    class VentaRepository {
        <<interface>>
        +findAll(Sort sort) List~Venta~
        +findById(Long id) Optional~Venta~
    }
    class VentaMapper {
        <<Mapper>>
        +toResponse(Venta venta) VentaResponse
        +toDetalleResponse(DetalleVenta detalle) DetalleVentaResponse
    }
    class ProductoService {
        <<interface>>
        +obtener(Long id) ProductoResponse
        +descontarStock(Long id, Integer cantidad) void
    }
    class ProductoResponse {
        <<record>>
        +Long id
        +String nombre
        +BigDecimal precio
        +Integer stock
        +CategoriaResumen categoria
    }
    class StockInsuficienteException
    class ConflictException
    class RuntimeException

    Venta "1" *-- "1..*" DetalleVenta : detalles, cascade ALL, orphanRemoval
    Venta --> EstadoVenta
    VentaRequest "1" *-- "1..*" DetalleVentaRequest
    VentaResponse "1" *-- "1..*" DetalleVentaResponse
    VentaController --> VentaService
    VentaService <|.. VentaServiceImpl
    VentaServiceImpl --> VentaRepository
    VentaServiceImpl --> VentaMapper
    VentaServiceImpl --> ProductoService : API pública de catalogo
    ProductoService ..> ProductoResponse
    DetalleVenta ..> ProductoResponse : solo guarda productoId
    VentaRepository ..> Venta
    VentaMapper ..> VentaResponse
    ProductoService ..> StockInsuficienteException : lanza
    StockInsuficienteException --|> ConflictException
    ConflictException --|> RuntimeException
    note for VentaServiceImpl "crear es @Transactional: todo o nada"
    note for ProductoService "@NamedInterface producto-service"
```

Este es el viaje de `POST /api/v1/ventas`, con los dos finales posibles:

```mermaid
sequenceDiagram
    autonumber
    actor C as Cliente
    participant VC as VentaController
    participant VS as VentaServiceImpl
    participant PS as ProductoService (catalogo)
    participant VR as VentaRepository
    participant DB as Oracle
    participant GH as GlobalExceptionHandler

    C->>VC: POST /api/v1/ventas con detalles
    Note over VC: @Valid VentaRequest y cada DetalleVentaRequest. Si falla: 400 y el servicio no se llama
    VC->>VS: crear(request)
    Note over VS,DB: BEGIN TRANSACTION (@Transactional)
    VS->>VS: new Venta(fecha = now, estado = REGISTRADA)
    loop por cada DetalleVentaRequest
        VS->>PS: obtener(productoId)
        PS->>DB: SELECT productos y su categoria
        DB-->>PS: fila del producto
        PS-->>VS: ProductoResponse (precio vigente, 404 si no existe)
        VS->>PS: descontarStock(productoId, cantidad)
        Note over PS: se une a la misma transacción (REQUIRED)
        PS-->>VS: stock menos cantidad, solo en memoria
        VS->>VS: subtotal = precio x cantidad, agregarDetalle(detalle)
    end
    alt stock suficiente en todas las líneas
        VS->>VR: save(venta)
        VR->>DB: INSERT VENTAS + INSERT DETALLE_VENTAS x N (cascade)
        Note over VS,DB: COMMIT: el flush envía UPDATE PRODUCTOS x N
        VS-->>VC: VentaResponse
        VC-->>C: 201 Created con la venta y sus detalles
    else stock insuficiente en alguna línea
        PS--xVS: StockInsuficienteException
        Note over VS,DB: ROLLBACK: ningún INSERT ni UPDATE se confirma
        VS--xGH: la excepción sale de crear()
        GH-->>C: 409 Conflict "Stock insuficiente para Detergente 2 kg: disponible 25, solicitado 100"
    end
```

<!-- gen:enlaces -->
> [!TIP]
> **Explicación interactiva de la semana 4:** [ábrela en GitHub Pages](https://upeu271.github.io/271-LP2-corp-sales/interactivo/semana-04/)
> o, si clonaste el repositorio, con doble clic en [`docs/interactivo/semana-04/index.html`](../../interactivo/semana-04/index.html).
<!-- /gen:enlaces -->

## 🛠️ Práctica guiada

> [!IMPORTANT]
> Partes de tu rama de la semana 3 (o de `origin/semana-03`) con Oracle encendido y **healthy**, y con `./mvnw clean verify` en verde (**27 pruebas**). Al final de hoy serán **38**.

Estructura del módulo nuevo:

```text
pe/edu/upeu/sales/ventas/
├── package-info.java                      ← @ApplicationModule (lista blanca)
└── venta/{controller,dto,entity,mapper,repository,service}
```

### Bloque A · Las tablas de la venta

- [ ] **A1.** Crea `sales-backend/db/03_ventas.sql`. Copia el archivo completo de la [rama `semana-04`](https://github.com/upeu271/271-LP2-corp-sales/blob/semana-04/sales-backend/db/03_ventas.sql). Este es su núcleo:

  ```sql
  ALTER SESSION SET CONTAINER = FREEPDB1;

  CREATE TABLE SALES_APP.VENTAS (
      ID     NUMBER(19) GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
      FECHA  TIMESTAMP          NOT NULL,
      ESTADO VARCHAR2(20 CHAR)  NOT NULL,
      TOTAL  NUMBER(12,2)       NOT NULL,
      CONSTRAINT CK_VENTAS_ESTADO CHECK (ESTADO IN ('REGISTRADA', 'ANULADA')),
      CONSTRAINT CK_VENTAS_TOTAL  CHECK (TOTAL >= 0)
  );

  CREATE TABLE SALES_APP.DETALLE_VENTAS (
      ID              NUMBER(19) GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
      ID_VENTA        NUMBER(19)         NOT NULL,
      ID_PRODUCTO     NUMBER(19)         NOT NULL,
      NOMBRE_PRODUCTO VARCHAR2(120 CHAR) NOT NULL,
      CANTIDAD        NUMBER(10)         NOT NULL,
      PRECIO_UNITARIO NUMBER(10,2)       NOT NULL,
      SUBTOTAL        NUMBER(12,2)       NOT NULL,
      CONSTRAINT CK_DETALLE_VENTAS_CANTIDAD CHECK (CANTIDAD > 0),
      CONSTRAINT CK_DETALLE_VENTAS_PRECIO   CHECK (PRECIO_UNITARIO >= 0),
      CONSTRAINT FK_DETALLE_VENTAS_VENTA FOREIGN KEY (ID_VENTA)
          REFERENCES SALES_APP.VENTAS (ID),
      CONSTRAINT FK_DETALLE_VENTAS_PRODUCTO FOREIGN KEY (ID_PRODUCTO)
          REFERENCES SALES_APP.PRODUCTOS (ID)
  );

  CREATE INDEX SALES_APP.IX_DETALLE_VENTAS_VENTA    ON SALES_APP.DETALLE_VENTAS (ID_VENTA);
  CREATE INDEX SALES_APP.IX_DETALLE_VENTAS_PRODUCTO ON SALES_APP.DETALLE_VENTAS (ID_PRODUCTO);
  ```

- [ ] **A2.** Los scripts de `db/` solo corren cuando se **crea** el volumen. Tienes dos caminos:

  ```bash
  cd sales-backend
  # Opción 1: empezar de cero (borra los datos de DEV y corre 01, 02 y 03)
  docker compose -f compose-dev.yml down -v
  docker compose -f compose-dev.yml up -d

  # Opción 2: conservar el volumen y correr solo el script nuevo
  docker exec -i sales-oracle sqlplus -s / as sysdba < db/03_ventas.sql
  ```

> [!TIP]
> **Punto de control A.** Mira el stock inicial; lo vas a necesitar para comprobar el rollback:
>
> ```bash
> docker exec -i sales-oracle sqlplus -s SALES_APP/123456@localhost/FREEPDB1 <<'EOF'
> SELECT ID, NOMBRE, STOCK FROM PRODUCTOS WHERE ID IN (1,2,5,8) ORDER BY ID;
> SELECT (SELECT COUNT(*) FROM VENTAS) VENTAS, (SELECT COUNT(*) FROM DETALLE_VENTAS) DETALLES FROM DUAL;
> EOF
> ```
>
> ```text
>   ID NOMBRE                  STOCK
> ---- ---------------------- ------
>    1 Agua mineral 625 ml       120
>    2 Gaseosa 1.5 L              60
>    5 Detergente 2 kg            25
>    8 Lejía 1 L                  50
>
> VENTAS DETALLES
> ------ --------
>      0        0
> ```

### Bloque B · Abrir el catálogo, pero solo lo necesario

Primero **provoca** el error, para entender qué protege Spring Modulith.

- [ ] **B1.** Agrega a `ProductoService` el método que usará el módulo de ventas:

  ```java
  /**
   * Resta unidades del stock. Lo usa el módulo ventas.
   * @throws pe.edu.upeu.sales.exception.ResourceNotFoundException si el producto no existe (404)
   * @throws pe.edu.upeu.sales.exception.StockInsuficienteException si no alcanza el stock (409)
   */
  void descontarStock(Long id, Integer cantidad);
  ```

- [ ] **B2.** Crea la excepción en `exception/StockInsuficienteException.java`. Hereda de la `ConflictException` de la semana 3, así que el `@ExceptionHandler(ConflictException.class)` que ya tienes la convierte en `409` **sin** escribir un handler nuevo (los handlers también atrapan subclases):

  ```java
  public class StockInsuficienteException extends ConflictException {
      public StockInsuficienteException(String mensaje) {
          super(mensaje);
      }
  }
  ```

- [ ] **B3.** Implementa `descontarStock` en `ProductoServiceImpl`. Fíjate en que **no** llama a `save()`:

  ```java
  /**
   * Sin save(): el producto está "managed" dentro de la transacción y Hibernate hace el UPDATE
   * al hacer commit (dirty checking). Si la transacción termina en rollback, el UPDATE nunca se confirma.
   */
  @Override
  @Transactional
  public void descontarStock(Long id, Integer cantidad) {
      Producto producto = buscarOFallar(id);
      if (producto.getStock() < cantidad) {
          throw new StockInsuficienteException("Stock insuficiente para " + producto.getNombre()
                  + ": disponible " + producto.getStock() + ", solicitado " + cantidad);
      }
      producto.setStock(producto.getStock() - cantidad);
      log.debug("Stock descontado productoId={} cantidad={} nuevoStock={}", id, cantidad, producto.getStock());
  }
  ```

  La regla es `stock < cantidad`: vender **exactamente** lo que hay (25 de 25) está permitido.

- [ ] **B4.** Haz el experimento: crea solo el paquete `ventas/venta/service` con un `VentaServiceImpl` que inyecte `ProductoService` y use `ProductoResponse` (puedes adelantar el Bloque E) y corre `./mvnw test -Dtest=ModularityTests`. **Sin** `package-info.java` falla así (mensaje real):

  ```text
  - Module 'ventas' depends on non-exposed type pe.edu.upeu.sales.catalogo.producto.service.ProductoService within module 'catalogo'!
  - Module 'ventas' depends on non-exposed type pe.edu.upeu.sales.catalogo.producto.dto.ProductoResponse within module 'catalogo'!
  ```

  Spring Modulith tiene razón: para él, `producto.service` y `producto.dto` son paquetes **internos** de `catalogo`.

- [ ] **B5.** Abre las dos puertas con nombre. `catalogo/producto/service/package-info.java`:

  ```java
  /**
   * API pública del catálogo para otros módulos: ProductoService es la única forma en que, por ejemplo,
   * el módulo ventas puede leer productos o descontar stock. Nunca accede a ProductoRepository ni a la
   * entidad Producto (esos paquetes siguen siendo internos del módulo catalogo).
   */
  @org.springframework.modulith.NamedInterface("producto-service")
  package pe.edu.upeu.sales.catalogo.producto.service;
  ```

  `catalogo/producto/dto/package-info.java`:

  ```java
  @org.springframework.modulith.NamedInterface("producto-dto")
  package pe.edu.upeu.sales.catalogo.producto.dto;
  ```

- [ ] **B6.** Escribe la lista blanca del módulo nuevo en `ventas/package-info.java`:

  ```java
  /**
   * Módulo de ventas (operación cabecera–detalle).
   * Declara explícitamente de qué puede depender: solo de la API pública de producto en el catálogo
   * (ProductoService y sus DTO) y de las excepciones comunes.
   */
  @org.springframework.modulith.ApplicationModule(
          displayName = "Ventas",
          allowedDependencies = {"catalogo :: producto-service", "catalogo :: producto-dto", "exception"})
  package pe.edu.upeu.sales.ventas;
  ```

  `exception` no necesita `@NamedInterface`: todas sus clases están en el paquete raíz del módulo, que ya es API pública.

> [!WARNING]
> `@NamedInterface` sobre un paquete expone **todos** sus tipos, también `ProductoServiceImpl`. Si quisieras esconder la implementación, la moverías a otro subpaquete. En el curso no lo hacemos para no reestructurar `catalogo`; la disciplina es inyectar siempre la **interfaz**.

> [!TIP]
> **Punto de control B.** `./mvnw test -Dtest=ModularityTests` termina en `BUILD SUCCESS`. Ahora rompe la regla a propósito: inyecta `ProductoRepository` en `VentaServiceImpl` (el atajo tentador) y vuelve a correrla. Mensaje real:
>
> ```text
> - Module 'ventas' depends on module 'catalogo' via pe.edu.upeu.sales.ventas.venta.service.VentaServiceImpl -> pe.edu.upeu.sales.catalogo.producto.repository.ProductoRepository. Allowed targets: catalogo :: producto-service, catalogo :: producto-dto, exception.
> ```
>
> Deshaz el cambio antes de seguir.

### Bloque C · Cabecera y detalle en Java

- [ ] **C1.** `ventas/venta/entity/EstadoVenta.java`. Se guarda como texto y la base lo restringe con `CK_VENTAS_ESTADO`:

  ```java
  public enum EstadoVenta {
      REGISTRADA,
      ANULADA
  }
  ```

- [ ] **C2.** `ventas/venta/entity/Venta.java` (la cabecera):

  ```java
  @Entity
  @Table(name = "VENTAS")
  @Getter
  @Setter
  @NoArgsConstructor
  public class Venta {
      @Id
      @GeneratedValue(strategy = GenerationType.IDENTITY)
      @Column(name = "ID")
      private Long id;

      @Column(name = "FECHA", nullable = false)
      private LocalDateTime fecha;

      @Enumerated(EnumType.STRING)
      @Column(name = "ESTADO", nullable = false, length = 20)
      private EstadoVenta estado;

      @Column(name = "TOTAL", nullable = false, precision = 12, scale = 2)
      private BigDecimal total;

      /**
       * mappedBy = "venta": la FK (ID_VENTA) la maneja DetalleVenta.venta; este lado es el inverso.
       * cascade = ALL: al guardar la venta se guardan sus detalles (un solo save).
       * orphanRemoval = true: un detalle que se quita de la lista se borra de la BD.
       */
      @OneToMany(mappedBy = "venta", cascade = CascadeType.ALL, orphanRemoval = true)
      private List<DetalleVenta> detalles = new ArrayList<>();

      /** Mantiene sincronizados los dos lados de la relación (lista y referencia a la cabecera). */
      public void agregarDetalle(DetalleVenta detalle) {
          detalles.add(detalle);
          detalle.setVenta(this);
      }
  }
  ```

  Sin `@Enumerated(EnumType.STRING)`, JPA guardaría el **ordinal** (`0`, `1`) y el `CHECK` de Oracle lo rechazaría. Y la lista se inicializa con `new ArrayList<>()` para que `agregarDetalle` nunca encuentre un `null`.

- [ ] **C3.** `ventas/venta/entity/DetalleVenta.java` (la línea, lado **dueño** de la relación):

  ```java
  @Entity
  @Table(name = "DETALLE_VENTAS")
  @Getter
  @Setter
  @NoArgsConstructor
  public class DetalleVenta {
      @Id
      @GeneratedValue(strategy = GenerationType.IDENTITY)
      @Column(name = "ID")
      private Long id;

      /** Lado dueño de la relación: aquí vive la FK ID_VENTA. */
      @ManyToOne(fetch = FetchType.LAZY, optional = false)
      @JoinColumn(name = "ID_VENTA", nullable = false)
      private Venta venta;

      /** Solo el id: la entidad Producto es interna del módulo catalogo. */
      @Column(name = "ID_PRODUCTO", nullable = false)
      private Long productoId;

      @Column(name = "NOMBRE_PRODUCTO", nullable = false, length = 120)
      private String nombreProducto;

      @Column(name = "CANTIDAD", nullable = false)
      private Integer cantidad;

      @Column(name = "PRECIO_UNITARIO", nullable = false, precision = 10, scale = 2)
      private BigDecimal precioUnitario;

      @Column(name = "SUBTOTAL", nullable = false, precision = 12, scale = 2)
      private BigDecimal subtotal;
  }
  ```

> [!CAUTION]
> No uses `@Data` de Lombok en estas entidades. Genera `toString`, `equals` y `hashCode` que recorren `venta → detalles → venta → ...` y terminan en un `StackOverflowError`. `@Getter` y `@Setter` bastan.

> [!TIP]
> **Punto de control C.** `./mvnw -q compile` termina sin errores. Si arrancas la app, `ddl-auto: validate` compara `Venta` y `DetalleVenta` con las tablas del Bloque A. Si arranca, coinciden.

### Bloque D · DTO, mapper y repositorio

- [ ] **D1.** Los DTO de entrada, en `ventas/venta/dto`. Mira el `@Valid` **sobre la lista**:

  ```java
  /**
   * @NotEmpty: una venta sin líneas no tiene sentido.
   * @Valid: propaga la validación a cada DetalleVentaRequest (sin él, cantidad = 0 pasaría).
   */
  public record VentaRequest(
          @NotEmpty(message = "La venta debe tener al menos un detalle")
          @Valid
          List<DetalleVentaRequest> detalles) {
  }
  ```

  ```java
  /** Una línea del pedido: solo qué producto y cuántas unidades. El precio lo pone el servidor. */
  public record DetalleVentaRequest(
          @NotNull(message = "El producto es obligatorio")
          Long productoId,

          @NotNull(message = "La cantidad es obligatoria")
          @Positive(message = "La cantidad debe ser mayor que cero")
          Integer cantidad) {
  }
  ```

- [ ] **D2.** Los DTO de salida:

  ```java
  public record VentaResponse(Long id, LocalDateTime fecha, EstadoVenta estado, BigDecimal total,
                              List<DetalleVentaResponse> detalles) {
  }

  public record DetalleVentaResponse(Long productoId, String nombreProducto, Integer cantidad,
                                     BigDecimal precioUnitario, BigDecimal subtotal) {
  }
  ```

- [ ] **D3.** `ventas/venta/mapper/VentaMapper.java`. Solo va de entidad a DTO: la entidad la arma el servicio, porque necesita datos del catálogo y cálculos. Para la lista `detalles`, MapStruct reutiliza `toDetalleResponse` elemento por elemento:

  ```java
  @Mapper(componentModel = "spring")
  public interface VentaMapper {

      VentaResponse toResponse(Venta venta);

      DetalleVentaResponse toDetalleResponse(DetalleVenta detalle);
  }
  ```

- [ ] **D4.** `ventas/venta/repository/VentaRepository.java`. Ya conoces el problema N+1 de la semana 3: al mapear una lista de ventas, cada `venta.getDetalles()` dispararía un `SELECT`. Lo evitas desde el principio:

  ```java
  /** Con @EntityGraph los detalles llegan en el mismo SELECT (JOIN): sin N+1 al mapear a VentaResponse. */
  public interface VentaRepository extends JpaRepository<Venta, Long> {

      @Override
      @EntityGraph(attributePaths = "detalles")
      List<Venta> findAll(Sort sort);

      @Override
      @EntityGraph(attributePaths = "detalles")
      Optional<Venta> findById(Long id);
  }
  ```

> [!TIP]
> **Punto de control D.** `./mvnw -q compile` genera `target/generated-sources/annotations/.../VentaMapperImpl.java`. Ábrelo: verás un método `detalleVentaListToDetalleVentaResponseList` que llama a `toDetalleResponse` en un bucle.

### Bloque E · El servicio: una transacción, todo o nada

- [ ] **E1.** `ventas/venta/service/VentaService.java`:

  ```java
  public interface VentaService {
      List<VentaResponse> listar();
      VentaResponse obtener(Long id);
      VentaResponse crear(VentaRequest request);
  }
  ```

- [ ] **E2.** `ventas/venta/service/VentaServiceImpl.java`. Lee los comentarios: cada línea importa.

  ```java
  @Slf4j
  @Service
  @RequiredArgsConstructor
  public class VentaServiceImpl implements VentaService {
      private static final Sort POR_ID = Sort.by("id");

      private final VentaRepository ventaRepository;
      /** Única puerta al catálogo: nada de ProductoRepository ni de la entidad Producto. */
      private final ProductoService productoService;
      private final VentaMapper ventaMapper;

      @Override
      @Transactional(readOnly = true)
      public List<VentaResponse> listar() {
          return ventaRepository.findAll(POR_ID).stream().map(ventaMapper::toResponse).toList();
      }

      @Override
      @Transactional(readOnly = true)
      public VentaResponse obtener(Long id) {
          Venta venta = ventaRepository.findById(id)
                  .orElseThrow(() -> new ResourceNotFoundException("Venta no encontrada: " + id));
          return ventaMapper.toResponse(venta);
      }

      /**
       * Todo o nada: si una línea falla (producto inexistente o sin stock), la excepción sale de este
       * método y Spring hace ROLLBACK de toda la transacción, incluidos los descuentos de stock de las
       * líneas anteriores. ProductoService.descontarStock (@Transactional, propagación REQUIRED) se une
       * a esta misma transacción en vez de abrir una propia.
       */
      @Override
      @Transactional
      public VentaResponse crear(VentaRequest request) {
          Venta venta = new Venta();
          venta.setFecha(LocalDateTime.now());
          venta.setEstado(EstadoVenta.REGISTRADA);

          BigDecimal total = BigDecimal.ZERO;
          for (DetalleVentaRequest linea : request.detalles()) {
              ProductoResponse producto = productoService.obtener(linea.productoId());   // 404 si no existe
              productoService.descontarStock(linea.productoId(), linea.cantidad());     // 409 si no alcanza

              BigDecimal subtotal = producto.precio().multiply(BigDecimal.valueOf(linea.cantidad()));

              DetalleVenta detalle = new DetalleVenta();
              detalle.setProductoId(producto.id());
              detalle.setNombreProducto(producto.nombre());
              detalle.setCantidad(linea.cantidad());
              detalle.setPrecioUnitario(producto.precio());   // precio vigente, no el que mande el cliente
              detalle.setSubtotal(subtotal);
              venta.agregarDetalle(detalle);

              total = total.add(subtotal);
          }
          venta.setTotal(total);

          venta = ventaRepository.save(venta);   // cascade = ALL: INSERT de VENTAS y de cada DETALLE_VENTAS
          log.info("Venta registrada id={} lineas={} total={}", venta.getId(), venta.getDetalles().size(), total);
          return ventaMapper.toResponse(venta);
      }
  }
  ```

> [!CAUTION]
> **No atrapes la excepción dentro de `crear`.** Un `try { ... } catch (StockInsuficienteException e) { log.warn(...); }` "para que no se caiga" hace justo lo contrario de lo que quieres: el método termina normalmente, Spring hace **commit** y la venta queda a medias. Y si atrapas la excepción que salió de `descontarStock` (que también es `@Transactional`), la transacción ya quedó marcada como *rollback-only* y Spring termina lanzando `UnexpectedRollbackException: Transaction silently rolled back because it has been marked as rollback-only`. Deja que la excepción **salga**: el `GlobalExceptionHandler` se encarga del `409`.

> [!NOTE]
> `BigDecimal` y no `double`: `0.1 + 0.2` en `double` da `0.30000000000000004`. Con dinero, eso no se negocia.

### Bloque F · Controlador y pruebas con `curl`

- [ ] **F1.** `ventas/venta/controller/VentaController.java`:

  ```java
  @Tag(name = "Ventas", description = "Registro y consulta de ventas (cabecera y detalle)")
  @RestController
  @RequestMapping("/api/v1/ventas")
  @RequiredArgsConstructor
  public class VentaController {
      private final VentaService ventaService;

      @Operation(summary = "Lista las ventas registradas con sus detalles")
      @ApiResponse(responseCode = "200", description = "Lista de ventas")
      @GetMapping
      public ResponseEntity<List<VentaResponse>> listar() {
          return ResponseEntity.ok(ventaService.listar());
      }

      @Operation(summary = "Consulta una venta por id, con sus detalles")
      @ApiResponse(responseCode = "200", description = "Venta encontrada")
      @ApiResponse(responseCode = "404", description = "No existe una venta con ese id")
      @GetMapping("/{id}")
      public ResponseEntity<VentaResponse> obtener(@PathVariable Long id) {
          return ResponseEntity.ok(ventaService.obtener(id));
      }

      @Operation(summary = "Registra una venta con sus detalles y descuenta el stock (todo o nada)")
      @ApiResponse(responseCode = "201", description = "Venta registrada")
      @ApiResponse(responseCode = "400", description = "Datos inválidos (sin detalles, cantidad <= 0...)")
      @ApiResponse(responseCode = "404", description = "Algún producto no existe")
      @ApiResponse(responseCode = "409", description = "Stock insuficiente; no se registra nada")
      @PostMapping
      @ResponseStatus(HttpStatus.CREATED)
      public VentaResponse crear(@Valid @RequestBody VentaRequest request) {
          return ventaService.crear(request);
      }
  }
  ```

- [ ] **F2.** Arranca la app (`./mvnw spring-boot:run`) y, en otra terminal, prueba **en este orden**. Todas las respuestas que siguen son reales, capturadas con la base recién creada.

  **Todavía no hay ventas:**

  ```bash
  curl -s -w '\nHTTP %{http_code}\n' http://localhost:8080/api/v1/ventas
  ```

  ```text
  []
  HTTP 200
  ```

  **Venta 1: agua x 2, gaseosa x 3, lejía x 4.** El cliente no manda precios:

  ```bash
  curl -s -w '\nHTTP %{http_code}\n' -X POST http://localhost:8080/api/v1/ventas \
    -H 'Content-Type: application/json' \
    -d '{"detalles":[{"productoId":1,"cantidad":2},{"productoId":2,"cantidad":3},{"productoId":8,"cantidad":4}]}'
  ```

  ```json
  {"id":1,"fecha":"2026-12-07T16:42:49.151899","estado":"REGISTRADA","total":37.7,
   "detalles":[{"productoId":1,"nombreProducto":"Agua mineral 625 ml","cantidad":2,"precioUnitario":1.5,"subtotal":3.0},
               {"productoId":2,"nombreProducto":"Gaseosa 1.5 L","cantidad":3,"precioUnitario":6.9,"subtotal":20.7},
               {"productoId":8,"nombreProducto":"Lejía 1 L","cantidad":4,"precioUnitario":3.5,"subtotal":14.0}]}
  HTTP 201
  ```

  `2 × 1.5 + 3 × 6.9 + 4 × 3.5 = 3.0 + 20.7 + 14.0 = 37.7`. Repite la consulta SQL del Punto de control A:

  ```text
    ID NOMBRE                  STOCK
     1 Agua mineral 625 ml       118
     2 Gaseosa 1.5 L              57
     5 Detergente 2 kg            25
     8 Lejía 1 L                  46

  VENTAS DETALLES
  ------ --------
       1        3
  ```

  **Consultar la venta y una que no existe:**

  ```bash
  curl -s -w '\nHTTP %{http_code}\n' http://localhost:8080/api/v1/ventas/1
  curl -s -w '\nHTTP %{http_code}\n' http://localhost:8080/api/v1/ventas/99
  ```

  ```text
  {"id":1,"fecha":"2026-12-07T16:42:49.151899","estado":"REGISTRADA","total":37.7,"detalles":[{"productoId":1,"nombreProducto":"Agua mineral 625 ml","cantidad":2,"precioUnitario":1.5,"subtotal":3},{"productoId":2,"nombreProducto":"Gaseosa 1.5 L","cantidad":3,"precioUnitario":6.9,"subtotal":20.7},{"productoId":8,"nombreProducto":"Lejía 1 L","cantidad":4,"precioUnitario":3.5,"subtotal":14}]}
  HTTP 200
  {"timestamp":"2026-12-07T21:42:49.355190Z","status":404,"error":"Not Found","message":"Venta no encontrada: 99","path":"/api/v1/ventas/99"}
  HTTP 404
  ```

> [!NOTE]
> Dos detalles que confunden. **(1)** En el `POST` el subtotal sale `3.0` y en el `GET` sale `3`: en el `POST` es `1.5 × 2` calculado en Java (escala 1); en el `GET` es el `NUMBER` que devuelve Oracle, sin ceros a la derecha. Numéricamente son iguales, como viste en la semana 2. **(2)** `fecha` dice `16:42` y `timestamp` dice `21:42`: `fecha` es un `LocalDateTime` (hora local del servidor, sin zona) y `timestamp` es un `Instant` en **UTC** (la `Z` del final). En Perú hay 5 horas de diferencia.

- [ ] **F3. 🎯 El rollback.** Ahora, el reto de arranque: **agua x 5** (sí hay) y **detergente x 100** (solo hay 25):

  ```bash
  curl -s -w '\nHTTP %{http_code}\n' -X POST http://localhost:8080/api/v1/ventas \
    -H 'Content-Type: application/json' \
    -d '{"detalles":[{"productoId":1,"cantidad":5},{"productoId":5,"cantidad":100}]}'
  ```

  ```json
  {"timestamp":"2026-12-07T21:42:49.372893Z","status":409,"error":"Conflict","message":"Stock insuficiente para Detergente 2 kg: disponible 25, solicitado 100","path":"/api/v1/ventas"}
  HTTP 409
  ```

  Y en Oracle:

  ```text
    ID NOMBRE                  STOCK
     1 Agua mineral 625 ml       118      ← sigue en 118, NO en 113
     2 Gaseosa 1.5 L              57
     5 Detergente 2 kg            25
     8 Lejía 1 L                  46

  VENTAS DETALLES
  ------ --------
       1        3                         ← no se creó una venta 2 a medias
  ```

> [!IMPORTANT]
> Esta es **la** evidencia de la sesión. La línea del agua se procesó primero y su stock **sí** se descontó (en memoria). Como la línea del detergente lanzó `StockInsuficienteException` y la excepción salió de `crear`, Spring hizo **rollback** de toda la transacción: el agua quedó como estaba y no se insertó ninguna fila. Ese es el *todo o nada*.

- [ ] **F4.** El resto de casos. Pruébalos y compara:

  | Petición (`-d`) | Código | Respuesta real (`message` / `errores`) |
  |---|:-:|---|
  | `{"detalles":[{"productoId":1,"cantidad":1},{"productoId":99,"cantidad":1}]}` | `404` | `"Producto no encontrado: 99"`. También hace rollback: el agua de la 1.ª línea vuelve a 118 |
  | `{"detalles":[]}` | `400` | `"errores":{"detalles":"La venta debe tener al menos un detalle"}` |
  | `{}` | `400` | El mismo mensaje: para `@NotEmpty`, `null` y `[]` son igual de vacíos |
  | `{"detalles":[{"productoId":1,"cantidad":0},{"cantidad":2}]}` | `400` | `"errores":{"detalles[0].cantidad":"La cantidad debe ser mayor que cero","detalles[1].productoId":"El producto es obligatorio"}` |
  | `{"detalles":[{"productoId":5,"cantidad":25}]}` | `201` | Venta 2, total `472.5`: vender **todo** el stock está permitido |
  | `{"detalles":[{"productoId":5,"cantidad":1}]}` | `409` | `"Stock insuficiente para Detergente 2 kg: disponible 0, solicitado 1"` |

  Fíjate en las rutas `detalles[0].cantidad` y `detalles[1].productoId`: el `@Valid` sobre la lista hace que el error diga **en qué línea** está el problema. El frontend de la semana 9 las usará para pintar en rojo la fila exacta.

- [ ] **F5.** Dos efectos colaterales que vale la pena ver:

  ```bash
  curl -s -w '\nHTTP %{http_code}\n' http://localhost:8080/api/v1/ventas/abc
  curl -s -w '\nHTTP %{http_code}\n' -X DELETE http://localhost:8080/api/v1/productos/8
  ```

  ```text
  {"timestamp":"2026-12-07T21:42:49.580696Z","status":400,"error":"Bad Request","message":"El parámetro 'id' tiene un valor inválido: abc","path":"/api/v1/ventas/abc"}
  HTTP 400
  {"timestamp":"2026-12-07T21:42:49.567461Z","status":409,"error":"Conflict","message":"La operación entra en conflicto con los datos existentes","path":"/api/v1/productos/8"}
  HTTP 409
  ```

  La lejía (producto 8) ya se vendió, así que la FK nueva `FK_DETALLE_VENTAS_PRODUCTO` impide borrarla. La red de seguridad de la semana 3 (`DataIntegrityViolationException` → `409` genérico) la atrapa, y el `ORA` solo aparece en **tu** log:

  ```text
  WARN p.e.u.s.e.GlobalExceptionHandler - Restricción de base de datos violada: ORA-02292: restricción de integridad (SALES_APP.FK_DETALLE_VENTAS_PRODUCTO) violada - registro secundario encontrado
  ```

> [!TIP]
> **Punto de control F.** `GET /api/v1/ventas` devuelve **2** ventas (ids 1 y 2), el detergente tiene stock **0** y el agua **118**. En Swagger UI aparece el grupo **Ventas** con `GET`/`POST /api/v1/ventas` y `GET /api/v1/ventas/{id}`.

### Bloque G · Ver el rollback en el log

Con `show-sql: true` y el log de `pe.edu.upeu.sales` en `DEBUG` (perfil `dev`), la consola cuenta la historia completa.

- [ ] **G1.** Busca el log de la **venta 1** (la que salió bien). El orden importa:

  ```text
  Hibernate: insert into ventas (estado, fecha, total, id) values (?, ?, ?, default)
  Hibernate: insert into detalle_ventas (cantidad, nombre_producto, precio_unitario, id_producto, subtotal, id_venta, id) values (?, ?, ?, ?, ?, ?, default)   (x3)
  2026-12-07 16:42:49.219 [6d5573aa-f32a-401d-ad36-e2a1b0948117] INFO  p.e.u.s.v.v.service.VentaServiceImpl - Venta registrada id=1 lineas=3 total=37.7
  Hibernate: update productos set id_categoria=?, nombre=?, precio=?, stock=? where id=?   (x3, en el commit)
  ```

  Los `INSERT` salen en el `save` porque el id es `IDENTITY` y Hibernate necesita que Oracle lo genere **ya**. Los `UPDATE` del stock salen **después** del `log.info`: en el flush del commit (dirty checking).

- [ ] **G2.** Ahora el log del **intento fallido** (agua x 5 + detergente x 100):

  ```text
  Hibernate: select p1_0.id, p1_0.id_categoria, p1_0.nombre, p1_0.precio, p1_0.stock from productos p1_0 where p1_0.id=?
  Hibernate: select c1_0.id, c1_0.descripcion, c1_0.nombre from categorias c1_0 where c1_0.id=?
  2026-12-07 16:42:49.370 [78b64374-88ed-40f4-bedc-49a1b35f5a94] DEBUG p.e.u.s.c.p.s.ProductoServiceImpl - Stock descontado productoId=1 cantidad=5 nuevoStock=113
  Hibernate: select p1_0.id, p1_0.id_categoria, p1_0.nombre, p1_0.precio, p1_0.stock from productos p1_0 where p1_0.id=?
  Hibernate: select c1_0.id, c1_0.descripcion, c1_0.nombre from categorias c1_0 where c1_0.id=?
  2026-12-07 16:42:49.373 [78b64374-88ed-40f4-bedc-49a1b35f5a94] WARN  o.s.w.s.m.m.a.ExceptionHandlerExceptionResolver - Resolved [pe.edu.upeu.sales.exception.StockInsuficienteException: Stock insuficiente para Detergente 2 kg: disponible 25, solicitado 100]
  ```

  Léelo despacio:

  1. `nuevoStock=113`: el agua **sí** bajó, pero solo en el objeto Java que Hibernate tiene en memoria.
  2. **No hay ningún `update productos`** ni ningún `insert`: la excepción llegó antes del `save` y antes del commit.
  3. Rollback: Hibernate descarta el contexto de persistencia y el `113` desaparece. En Oracle siempre hubo 118.

> [!NOTE]
> Por cada línea hay **2** `SELECT`: el producto y su categoría (porque `obtener` arma un `ProductoResponse` con `CategoriaResumen`). `descontarStock` **no** vuelve a consultar: el producto ya está en el contexto de persistencia de **esta** transacción y `findById` lo reutiliza. Otra prueba de que ambos métodos comparten la misma transacción.

> [!TIP]
> **Punto de control G.** En tu consola, el intento fallido tiene un `nuevoStock=113` y **cero** líneas `update productos`. En la venta 1, en cambio, los tres `update productos` aparecen **después** de `Venta registrada`.

### Bloque H · Pruebas automáticas

Son 11 pruebas nuevas en 3 clases. Copia las clases completas de la [rama `semana-04`](https://github.com/upeu271/271-LP2-corp-sales/tree/semana-04/sales-backend/src/test/java/pe/edu/upeu/sales/ventas/venta). Lo esencial:

- [ ] **H1. `VentaServiceImplTest`** (Mockito puro, 2 pruebas, sin Spring ni Oracle). Usa el `VentaMapper` real con `@Spy` y `Mappers.getMapper(VentaMapper.class)`. Comprueba que el total se calcula con el **precio del catálogo** (`2 × 1.50 + 3 × 6.90 = 23.70`), que se llama `descontarStock` por cada línea, que cada detalle apunta a su venta (`agregarDetalle`) y que, sin stock, la excepción se propaga y **nunca** se llama `save`:

  ```java
  verify(ventaRepository, never()).save(any());
  ```

- [ ] **H2. `VentaControllerTest`** (`@WebMvcTest`, 8 pruebas, servicio con `@MockitoBean`): listar 200, obtener 200 y 404, crear 201, 400 sin detalles, 400 con errores **anidados**, 404 de producto y 409 con el mensaje exacto. La de errores anidados usa corchetes en `jsonPath` porque la clave contiene `[` y `.`:

  ```java
  .andExpect(jsonPath("$.errores['detalles[0].cantidad']").value("La cantidad debe ser mayor que cero"))
  .andExpect(jsonPath("$.errores['detalles[1].productoId']").value("El producto es obligatorio"));
  ```

- [ ] **H3. `VentaRollbackTest`** (`@SpringBootTest` contra Oracle, 1 prueba). Es la prueba **más importante** de la semana:

  ```java
  @SpringBootTest   // a propósito NO @Transactional: crear() abre y cierra su propia transacción
  class VentaRollbackTest {

      @Autowired
      private VentaService ventaService;
      @Autowired
      private ProductoService productoService;
      @Autowired
      private JdbcTemplate jdbc;

      @Test
      void crear_siUnaLineaNoTieneStock_noDescuentaNadaNiGuardaLaVenta() {
          Long agua = 1L;
          Long detergente = 5L;
          int stockAguaAntes = productoService.obtener(agua).stock();
          int stockDetergente = productoService.obtener(detergente).stock();
          long ventasAntes = contar("VENTAS");
          long detallesAntes = contar("DETALLE_VENTAS");

          // La 1.ª línea es válida (y su stock SÍ se descuenta en memoria); la 2.ª pide más de lo que hay.
          VentaRequest request = new VentaRequest(List.of(
                  new DetalleVentaRequest(agua, 2),
                  new DetalleVentaRequest(detergente, stockDetergente + 1)));

          assertThatThrownBy(() -> ventaService.crear(request))
                  .isInstanceOf(StockInsuficienteException.class)
                  .hasMessageContaining("disponible " + stockDetergente);

          assertThat(productoService.obtener(agua).stock()).isEqualTo(stockAguaAntes);
          assertThat(productoService.obtener(detergente).stock()).isEqualTo(stockDetergente);
          assertThat(contar("VENTAS")).isEqualTo(ventasAntes);
          assertThat(contar("DETALLE_VENTAS")).isEqualTo(detallesAntes);
      }

      private long contar(String tabla) {
          return jdbc.queryForObject("SELECT COUNT(*) FROM " + tabla, Long.class);
      }
  }
  ```

> [!WARNING]
> **No le pongas `@Transactional` a esta prueba.** Un test `@Transactional` envuelve todo en **su propia** transacción, la de `crear` se une a ella (`REQUIRED`) y al final el test hace rollback de todo de todas formas: no estarías probando nada. Sin `@Transactional`, `crear` abre y cierra su transacción como cuando llega una petición HTTP. Y como la venta falla, la base queda igual que antes: la prueba se limpia sola.

- [ ] **H4.** Corre todo:

  ```bash
  ./mvnw clean verify
  ```

> [!TIP]
> **Punto de control H.** `Tests run: 38, Failures: 0, Errors: 0` y `BUILD SUCCESS`. `ModularityTests` ahora ve 4 módulos (`catalogo`, `exception`, `filter`, `ventas`) y genera también `target/spring-modulith-docs/module-ventas.adoc` y `module-ventas.puml`. `SalesBackendApplicationTests` valida `VENTAS` y `DETALLE_VENTAS` con `ddl-auto: validate`. `VentaRollbackTest` y `SalesBackendApplicationTests` necesitan Oracle encendido.

## 🆘 ¿Te atascaste?

<details>
<summary><b><code>ModularityTests</code>: <i>Module 'ventas' depends on non-exposed type ...ProductoService within module 'catalogo'!</i></b></summary>

Pasó de verdad al construir la rama (paso B4). Para Spring Modulith, solo el paquete raíz `pe.edu.upeu.sales.catalogo` es API pública; `producto.service` y `producto.dto` son internos. Crea los dos `package-info.java` con `@NamedInterface("producto-service")` y `@NamedInterface("producto-dto")` (paso B5). Mensaje completo:

```text
- Module 'ventas' depends on non-exposed type pe.edu.upeu.sales.catalogo.producto.service.ProductoService within module 'catalogo'!
- Module 'ventas' depends on non-exposed type pe.edu.upeu.sales.catalogo.producto.dto.ProductoResponse within module 'catalogo'!
```
</details>

<details>
<summary><b><code>IllegalArgumentException: No named interface named 'producto-service' found!</code></b></summary>

```text
java.lang.IllegalArgumentException: No named interface named 'producto-service' found! Original dependency declaration: ventas -> catalogo :: producto-service.
```

`ventas/package-info.java` nombra una interfaz que no existe. Revisa que `catalogo/producto/service/package-info.java` exista, que esté en el paquete correcto y que el nombre sea **idéntico** (`producto-service`, con guion). La sintaxis de `allowedDependencies` es `"módulo :: interfaz"`.
</details>

<details>
<summary><b><i>Module 'ventas' depends on module 'catalogo' via ...VentaServiceImpl -> ...ProductoRepository</i></b></summary>

```text
- Module 'ventas' depends on module 'catalogo' via pe.edu.upeu.sales.ventas.venta.service.VentaServiceImpl -> pe.edu.upeu.sales.catalogo.producto.repository.ProductoRepository. Allowed targets: catalogo :: producto-service, catalogo :: producto-dto, exception.
```

Tomaste el atajo: inyectaste `ProductoRepository` (o usaste la entidad `Producto`) para leer el precio o bajar el stock. Spring Modulith te dice exactamente qué clase lo hace y qué **sí** puedes usar. Pide todo a través de `ProductoService` (`obtener` y `descontarStock`).
</details>

<details>
<summary><b><code>Schema-validation: missing table [ventas]</code> al arrancar</b></summary>

El volumen de Oracle ya existía y `03_ventas.sql` nunca se ejecutó (los scripts de `db/` solo corren al **crear** el volumen). Elige una opción del paso A2: `down -v` y `up -d` (borra los datos de DEV), o ejecuta solo el script nuevo:

```bash
docker exec -i sales-oracle sqlplus -s / as sysdba < db/03_ventas.sql
```

Comprueba con `docker logs sales-oracle 2>&1 | grep 03_ventas` o con `SELECT COUNT(*) FROM VENTAS;`.
</details>

<details>
<summary><b>El agua bajó a 113 aunque la venta respondió 409 (no hubo rollback)</b></summary>

Revisa, en este orden:

1. ¿`crear` tiene `@Transactional`? Usa el de `org.springframework.transaction.annotation`, como en el resto del proyecto. Sin anotación, cada llamada a `descontarStock` abre y confirma **su propia** transacción, y el agua queda descontada aunque luego falle el detergente.
2. ¿Atrapaste la excepción dentro de `crear` con un `try/catch`? Entonces el método terminó "bien" y Spring hizo commit. Quita el `try/catch`.
3. ¿Tu excepción hereda de `Exception` (checked) en lugar de `RuntimeException`? Por defecto, Spring **no** hace rollback con excepciones checked. `StockInsuficienteException` hereda de `ConflictException`, que hereda de `RuntimeException`.
4. ¿Llamas a `crear` desde otro método **de la misma clase**? El proxy de Spring no intercepta llamadas internas (`this.crear(...)`) y la anotación se ignora. Llámalo desde el controlador, como en la guía.
</details>

<details>
<summary><b><code>UnexpectedRollbackException: Transaction silently rolled back because it has been marked as rollback-only</code></b></summary>

Atrapaste (con `try/catch`) la excepción que salió de `productoService.descontarStock`. Como ese método también es `@Transactional` y se unió a la transacción de `crear`, al lanzar la excepción ya **marcó** la transacción para rollback. Tu `catch` siguió adelante, `crear` intentó hacer commit y Spring se negó. La solución es la misma: no atrapes la excepción, deja que salga.
</details>

<details>
<summary><b><code>ORA-01400: cannot insert NULL into ("SALES_APP"."DETALLE_VENTAS"."ID_VENTA")</code></b></summary>

Este error **no** ocurrió en la rama porque se evitó desde el diseño, pero es el más común con relaciones bidireccionales. Agregaste el detalle solo a la lista (`venta.getDetalles().add(detalle)`) y no hiciste `detalle.setVenta(venta)`. El lado **dueño** (`DetalleVenta.venta`) es el que decide qué va en `ID_VENTA`, y estaba en `null`. Con `optional = false`, Hibernate puede quejarse antes con *not-null property references a null or transient value*. Usa siempre `venta.agregarDetalle(detalle)`.
</details>

<details>
<summary><b>Se guarda la venta, pero sin detalles</b></summary>

También es un error previsto, no capturado en la rama. Falta `cascade = CascadeType.ALL` en el `@OneToMany`. Sin cascada, `save(venta)` guarda solo la cabecera y los detalles quedan como objetos *transient* (Hibernate puede lanzar `TransientObjectException` o simplemente ignorarlos). Revisa el paso C2.
</details>

<details>
<summary><b>Una venta con <code>"cantidad":0</code> llega a Oracle y responde un 409 genérico</b></summary>

Olvidaste el `@Valid` **sobre la lista** en `VentaRequest`. Sin él, Bean Validation revisa que la lista no esté vacía, pero **no** entra a cada `DetalleVentaRequest`. Esta vez te salvó `CK_DETALLE_VENTAS_CANTIDAD` en Oracle (`ORA-02290`, traducido a 409 genérico), pero con una cantidad **negativa** algo peor ocurriría antes de llegar al `INSERT`: `descontarStock` **sumaría** stock. Valida en la frontera.
</details>

<details>
<summary><b><code>DELETE /api/v1/productos/8</code> responde 409 "La operación entra en conflicto con los datos existentes"</b></summary>

No es un error: es la integridad funcionando. El producto ya aparece en `DETALLE_VENTAS` y la FK `FK_DETALLE_VENTAS_PRODUCTO` lo protege (`ORA-02292` en tu log). Un producto vendido no se borra; en un sistema real se "desactiva". Si quieres el mensaje claro en lugar del genérico, ese es el reto 🥇 de la semana 3 aplicado a ventas.
</details>

<details>
<summary><b><code>Port 8080 was already in use</code></b></summary>

Pasó de verdad al capturar las respuestas de esta guía. Arranca en otro puerto con `./mvnw spring-boot:run -Dspring-boot.run.arguments=--server.port=8081` y cambia `8080` por `8081` en los `curl`. Las respuestas son idénticas.
</details>

## 🏆 Retos por niveles

### 🥉 Básico · La prueba del id inválido

`GET /api/v1/ventas/abc` responde `400` (paso F5), pero ninguna prueba lo cubre. Agrega a `VentaControllerTest` una prueba que verifique el código, el mensaje y que el servicio **no** se llamó.

<details>
<summary>Pista</summary>

El error ocurre al convertir `"abc"` en el `Long` del `@PathVariable`, antes de entrar al método. `verifyNoInteractions(ventaService)` lo demuestra.
</details>

<details>
<summary>Solución</summary>

```java
@Test
void obtener_conIdNoNumerico_devuelve400() throws Exception {
    mockMvc.perform(get("/api/v1/ventas/abc"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value("El parámetro 'id' tiene un valor inválido: abc"))
            .andExpect(jsonPath("$.path").value("/api/v1/ventas/abc"));

    verifyNoInteractions(ventaService);
}
```

Ahora son 39 pruebas.
</details>

### 🥈 Intermedio · El rollback también vale para el 404

En el paso F4, `{"detalles":[{"productoId":1,"cantidad":1},{"productoId":99,"cantidad":1}]}` respondió `404`. En el log apareció `nuevoStock=117` para el agua, pero en Oracle siguió en 118. Escribe una segunda prueba en `VentaRollbackTest` que lo demuestre.

<details>
<summary>Pista</summary>

Es casi igual a la prueba existente. Cambia la segunda línea por un producto que no existe y la excepción esperada por `ResourceNotFoundException`.
</details>

<details>
<summary>Solución</summary>

```java
@Test
void crear_siUnProductoNoExiste_noDescuentaNadaNiGuardaLaVenta() {
    Long agua = 1L;
    int stockAguaAntes = productoService.obtener(agua).stock();
    long ventasAntes = contar("VENTAS");

    VentaRequest request = new VentaRequest(List.of(
            new DetalleVentaRequest(agua, 1),
            new DetalleVentaRequest(99L, 1)));

    assertThatThrownBy(() -> ventaService.crear(request))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessage("Producto no encontrado: 99");

    assertThat(productoService.obtener(agua).stock()).isEqualTo(stockAguaAntes);
    assertThat(contar("VENTAS")).isEqualTo(ventasAntes);
}
```

`ResourceNotFoundException` también es una `RuntimeException`, así que provoca el mismo rollback. Lo que decide el rollback no es el código HTTP, sino que la excepción **salga** del método transaccional.
</details>

### 🥇 Avanzado · Anular una venta

El enum ya tiene `ANULADA` y la base lo permite. Implementa `POST /api/v1/ventas/{id}/anular`: cambia el estado a `ANULADA`, **devuelve** al stock las unidades de cada línea y responde `200` con la venta. Si la venta ya estaba anulada, responde `409` con `"La venta 1 ya está anulada"`. Todo en una transacción.

<details>
<summary>Pista</summary>

Necesitas un método nuevo en la API pública del catálogo, `reponerStock(Long id, Integer cantidad)`, porque `ventas` no puede tocar `Producto`. En `anular`, recorre `venta.getDetalles()` y llama a `reponerStock` por cada línea. No hace falta `save`: la venta y los productos son entidades *managed*.
</details>

<details>
<summary>Solución propuesta (no está en la rama <code>semana-04</code>)</summary>

En `ProductoService` / `ProductoServiceImpl`:

```java
@Override
@Transactional
public void reponerStock(Long id, Integer cantidad) {
    Producto producto = buscarOFallar(id);
    producto.setStock(producto.getStock() + cantidad);
}
```

En `VentaServiceImpl`:

```java
@Override
@Transactional
public VentaResponse anular(Long id) {
    Venta venta = ventaRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Venta no encontrada: " + id));
    if (venta.getEstado() == EstadoVenta.ANULADA) {
        throw new ConflictException("La venta " + id + " ya está anulada");
    }
    venta.getDetalles().forEach(d -> productoService.reponerStock(d.getProductoId(), d.getCantidad()));
    venta.setEstado(EstadoVenta.ANULADA);
    log.info("Venta anulada id={}", id);
    return ventaMapper.toResponse(venta);
}
```

En `VentaController`:

```java
@Operation(summary = "Anula una venta y devuelve su stock")
@PostMapping("/{id}/anular")
public VentaResponse anular(@PathVariable Long id) {
    return ventaService.anular(id);
}
```

Comprueba con SQL que, tras anular la venta 1, el agua vuelve a 120, la gaseosa a 60 y la lejía a 50. ¿Por qué `POST .../anular` y no `DELETE`? Porque una venta anulada **no desaparece**: queda en el historial con otro estado.
</details>

## ✅ Autoevaluación

<details>
<summary><b>1. ¿Por qué el agua siguió en 118 si el log decía <code>nuevoStock=113</code>?</b></summary>

Porque el 113 solo existió en el objeto `Producto` que Hibernate tenía en memoria (entidad *managed*). El `UPDATE` se envía en el flush, justo antes del commit. La línea del detergente lanzó `StockInsuficienteException`, la excepción salió de `crear` y Spring hizo rollback: el `UPDATE` nunca llegó a confirmarse. En Oracle siempre hubo 118.
</details>

<details>
<summary><b>2. ¿Qué pasa si haces <code>venta.getDetalles().add(detalle)</code> en lugar de <code>venta.agregarDetalle(detalle)</code>?</b></summary>

La lista tiene el detalle, pero `detalle.venta` queda en `null`. Como `Venta.detalles` tiene `mappedBy`, es el lado **inverso**: Hibernate toma el valor de `ID_VENTA` del lado **dueño** (`DetalleVenta.venta`). Resultado: intento de insertar `ID_VENTA = NULL` (`ORA-01400`) o un error de Hibernate por `optional = false`. `agregarDetalle` sincroniza los dos lados en un solo lugar.
</details>

<details>
<summary><b>3. ¿Por qué <code>DetalleVenta</code> tiene <code>Long productoId</code> y no <code>@ManyToOne Producto producto</code>?</b></summary>

Porque `Producto` es una entidad **interna** del módulo `catalogo`. Si `ventas` la usara, `ModularityTests` fallaría y los dos módulos quedarían acoplados por el modelo de datos. `ventas` solo ve la API pública (`ProductoService`, `ProductoResponse`). La integridad no se pierde: Oracle la garantiza con `FK_DETALLE_VENTAS_PRODUCTO`.
</details>

<details>
<summary><b>4. ¿Por qué <code>VentaRollbackTest</code> no es <code>@Transactional</code>, a diferencia de lo que harías en muchas pruebas de integración?</b></summary>

Porque un test `@Transactional` abre su propia transacción, `crear` se une a ella y al final el test hace rollback de todo. No probarías el rollback **de `crear`**, sino el del test. Sin la anotación, `crear` abre y cierra su transacción como en una petición real, y las consultas posteriores (`productoService.obtener`, `COUNT(*)`) leen lo que de verdad quedó en Oracle.
</details>

<details>
<summary><b>5. Un compañero propone que el cliente envíe también <code>precioUnitario</code> "para no consultar el catálogo". ¿Qué le respondes?</b></summary>

Que el precio es una regla de negocio y la decide el servidor. Si se acepta del cliente, cualquiera puede manipular el JSON y comprar a S/ 0.01. Además, la consulta al catálogo es necesaria de todos modos para validar que el producto existe y para descontar el stock. El servidor toma el precio vigente y lo **copia** en `PRECIO_UNITARIO` como foto del momento de la venta.
</details>

## 🏠 Actividad autónoma (1.5 h)

**Documenta la operación de venta y demuestra que es atómica.**

Entrega en tu repositorio, en `sales-backend/EVIDENCIAS-semana-04.md`:

- [ ] **Modelo:** el diagrama entidad-relación de `VENTAS`, `DETALLE_VENTAS` y `PRODUCTOS` (puedes adaptar el `erDiagram` de esta guía) y, en tus palabras, qué hacen `mappedBy`, `cascade = ALL` y `orphanRemoval = true`.
- [ ] **Evidencia de rollback:** el `curl` del paso F3 con su respuesta `409`, la consulta SQL del stock **antes** y **después**, y el fragmento de log con `nuevoStock=113` y **sin** `update productos`.
- [ ] **Tabla de endpoints de ventas:** `Método | Ruta | Cuerpo | Éxito | Errores posibles`, con un ejemplo real de `201`, `400` (con errores anidados), `404` y `409`.
- [ ] **Módulos:** el archivo `target/spring-modulith-docs/module-ventas.puml` (o una captura renderizada) y una explicación de por qué `ventas` no puede usar `ProductoRepository`.
- [ ] **Script de pruebas manuales:** `sales-backend/http/ventas.http` (o una colección de Postman) con todas las peticiones del Bloque F en el orden de la guía.
- [ ] **Pruebas:** la salida final de `./mvnw clean verify` (`Tests run: 38, Failures: 0`) y, si hiciste los retos, 39 o 40.

> [!NOTE]
> **Para pensar (no se entrega código):** dos cajeros venden al mismo tiempo el **último** detergente. Ambos leen `stock = 1`, ambos pasan el `if` y ambos descuentan. ¿Qué stock queda? Investiga cómo lo evitarían `@Version` (bloqueo optimista) o un `UPDATE PRODUCTOS SET STOCK = STOCK - ? WHERE ID = ? AND STOCK >= ?`. Es una limitación conocida de la solución de hoy.

## 🏁 Cierre

**Ya sé hacer…**

- [ ] Modelar una relación cabecera–detalle bidireccional con `@OneToMany(mappedBy)` y `@ManyToOne`, y explicar cuál es el lado dueño.
- [ ] Guardar la cabecera y sus líneas con un solo `save` gracias a `cascade = ALL`, y mantener la relación sincronizada con `agregarDetalle`.
- [ ] Hacer que una operación de varias líneas sea **todo o nada** con `@Transactional`, y demostrar el rollback en Oracle y con una prueba.
- [ ] Explicar por qué el `UPDATE` del stock sale en el commit (dirty checking) y por qué una excepción checked no haría rollback.
- [ ] Responder `409` con una excepción de dominio (`StockInsuficienteException`) reutilizando el manejador global.
- [ ] Validar listas anidadas con `@Valid` y leer errores como `detalles[0].cantidad`.
- [ ] Crear un módulo nuevo de Spring Modulith y exponer solo lo necesario de otro con `@NamedInterface` y `allowedDependencies`.

**Guarda tu avance:**

```bash
git add sales-backend
git commit -m "Semana 4: venta cabecera-detalle con descuento de stock transaccional"
git push
```

Compara tu trabajo con la solución: `git fetch origin && git diff origin/semana-04 -- sales-backend/src`.

**La próxima semana:** consultas y **reportes REST** sobre lo que ya vendiste (por ejemplo, ventas en un rango de fechas o totales por producto) y **CORS**, para que una aplicación web en otro origen pueda llamar a tu API. Es la última pieza antes de la evaluación de la Unidad 1.
