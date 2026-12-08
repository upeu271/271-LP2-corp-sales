# Semana 6 · Evaluación U1: integración del backend REST

<!-- gen:encabezado -->
| Unidad | Semana | Fecha | Rama de inicio | Rama de llegada | Tiempo total |
|---|:---:|---|---|---|---|
| 1. Backend REST empresarial | 6 de 16 | 19-04-2027 | [`semana-05`](https://github.com/upeu271/271-LP2-corp-sales/tree/semana-05) | [`semana-06`](https://github.com/upeu271/271-LP2-corp-sales/tree/semana-06) | 4 h (2 h teoría + 2 h práctica) + 1.5 h autónomas |
<!-- /gen:encabezado -->

<!-- gen:meditacion -->
## 🙏 Meditación (3–5 min) · Un obrero aprobado

> **2 Timoteo 2:15 (RVR1960).** «Procura con diligencia presentarte a Dios aprobado, como obrero que no tiene de qué avergonzarse, que usa bien la palabra de verdad.»

Pablo le escribe a Timoteo, un joven líder, y le habla como a un trabajador: alguien que presenta su obra y no tiene de qué avergonzarse. La palabra "diligencia" sugiere esfuerzo sostenido, no improvisación de último momento.

Hoy presentas y sustentas el backend de la Unidad 1. Una evaluación no es solo una nota: es la oportunidad de mostrar lo que construiste y de explicar por qué lo hiciste así. Quien entiende su código no teme las preguntas; las disfruta. Y quien encuentra un error durante la sustentación y lo reconoce con honestidad también demuestra madurez profesional.

"No tener de qué avergonzarse" no significa ser perfecto. Significa haber hecho el trabajo propio con esmero y ser transparente sobre lo que falta. Ese es el obrero que Dios aprueba y que las empresas buscan.

**Para dialogar:** ¿Qué diferencia hay entre presentar un trabajo para "aprobar" y presentarlo como alguien que no tiene de qué avergonzarse?

**Para esta semana:** Antes de sustentar, explica tu código en voz alta a un compañero durante cinco minutos sin mirar tus apuntes.

<sub>Esta meditación forma parte de las [16 meditaciones del curso](../meditaciones.md).</sub>
<!-- /gen:meditacion -->

## 🎯 Objetivo de la evaluación

Hoy no aprendes algo nuevo: **demuestras lo que ya construiste**. En una sola sesión vas a ampliar el `sales-backend` de las semanas 1 a 5 con un módulo que no existe todavía, **Clientes**, y lo vas a integrar con las ventas, los reportes y las pruebas. Al final sustentas tu trabajo ante el docente.

Al terminar debes poder demostrar, con tu propio código y con `curl`, que sabes:

- Diseñar un recurso REST por capas (controlador, servicio, repositorio, entidad) que expone **DTO** y no entidades.
- Mapear una tabla Oracle nueva con JPA y una **relación opcional** con una tabla existente, con `ddl-auto: validate`.
- Responder con los códigos correctos (**200, 201, 204, 400, 404 y 409**) con el formato uniforme del `GlobalExceptionHandler`.
- Respetar las fronteras de los módulos de Spring Modulith (`ModularityTests` en verde).
- Escribir una consulta de reporte con JPQL y proyecciones a `record`.
- Probar todo de forma automática (`./mvnw clean verify`) y documentar el contrato.

> [!IMPORTANT]
> Esta evaluación es el **Producto de la Unidad 1** y vale **20 %** de la nota final. La **evaluación de sesiones** de la unidad vale otro **5 %**. En total, la Unidad 1 pesa **25 %** del curso (ver [Evaluación en el README](../../../README.md#evaluación)). La nota mínima aprobatoria es **13**.

## 🔁 Repaso integrador

Antes de escribir una línea de código, explícale a tu compañero (2 minutos cada uno) qué pasa en el backend cuando llega esta petición, **capa por capa**, y por qué la respuesta es un 409 y no un 500:

```bash
curl -s -X POST http://localhost:8080/api/v1/ventas \
  -H 'Content-Type: application/json' \
  -d '{"detalles":[{"productoId":5,"cantidad":100}]}'
```

```json
{"timestamp":"2026-12-07T21:42:49.372893Z","status":409,"error":"Conflict","message":"Stock insuficiente para Detergente 2 kg: disponible 25, solicitado 100","path":"/api/v1/ventas"}
```

Si puedes nombrar `CorrelationIdFilter`, `VentaController`, `@Valid`, `VentaServiceImpl.crear` con `@Transactional`, `ProductoService.descontarStock`, `StockInsuficienteException`, `ConflictException`, el *rollback* y `GlobalExceptionHandler`, estás listo. Si no, abre la explicación interactiva de esta semana y recorre la arquitectura completa.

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
| Verificación del producto | El docente revisa tu [checklist previo](#-checklist-previo): rama base, Oracle sano y `./mvnw clean verify` en verde. |
| Evaluación teórico-práctica | Resuelves el [caso práctico](#-caso-práctico-clientes-en-el-sistema-de-ventas) en tu rama. |
| Sustentaciones | Pasas por turnos (6–8 min). Mientras esperas, sigues avanzando. Último `git push`: al terminar este bloque. |
| Retroalimentación y cierre | Resultados generales y errores frecuentes. |

## 📚 Alcance evaluado: el backend de la Unidad 1

Todo lo que se evalúa ya existe en la rama `semana-05` y lo construiste tú en estas semanas:

| Semana | Lo que aporta al producto | Lo que se evalúa hoy |
|:---:|---|---|
| 1 | Proyecto Spring Boot 4 + Oracle, capas, DTO, `/api/v1`, OpenAPI, `ModularityTests` | Estructura por capas, `ddl-auto: validate`, contrato publicado |
| 2 | CRUD de Producto, Bean Validation, `GlobalExceptionHandler`, `X-Trace-ID` | Validaciones y códigos 400/404/409 con el formato uniforme |
| 3 | Relación Categoría–Producto (`@ManyToOne`), MapStruct, subrecurso, 409 al eliminar | Relación entre entidades, mapper, reglas al eliminar |
| 4 | Venta cabecera–detalle, `@Transactional` todo o nada, `@NamedInterface` | Transacción, *rollback*, fronteras de módulos |
| 5 | Paginación, filtros, reportes con JPQL, proyecciones, CORS | Consultas con filtros opcionales y proyecciones a `record` |

### Diagrama de clases del alcance de la U1

Los servicios aparecen como un solo bloque (interfaz + `Impl`) para que el diagrama sea legible. Los DTO, mappers y repositorios de categoría se omiten por la misma razón.

```mermaid
classDiagram
    direction LR
    namespace catalogo {
        class CategoriaController {
            <<RestController>>
            +listar() List~CategoriaResponse~
            +listarProductos(Long id) List~ProductoResponse~
            +crear(CategoriaRequest r) CategoriaResponse
            +eliminar(Long id) void
        }
        class CategoriaService {
            <<Service>>
            +listar() List~CategoriaResponse~
            +crear(CategoriaRequest r) CategoriaResponse
            +eliminar(Long id) void
        }
        class ProductoController {
            <<RestController>>
            +listar(String q, Long categoriaId, Pageable p) PaginaResponse~ProductoResponse~
            +stockBajo(int umbral) List~ProductoResponse~
            +crear(ProductoRequest r) ProductoResponse
        }
        class ProductoService {
            <<Service · producto-service>>
            +obtener(Long id) ProductoResponse
            +buscar(String q, Long categoriaId, Pageable p) PaginaResponse~ProductoResponse~
            +descontarStock(Long id, Integer cantidad) void
        }
        class ProductoRepository {
            <<JpaRepository>>
            +findByNombreContainingIgnoreCase(String n, Pageable p) Page~Producto~
            +buscarStockBajo(int umbral) List~Producto~
            +countByCategoriaId(Long id) long
        }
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
    }
    namespace ventas {
        class VentaController {
            <<RestController>>
            +listar(EstadoVenta e, LocalDate desde, LocalDate hasta) List~VentaResponse~
            +reporte(LocalDate desde, LocalDate hasta) VentaReporte
            +topProductos(LocalDate desde, LocalDate hasta, int limite) List~ProductoVendido~
            +crear(VentaRequest r) VentaResponse
        }
        class VentaService {
            <<Service>>
            +buscar(EstadoVenta e, LocalDate desde, LocalDate hasta) List~VentaResponse~
            +reporte(LocalDate desde, LocalDate hasta) VentaReporte
            +crear(VentaRequest r) VentaResponse
        }
        class VentaRepository {
            <<JpaRepository>>
            +buscar(EstadoVenta e, LocalDateTime d, LocalDateTime h, Sort s) List~Venta~
            +agregar(EstadoVenta e, LocalDateTime d, LocalDateTime h) VentaAgregado
            +topProductos(EstadoVenta e, LocalDateTime d, LocalDateTime h, Pageable l) List~ProductoVendido~
        }
        class Venta {
            <<Entity>>
            -Long id
            -LocalDateTime fecha
            -EstadoVenta estado
            -BigDecimal total
            -List~DetalleVenta~ detalles
            +agregarDetalle(DetalleVenta d) void
        }
        class DetalleVenta {
            <<Entity>>
            -Long id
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
    }
    namespace exception {
        class GlobalExceptionHandler {
            <<RestControllerAdvice>>
        }
        class ResourceNotFoundException
        class ConflictException
        class StockInsuficienteException
        class SolicitudInvalidaException
    }

    CategoriaController --> CategoriaService
    CategoriaController --> ProductoService : subrecurso
    ProductoController --> ProductoService
    CategoriaService --> ProductoRepository : countByCategoriaId
    ProductoService --> ProductoRepository
    Producto "0..*" --> "1" Categoria : ManyToOne LAZY
    VentaController --> VentaService
    VentaService --> VentaRepository
    VentaService --> ProductoService : obtener y descontarStock
    VentaRepository ..> Venta
    ProductoRepository ..> Producto
    Venta "1" *-- "1..*" DetalleVenta : cascade ALL
    Venta --> EstadoVenta
    DetalleVenta ..> Producto : solo productoId
    StockInsuficienteException --|> ConflictException
    GlobalExceptionHandler ..> ResourceNotFoundException : 404
    GlobalExceptionHandler ..> ConflictException : 409
    GlobalExceptionHandler ..> SolicitudInvalidaException : 400
```

Fíjate en dos decisiones que el caso de hoy te obliga a repetir: `DetalleVenta` guarda **solo el id** del producto (no un `@ManyToOne Producto`, porque la entidad es interna del módulo `catalogo`), y `VentaService` llega al catálogo **solo** por `ProductoService`, expuesto con `@NamedInterface("producto-service")`.

### Diagrama de secuencia: registrar una venta

Es el flujo más exigente de la unidad: una transacción, varias líneas, descuento de stock y *rollback* si algo falla.

```mermaid
sequenceDiagram
    autonumber
    actor C as Cliente (curl)
    participant F as CorrelationIdFilter
    participant VC as VentaController
    participant VS as VentaServiceImpl
    participant PS as ProductoService
    participant VR as VentaRepository
    participant DB as Oracle
    participant GH as GlobalExceptionHandler

    C->>F: POST /api/v1/ventas {"detalles":[...]}
    F->>VC: agrega X-Trace-ID (MDC y respuesta)
    alt cuerpo inválido (detalles vacío, cantidad 0)
        VC-->>GH: MethodArgumentNotValidException
        GH-->>C: 400 "Error de validación en los datos enviados" + errores
    else cuerpo válido
        VC->>VS: crear(request)
        Note over VS,DB: @Transactional: BEGIN
        loop por cada línea
            VS->>PS: obtener(productoId)
            alt producto no existe
                PS-->>VS: ResourceNotFoundException
                Note over VS,DB: ROLLBACK de todo
                VS-->>GH: propaga
                GH-->>C: 404 "Producto no encontrado: 99"
            end
            VS->>PS: descontarStock(productoId, cantidad)
            alt stock menor que cantidad
                PS-->>VS: StockInsuficienteException
                Note over VS,DB: ROLLBACK: el stock de las líneas anteriores vuelve
                VS-->>GH: propaga
                GH-->>C: 409 "Stock insuficiente para Detergente 2 kg: disponible 25, solicitado 100"
            end
            VS->>VS: copia nombre y precio vigente, calcula subtotal
        end
        VS->>VR: save(venta) con cascade ALL
        VR->>DB: INSERT VENTAS + INSERT DETALLE_VENTAS + UPDATE PRODUCTOS
        Note over VS,DB: COMMIT
        VS-->>VC: VentaResponse
        VC-->>C: 201 Created + JSON
    end
```

### Endpoints que ya existen (rama `semana-05`)

| Método | Ruta | Respuestas |
|---|---|---|
| `GET` | `/api/v1/categorias`, `/api/v1/categorias/{id}`, `/api/v1/categorias/{id}/productos` | 200, 404 |
| `POST` / `PUT` / `DELETE` | `/api/v1/categorias[/{id}]` | 201 / 200 / 204, 400, 404, 409 |
| `GET` | `/api/v1/productos?q=&categoriaId=&page=&size=&sort=` | 200 (`PaginaResponse`), 400, 404 |
| `GET` | `/api/v1/productos/stock-bajo?umbral=` | 200, 400 |
| `POST` / `PUT` / `DELETE` | `/api/v1/productos[/{id}]` | 201 / 200 / 204, 400, 404, 409 |
| `GET` | `/api/v1/ventas?estado=&desde=&hasta=`, `/api/v1/ventas/{id}` | 200, 400, 404 |
| `GET` | `/api/v1/ventas/reporte?desde=&hasta=`, `/api/v1/ventas/top-productos?limite=` | 200, 400 |
| `POST` | `/api/v1/ventas` | 201, 400, 404, 409 |

<!-- gen:enlaces -->
> [!TIP]
> **Explicación interactiva de la semana 6:** [ábrela en GitHub Pages](https://upeu271.github.io/271-LP2-corp-sales/interactivo/semana-06/)
> o, si clonaste el repositorio, con doble clic en [`docs/interactivo/semana-06/index.html`](../../interactivo/semana-06/index.html).
<!-- /gen:enlaces -->

## 🧩 Caso práctico: clientes en el Sistema de Ventas

### Contexto

La gerencia del minimarket quiere saber **quién compra**. Hoy cada venta es anónima. Te piden:

1. Registrar a los **clientes** (personas con DNI y empresas con RUC).
2. Poder asociar una venta a un cliente **cuando el cliente lo pide** (por ejemplo, para emitir factura). Las ventas al paso siguen siendo anónimas.
3. Un **reporte de ventas por cliente** para premiar a los mejores compradores.

No se toca el frontend. Todo se resuelve en `sales-backend`.

### Punto de partida

La rama `semana-06` es la `semana-05` sin cambios en el código, más el archivo `EVALUACION-U1.md`. Parte de ella:

```bash
git fetch origin
git switch -c evaluacion-u1-<tu-codigo> origin/semana-06
cd sales-backend
docker compose -f compose-dev.yml up -d          # Oracle healthy
./mvnw clean verify                              # 65 pruebas en verde antes de empezar
```

> [!WARNING]
> Si `./mvnw clean verify` no está en verde **antes** de empezar, avisa al docente en el bloque de verificación. No empieces el caso sobre una base rota: no podrás distinguir tus errores de los que ya estaban.

### Datos de prueba

Tu script `db/05_clientes.sql` debe dejar la base en este estado (con la base recién creada por `01`…`04`):

| ID | Tipo | Número | Nombre | Correo |
|:---:|:---:|---|---|---|
| 1 | DNI | `45871236` | María Quispe Huamán | `maria.quispe@correo.pe` |
| 2 | RUC | `20601234567` | Bodega San Martín E.I.R.L. | — |
| 3 | DNI | `70214589` | Carlos Mamani Torres | — |

Y asociar las ventas de ejemplo de `04_ventas_ejemplo.sql`:

| Venta | Fecha | Estado | Total | Cliente |
|:---:|---|---|---:|---|
| 1 | 2026-11-03 | REGISTRADA | 22.80 | 1 · María Quispe Huamán |
| 2 | 2026-11-10 | REGISTRADA | 91.20 | 2 · Bodega San Martín E.I.R.L. |
| 3 | 2026-11-18 | ANULADA | 37.80 | 2 · Bodega San Martín E.I.R.L. |
| 4 | 2026-11-25 | REGISTRADA | 58.80 | 1 · María Quispe Huamán |
| 5 | 2026-12-01 | REGISTRADA | 42.40 | 2 · Bodega San Martín E.I.R.L. |
| 6 | 2026-12-05 | REGISTRADA | 44.70 | sin cliente |

### Requisitos

Cada requisito tiene un código (R1…R10) que usarás en tus commits, en el README y en las evidencias.

**Persistencia**

- **R1. Script `db/05_clientes.sql`.** Mismo estilo que `03_ventas.sql` (`ALTER SESSION SET CONTAINER = FREEPDB1;` y esquema `SALES_APP`):
  - Tabla `CLIENTES`: `ID` identidad, `TIPO_DOCUMENTO VARCHAR2(3 CHAR) NOT NULL` con `CK_CLIENTES_TIPO_DOCUMENTO` (`'DNI'`, `'RUC'`), `NUMERO_DOCUMENTO VARCHAR2(11 CHAR) NOT NULL` con `UK_CLIENTES_DOCUMENTO`, `NOMBRE VARCHAR2(150 CHAR) NOT NULL`, `EMAIL VARCHAR2(120 CHAR)` opcional.
  - En `VENTAS`: columnas **opcionales** `ID_CLIENTE NUMBER(19)` con `FK_VENTAS_CLIENTE` hacia `CLIENTES(ID)` e índice `IX_VENTAS_CLIENTE`, y `NOMBRE_CLIENTE VARCHAR2(150 CHAR)` (la "foto" del nombre al momento de vender, igual que `NOMBRE_PRODUCTO` en el detalle).
  - Los datos de prueba de las dos tablas anteriores y `COMMIT`.
- **R2. Entidades.** `Cliente` (con un enum `TipoDocumento { DNI, RUC }` guardado como texto) en un **módulo nuevo** `pe.edu.upeu.sales.clientes`, con subpaquetes `cliente.{controller,dto,entity,mapper,repository,service}`. `Venta` gana `clienteId` (`Long`, puede ser `null`) y `nombreCliente`. La app arranca con `ddl-auto: validate` sin errores.

**API de clientes**

- **R3. CRUD `/api/v1/clientes`.** `GET` (lista ordenada por `id`, con filtro opcional `?q=` que busca en el nombre sin distinguir mayúsculas o al inicio del número de documento), `GET /{id}`, `POST` (201), `PUT /{id}` (200) y `DELETE /{id}` (204). Expone `ClienteRequest` y `ClienteResponse(id, tipoDocumento, numeroDocumento, nombre, email)`. Usa un mapper MapStruct como en el catálogo.
- **R4. Validaciones (400).** `nombre` obligatorio (máx. 150), `tipoDocumento` obligatorio, `numeroDocumento` obligatorio y solo dígitos, `email` opcional pero con formato válido (máx. 120). **Regla de negocio** en el servicio: un DNI tiene 8 dígitos y un RUC tiene 11; si no, 400 con `SolicitudInvalidaException` (ya existe). El formato del error es el del `GlobalExceptionHandler`: no agregues otro.
- **R5. Errores 404 y 409.** `Cliente no encontrado: {id}` (404). Documento repetido al crear o al editar: `Ya existe un cliente con el documento {numero}` (409). Eliminar un cliente que tiene ventas: 409, **sin** `ORA-xxxxx` en la respuesta.

**Integración con ventas**

- **R6. Venta con cliente opcional.** `VentaRequest` acepta `clienteId` opcional. Si viene, el cliente debe existir (si no, 404 `Cliente no encontrado: {id}`) y la venta guarda su id y su nombre. **El cliente se valida antes de tocar el stock**: una venta rechazada por cliente inexistente no descuenta nada. Sin `clienteId`, la venta funciona exactamente como antes. `VentaResponse` gana `clienteId` y `nombreCliente` (`null` en ventas anónimas).
- **R7. Fronteras de módulos.** `ventas` solo puede usar `ClienteService` y los DTO de clientes, publicados con `@NamedInterface`, y los declara en su `allowedDependencies`. `clientes` **no** depende de `ventas`. `ModularityTests` sigue en verde.

**Consultas**

- **R8. Filtro de ventas por cliente.** `GET /api/v1/ventas` acepta `?clienteId=` opcional, combinable con `estado`, `desde` y `hasta`, con el mismo patrón `(:p IS NULL OR ...)` de la semana 5.
- **R9. Reporte de ventas por cliente.** `GET /api/v1/ventas/por-cliente?desde=&hasta=` (ambas opcionales, `yyyy-MM-dd`, días completos) devuelve una lista de `VentaPorCliente(clienteId, nombreCliente, cantidadVentas, totalVendido)` calculada **en Oracle** con una consulta JPQL agrupada y una *constructor expression*. Solo cuenta ventas `REGISTRADA`. Las ventas sin cliente se agrupan como `"nombreCliente":"Cliente varios"` con `clienteId` `null`. Orden: mayor `totalVendido` primero. `desde` > `hasta` responde 400 con el mensaje que ya usa el reporte.

**Calidad**

- **R10. Pruebas y documentación.** Todas las pruebas anteriores siguen pasando y agregas, como mínimo:
  - `ClienteControllerTest` (`@WebMvcTest` + `@MockitoBean`): 6 casos o más (listar 200, obtener 404, crear 201, crear 400 con `errores`, crear 409, eliminar 204).
  - En `VentaServiceImplTest`: venta con cliente inexistente lanza `ResourceNotFoundException` y **nunca** llama a `descontarStock` ni a `save`.
  - Una prueba del reporte por cliente (controlador o repositorio).
  - Anotaciones OpenAPI (`@Tag`, `@Operation`, `@ApiResponse`) en `ClienteController` y en el endpoint nuevo de ventas.

### Diagrama de clases esperado de la solución

Lo nuevo está en el módulo `clientes`. En `ventas` solo cambian las clases marcadas con `+`.

```mermaid
classDiagram
    direction LR
    namespace clientes {
        class ClienteController {
            <<RestController>>
            +listar(String q) List~ClienteResponse~
            +obtener(Long id) ClienteResponse
            +crear(ClienteRequest r) ClienteResponse
            +actualizar(Long id, ClienteRequest r) ClienteResponse
            +eliminar(Long id) void
        }
        class ClienteService {
            <<interface · cliente-service>>
            +listar(String q) List~ClienteResponse~
            +obtener(Long id) ClienteResponse
            +crear(ClienteRequest r) ClienteResponse
            +actualizar(Long id, ClienteRequest r) ClienteResponse
            +eliminar(Long id) void
        }
        class ClienteServiceImpl {
            <<Service>>
            -validarDocumento(TipoDocumento t, String numero) void
        }
        class ClienteRepository {
            <<JpaRepository>>
            +existsByNumeroDocumento(String n) boolean
            +existsByNumeroDocumentoAndIdNot(String n, Long id) boolean
        }
        class ClienteMapper {
            <<Mapper>>
            +toEntity(ClienteRequest r) Cliente
            +toResponse(Cliente c) ClienteResponse
            +actualizar(ClienteRequest r, Cliente c) void
        }
        class Cliente {
            <<Entity>>
            -Long id
            -TipoDocumento tipoDocumento
            -String numeroDocumento
            -String nombre
            -String email
        }
        class TipoDocumento {
            <<enumeration>>
            DNI
            RUC
        }
        class ClienteRequest {
            <<record · cliente-dto>>
            +TipoDocumento tipoDocumento
            +String numeroDocumento
            +String nombre
            +String email
        }
        class ClienteResponse {
            <<record · cliente-dto>>
            +Long id
            +TipoDocumento tipoDocumento
            +String numeroDocumento
            +String nombre
            +String email
        }
    }
    namespace ventas {
        class VentaController {
            <<RestController>>
            +listar(EstadoVenta e, Long clienteId, LocalDate desde, LocalDate hasta) List~VentaResponse~
            +porCliente(LocalDate desde, LocalDate hasta) List~VentaPorCliente~
        }
        class VentaServiceImpl {
            <<Service>>
            -ClienteService clienteService
            +crear(VentaRequest r) VentaResponse
            +porCliente(LocalDate desde, LocalDate hasta) List~VentaPorCliente~
        }
        class VentaRepository {
            <<JpaRepository>>
            +ventasPorCliente(EstadoVenta e, LocalDateTime d, LocalDateTime h) List~VentaPorCliente~
        }
        class Venta {
            <<Entity>>
            +Long clienteId
            +String nombreCliente
        }
        class VentaRequest {
            <<record>>
            +Long clienteId
            +List~DetalleVentaRequest~ detalles
        }
        class VentaPorCliente {
            <<record>>
            +Long clienteId
            +String nombreCliente
            +long cantidadVentas
            +BigDecimal totalVendido
        }
    }

    ClienteController --> ClienteService
    ClienteServiceImpl ..|> ClienteService
    ClienteServiceImpl --> ClienteRepository
    ClienteServiceImpl --> ClienteMapper
    ClienteRepository ..> Cliente
    Cliente --> TipoDocumento
    VentaController --> VentaServiceImpl
    VentaServiceImpl --> ClienteService : obtener(clienteId)
    VentaServiceImpl --> VentaRepository
    VentaRepository ..> VentaPorCliente : constructor expression
    Venta "0..*" ..> "0..1" Cliente : solo clienteId
```

Y en Oracle:

```mermaid
erDiagram
    CLIENTES |o--o{ VENTAS : "compra (FK_VENTAS_CLIENTE, opcional)"
    VENTAS ||--|{ DETALLE_VENTAS : "tiene"
    CLIENTES {
        NUMBER ID PK "IDENTITY"
        VARCHAR2 TIPO_DOCUMENTO "3, CK: DNI o RUC"
        VARCHAR2 NUMERO_DOCUMENTO UK "11, UK_CLIENTES_DOCUMENTO"
        VARCHAR2 NOMBRE "150, NOT NULL"
        VARCHAR2 EMAIL "120, opcional"
    }
    VENTAS {
        NUMBER ID PK "IDENTITY"
        TIMESTAMP FECHA "NOT NULL"
        VARCHAR2 ESTADO "REGISTRADA o ANULADA"
        NUMBER TOTAL "12,2"
        NUMBER ID_CLIENTE FK "nuevo, NULL permitido"
        VARCHAR2 NOMBRE_CLIENTE "nuevo, foto del nombre"
    }
    DETALLE_VENTAS {
        NUMBER ID PK
        NUMBER ID_VENTA FK
        NUMBER ID_PRODUCTO FK
    }
```

### Criterios de aceptación

Ejecútalos **en este orden**, con la base recién cargada (`01`…`05`) y la app en el puerto 8080. Los `timestamp` cambian; el resto de la respuesta debe coincidir. Oracle puede devolver `133.6` o `133.60`: ambos son correctos.

> [!TIP]
> Guárdalos tal cual en tu colección de pruebas (ver [Entregables](#-entregables)). Con `-w '\nHTTP %{http_code}\n'` ves el código de estado al final de cada respuesta.

| # | Requisito | Petición | Resultado esperado |
|---|:---:|---|---|
| CA-01 | R1, R2 | `./mvnw spring-boot:run` | Arranca sin errores de *schema validation*. |
| CA-02 | R3 | `GET /api/v1/clientes` | 200 con los 3 clientes, ordenados por `id`. |
| CA-03 | R3 | `GET /api/v1/clientes?q=quispe` | 200 con solo María Quispe Huamán. |
| CA-04 | R3 | `GET /api/v1/clientes?q=206` | 200 con solo Bodega San Martín E.I.R.L. |
| CA-05 | R5 | `GET /api/v1/clientes/99` | 404 `Cliente no encontrado: 99`. |
| CA-06 | R3 | `POST /api/v1/clientes` con un DNI nuevo | 201 con `id` 4. |
| CA-07 | R5 | El mismo `POST` otra vez | 409 `Ya existe un cliente con el documento 41234567`. |
| CA-08 | R4 | `POST` con `nombre` vacío y `email` inválido | 400 con `errores.nombre` y `errores.email`. |
| CA-09 | R4 | `POST` con `tipoDocumento` DNI y 11 dígitos | 400 por la regla de negocio. |
| CA-10 | R3 | `PUT /api/v1/clientes/4` | 200 con los datos nuevos. |
| CA-11 | R3, R5 | `DELETE /api/v1/clientes/4` y luego `GET /api/v1/clientes/4` | 204 y después 404. |
| CA-12 | R5 | `DELETE /api/v1/clientes/1` | 409 sin `ORA-` en el cuerpo. |
| CA-13 | R8 | `GET /api/v1/ventas?clienteId=1` | 200 con las ventas 4 y 1, en ese orden. |
| CA-14 | R9 | `GET /api/v1/ventas/por-cliente` | 200: Bodega 2 / 133.60, María 2 / 81.60, Cliente varios 1 / 44.70. |
| CA-15 | R9 | `GET /api/v1/ventas/por-cliente?desde=2026-11-01&hasta=2026-11-30` | 200: Bodega 1 / 91.20, María 2 / 81.60. |
| CA-16 | R9 | `GET /api/v1/ventas/por-cliente?desde=2026-12-31&hasta=2026-12-01` | 400 con el mensaje del rango al revés. |
| CA-17 | R6 | `POST /api/v1/ventas` con `clienteId` 3 | 201 con `clienteId` 3 y `nombreCliente`. |
| CA-18 | R6 | `POST /api/v1/ventas` con `clienteId` 99 | 404 y el stock **no** cambia. |
| CA-19 | R6 | `POST /api/v1/ventas` sin `clienteId` | 201 con `clienteId` y `nombreCliente` en `null`. |
| CA-20 | R7, R10 | `./mvnw clean verify` | `BUILD SUCCESS`, más de 65 pruebas, `ModularityTests` en verde. |

<details>
<summary><b>Comandos y respuestas esperadas de CA-02 a CA-19</b></summary>

```bash
# CA-02
curl -s -w '\nHTTP %{http_code}\n' http://localhost:8080/api/v1/clientes
```

```json
[{"id":1,"tipoDocumento":"DNI","numeroDocumento":"45871236","nombre":"María Quispe Huamán","email":"maria.quispe@correo.pe"},{"id":2,"tipoDocumento":"RUC","numeroDocumento":"20601234567","nombre":"Bodega San Martín E.I.R.L.","email":null},{"id":3,"tipoDocumento":"DNI","numeroDocumento":"70214589","nombre":"Carlos Mamani Torres","email":null}]
```

```bash
# CA-03 y CA-04
curl -s 'http://localhost:8080/api/v1/clientes?q=quispe'
curl -s 'http://localhost:8080/api/v1/clientes?q=206'

# CA-05
curl -s -w '\nHTTP %{http_code}\n' http://localhost:8080/api/v1/clientes/99
```

```json
{"timestamp":"...","status":404,"error":"Not Found","message":"Cliente no encontrado: 99","path":"/api/v1/clientes/99"}
```

```bash
# CA-06 (y CA-07: repite exactamente el mismo comando)
curl -s -w '\nHTTP %{http_code}\n' -X POST http://localhost:8080/api/v1/clientes \
  -H 'Content-Type: application/json' \
  -d '{"tipoDocumento":"DNI","numeroDocumento":"41234567","nombre":"Ana Torres Vela","email":"ana.torres@correo.pe"}'
```

```json
{"id":4,"tipoDocumento":"DNI","numeroDocumento":"41234567","nombre":"Ana Torres Vela","email":"ana.torres@correo.pe"}
HTTP 201

{"timestamp":"...","status":409,"error":"Conflict","message":"Ya existe un cliente con el documento 41234567","path":"/api/v1/clientes"}
HTTP 409
```

```bash
# CA-08
curl -s -w '\nHTTP %{http_code}\n' -X POST http://localhost:8080/api/v1/clientes \
  -H 'Content-Type: application/json' \
  -d '{"tipoDocumento":"DNI","numeroDocumento":"40000001","nombre":"","email":"no-es-correo"}'
```

```json
{"timestamp":"...","status":400,"error":"Bad Request","message":"Error de validación en los datos enviados","path":"/api/v1/clientes","errores":{"nombre":"El nombre es obligatorio","email":"El correo no tiene un formato válido"}}
```

```bash
# CA-09
curl -s -w '\nHTTP %{http_code}\n' -X POST http://localhost:8080/api/v1/clientes \
  -H 'Content-Type: application/json' \
  -d '{"tipoDocumento":"DNI","numeroDocumento":"20123456789","nombre":"Documento cruzado"}'
```

```json
{"timestamp":"...","status":400,"error":"Bad Request","message":"Un DNI debe tener 8 dígitos","path":"/api/v1/clientes"}
```

```bash
# CA-10
curl -s -w '\nHTTP %{http_code}\n' -X PUT http://localhost:8080/api/v1/clientes/4 \
  -H 'Content-Type: application/json' \
  -d '{"tipoDocumento":"DNI","numeroDocumento":"41234567","nombre":"Ana Torres Vela de Ríos","email":null}'

# CA-11
curl -s -w '\nHTTP %{http_code}\n' -X DELETE http://localhost:8080/api/v1/clientes/4    # HTTP 204
curl -s -w '\nHTTP %{http_code}\n' http://localhost:8080/api/v1/clientes/4              # HTTP 404

# CA-12: María tiene ventas. La FK FK_VENTAS_CLIENTE lo impide.
curl -s -w '\nHTTP %{http_code}\n' -X DELETE http://localhost:8080/api/v1/clientes/1
```

```json
{"timestamp":"...","status":409,"error":"Conflict","message":"La operación entra en conflicto con los datos existentes","path":"/api/v1/clientes/1"}
```

Ese mensaje genérico es el que ya da la red de seguridad del `GlobalExceptionHandler` (lo viste en la semana 4 al eliminar un producto vendido). Un mensaje más claro, como `No se puede eliminar el cliente 'María Quispe Huamán' porque tiene ventas registradas`, suma en la rúbrica, pero **sin** que `clientes` dependa de `ventas`.

```bash
# CA-13
curl -s 'http://localhost:8080/api/v1/ventas?clienteId=1'
# → [{"id":4,...,"clienteId":1,"nombreCliente":"María Quispe Huamán",...},{"id":1,...}]

# CA-14
curl -s -w '\nHTTP %{http_code}\n' http://localhost:8080/api/v1/ventas/por-cliente
```

```json
[{"clienteId":2,"nombreCliente":"Bodega San Martín E.I.R.L.","cantidadVentas":2,"totalVendido":133.6},{"clienteId":1,"nombreCliente":"María Quispe Huamán","cantidadVentas":2,"totalVendido":81.6},{"clienteId":null,"nombreCliente":"Cliente varios","cantidadVentas":1,"totalVendido":44.7}]
```

La venta 3 (ANULADA, 37.80) de Bodega **no** cuenta: 91.20 + 42.40 = 133.60.

```bash
# CA-15
curl -s 'http://localhost:8080/api/v1/ventas/por-cliente?desde=2026-11-01&hasta=2026-11-30'
```

```json
[{"clienteId":2,"nombreCliente":"Bodega San Martín E.I.R.L.","cantidadVentas":1,"totalVendido":91.2},{"clienteId":1,"nombreCliente":"María Quispe Huamán","cantidadVentas":2,"totalVendido":81.6}]
```

```bash
# CA-16
curl -s 'http://localhost:8080/api/v1/ventas/por-cliente?desde=2026-12-31&hasta=2026-12-01'
```

```json
{"timestamp":"...","status":400,"error":"Bad Request","message":"La fecha 'desde' (2026-12-31) no puede ser posterior a la fecha 'hasta' (2026-12-01)","path":"/api/v1/ventas/por-cliente"}
```

```bash
# CA-17: 2 aguas para Carlos
curl -s -w '\nHTTP %{http_code}\n' -X POST http://localhost:8080/api/v1/ventas \
  -H 'Content-Type: application/json' \
  -d '{"clienteId":3,"detalles":[{"productoId":1,"cantidad":2}]}'
# → 201 {"id":7,...,"total":3.0,...,"clienteId":3,"nombreCliente":"Carlos Mamani Torres"}

# CA-18: anota el stock del agua (118 después de CA-17), intenta la venta y vuelve a mirar.
curl -s http://localhost:8080/api/v1/productos/1
curl -s -w '\nHTTP %{http_code}\n' -X POST http://localhost:8080/api/v1/ventas \
  -H 'Content-Type: application/json' \
  -d '{"clienteId":99,"detalles":[{"productoId":1,"cantidad":2}]}'
curl -s http://localhost:8080/api/v1/productos/1      # el stock sigue en 118
```

```json
{"timestamp":"...","status":404,"error":"Not Found","message":"Cliente no encontrado: 99","path":"/api/v1/ventas"}
```

```bash
# CA-19: la venta al paso de siempre
curl -s -w '\nHTTP %{http_code}\n' -X POST http://localhost:8080/api/v1/ventas \
  -H 'Content-Type: application/json' \
  -d '{"detalles":[{"productoId":8,"cantidad":1}]}'
# → 201 {..., "clienteId":null, "nombreCliente":null}
```

</details>

> [!NOTE]
> El `id` de la venta de CA-17 es 7 solo si la base está recién creada. Si corriste antes `./mvnw verify`, las pruebas de repositorio consumen números de la identidad aunque hagan *rollback* y verás un id mayor (lo viste en la semana 5). Es correcto: un id no es un correlativo de boleta.

## 📦 Entregables

Todo va en **tu repositorio**, en la rama `evaluacion-u1-<tu-codigo>`, con el último `git push` antes de que termine el bloque de sustentaciones.

- [ ] **Código** del módulo `clientes` y los cambios en `ventas` (R2–R9).
- [ ] **Script** `sales-backend/db/05_clientes.sql` (R1).
- [ ] **Commits pequeños y descriptivos**, al menos uno por grupo de requisitos, con el código del requisito. Ejemplo: `R1-R2: tabla CLIENTES y entidad Cliente`. Un único commit al final con todo **no** cuenta como evidencia de proceso.
- [ ] **README** `sales-backend/README.md`, sección nueva "Clientes (evaluación U1)": cómo aplicar el script 05, tabla `Método | Ruta | Respuestas` de los endpoints nuevos y decisiones de diseño (por qué `clienteId` y no `@ManyToOne Cliente`, por qué la foto del nombre).
- [ ] **Colección de pruebas** en `sales-backend/pruebas/`: un `evaluacion-u1.http` (IntelliJ o VS Code REST Client), una colección exportada de Postman o Bruno, o un `evaluacion-u1.sh` con los `curl`. Debe cubrir de CA-02 a CA-19.
- [ ] **Evidencias** en `sales-backend/EVIDENCIAS-evaluacion-u1.md`:
  - El resumen de `./mvnw clean verify` (líneas `Tests run: ...` y `BUILD SUCCESS`).
  - La salida real de cada criterio de aceptación, con su código HTTP.
  - Una captura de Swagger UI con el grupo **Clientes** y el contrato exportado (`curl http://localhost:8080/v3/api-docs -o openapi-v1.json`).
  - Si algo no funciona, **dilo**: qué falla, qué intentaste y qué harías. Vale más que esconderlo.

## 📊 Rúbrica

Cada criterio se califica en un nivel (A = 20, B = 15, C = 10, D = 5 puntos; 0 si no se presenta). La nota es la suma de `peso / 100 × puntos del nivel`, sobre 20. La columna **Máx.** muestra cuánto aporta cada criterio si alcanzas el nivel A.

| Criterio | Peso | Máx. | A · 20 | B · 15 | C · 10 | D · 5 |
|---|---:|---:|---|---|---|---|
| 1. Persistencia: script, entidades y relación opcional (R1, R2) | 15 | 3.0 | Script completo con restricciones nombradas y datos. `Cliente` y los campos nuevos de `Venta` mapeados. Arranca con `validate`. | Arranca con `validate`, pero falta alguna restricción (CHECK, UNIQUE o índice) o algún dato. | Tablas creadas a mano o script incompleto. La relación no es opcional o usa `@ManyToOne Cliente` entre módulos. | Entidad sin tabla coherente: la app no arranca con `validate`. |
| 2. API REST de clientes por capas (R3, R4, R5) | 25 | 5.0 | CRUD completo con DTO y mapper. Las 4 validaciones y la regla DNI/RUC dan 400. 404 y 409 con mensajes exactos. Pasan de CA-02 a CA-12. | CRUD completo, pero falla 1 o 2 criterios de CA-02 a CA-12 (p. ej. 409 al editar o búsqueda `q`). | CRUD parcial o devuelve la entidad. Faltan varios códigos de error, o salen 500. | Solo listar u obtener, o la lógica está en el controlador. |
| 3. Integración venta–cliente y fronteras (R6, R7) | 20 | 4.0 | Venta con y sin cliente. El cliente inexistente da 404 **sin** descontar stock. `ventas` usa solo `ClienteService` y DTO declarados. `ModularityTests` en verde. Pasan CA-17, CA-18 y CA-19. | Funciona, pero el cliente se valida después de descontar (el *rollback* lo salva) o falta declarar la dependencia. | La venta guarda el cliente, pero rompe las ventas sin cliente o `ModularityTests` falla. | Sin integración funcional. |
| 4. Consultas y reporte por cliente (R8, R9) | 15 | 3.0 | Filtro `clienteId` combinable. Reporte agrupado en Oracle (JPQL + `record`), solo `REGISTRADA`, "Cliente varios", orden y rango con 400. Pasan CA-13 a CA-16. | Reporte correcto, pero falla un detalle (orden, ventas sin cliente o rango). | Reporte calculado en Java recorriendo todas las ventas, o incluye las anuladas. | Solo el filtro o un reporte con datos incorrectos. |
| 5. Pruebas, contrato y evidencias (R10, entregables) | 10 | 2.0 | `verify` en verde con todas las pruebas pedidas. OpenAPI documentado. Colección, README y evidencias completas. Commits por requisito. | Falta una de las pruebas pedidas o una parte de las evidencias. | Pocas pruebas nuevas o evidencias sin salidas reales. Un solo commit. | Sin pruebas nuevas o `verify` en rojo. |
| 6. Sustentación | 15 | 3.0 | Explica y modifica su código en vivo con lenguaje técnico preciso. Responde las preguntas con argumentos y muestra en su producto lo que el caso no ejercita: los logs con `X-Trace-ID` y el CORS de la semana 5. | Explica su código con pequeñas imprecisiones. | Explica parcialmente; duda en partes centrales de su propio código. | No puede explicar lo que entregó. |
| **Total** | **100** | **20.0** | | | | |

**Correspondencia con los criterios del [sílabo](../../silabo_lp2_2026_2.md)** (Unidad 1; detalle en el [producto de la U1](../../proyecto-sello/u1-producto.md)):

| Criterio del sílabo | Se califica en |
|---|---|
| 1. Proyecto backend con ORM, conexión, recurso REST inicial, DTO y OpenAPI | Criterios 1 y 5 |
| 2. CRUD REST con validaciones, excepciones, logs y pruebas | Criterios 2 y 5 (los logs, en el 6) |
| 3. Objetos relacionados con ORM, DTO y reglas de asociación | Criterios 1 y 3 |
| 4. Operación cabecera–detalle atómica con commit y *rollback* | Criterio 3 |
| 5. Consultas, filtros, ordenamiento, agregaciones, reportes y CORS | Criterio 4 (el CORS, en el 6) |
| Presentar y sustentar el Backend REST empresarial | Criterio 6 |

**Subaspectos que el docente observa en la sustentación** (criterio 6):

| Subaspecto | Qué se observa |
|---|---|
| Aporte individual | Demuestras que **tú** escribiste lo que entregas: lo navegas, lo explicas y lo cambias. |
| Comunicación y orden | Claridad, estructura, tiempo y lenguaje técnico. |
| Presentación personal y actitud | Puntualidad, actitud profesional, honestidad y coherencia con los valores institucionales. |
| Repositorio y estándares | Rama, commits por requisito, README y topics del repositorio en orden. |
| Demo ejecutiva | En 1 minuto: qué pidió el negocio, qué construiste y una petición que lo demuestre. |

> [!NOTE]
> El umbral de logro de la competencia en esta unidad es **70 % de los estudiantes en nivel B o superior** en cada criterio técnico ([matriz de competencias](../../proyecto-sello/matriz-competencias.md)). El **5 % de evaluación de sesiones** de la U1 sale de tus actividades autónomas (`EVIDENCIAS-semana-0N.md`) y de los quizzes de las semanas 1 a 5. No se recupera hoy.

## ✅ Checklist previo

Hazlo **antes** de la sesión (en casa) y otra vez al llegar. El docente lo revisa en el bloque "Verificación del producto". En la explicación interactiva tienes este mismo checklist con casillas que se guardan en tu navegador.

**Ambiente**

- [ ] `java -version` dice 21 y `docker ps` muestra `sales-oracle` **(healthy)**.
- [ ] Sabes recrear la base desde cero: `docker compose -f compose-dev.yml down -v` y `up -d`.
- [ ] Sabes aplicar un script nuevo sin borrar el volumen: `docker exec -i sales-oracle sqlplus -s / as sysdba < db/05_clientes.sql`.
- [ ] Si el 8080 está ocupado, sabes cambiar el puerto: `./mvnw spring-boot:run -Dspring-boot.run.arguments=--server.port=8081`.

**Base de código**

- [ ] Tienes la rama `semana-06` descargada (`git fetch origin`) y `./mvnw clean verify` da 65 pruebas en verde.
- [ ] `curl http://localhost:8080/actuator/health` responde `UP` con el componente `db`.
- [ ] Swagger UI abre en `http://localhost:8080/swagger-ui.html` con Categorías, Productos y Ventas.

**Conceptos** (si dudas en alguno, repasa la guía de esa semana)

- [ ] Puedes explicar por qué el controlador devuelve DTO y no entidades (semana 1).
- [ ] Sabes qué excepción produce cada código: 400, 404 y 409 (semanas 2 y 5).
- [ ] Sabes por qué `DetalleVenta` guarda `productoId` y no un `@ManyToOne Producto` (semana 4).
- [ ] Sabes qué hace `@NamedInterface` y qué valida `ModularityTests` (semana 4).
- [ ] Sabes escribir una consulta JPQL con `SELECT new ...` y qué tipos devuelven `COUNT` y `SUM` (semana 5).
- [ ] Sabes por qué el rango de fechas es `[desde 00:00, hasta + 1 día 00:00)` (semana 5).

**Entrega**

- [ ] Tu repositorio remoto acepta `git push` (prueba con un commit vacío en una rama de práctica).
- [ ] Tienes listo un cliente HTTP: `curl`, el REST Client de tu IDE, Postman o Bruno.

## 🎤 Preguntas de sustentación

El docente elige 3 o 4 preguntas y te pide **al menos un cambio en vivo**. Responde con tu código abierto.

**Diseño y capas**

1. Muéstrame el camino de `POST /api/v1/clientes` desde el controlador hasta Oracle. ¿En qué capa está la regla "un DNI tiene 8 dígitos" y por qué no va en el controlador ni solo con `@Pattern`?
2. ¿Por qué `ClienteResponse` es un `record` y no la entidad `Cliente`? ¿Qué pasaría si mañana agregas una columna `NOTAS_INTERNAS`?
3. `Venta` guarda `clienteId` y no `@ManyToOne Cliente`. ¿Qué regla del proyecto te obliga a eso? ¿Qué pierdes y qué ganas?
4. Guardas `nombreCliente` en la venta. Si María se cambia de nombre, ¿qué muestra una venta antigua? ¿Y el reporte por cliente? ¿Es un error o una decisión?

**Transacciones y errores**

5. ¿Por qué el cliente se valida **antes** de descontar stock si, de todos modos, el *rollback* desharía el descuento?
6. Si eliminas a María, ¿quién genera el 409: tu servicio, Oracle o el `GlobalExceptionHandler`? Muéstrame en el log el `Resolved [...]` de esa petición.
7. ¿Por qué `clientes` no puede preguntarle a `ventas` si un cliente tiene ventas? ¿Qué diría `ModularityTests`? ¿Cómo darías un mensaje claro sin romper esa regla?
8. Envía `"tipoDocumento":"PASAPORTE"`. ¿Qué código y qué mensaje recibes? ¿Qué handler lo produce y por qué no es un error de Bean Validation?

**Consultas**

9. Lee en voz alta el SQL que Hibernate generó para el reporte por cliente (`show-sql`). ¿Dónde se calcula la suma, en Java o en Oracle? ¿Por qué importa?
10. ¿Qué tipo Java devuelve `COUNT(v)` en JPQL? ¿Qué pasa al arrancar si tu `record` declara `int cantidadVentas`?
11. ¿Por qué `?hasta=2026-11-30` incluye una venta del 30 de noviembre a las 19:30?

**Cambios en vivo** (el docente elige uno)

- Agrega `ticketPromedio` al reporte por cliente.
- Haz que `GET /api/v1/clientes` responda una página con `PaginaResponse`.
- Agrega la validación de que el RUC empiece con `10` o `20`, con su prueba.
- Haz que el `DELETE` de un cliente con ventas devuelva un mensaje claro.

## ⚖️ Integridad académica

- La evaluación es **individual**. Puedes consultar tus guías, la documentación oficial (Spring, Hibernate, Oracle) y **tu propio** repositorio.
- No está permitido copiar código de compañeros ni compartir el tuyo durante la sesión. Tampoco puedes pedirle a un asistente de IA que resuelva el caso. Si el docente autoriza alguna herramienta, decláralo en el README con lo que te ayudó a hacer.
- Si reutilizas un fragmento de una fuente externa, cítalo en un comentario o en el README.
- Tus commits son tu evidencia de proceso. Un repositorio con un solo commit al final, o con código que no puedes explicar, se califica en **D** en los criterios afectados, aunque funcione.
- Dos entregas con la misma estructura no trivial (nombres, comentarios, errores idénticos) se revisan en una sustentación ampliada. Se aplica el Reglamento de Estudios de la UPeU.
- Lo honesto se premia: reportar en tus evidencias lo que **no** te funcionó vale más que ocultarlo.

> [!TIP]
> "Procura con diligencia presentarte… como obrero que no tiene de qué avergonzarse." Una entrega incompleta pero tuya, bien explicada y con evidencias honestas, es una entrega de la que no tienes que avergonzarte.

## 🆘 ¿Te atascaste?

<details>
<summary><b>La app no arranca y menciona <code>missing column [id_cliente]</code> o <code>missing table [clientes]</code></b></summary>

`ddl-auto: validate` encontró un campo de la entidad sin columna en Oracle. El script `05_clientes.sql` no se ejecutó, porque los scripts de `db/` solo corren al **crear** el volumen. Aplícalo sobre el volumen actual:

```bash
docker exec -i sales-oracle sqlplus -s / as sysdba < db/05_clientes.sql
```

O recrea todo con `down -v` y `up -d` (borra los datos de DEV).
</details>

<details>
<summary><b><code>ModularityTests</code>: <i>Module 'ventas' depends on non-exposed type ... ClienteService within module 'clientes'</i></b></summary>

Es el mismo error de la semana 4 con producto. Spring Modulith solo publica el paquete raíz del módulo. Marca los paquetes que quieres exponer con `package-info.java`:

```java
@org.springframework.modulith.NamedInterface("cliente-service")
package pe.edu.upeu.sales.clientes.cliente.service;
```

Haz lo mismo con `cliente-dto` y agrega `"clientes :: cliente-service"` y `"clientes :: cliente-dto"` a `allowedDependencies` en `ventas/package-info.java`. Si en cambio el mensaje dice *Allowed targets: catalogo :: producto-service, catalogo :: producto-dto, exception*, expusiste el paquete pero olvidaste declararlo en `ventas`.
</details>

<details>
<summary><b><code>ModularityTests</code> detecta un ciclo entre <code>clientes</code> y <code>ventas</code></b></summary>

Hiciste que `clientes` use algo de `ventas` (por ejemplo, para contar ventas antes de eliminar) y `ventas` ya usa `clientes`. Un ciclo entre módulos no está permitido. Deja que la FK `FK_VENTAS_CLIENTE` proteja la integridad o busca un mensaje claro que no cree la dependencia.
</details>

<details>
<summary><b>El reporte falla al arrancar con <code>Missing constructor for type 'VentaPorCliente'</code></b></summary>

Spring Data valida las `@Query` al iniciar. Los tipos del `record` deben coincidir con los de la consulta: `COUNT` devuelve `Long` y `SUM` de un `BigDecimal` devuelve `BigDecimal`. Usa `long cantidadVentas` y escribe el nombre completo de la clase en `SELECT new pe.edu.upeu.sales.ventas.venta.dto.VentaPorCliente(...)`. Es el error 2 de la semana 5.
</details>

<details>
<summary><b><code>"tipoDocumento":"PASAPORTE"</code> responde <i>El cuerpo de la petición no es un JSON válido</i></b></summary>

Es lo esperado: Jackson no puede convertir `"PASAPORTE"` al enum `TipoDocumento` y lanza `HttpMessageNotReadableException`, que el handler ya traduce a 400. No es un error de Bean Validation porque el objeto ni siquiera se pudo construir.
</details>

<details>
<summary><b>CA-12 responde 409, pero en el log hay un <code>ORA-02292</code></b></summary>

Está bien: el `ORA-02292` (integridad violada, registro hijo encontrado) debe quedar **en el log**, nunca en la respuesta. El handler de `DataIntegrityViolationException` registra la causa con `log.warn` y responde el mensaje genérico.
</details>

<details>
<summary><b>CA-14 da números distintos</b></summary>

Probablemente registraste ventas durante tus pruebas (CA-17 y CA-19 agregan ventas) o corriste los criterios en otro orden. Recrea la base (`down -v` y `up -d`) y ejecútalos en orden. Revisa también que el filtro sea `v.estado = REGISTRADA`: si la venta 3 entra, Bodega sumará 171.40.
</details>

## 👩‍🏫 Para el docente: solución de referencia

<details>
<summary><b>Estructura de la solución, endpoints y pruebas (resumen, sin código completo)</b></summary>

**Archivos nuevos** (bajo `sales-backend/src/main/java/pe/edu/upeu/sales/`):

```text
clientes/
├── package-info.java                       @ApplicationModule(displayName = "Clientes", allowedDependencies = "exception")
└── cliente/
    ├── controller/ClienteController.java   @Tag("Clientes"), /api/v1/clientes
    ├── dto/package-info.java               @NamedInterface("cliente-dto")
    ├── dto/ClienteRequest.java             @NotNull tipoDocumento; @NotBlank @Pattern("\\d+") numeroDocumento;
    │                                       @NotBlank @Size(150) nombre; @Email @Size(120) email
    ├── dto/ClienteResponse.java
    ├── dto/TipoDocumento.java              DNI, RUC (junto a los DTO: así queda dentro de cliente-dto)
    ├── entity/Cliente.java                 @Enumerated(STRING) tipoDocumento
    ├── mapper/ClienteMapper.java           MapStruct, componentModel = "spring"
    ├── repository/ClienteRepository.java   existsByNumeroDocumento, existsByNumeroDocumentoAndIdNot,
    │                                       findByNombreContainingIgnoreCaseOrNumeroDocumentoStartingWith(q, q, Sort)
    ├── service/package-info.java           @NamedInterface("cliente-service")
    ├── service/ClienteService.java
    └── service/ClienteServiceImpl.java     validarDocumento(): DNI = 8, RUC = 11 -> SolicitudInvalidaException
ventas/venta/dto/VentaPorCliente.java       record (Long, String, long, BigDecimal)
db/05_clientes.sql
```

> `TipoDocumento` aparece en `ClienteRequest` y `ClienteResponse`, que `ventas` usa. Si un estudiante lo deja en `entity/` y `ModularityTests` sigue en verde, también es válido: `ventas` solo lee `id()` y `nombre()`.

**Cambios en `ventas`:**

- `package-info.java`: `allowedDependencies` agrega `"clientes :: cliente-service"` y `"clientes :: cliente-dto"`.
- `Venta`: `@Column(name = "ID_CLIENTE") Long clienteId` y `@Column(name = "NOMBRE_CLIENTE", length = 150) String nombreCliente`.
- `VentaRequest(Long clienteId, @NotEmpty @Valid List<DetalleVentaRequest> detalles)`. `VentaResponse` agrega `clienteId` y `nombreCliente` (MapStruct los copia solo, porque se llaman igual).
- `VentaServiceImpl.crear`: **primera línea** `if (request.clienteId() != null) { ClienteResponse c = clienteService.obtener(id); venta.setClienteId(c.id()); venta.setNombreCliente(c.nombre()); }` y luego el bucle de siempre.
- `VentaRepository.buscar`: agrega `AND (:clienteId IS NULL OR v.clienteId = :clienteId)`.
- `VentaRepository.ventasPorCliente`:

  ```sql
  SELECT new pe.edu.upeu.sales.ventas.venta.dto.VentaPorCliente(
      v.clienteId, COALESCE(v.nombreCliente, 'Cliente varios'), COUNT(v), SUM(v.total))
  FROM Venta v
  WHERE v.estado = :estado
    AND (:desde IS NULL OR v.fecha >= :desde) AND (:hasta IS NULL OR v.fecha < :hasta)
  GROUP BY v.clienteId, v.nombreCliente
  ORDER BY SUM(v.total) DESC
  ```

- `VentaController.porCliente`: `GET /por-cliente`, `desde` y `hasta` opcionales con `@DateTimeFormat(iso = DATE)`. Reusa `validarRango`, `inicioDe` y `finDe`.

**Endpoints finales:**

| Método | Ruta | Éxito | Errores |
|---|---|:---:|---|
| `GET` | `/api/v1/clientes?q=` | 200 | — |
| `GET` | `/api/v1/clientes/{id}` | 200 | 400 (id no numérico), 404 |
| `POST` | `/api/v1/clientes` | 201 | 400 (Bean Validation, DNI/RUC, JSON o enum inválido), 409 (documento) |
| `PUT` | `/api/v1/clientes/{id}` | 200 | 400, 404, 409 |
| `DELETE` | `/api/v1/clientes/{id}` | 204 | 404, 409 (FK) |
| `GET` | `/api/v1/ventas?clienteId=&estado=&desde=&hasta=` | 200 | 400 |
| `GET` | `/api/v1/ventas/por-cliente?desde=&hasta=` | 200 | 400 |
| `POST` | `/api/v1/ventas` (`clienteId` opcional) | 201 | 400, 404 (producto o cliente), 409 |

**Secuencia de la venta con cliente:**

```mermaid
sequenceDiagram
    autonumber
    actor C as Cliente HTTP
    participant VS as VentaServiceImpl
    participant CS as ClienteService
    participant PS as ProductoService
    participant DB as Oracle
    C->>VS: crear({"clienteId":99,"detalles":[...]})
    Note over VS,DB: @Transactional: BEGIN
    alt clienteId presente
        VS->>CS: obtener(99)
        CS-->>VS: ResourceNotFoundException
        Note over VS,DB: ROLLBACK (no se tocó ningún stock)
        VS-->>C: 404 "Cliente no encontrado: 99"
    end
    loop cada línea
        VS->>PS: obtener y descontarStock
    end
    VS->>DB: INSERT VENTAS (ID_CLIENTE, NOMBRE_CLIENTE) + DETALLE_VENTAS
    Note over VS,DB: COMMIT
    VS-->>C: 201 con clienteId y nombreCliente
```

**Pruebas de referencia** (además de las 65 existentes):

- `ClienteControllerTest` (8): listar, listar con `q`, obtener 404, crear 201, crear 400 con `errores.nombre` y `errores.email`, crear 400 DNI/RUC, crear 409, eliminar 204.
- `ClienteServiceImplTest` (3, con Mockito): DNI de 11 dígitos lanza `SolicitudInvalidaException`; documento repetido lanza `ConflictException` y no llama a `save`; actualizar con su propio documento no da 409.
- `VentaServiceImplTest` (+2): cliente inexistente lanza 404 con `verify(productoService, never()).descontarStock(any(), any())` y `verify(ventaRepository, never()).save(any())`; venta con cliente copia `clienteId` y `nombreCliente`.
- `VentaConsultaControllerTest` (+2): `por-cliente` 200 y rango al revés 400. Opcional: un caso en `VentaRepositoryReporteTest` que compruebe la agrupación de "Cliente varios" y la exclusión de las anuladas.
- `ModularityTests` en verde, ahora con 5 módulos: `catalogo`, `clientes`, `exception`, `filter`, `ventas`.

**Señales de alerta al corregir:** `@ManyToOne Cliente` dentro de `Venta` (rompe la frontera o exige exponer la entidad), `ClienteRepository` inyectado en `VentaServiceImpl`, el reporte calculado con `findAll()` y `stream()`, validar el cliente después del bucle de stock y mensajes `ORA-` en las respuestas.

</details>

## 🏁 Cierre

**Ya sé hacer…**

- [ ] Agregar un módulo nuevo a un backend existente sin romper lo anterior.
- [ ] Mapear una relación opcional entre tablas respetando las fronteras de los módulos.
- [ ] Responder 400, 404 y 409 con un formato uniforme y mensajes que el usuario entiende.
- [ ] Ordenar las validaciones dentro de una transacción para no hacer trabajo inútil.
- [ ] Escribir un reporte agrupado que calcula Oracle y no Java.
- [ ] Demostrar con pruebas automáticas y evidencias que mi backend cumple el contrato.

**Entrega final:**

```bash
git add sales-backend
git commit -m "R10: pruebas, colección y evidencias de la evaluación U1"
git push -u origin evaluacion-u1-<tu-codigo>
```

**La próxima semana** empieza la Unidad 2: creas la **SPA en Angular** que consume este mismo backend. El CORS de la semana 5 y los contratos que hoy documentaste son la puerta de entrada del frontend.
