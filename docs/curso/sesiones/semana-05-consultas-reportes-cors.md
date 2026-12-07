# Semana 5 · Consultas, reportes REST y CORS

<!-- gen:encabezado -->
| Unidad | Semana | Fecha | Rama de inicio | Rama de llegada | Tiempo total |
|---|:---:|---|---|---|---|
| 1. Backend REST empresarial | 5 de 16 | 12-04-2027 | [`semana-04`](https://github.com/upeu271/271-LP2-corp-sales/tree/semana-04) | [`semana-05`](https://github.com/upeu271/271-LP2-corp-sales/tree/semana-05) | 4 h (2 h teoría + 2 h práctica) + 1.5 h autónomas |
<!-- /gen:encabezado -->

<!-- gen:meditacion -->
## 🙏 Meditación (3–5 min) · Conocer el estado del rebaño

> **Proverbios 27:23 (RVR1960).** «Sé diligente en conocer el estado de tus ovejas, y mira con cuidado por tus rebaños;»

El pastor sabio no administra a ciegas. Cuenta sus ovejas, sabe cuáles están enfermas, cuáles se alejaron y cuáles necesitan atención. Ese conocimiento no es control frío: es cuidado.

Esta semana construyes consultas y reportes: filtros, totales, agrupaciones. Un reporte bien hecho le permite a quien administra un negocio "conocer el estado de su rebaño": qué se vende, qué falta, dónde hay problemas. Detrás de cada número hay personas: clientes, trabajadores, familias que dependen de ese negocio. Un reporte inexacto lleva a malas decisiones que afectan a gente real.

La Biblia presenta a las personas como mayordomos de lo que Dios les confía. Llevar cuentas claras y mirar con cuidado los datos es parte de esa mayordomía. Y también aplica a ti: ¿conoces el estado de tus propios "rebaños": tu tiempo, tu salud, tus estudios, tus relaciones?

**Para dialogar:** Si tuvieras un "reporte" honesto de cómo usaste tu tiempo la semana pasada, ¿qué decisiones tomarías?

**Para esta semana:** Al probar cada reporte, calcula a mano un resultado y compáralo con lo que devuelve la API.

<sub>Esta meditación forma parte de las [16 meditaciones del curso](../meditaciones.md).</sub>
<!-- /gen:meditacion -->

## 🎯 Meta de hoy

Hasta la semana 4 tu backend aprendió a **guardar** bien: productos, categorías y ventas con su detalle, todo dentro de transacciones. Esta es una semana de **lectura**: vas a **consultar bien** lo que ya se guarda y a **abrir la API** a una aplicación web que vive en otro origen.

Al terminar vas a tener:

- `GET /api/v1/productos` **paginado, ordenado y con búsqueda**: `?page=0&size=5&sort=precio,desc`, `?q=agua`, `?categoriaId=2`. La respuesta es un contrato propio y plano, **`PaginaResponse<T>`**, y no el `Page` de Spring Data (vas a ver el `WARN` que explica por qué).
- `GET /api/v1/productos/stock-bajo?umbral=40` con una consulta **JPQL** escrita a mano (`@Query` + `JOIN FETCH`).
- Ventas filtradas por **rango de fechas** y **estado**, un **reporte** (`/api/v1/ventas/reporte`) con total vendido, cantidad y ticket promedio, y un **ranking** de productos más vendidos (`/api/v1/ventas/top-productos`), calculados por Oracle con `COUNT`, `SUM`, `GROUP BY` y **constructor expressions** (`SELECT new ...VentaAgregado(...)`).
- Parámetros mal enviados que responden **`400` con un mensaje claro**: fecha mal formada, estado desconocido, `desde` posterior a `hasta`, `sort` por un campo que no existe, `limite` fuera de rango.
- **CORS** configurado para el frontend de Angular (`http://localhost:4200`): el *preflight* `OPTIONS` permitido responde `200` con sus cabeceras `Access-Control-*`, y el de un origen extraño responde **`403 Invalid CORS request`**.

Partes de la rama `semana-04` y llegas a la rama `semana-05`.

> [!WARNING]
> **Hoy cambia un contrato.** `GET /api/v1/productos` deja de devolver una lista `[...]` y pasa a devolver una página `{"content":[...],"page":0,...}`. Si algún cliente (tu colección de Postman, un script) leía la lista directamente, hay que actualizarlo. En un sistema en producción esto pediría `/api/v2`; aquí todavía no hay clientes reales y el único consumidor será el Angular de la semana 7.

## 🔥 Reto de arranque

El gerente te escribe: *"¿Cuánto vendimos en noviembre y cuál fue el ticket promedio?"*. Estas son las ventas de noviembre y diciembre que hay en la base (las cargarás hoy con `db/04_ventas_ejemplo.sql`):

```text
ID  FECHA                ESTADO      TOTAL
 1  2026-11-03 09:15     REGISTRADA  22.80
 2  2026-11-10 17:40     REGISTRADA  91.20
 3  2026-11-18 11:05     ANULADA     37.80
 4  2026-11-25 19:30     REGISTRADA  58.80
 5  2026-12-01 08:50     REGISTRADA  42.40
 6  2026-12-05 16:20     REGISTRADA  44.70
```

Piensa en parejas durante 3 minutos:

1. ¿Qué ventas entran en "noviembre"? ¿La **3** debe sumar? Calcula el total y el ticket promedio.
2. Un compañero escribe el filtro como `WHERE FECHA >= '2026-11-01 00:00' AND FECHA <= '2026-11-30 00:00'`. ¿Qué venta de noviembre se le escapa si hubiera una el 30 a las 19:30?
3. ¿Ese cálculo lo debería hacer **Java** (trayendo todas las ventas) u **Oracle** (devolviendo una sola fila)? ¿Qué pasa cuando haya 200 000 ventas?

> [!NOTE]
> En el Bloque E vas a pedir exactamente este reporte y la respuesta real será `"cantidadVentas":3,"totalVendido":172.8,"ticketPromedio":57.60`. La venta anulada **no** cuenta y el día 30 se incluye **completo** gracias a un rango medio abierto (`fecha < 2026-12-01 00:00`).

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

**Nunca devuelvas "todo".** Hoy hay 8 productos; en un minimarket real hay miles. Una lista completa es lenta para Oracle, pesada para la red y para el navegador. **Paginar** es pedir un trozo: la página `page` (empieza en **0**) de tamaño `size`, en un orden `sort`. Spring Data lo resuelve con un solo parámetro, `Pageable`, que Spring MVC arma solo a partir de la URL:

| URL | `Pageable` que llega al controlador |
|---|---|
| `/api/v1/productos` | `page=0, size=10, sort=id` (lo dice `@PageableDefault(size = 10, sort = "id")`) |
| `?page=1&size=5&sort=precio,desc` | página 1 de 5, por precio descendente |
| `?sort=categoria.nombre,asc&sort=precio,desc&size=3` | varios criterios, incluso un atributo de la relación |
| `?size=1000` | `size=50`: lo recorta `spring.data.web.pageable.max-page-size: 50` |

Con un `Pageable`, Spring Data ejecuta **dos** SQL: la página (`order by ... offset ? rows fetch first ? rows only`) y un `select count(...)` para saber el total. Si la página viene **incompleta** (pediste 5 y llegaron 3), ya conoce el total y **se salta el `COUNT`**.

**¿Por qué no devolver el `Page<T>` tal cual?** Porque Spring Data mismo te lo desaconseja. Al devolver un `PageImpl` desde un controlador, en Spring Boot 4 aparece este `WARN` real:

```text
WARN  o.s.d.w.c.SpringDataJackson3Configuration$PageModule$WarningLoggingModifier - Serializing PageImpl instances as-is is not supported, meaning that there is no guarantee about the stability of the resulting JSON structure!
	For a stable JSON structure, please use Spring Data's PagedModel (globally via @EnableSpringDataWebSupport(pageSerializationMode = VIA_DTO))
```

Y el JSON trae ruido interno (`pageable`, `sort{empty,sorted,unsorted}`, `numberOfElements`, `empty`...). Las opciones:

| Opción | JSON | Por qué sí / por qué no |
|---|---|---|
| `Page<T>` directo | plano pero con ruido interno | ❌ Spring Data no garantiza su estructura (el `WARN`) |
| `PagedModel` (`@EnableSpringDataWebSupport(pageSerializationMode = VIA_DTO)`) | `{"content":[...],"page":{"size","number","totalElements","totalPages"}}` | ✅ estable, pero anida los totales y es una configuración global "mágica" |
| **`PaginaResponse<T>` propio** (lo que usamos) | `{"content":[...],"page","size","totalElements","totalPages","first","last"}` | ✅ explícito, plano, aparece tal cual en Swagger y **el contrato lo decide el equipo** |

```java
public record PaginaResponse<T>(List<T> content, int page, int size, long totalElements, int totalPages,
                                boolean first, boolean last) {
    public static <T> PaginaResponse<T> de(Page<T> pagina) {
        return new PaginaResponse<>(pagina.getContent(), pagina.getNumber(), pagina.getSize(),
                pagina.getTotalElements(), pagina.getTotalPages(), pagina.isFirst(), pagina.isLast());
    }
}
```

**Buscar sin escribir SQL.** Un método derivado como `findByNombreContainingIgnoreCase(String nombre, Pageable pageable)` se traduce en `where upper(p1_0.nombre) like upper(?) escape '\'`; Spring Data agrega los `%` por ti. Si `q` viene vacío o con espacios, el servicio lo trata como "sin filtro" (`StringUtils.hasText(q)`).

**JPQL: consultas sobre entidades, no sobre tablas.** Cuando el nombre del método se vuelve ilegible, escribes la consulta con `@Query`. JPQL habla de **clases y atributos** (`Producto p`, `p.stock`, `p.categoria`), y Hibernate la traduce al SQL de Oracle:

```java
@Query("""
        SELECT p FROM Producto p JOIN FETCH p.categoria
        WHERE p.stock <= :umbral
        ORDER BY p.stock ASC, p.nombre ASC
        """)
List<Producto> buscarStockBajo(@Param("umbral") int umbral);
```

`JOIN FETCH` cumple el papel del `@EntityGraph`: trae la categoría en el mismo `SELECT` (sin N+1).

**Filtros opcionales y rangos de fechas.** `(:estado IS NULL OR v.estado = :estado)` hace que un parámetro `null` **no filtre**. Las fechas se reciben como días (`LocalDate`, `yyyy-MM-dd`) y el servicio las convierte en un rango **medio abierto** `[desde 00:00, hasta + 1 día 00:00)`: así entra todo el último día, hasta las 23:59:59.

**Reportes: que Oracle haga la cuenta.** Para un reporte no necesitas las entidades completas, solo unos números. Una **constructor expression** le pide a Hibernate que construya un DTO con el resultado de la consulta:

```java
@Query("""
        SELECT new pe.edu.upeu.sales.ventas.venta.dto.VentaAgregado(COUNT(v), COALESCE(SUM(v.total), 0))
        FROM Venta v
        WHERE v.estado = :estado AND v.fecha >= :desde AND v.fecha < :hasta
        """)
VentaAgregado agregar(@Param("estado") EstadoVenta estado,
                      @Param("desde") LocalDateTime desde,
                      @Param("hasta") LocalDateTime hasta);
```

Oracle devuelve **una sola fila** (`select count(v1_0.id), coalesce(sum(v1_0.total), 0) from ventas v1_0 where ...`) y Hibernate llama a `new VentaAgregado(long, BigDecimal)`. Reglas que hay que respetar:

| En la consulta | Tipo Java que llega | Consecuencia |
|---|---|---|
| `COUNT(...)` | `Long` | el constructor recibe `long`, **no** `int` |
| `SUM` de un `Integer` (`d.cantidad`) | `Long` | `ProductoVendido.cantidadVendida` es `Long` |
| `SUM` de un `BigDecimal` (`v.total`) | `BigDecimal` | `COALESCE(..., 0)` evita `null` si no hay filas |
| `SIZE(v.detalles)` | `Integer` | Hibernate lo traduce a una subconsulta `count(*)` |
| `new ...` | nombre **completo** de la clase | con paquete; si no coincide un constructor, la app **no arranca** |

Con `GROUP BY` obtienes **una fila por grupo**: el ranking agrupa las líneas por producto y suma unidades y montos. Para "los 5 primeros" se pasa `PageRequest.of(0, limite)`: como el método devuelve `List` (no `Page`), solo se aplica `fetch first ? rows only`, sin `COUNT`.

**Parámetros inválidos = `400`, siempre con el mismo formato.** El manejador global gana cuatro handlers nuevos y mejora uno:

| Situación | Excepción | Mensaje real |
|---|---|---|
| Falta un parámetro obligatorio | `MissingServletRequestParameterException` | `Falta el parámetro obligatorio 'hasta'` |
| `@Min`, `@Max`, `@PositiveOrZero` sobre un parámetro | `HandlerMethodValidationException` | `Error de validación en los parámetros` + `errores` |
| `desde` posterior a `hasta` (regla del servicio) | `SolicitudInvalidaException` (nueva) | `La fecha 'desde' (...) no puede ser posterior a la fecha 'hasta' (...)` |
| `sort` por un campo que no existe | `PropertyReferenceException` | `No se puede ordenar ni filtrar por 'precioo'` |
| Fecha o enum mal escritos | `MethodArgumentTypeMismatchException` | `... (formato esperado: yyyy-MM-dd)` / `... (valores permitidos: [REGISTRADA, ANULADA])` |

```mermaid
flowchart LR
    R["GET con parámetros"] --> CV{"¿Se pudo convertir<br/>cada parámetro?"}
    CV -->|"no: fecha, enum, número"| E1["MethodArgumentTypeMismatchException"]
    CV -->|"falta uno obligatorio"| E2["MissingServletRequestParameterException"]
    CV -->|"sí"| VA{"¿Cumple @Min, @Max,<br/>@PositiveOrZero?"}
    VA -->|"no"| E3["HandlerMethodValidationException"]
    VA -->|"sí"| SV["Servicio"]
    SV -->|"desde posterior a hasta"| E4["SolicitudInvalidaException"]
    SV -->|"sort desconocido"| E5["PropertyReferenceException"]
    SV -->|"todo bien"| OK["200 OK"]
    E1 & E2 & E3 & E4 & E5 --> GH["GlobalExceptionHandler<br/>400 + mensaje claro"]
```

**CORS: el navegador protege al usuario.** Un **origen** es *esquema + host + puerto*: `http://localhost:4200` (Angular) y `http://localhost:8080` (tu API) son **orígenes distintos**. Por la *política del mismo origen*, el navegador no deja que el JavaScript de una página lea respuestas de otro origen, salvo que ese otro origen lo autorice con cabeceras `Access-Control-*`. Eso es **CORS** (*Cross-Origin Resource Sharing*).

- Para un `POST` con `Content-Type: application/json` (o un `PUT`, `DELETE`...), el navegador primero envía un **preflight**: un `OPTIONS` con `Origin`, `Access-Control-Request-Method` y `Access-Control-Request-Headers`. Solo si la respuesta lo autoriza, envía la petición real.
- Spring MVC responde el preflight **sin llegar a tu controlador**. Si el origen o el método no están permitidos, responde **`403`** con el cuerpo de texto `Invalid CORS request` (lo escribe `DefaultCorsProcessor`; no pasa por `GlobalExceptionHandler`).
- **CORS no es seguridad del servidor.** `curl`, Postman u otro backend no envían `Origin` y CORS **no aplica**. CORS evita que una página maliciosa use el navegador de tu usuario contra tu API. La autenticación (JWT) llega en la semana 10.

```java
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    @Value("${sales.cors.allowed-origins:http://localhost:4200}")
    private String[] allowedOrigins;

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins(allowedOrigins)
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE")
                .allowedHeaders("*")
                .exposedHeaders("X-Trace-ID")
                .maxAge(3600);
    }
}
```

Así queda el código que construyes hoy:

```mermaid
classDiagram
    direction LR
    class PaginaResponse~T~ {
        <<record>>
        +List~T~ content
        +int page
        +int size
        +long totalElements
        +int totalPages
        +boolean first
        +boolean last
        +de(Page~T~ pagina)$ PaginaResponse~T~
    }
    class ProductoController {
        <<RestController>>
        +listar(String q, Long categoriaId, Pageable pageable) PaginaResponse~ProductoResponse~
        +stockBajo(int umbral) List~ProductoResponse~
    }
    class ProductoService {
        <<interface>>
        +buscar(String q, Long categoriaId, Pageable pageable) PaginaResponse~ProductoResponse~
        +listarStockBajo(int umbral) List~ProductoResponse~
    }
    class ProductoRepository {
        <<interface>>
        +findAll(Pageable pageable) Page~Producto~
        +findByCategoriaId(Long categoriaId, Pageable pageable) Page~Producto~
        +findByNombreContainingIgnoreCase(String nombre, Pageable pageable) Page~Producto~
        +findByCategoriaIdAndNombreContainingIgnoreCase(Long categoriaId, String nombre, Pageable pageable) Page~Producto~
        +buscarStockBajo(int umbral) List~Producto~
    }
    class VentaController {
        <<RestController>>
        +listar(EstadoVenta estado, LocalDate desde, LocalDate hasta) List~VentaResponse~
        +reporte(LocalDate desde, LocalDate hasta) VentaReporte
        +topProductos(LocalDate desde, LocalDate hasta, int limite) List~ProductoVendido~
    }
    class VentaService {
        <<interface>>
        +buscar(EstadoVenta estado, LocalDate desde, LocalDate hasta) List~VentaResponse~
        +reporte(LocalDate desde, LocalDate hasta) VentaReporte
        +topProductos(LocalDate desde, LocalDate hasta, int limite) List~ProductoVendido~
    }
    class VentaServiceImpl {
        <<Service>>
        -validarRango(LocalDate desde, LocalDate hasta)$ void
        -inicioDe(LocalDate desde)$ LocalDateTime
        -finDe(LocalDate hasta)$ LocalDateTime
    }
    class VentaRepository {
        <<interface>>
        +buscar(EstadoVenta estado, LocalDateTime desde, LocalDateTime hasta, Sort sort) List~Venta~
        +agregar(EstadoVenta estado, LocalDateTime desde, LocalDateTime hasta) VentaAgregado
        +resumir(EstadoVenta estado, LocalDateTime desde, LocalDateTime hasta) List~VentaResumen~
        +topProductos(EstadoVenta estado, LocalDateTime desde, LocalDateTime hasta, Pageable limite) List~ProductoVendido~
    }
    class VentaReporte {
        <<record>>
        +LocalDate desde
        +LocalDate hasta
        +VentaAgregado agregado
        +List~VentaResumen~ ventas
    }
    class VentaAgregado {
        <<record>>
        +long cantidadVentas
        +BigDecimal totalVendido
        +BigDecimal ticketPromedio
        +VentaAgregado(long cantidadVentas, BigDecimal totalVendido)
    }
    class VentaResumen {
        <<record>>
        +Long id
        +LocalDateTime fecha
        +EstadoVenta estado
        +BigDecimal total
        +int cantidadDetalles
    }
    class ProductoVendido {
        <<record>>
        +Long productoId
        +String nombreProducto
        +Long cantidadVendida
        +BigDecimal totalVendido
    }
    class EstadoVenta {
        <<enumeration>>
        REGISTRADA
        ANULADA
    }
    class Venta {
        <<Entity>>
    }
    class DetalleVenta {
        <<Entity>>
    }
    class CorsConfig {
        <<Configuration>>
        -String[] allowedOrigins
        +addCorsMappings(CorsRegistry registry) void
    }
    class WebMvcConfigurer {
        <<interface>>
    }
    class SolicitudInvalidaException
    class RuntimeException

    ProductoController --> ProductoService
    ProductoService --> ProductoRepository : implementado por ProductoServiceImpl
    ProductoController ..> PaginaResponse : devuelve la página de ProductoResponse
    VentaController --> VentaService
    VentaService <|.. VentaServiceImpl
    VentaServiceImpl --> VentaRepository
    VentaReporte "1" *-- "1" VentaAgregado
    VentaReporte "1" *-- "0..*" VentaResumen
    VentaResumen --> EstadoVenta
    VentaRepository ..> VentaAgregado : SELECT new, COUNT y SUM
    VentaRepository ..> VentaResumen : SELECT new, SIZE
    VentaRepository ..> ProductoVendido : SELECT new, GROUP BY
    VentaAgregado ..> Venta : se calcula desde
    VentaResumen ..> Venta : se calcula desde
    ProductoVendido ..> DetalleVenta : se calcula desde
    VentaServiceImpl ..> SolicitudInvalidaException : lanza si desde es posterior a hasta
    SolicitudInvalidaException --|> RuntimeException
    CorsConfig ..|> WebMvcConfigurer
    note for CorsConfig "addMapping /api/** con origen http://localhost:4200"
    note for VentaAgregado "ticketPromedio = total / cantidad, 2 decimales HALF_UP, 0 si no hay ventas"
```

Este es el viaje del reporte de noviembre, con sus tres formas de fallar:

```mermaid
sequenceDiagram
    autonumber
    actor C as Cliente
    participant VC as VentaController
    participant VS as VentaServiceImpl
    participant VR as VentaRepository
    participant DB as Oracle
    participant GH as GlobalExceptionHandler

    C->>VC: GET /api/v1/ventas/reporte?desde=2026-11-01&hasta=2026-11-30
    alt falta desde o hasta
        VC--xGH: MissingServletRequestParameterException
        GH-->>C: 400 "Falta el parámetro obligatorio 'hasta'"
    else fecha mal formada (2026-13-45)
        VC--xGH: MethodArgumentTypeMismatchException
        GH-->>C: 400 "... (formato esperado: yyyy-MM-dd)"
    else parámetros convertidos a LocalDate
        VC->>VS: reporte(desde, hasta)
        Note over VS: @Transactional(readOnly = true)
        alt desde posterior a hasta
            VS--xGH: SolicitudInvalidaException
            GH-->>C: 400 "La fecha 'desde' (...) no puede ser posterior a la fecha 'hasta' (...)"
        else rango válido
            Note over VS: inicio = 2026-11-01T00:00, fin = 2026-12-01T00:00 (exclusivo)
            VS->>VR: agregar(REGISTRADA, inicio, fin)
            VR->>DB: select count(v1_0.id), coalesce(sum(v1_0.total), 0) from ventas ...
            DB-->>VR: 1 fila: 3, 172.8
            VR-->>VS: new VentaAgregado(3, 172.8) con ticketPromedio 57.60
            VS->>VR: resumir(REGISTRADA, inicio, fin)
            VR->>DB: select id, fecha, estado, total, (select count(*) from detalle_ventas ...) order by fecha desc
            DB-->>VR: ventas 4, 2 y 1
            VR-->>VS: List de VentaResumen
            VS-->>VC: new VentaReporte(desde, hasta, agregado, ventas)
            VC-->>C: 200 OK con el reporte en JSON
        end
    end
```

Y este es el diálogo entre el navegador y tu API cuando Angular quiere registrar una venta:

```mermaid
sequenceDiagram
    autonumber
    participant N as Navegador (página en localhost:4200)
    participant F as CorrelationIdFilter
    participant MVC as Spring MVC (CORS de /api/**)
    participant VC as VentaController

    N->>F: OPTIONS /api/v1/ventas con Origin http://localhost:4200, Access-Control-Request-Method POST, Access-Control-Request-Headers content-type
    F->>MVC: agrega X-Trace-ID y sigue
    alt origen y método permitidos por CorsConfig
        MVC-->>N: 200 sin cuerpo, Access-Control-Allow-Origin http://localhost:4200, Allow-Methods GET,POST,PUT,PATCH,DELETE, Max-Age 3600
        Note over N,MVC: el preflight nunca llega al controlador
        N->>F: POST /api/v1/ventas real, con Origin
        F->>VC: crear(request)
        VC-->>N: 201 Created + Access-Control-Allow-Origin + Access-Control-Expose-Headers X-Trace-ID
        Note over N: el JavaScript puede leer la respuesta
    else origen no permitido (http://sitio-malicioso.com) o método TRACE
        MVC-->>N: 403 "Invalid CORS request", sin Access-Control-Allow-Origin
        Note over N: el navegador NO envía el POST y muestra el error de CORS en la consola
    end
```

<!-- gen:enlaces -->
> [!TIP]
> **Explicación interactiva de la semana 5:** [ábrela en GitHub Pages](https://upeu271.github.io/271-LP2-corp-sales/interactivo/semana-05/)
> o, si clonaste el repositorio, con doble clic en [`docs/interactivo/semana-05/index.html`](../../interactivo/semana-05/index.html).
<!-- /gen:enlaces -->

## 🛠️ Práctica guiada

> [!IMPORTANT]
> Partes de tu rama de la semana 4 (o de `origin/semana-04`) con Oracle encendido y **healthy**, y con `./mvnw clean verify` en verde (**38 pruebas**). Al final de hoy serán **65**. Todos los `curl` usan el puerto **8080**; si lo tienes ocupado, mira [¿Te atascaste?](#-te-atascaste).

Archivos que vas a crear o tocar (bajo `sales-backend/`):

```text
db/04_ventas_ejemplo.sql                                     ← nuevo
src/main/resources/application.yml                           ← paginación, CORS, umbral
src/main/java/pe/edu/upeu/sales/
├── CorsConfig.java                                          ← nuevo
├── exception/{SolicitudInvalidaException, GlobalExceptionHandler}.java
├── catalogo/producto/
│   ├── dto/PaginaResponse.java                              ← nuevo
│   └── {controller,repository,service}/...                  ← paginación, búsqueda, stock bajo
└── ventas/venta/
    ├── dto/{VentaAgregado,VentaResumen,VentaReporte,ProductoVendido}.java   ← nuevos
    ├── entity/Venta.java                                    ← @OrderBy("id")
    └── {controller,repository,service}/...                  ← filtros, reporte, top
```

### Bloque A · Datos para consultar

Para que un reporte diga algo necesitas ventas con fechas distintas. El script nuevo carga **6 ventas** de noviembre y diciembre de 2026 (la **3** está `ANULADA`) con **15 detalles**.

- [ ] **A1.** Crea `db/04_ventas_ejemplo.sql`. Copia el archivo completo de la [rama `semana-05`](https://github.com/upeu271/271-LP2-corp-sales/blob/semana-05/sales-backend/db/04_ventas_ejemplo.sql). Su estructura:

  ```sql
  ALTER SESSION SET CONTAINER = FREEPDB1;

  -- Venta 1 · 03/11: agua x6 (9.00) + gaseosa x2 (13.80) = 22.80
  INSERT INTO SALES_APP.VENTAS (ID, FECHA, ESTADO, TOTAL) VALUES (1, TIMESTAMP '2026-11-03 09:15:00', 'REGISTRADA', 22.80);
  INSERT INTO SALES_APP.DETALLE_VENTAS (ID_VENTA, ID_PRODUCTO, NOMBRE_PRODUCTO, CANTIDAD, PRECIO_UNITARIO, SUBTOTAL) VALUES (1, 1, 'Agua mineral 625 ml', 6, 1.50, 9.00);
  -- ... ventas 2 a 6 ...

  -- La próxima venta de la API será la 7 (START WITH LIMIT VALUE = máximo ID actual + 1).
  ALTER TABLE SALES_APP.VENTAS MODIFY ID GENERATED BY DEFAULT AS IDENTITY (START WITH LIMIT VALUE);

  COMMIT;
  ```

  Las ventas llevan **ID explícito** (la columna es `GENERATED BY DEFAULT`, así que lo permite) y la última línea ajusta la identidad para que la API siga desde el 7. El stock de `PRODUCTOS` no se toca: el de los scripts 01/02 se interpreta como el stock **después** de estas ventas.

- [ ] **A2.** Aplica el script. Elige **una** opción:

  ```bash
  # Opción 1: base limpia (borra los datos de DEV y ejecuta 01..04)
  docker compose -f compose-dev.yml down -v && docker compose -f compose-dev.yml up -d

  # Opción 2: conservar el volumen y ejecutar solo el script nuevo
  docker exec -i sales-oracle sqlplus -s / as sysdba < db/04_ventas_ejemplo.sql
  ```

  > Con la opción 2, si ya registraste ventas en la semana 4, los IDs 1–6 del script chocarían con las tuyas (clave primaria repetida). En ese caso usa la opción 1.

- [ ] **A3.** Agrega a `src/main/resources/application.yml` (lo común a todos los ambientes):

  ```yaml
  spring:
    data:
      web:
        pageable:
          # Nadie puede pedir ?size=100000: el tamaño de página se recorta a 50.
          max-page-size: 50

  # Propiedades propias del sistema de ventas
  sales:
    cors:
      # Orígenes (frontend) que pueden llamar a /api/**. Separados por comas.
      allowed-origins: http://localhost:4200
    inventario:
      # Umbral por defecto de GET /api/v1/productos/stock-bajo (se puede cambiar con ?umbral=).
      umbral-stock-bajo: 10
  ```

> [!TIP]
> **Punto de control A.** `docker inspect -f '{{.State.Health.Status}}' sales-oracle` dice `healthy` y, en `sqlplus`, `SELECT COUNT(*) FROM VENTAS;` devuelve **6** y `SELECT COUNT(*) FROM DETALLE_VENTAS;` devuelve **15**.

### Bloque B · Productos paginados y con búsqueda

- [ ] **B1. El contrato de la página.** Crea `catalogo/producto/dto/PaginaResponse.java` con el `record` de la teoría. Vive en `producto/dto`, que ya es la `@NamedInterface("producto-dto")` desde la semana 4: si mañana `ventas` lo quiere usar, ya puede.

- [ ] **B2. Repositorio.** En `ProductoRepository` agrega las versiones con `Pageable`. Todas llevan `@EntityGraph` para traer la categoría en el mismo `SELECT`:

  ```java
  @Override
  @EntityGraph(attributePaths = "categoria")
  Page<Producto> findAll(Pageable pageable);

  @EntityGraph(attributePaths = "categoria")
  Page<Producto> findByCategoriaId(Long categoriaId, Pageable pageable);

  /** Búsqueda por nombre: ... WHERE UPPER(NOMBRE) LIKE UPPER('%' || ? || '%'). */
  @EntityGraph(attributePaths = "categoria")
  Page<Producto> findByNombreContainingIgnoreCase(String nombre, Pageable pageable);

  @EntityGraph(attributePaths = "categoria")
  Page<Producto> findByCategoriaIdAndNombreContainingIgnoreCase(Long categoriaId, String nombre,
                                                                Pageable pageable);
  ```

  Conserva `findAll(Sort)` y `findByCategoriaId(Long, Sort)`: los siguen usando `listar()` y `/categorias/{id}/productos`.

- [ ] **B3. Servicio.** Agrega a `ProductoService` el método `PaginaResponse<ProductoResponse> buscar(String q, Long categoriaId, Pageable pageable)` y en `ProductoServiceImpl`:

  ```java
  @Override
  @Transactional(readOnly = true)
  public PaginaResponse<ProductoResponse> buscar(String q, Long categoriaId, Pageable pageable) {
      boolean conTexto = StringUtils.hasText(q);   // q=null, q="" y q="   " significan "sin filtro"
      Page<Producto> pagina;
      if (categoriaId != null) {
          buscarCategoriaOFallar(categoriaId);
          pagina = conTexto
                  ? productoRepository.findByCategoriaIdAndNombreContainingIgnoreCase(categoriaId, q.trim(), pageable)
                  : productoRepository.findByCategoriaId(categoriaId, pageable);
      } else {
          pagina = conTexto
                  ? productoRepository.findByNombreContainingIgnoreCase(q.trim(), pageable)
                  : productoRepository.findAll(pageable);
      }
      // Page.map convierte cada entidad a DTO y conserva número de página, totales, etc.
      return PaginaResponse.de(pagina.map(productoMapper::toResponse));
  }
  ```

  `StringUtils` es `org.springframework.util.StringUtils`.

- [ ] **B4. Controlador.** Reemplaza el `listar` de `ProductoController`:

  ```java
  @Operation(summary = "Consulta paginada de productos, con búsqueda por nombre y filtro por categoría")
  @GetMapping
  public ResponseEntity<PaginaResponse<ProductoResponse>> listar(
          @Parameter(description = "Texto a buscar en el nombre (sin distinguir mayúsculas)")
          @RequestParam(required = false) String q,
          @Parameter(description = "Id de la categoría para filtrar (opcional)")
          @RequestParam(required = false) Long categoriaId,
          @ParameterObject @PageableDefault(size = 10, sort = "id") Pageable pageable) {
      return ResponseEntity.ok(productoService.buscar(q, categoriaId, pageable));
  }
  ```

  `@ParameterObject` (de `org.springdoc.core.annotations`) hace que Swagger muestre `page`, `size` y `sort` como tres parámetros sueltos en lugar de un objeto. `@PageableDefault` es de `org.springframework.data.web`.

- [ ] **B5.** Arranca la app (`./mvnw spring-boot:run`) y pide la primera página de 5, del más caro al más barato:

  ```bash
  curl -s -w '\nHTTP %{http_code}\n' 'http://localhost:8080/api/v1/productos?page=0&size=5&sort=precio,desc'
  ```

  ```text
  {"content":[{"id":3,"nombre":"Arroz extra 5 kg","precio":22.5,"stock":40,"categoria":{"id":2,"nombre":"Abarrotes"}},{"id":5,"nombre":"Detergente 2 kg","precio":18.9,"stock":25,"categoria":{"id":3,"nombre":"Limpieza"}},{"id":4,"nombre":"Aceite vegetal 1 L","precio":9.8,"stock":35,"categoria":{"id":2,"nombre":"Abarrotes"}},{"id":2,"nombre":"Gaseosa 1.5 L","precio":6.9,"stock":60,"categoria":{"id":1,"nombre":"Bebidas"}},{"id":6,"nombre":"Jugo de naranja 1 L","precio":5.4,"stock":45,"categoria":{"id":1,"nombre":"Bebidas"}}],"page":0,"size":5,"totalElements":8,"totalPages":2,"first":true,"last":false}
  HTTP 200
  ```

  En la consola (`show-sql`) aparecen **dos** consultas: la página y el conteo.

  ```text
  select p1_0.id, ..., c1_0.nombre, ... from productos p1_0 join categorias c1_0 on c1_0.id=p1_0.id_categoria
  order by p1_0.precio desc offset ? rows fetch first ? rows only
  select count(p1_0.id) from productos p1_0
  ```

  En la página 0 Hibernate omite el `offset` (`fetch first ? rows only`).

- [ ] **B6.** La segunda página trae los 3 que faltan y `"last":true`. Fíjate en la consola: **no** hay `select count`, porque la página vino incompleta y Spring Data ya sabe que el total es 5 + 3 = 8.

  ```text
  $ curl -s -w '\nHTTP %{http_code}\n' 'http://localhost:8080/api/v1/productos?page=1&size=5&sort=precio,desc'
  {"content":[{"id":7,"nombre":"Azúcar rubia 1 kg","precio":4.2,"stock":80,"categoria":{"id":2,"nombre":"Abarrotes"}},{"id":8,"nombre":"Lejía 1 L","precio":3.5,"stock":50,"categoria":{"id":3,"nombre":"Limpieza"}},{"id":1,"nombre":"Agua mineral 625 ml","precio":1.5,"stock":120,"categoria":{"id":1,"nombre":"Bebidas"}}],"page":1,"size":5,"totalElements":8,"totalPages":2,"first":false,"last":true}
  HTTP 200
  ```

- [ ] **B7.** Prueba la búsqueda, la combinación con categoría y los límites:

  ```text
  $ curl -s -w '\nHTTP %{http_code}\n' 'http://localhost:8080/api/v1/productos?q=AGUA'
  {"content":[{"id":1,"nombre":"Agua mineral 625 ml","precio":1.5,"stock":120,"categoria":{"id":1,"nombre":"Bebidas"}}],"page":0,"size":10,"totalElements":1,"totalPages":1,"first":true,"last":true}
  HTTP 200

  $ curl -s -w '\nHTTP %{http_code}\n' 'http://localhost:8080/api/v1/productos?q=a&categoriaId=2&sort=nombre'
  {"content":[{"id":4,"nombre":"Aceite vegetal 1 L","precio":9.8,"stock":35,"categoria":{"id":2,"nombre":"Abarrotes"}},{"id":3,"nombre":"Arroz extra 5 kg","precio":22.5,"stock":40,"categoria":{"id":2,"nombre":"Abarrotes"}},{"id":7,"nombre":"Azúcar rubia 1 kg","precio":4.2,"stock":80,"categoria":{"id":2,"nombre":"Abarrotes"}}],"page":0,"size":10,"totalElements":3,"totalPages":1,"first":true,"last":true}
  HTTP 200

  $ curl -s -w '\nHTTP %{http_code}\n' 'http://localhost:8080/api/v1/productos?q=xyz'
  {"content":[],"page":0,"size":10,"totalElements":0,"totalPages":0,"first":true,"last":true}
  HTTP 200

  $ curl -s -w '\nHTTP %{http_code}\n' 'http://localhost:8080/api/v1/productos?categoriaId=99'
  {"timestamp":"2026-12-07T21:54:14.570304Z","status":404,"error":"Not Found","message":"Categoría no encontrada: 99","path":"/api/v1/productos"}
  HTTP 404
  ```

  Con `?size=1000` la respuesta dice `"size":50`: el máximo de `application.yml` manda. Y con `?sort=categoria.nombre,asc&sort=precio,desc&size=3` obtienes los tres abarrotes del más caro al más barato (arroz, aceite, azúcar): se puede ordenar por un atributo de la relación y por varios campos.

> [!TIP]
> **Punto de control B.** `q=AGUA` encuentra "Agua mineral 625 ml" (la búsqueda ignora mayúsculas: `where upper(p1_0.nombre) like upper(?) escape '\'`), `q=xyz` responde `200` con `content` vacío (una búsqueda sin resultados **no** es un 404) y `?size=1000` devuelve `"size":50`.

### Bloque C · Stock bajo con JPQL

- [ ] **C1.** Agrega a `ProductoRepository` la consulta `buscarStockBajo` de la teoría (`@Query` con `JOIN FETCH`) y a `ProductoService`/`ProductoServiceImpl`:

  ```java
  @Override
  @Transactional(readOnly = true)
  public List<ProductoResponse> listarStockBajo(int umbral) {
      return productoRepository.buscarStockBajo(umbral).stream().map(productoMapper::toResponse).toList();
  }
  ```

- [ ] **C2.** En `ProductoController`, **antes** de `@GetMapping("/{id}")`:

  ```java
  @Operation(summary = "Lista los productos con stock bajo (stock <= umbral), del más urgente al menos urgente")
  @GetMapping("/stock-bajo")
  public ResponseEntity<List<ProductoResponse>> stockBajo(
          @Parameter(description = "Stock máximo para considerarlo bajo")
          @RequestParam(defaultValue = "${sales.inventario.umbral-stock-bajo:10}")
          @PositiveOrZero(message = "El umbral no puede ser negativo") int umbral) {
      return ResponseEntity.ok(productoService.listarStockBajo(umbral));
  }
  ```

  El umbral se configura en **dos niveles**: el valor por defecto sale de `application.yml` (`${...}` dentro de `defaultValue`) y cada petición puede cambiarlo con `?umbral=`. `@PositiveOrZero` va **directamente sobre el parámetro**: desde Spring 6.1 eso basta para validarlo, sin `@Validated` en la clase.

- [ ] **C3.** Pruébalo:

  ```text
  $ curl -s -w '\nHTTP %{http_code}\n' 'http://localhost:8080/api/v1/productos/stock-bajo'
  []
  HTTP 200

  $ curl -s -w '\nHTTP %{http_code}\n' 'http://localhost:8080/api/v1/productos/stock-bajo?umbral=40'
  [{"id":5,"nombre":"Detergente 2 kg","precio":18.9,"stock":25,"categoria":{"id":3,"nombre":"Limpieza"}},{"id":4,"nombre":"Aceite vegetal 1 L","precio":9.8,"stock":35,"categoria":{"id":2,"nombre":"Abarrotes"}},{"id":3,"nombre":"Arroz extra 5 kg","precio":22.5,"stock":40,"categoria":{"id":2,"nombre":"Abarrotes"}}]
  HTTP 200
  ```

  Con el umbral por defecto (10) no hay nada que reponer: el producto con menos stock es el detergente, con 25.

> [!NOTE]
> `umbral=-5` y `umbral=diez` todavía responden algo feo. Los vas a arreglar en el Bloque F.

> [!TIP]
> **Punto de control C.** `?umbral=40` devuelve detergente (25), aceite (35) y arroz (40), en ese orden (`ORDER BY p.stock ASC, p.nombre ASC`), y el 40 **entra** porque la condición es `<=`.

### Bloque D · Ventas filtradas por fecha y estado

- [ ] **D1. Repositorio.** En `VentaRepository`, una sola consulta con filtros **opcionales**:

  ```java
  @EntityGraph(attributePaths = "detalles")
  @Query("""
          SELECT v FROM Venta v
          WHERE (:estado IS NULL OR v.estado = :estado)
            AND (:desde IS NULL OR v.fecha >= :desde)
            AND (:hasta IS NULL OR v.fecha < :hasta)
          """)
  List<Venta> buscar(@Param("estado") EstadoVenta estado,
                     @Param("desde") LocalDateTime desde,
                     @Param("hasta") LocalDateTime hasta,
                     Sort sort);
  ```

  Aquí **no** se pagina a propósito: con `@EntityGraph` sobre una **colección** (`detalles`) más un `Pageable`, Hibernate no puede paginar en SQL y lo hace en memoria (ver [¿Te atascaste?](#-te-atascaste)). Productos sí se pagina porque su `categoria` es `@ManyToOne`.

- [ ] **D2. Servicio.** En `VentaServiceImpl`, reemplaza `listar()` por `buscar(...)` y agrega tres ayudantes privados:

  ```java
  /** La más reciente primero; a igual fecha, la de id mayor. */
  private static final Sort RECIENTES_PRIMERO = Sort.by(Sort.Direction.DESC, "fecha", "id");

  @Override
  @Transactional(readOnly = true)
  public List<VentaResponse> buscar(EstadoVenta estado, LocalDate desde, LocalDate hasta) {
      validarRango(desde, hasta);
      return ventaRepository.buscar(estado, inicioDe(desde), finDe(hasta), RECIENTES_PRIMERO)
              .stream().map(ventaMapper::toResponse).toList();
  }

  /** Regla de negocio: un rango al revés no es un rango vacío, es un error del cliente (400). */
  private static void validarRango(LocalDate desde, LocalDate hasta) {
      if (desde != null && hasta != null && desde.isAfter(hasta)) {
          throw new SolicitudInvalidaException("La fecha 'desde' (" + desde
                  + ") no puede ser posterior a la fecha 'hasta' (" + hasta + ")");
      }
  }

  /** 2026-11-01 -> 2026-11-01T00:00 (inclusive). */
  private static LocalDateTime inicioDe(LocalDate desde) {
      return desde == null ? null : desde.atStartOfDay();
  }

  /** 2026-11-30 -> 2026-12-01T00:00 (exclusivo): así entra todo el día 30, hasta las 23:59:59.999. */
  private static LocalDateTime finDe(LocalDate hasta) {
      return hasta == null ? null : hasta.plusDays(1).atStartOfDay();
  }
  ```

  Crea también `exception/SolicitudInvalidaException.java` (`extends RuntimeException`, constructor con el mensaje). La regla `desde > hasta` vive en el **servicio** porque es una regla de negocio y la reutilizan los tres endpoints de ventas.

- [ ] **D3. Entidad.** En `Venta.detalles` agrega `@OrderBy("id")` (de `jakarta.persistence`):

  ```java
  @OneToMany(mappedBy = "venta", cascade = CascadeType.ALL, orphanRemoval = true)
  @OrderBy("id")
  private List<DetalleVenta> detalles = new ArrayList<>();
  ```

  Sin esto, al filtrar ventas, las líneas de la venta 4 llegaron como agua, jugo, gaseosa en lugar del orden de registro (gaseosa, jugo, agua). Una `List` de `@OneToMany` sin `@OrderBy` no tiene orden garantizado.

- [ ] **D4. Controlador.** En `VentaController`, el `listar` recibe los filtros:

  ```java
  @GetMapping
  public ResponseEntity<List<VentaResponse>> listar(
          @Parameter(description = "Estado de la venta: REGISTRADA o ANULADA")
          @RequestParam(required = false) EstadoVenta estado,
          @Parameter(description = "Primer día del rango (yyyy-MM-dd), inclusive")
          @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
          @Parameter(description = "Último día del rango (yyyy-MM-dd), inclusive")
          @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
      return ResponseEntity.ok(ventaService.buscar(estado, desde, hasta));
  }
  ```

- [ ] **D5.** Prueba los filtros. Las ventas salen **de la más reciente a la más antigua**:

  ```text
  $ curl -s -w '\nHTTP %{http_code}\n' 'http://localhost:8080/api/v1/ventas?desde=2026-11-01&hasta=2026-11-30&estado=ANULADA'
  [{"id":3,"fecha":"2026-11-18T11:05:00","estado":"ANULADA","total":37.8,"detalles":[{"productoId":5,"nombreProducto":"Detergente 2 kg","cantidad":2,"precioUnitario":18.9,"subtotal":37.8}]}]
  HTTP 200

  $ curl -s -w '\nHTTP %{http_code}\n' 'http://localhost:8080/api/v1/ventas?estado=REGISTRADA&desde=2026-12-01'
  [{"id":6,"fecha":"2026-12-05T16:20:00","estado":"REGISTRADA","total":44.7,"detalles":[{"productoId":7,"nombreProducto":"Azúcar rubia 1 kg","cantidad":2,"precioUnitario":4.2,"subtotal":8.4},{"productoId":3,"nombreProducto":"Arroz extra 5 kg","cantidad":1,"precioUnitario":22.5,"subtotal":22.5},{"productoId":2,"nombreProducto":"Gaseosa 1.5 L","cantidad":2,"precioUnitario":6.9,"subtotal":13.8}]},{"id":5,"fecha":"2026-12-01T08:50:00","estado":"REGISTRADA","total":42.4,"detalles":[{"productoId":5,"nombreProducto":"Detergente 2 kg","cantidad":1,"precioUnitario":18.9,"subtotal":18.9},{"productoId":8,"nombreProducto":"Lejía 1 L","cantidad":5,"precioUnitario":3.5,"subtotal":17.5},{"productoId":1,"nombreProducto":"Agua mineral 625 ml","cantidad":4,"precioUnitario":1.5,"subtotal":6}]}]
  HTTP 200
  ```

  Y `?desde=2026-11-01&hasta=2026-11-30` sin estado devuelve las ventas **4, 3, 2 y 1** (la anulada incluida: aquí no se filtró por estado).

> [!TIP]
> **Punto de control D.** Los tres filtros funcionan solos o combinados, y en la venta 4 las líneas salen en el orden en que se registraron (gaseosa, jugo, agua) gracias a `@OrderBy("id")`.

### Bloque E · Reportes con constructor expressions

- [ ] **E1. Los DTO del reporte** (`ventas/venta/dto/`). Son `record` y **no son entidades**: no tienen tabla, se construyen con el resultado de una consulta.

  ```java
  public record VentaAgregado(long cantidadVentas, BigDecimal totalVendido, BigDecimal ticketPromedio) {
      /** Constructor que usa la consulta JPQL (2 columnas); el promedio se calcula aquí. */
      public VentaAgregado(long cantidadVentas, BigDecimal totalVendido) {
          this(cantidadVentas, totalVendido, cantidadVentas == 0
                  ? BigDecimal.ZERO
                  : totalVendido.divide(BigDecimal.valueOf(cantidadVentas), 2, RoundingMode.HALF_UP));
      }
  }

  public record VentaResumen(Long id, LocalDateTime fecha, EstadoVenta estado, BigDecimal total,
                             int cantidadDetalles) {
  }

  public record VentaReporte(LocalDate desde, LocalDate hasta, VentaAgregado agregado, List<VentaResumen> ventas) {
  }

  public record ProductoVendido(Long productoId, String nombreProducto, Long cantidadVendida,
                                BigDecimal totalVendido) {
  }
  ```

  `VentaAgregado` tiene un **constructor extra de 2 argumentos**: Oracle calcula `COUNT` y `SUM`, y el promedio (2 decimales, `HALF_UP`, `0` si no hay ventas para no dividir entre cero) se calcula en Java.

- [ ] **E2. Repositorio.** Agrega a `VentaRepository` la consulta `agregar` de la teoría y estas dos:

  ```java
  /** SIZE(v.detalles) cuenta las líneas de cada venta sin cargarlas (subconsulta COUNT en SQL). */
  @Query("""
          SELECT new pe.edu.upeu.sales.ventas.venta.dto.VentaResumen(
              v.id, v.fecha, v.estado, v.total, SIZE(v.detalles))
          FROM Venta v
          WHERE v.estado = :estado AND v.fecha >= :desde AND v.fecha < :hasta
          ORDER BY v.fecha DESC
          """)
  List<VentaResumen> resumir(@Param("estado") EstadoVenta estado,
                             @Param("desde") LocalDateTime desde,
                             @Param("hasta") LocalDateTime hasta);

  @Query("""
          SELECT new pe.edu.upeu.sales.ventas.venta.dto.ProductoVendido(
              d.productoId, d.nombreProducto, SUM(d.cantidad), SUM(d.subtotal))
          FROM DetalleVenta d
          WHERE d.venta.estado = :estado
            AND (:desde IS NULL OR d.venta.fecha >= :desde)
            AND (:hasta IS NULL OR d.venta.fecha < :hasta)
          GROUP BY d.productoId, d.nombreProducto
          ORDER BY SUM(d.cantidad) DESC, SUM(d.subtotal) DESC
          """)
  List<ProductoVendido> topProductos(@Param("estado") EstadoVenta estado,
                                     @Param("desde") LocalDateTime desde,
                                     @Param("hasta") LocalDateTime hasta,
                                     Pageable limite);
  ```

  El `GROUP BY` lleva **todas** las columnas que no están dentro de un `SUM`. Los empates en unidades se desempatan por monto (`SUM(d.subtotal) DESC`).

- [ ] **E3. Servicio.** Ambos métodos solo cuentan ventas `REGISTRADA` (una venta anulada no es ingreso):

  ```java
  @Override
  @Transactional(readOnly = true)
  public VentaReporte reporte(LocalDate desde, LocalDate hasta) {
      validarRango(desde, hasta);
      LocalDateTime inicio = inicioDe(desde);
      LocalDateTime fin = finDe(hasta);
      VentaAgregado agregado = ventaRepository.agregar(EstadoVenta.REGISTRADA, inicio, fin);
      List<VentaResumen> ventas = ventaRepository.resumir(EstadoVenta.REGISTRADA, inicio, fin);
      return new VentaReporte(desde, hasta, agregado, ventas);
  }

  @Override
  @Transactional(readOnly = true)
  public List<ProductoVendido> topProductos(LocalDate desde, LocalDate hasta, int limite) {
      validarRango(desde, hasta);
      return ventaRepository.topProductos(EstadoVenta.REGISTRADA, inicioDe(desde), finDe(hasta),
              PageRequest.of(0, limite));
  }
  ```

- [ ] **E4. Controlador.** En el reporte, `desde` y `hasta` son **obligatorias**; en el top, opcionales, y `limite` va de 1 a 50:

  ```java
  @GetMapping("/reporte")
  public ResponseEntity<VentaReporte> reporte(
          @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
          @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
      return ResponseEntity.ok(ventaService.reporte(desde, hasta));
  }

  @GetMapping("/top-productos")
  public ResponseEntity<List<ProductoVendido>> topProductos(
          @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
          @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
          @Parameter(description = "Cuántos productos devolver (1 a 50)")
          @RequestParam(defaultValue = "5")
          @Min(value = 1, message = "El límite debe ser al menos 1")
          @Max(value = 50, message = "El límite no puede ser mayor que 50") int limite) {
      return ResponseEntity.ok(ventaService.topProductos(desde, hasta, limite));
  }
  ```

  Ponlos **antes** de `@GetMapping("/{id}")` para que se lean en orden (Spring elige la ruta literal de todos modos, pero así el controlador se entiende mejor).

- [ ] **E5.** El reporte de noviembre, el de diciembre y un mes sin ventas:

  ```text
  $ curl -s -w '\nHTTP %{http_code}\n' 'http://localhost:8080/api/v1/ventas/reporte?desde=2026-11-01&hasta=2026-11-30'
  {"desde":"2026-11-01","hasta":"2026-11-30","agregado":{"cantidadVentas":3,"totalVendido":172.8,"ticketPromedio":57.60},"ventas":[{"id":4,"fecha":"2026-11-25T19:30:00","estado":"REGISTRADA","total":58.8,"cantidadDetalles":3},{"id":2,"fecha":"2026-11-10T17:40:00","estado":"REGISTRADA","total":91.2,"cantidadDetalles":3},{"id":1,"fecha":"2026-11-03T09:15:00","estado":"REGISTRADA","total":22.8,"cantidadDetalles":2}]}
  HTTP 200

  $ curl -s -w '\nHTTP %{http_code}\n' 'http://localhost:8080/api/v1/ventas/reporte?desde=2026-12-01&hasta=2026-12-31'
  {"desde":"2026-12-01","hasta":"2026-12-31","agregado":{"cantidadVentas":2,"totalVendido":87.1,"ticketPromedio":43.55},"ventas":[{"id":6,"fecha":"2026-12-05T16:20:00","estado":"REGISTRADA","total":44.7,"cantidadDetalles":3},{"id":5,"fecha":"2026-12-01T08:50:00","estado":"REGISTRADA","total":42.4,"cantidadDetalles":3}]}
  HTTP 200

  $ curl -s -w '\nHTTP %{http_code}\n' 'http://localhost:8080/api/v1/ventas/reporte?desde=2027-01-01&hasta=2027-01-31'
  {"desde":"2027-01-01","hasta":"2027-01-31","agregado":{"cantidadVentas":0,"totalVendido":0,"ticketPromedio":0},"ventas":[]}
  HTTP 200
  ```

  22.80 + 91.20 + 58.80 = 172.80, entre 3 = **57.60**. La anulada (37.80) no cuenta. `ticketPromedio` sale con 2 decimales (`57.60`) porque lo calcula `divide(..., 2, HALF_UP)`; `totalVendido` sale como lo devuelve Oracle (`172.8`). En enero: `0 / 0 / 0` gracias a `COALESCE` y al `if` del constructor.

  Las tres SQL que llegan a Oracle:

  ```text
  select count(v1_0.id), coalesce(sum(v1_0.total), 0) from ventas v1_0
  where v1_0.estado=? and v1_0.fecha>=? and v1_0.fecha<?

  select v1_0.id, v1_0.fecha, v1_0.estado, v1_0.total,
         (select count(*) from detalle_ventas d1_0 where v1_0.id=d1_0.id_venta)
  from ventas v1_0 where v1_0.estado=? and v1_0.fecha>=? and v1_0.fecha<? order by v1_0.fecha desc
  ```

- [ ] **E6.** El ranking, sin rango (todo el historial) y con rango y límite:

  ```text
  $ curl -s -w '\nHTTP %{http_code}\n' 'http://localhost:8080/api/v1/ventas/top-productos'
  [{"productoId":1,"nombreProducto":"Agua mineral 625 ml","cantidadVendida":20,"totalVendido":30},{"productoId":2,"nombreProducto":"Gaseosa 1.5 L","cantidadVendida":8,"totalVendido":55.2},{"productoId":7,"nombreProducto":"Azúcar rubia 1 kg","cantidadVendida":6,"totalVendido":25.2},{"productoId":8,"nombreProducto":"Lejía 1 L","cantidadVendida":5,"totalVendido":17.5},{"productoId":3,"nombreProducto":"Arroz extra 5 kg","cantidadVendida":3,"totalVendido":67.5}]
  HTTP 200

  $ curl -s -w '\nHTTP %{http_code}\n' 'http://localhost:8080/api/v1/ventas/top-productos?desde=2026-11-01&hasta=2026-11-30&limite=3'
  [{"productoId":1,"nombreProducto":"Agua mineral 625 ml","cantidadVendida":16,"totalVendido":24},{"productoId":2,"nombreProducto":"Gaseosa 1.5 L","cantidadVendida":6,"totalVendido":41.4},{"productoId":7,"nombreProducto":"Azúcar rubia 1 kg","cantidadVendida":4,"totalVendido":16.8}]
  HTTP 200
  ```

  SQL del ranking (los filtros opcionales llegan tal cual a Oracle como `(? is null or ...)`):

  ```text
  select dv1_0.id_producto, dv1_0.nombre_producto, sum(dv1_0.cantidad), sum(dv1_0.subtotal)
  from detalle_ventas dv1_0 join ventas v1_0 on v1_0.id=dv1_0.id_venta
  where v1_0.estado=? and (? is null or v1_0.fecha>=?) and (? is null or v1_0.fecha<?)
  group by dv1_0.id_producto, dv1_0.nombre_producto
  order by sum(dv1_0.cantidad) desc, sum(dv1_0.subtotal) desc
  fetch first ? rows only
  ```

> [!NOTE]
> El arroz entra quinto con 3 unidades, empatado con el aceite y el jugo (también 3): gana por monto (67.5). Y el detergente suma solo 1 unidad: los 2 de la venta 3 están **anulados** y no cuentan.

- [ ] **E7. El reporte está vivo.** Registra una venta de 20 detergentes y vuelve a consultar:

  ```text
  $ curl -s -w '\nHTTP %{http_code}\n' -X POST http://localhost:8080/api/v1/ventas -H 'Content-Type: application/json' -d '{"detalles":[{"productoId":5,"cantidad":20}]}'
  {"id":27,"fecha":"2026-12-07T16:55:09.650009","estado":"REGISTRADA","total":378.0,"detalles":[{"productoId":5,"nombreProducto":"Detergente 2 kg","cantidad":20,"precioUnitario":18.9,"subtotal":378.0}]}
  HTTP 201

  $ curl -s -w '\nHTTP %{http_code}\n' 'http://localhost:8080/api/v1/productos/stock-bajo'
  [{"id":5,"nombre":"Detergente 2 kg","precio":18.9,"stock":5,"categoria":{"id":3,"nombre":"Limpieza"}}]
  HTTP 200
  ```

  Ahora el detergente (25 − 20 = 5) aparece en el stock bajo con el umbral por defecto, y el reporte de diciembre pasa a `"cantidadVentas":3,"totalVendido":465.1,"ticketPromedio":155.03`. ¿Por qué el `id` salió **27** y no 7, si el script dejó la identidad en 7? Lo verás en [¿Te atascaste?](#-te-atascaste). (Y `378.0` en el `POST` frente a `378` en el reporte es la misma escala de `BigDecimal` de la semana 4.)

> [!TIP]
> **Punto de control E.** Noviembre da `3 / 172.8 / 57.60`, enero da `0 / 0 / 0` sin errores, y en el ranking el agua encabeza con 20 unidades.

### Bloque F · Parámetros inválidos: `400` claros

- [ ] **F1.** En `GlobalExceptionHandler`, agrega los handlers nuevos (imports: `org.springframework.web.bind.MissingServletRequestParameterException`, `org.springframework.web.method.annotation.HandlerMethodValidationException`, `org.springframework.data.core.PropertyReferenceException`):

  ```java
  /** Falta un @RequestParam obligatorio (p. ej. /ventas/reporte sin ?desde=). */
  @ExceptionHandler(MissingServletRequestParameterException.class)
  public ResponseEntity<Map<String, Object>> handleMissingParam(MissingServletRequestParameterException ex,
                                                                HttpServletRequest request) {
      return construir(HttpStatus.BAD_REQUEST,
              "Falta el parámetro obligatorio '" + ex.getParameterName() + "'", request);
  }

  /** @PositiveOrZero int umbral, @Min/@Max int limite: mismo formato que los errores del cuerpo. */
  @ExceptionHandler(HandlerMethodValidationException.class)
  public ResponseEntity<Map<String, Object>> handleMethodValidation(HandlerMethodValidationException ex,
                                                                    HttpServletRequest request) {
      Map<String, String> errores = new LinkedHashMap<>();
      ex.getParameterValidationResults().forEach(resultado -> resultado.getResolvableErrors()
              .forEach(error -> errores.putIfAbsent(resultado.getMethodParameter().getParameterName(),
                      error.getDefaultMessage())));
      ResponseEntity<Map<String, Object>> respuesta =
              construir(HttpStatus.BAD_REQUEST, "Error de validación en los parámetros", request);
      respuesta.getBody().put("errores", errores);
      return respuesta;
  }

  /** Regla de negocio sobre los parámetros (p. ej. rango de fechas al revés). */
  @ExceptionHandler(SolicitudInvalidaException.class)
  public ResponseEntity<Map<String, Object>> handleSolicitudInvalida(SolicitudInvalidaException ex,
                                                                     HttpServletRequest request) {
      return construir(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
  }

  /** ?sort=campoQueNoExiste: Spring Data no encuentra el atributo en la entidad. */
  @ExceptionHandler(PropertyReferenceException.class)
  public ResponseEntity<Map<String, Object>> handlePropertyReference(PropertyReferenceException ex,
                                                                     HttpServletRequest request) {
      return construir(HttpStatus.BAD_REQUEST,
              "No se puede ordenar ni filtrar por '" + ex.getPropertyName() + "'", request);
  }
  ```

- [ ] **F2.** Mejora el handler de `MethodArgumentTypeMismatchException` (el de la semana 2) para que dé una **pista**:

  ```java
  String mensaje = "El parámetro '" + ex.getName() + "' tiene un valor inválido: " + ex.getValue();
  Class<?> tipo = ex.getRequiredType();
  if (tipo == LocalDate.class) {
      mensaje += " (formato esperado: yyyy-MM-dd)";
  } else if (tipo != null && tipo.isEnum()) {
      mensaje += " (valores permitidos: " + Arrays.toString(tipo.getEnumConstants()) + ")";
  }
  return construir(HttpStatus.BAD_REQUEST, mensaje, request);
  ```

- [ ] **F3.** Provoca cada error. Todos responden `400` con el formato de siempre:

  ```text
  $ curl -s 'http://localhost:8080/api/v1/ventas?desde=01/11/2026'
  {"timestamp":"2026-12-07T21:54:26.846936Z","status":400,"error":"Bad Request","message":"El parámetro 'desde' tiene un valor inválido: 01/11/2026 (formato esperado: yyyy-MM-dd)","path":"/api/v1/ventas"}

  $ curl -s 'http://localhost:8080/api/v1/ventas?estado=PAGADA'
  {"timestamp":"2026-12-07T21:54:26.854611Z","status":400,"error":"Bad Request","message":"El parámetro 'estado' tiene un valor inválido: PAGADA (valores permitidos: [REGISTRADA, ANULADA])","path":"/api/v1/ventas"}

  $ curl -s 'http://localhost:8080/api/v1/ventas?desde=2026-11-30&hasta=2026-11-01'
  {"timestamp":"2026-12-07T21:54:26.864002Z","status":400,"error":"Bad Request","message":"La fecha 'desde' (2026-11-30) no puede ser posterior a la fecha 'hasta' (2026-11-01)","path":"/api/v1/ventas"}

  $ curl -s 'http://localhost:8080/api/v1/ventas/reporte?desde=2026-11-01'
  {"timestamp":"2026-12-07T21:54:26.924673Z","status":400,"error":"Bad Request","message":"Falta el parámetro obligatorio 'hasta'","path":"/api/v1/ventas/reporte"}

  $ curl -s 'http://localhost:8080/api/v1/ventas/top-productos?limite=100'
  {"timestamp":"2026-12-07T21:54:26.983583Z","status":400,"error":"Bad Request","message":"Error de validación en los parámetros","path":"/api/v1/ventas/top-productos","errores":{"limite":"El límite no puede ser mayor que 50"}}

  $ curl -s 'http://localhost:8080/api/v1/productos/stock-bajo?umbral=-5'
  {"timestamp":"2026-12-07T21:54:14.667256Z","status":400,"error":"Bad Request","message":"Error de validación en los parámetros","path":"/api/v1/productos/stock-bajo","errores":{"umbral":"El umbral no puede ser negativo"}}

  $ curl -s 'http://localhost:8080/api/v1/productos/stock-bajo?umbral=diez'
  {"timestamp":"2026-12-07T21:54:14.679251Z","status":400,"error":"Bad Request","message":"El parámetro 'umbral' tiene un valor inválido: diez","path":"/api/v1/productos/stock-bajo"}

  $ curl -s 'http://localhost:8080/api/v1/productos?sort=precioo,desc'
  {"timestamp":"2026-12-07T21:54:14.583300Z","status":400,"error":"Bad Request","message":"No se puede ordenar ni filtrar por 'precioo'","path":"/api/v1/productos"}
  ```

  En el log del `sort` inválido verás la causa con una sugerencia:

  ```text
  Resolved [org.springframework.data.core.PropertyReferenceException: No property 'precioo' found for type 'Producto'; Did you mean 'precio']
  ```

> [!TIP]
> **Punto de control F.** Ninguna de estas peticiones produce un `500` ni una traza. Fíjate en las dos formas de "umbral malo": `-5` **sí** es un `int` y falla la **validación** (`errores.umbral`); `diez` ni siquiera se puede **convertir** a `int` (mensaje de tipo inválido).

### Bloque G · CORS para el frontend

- [ ] **G1.** Crea `pe/edu/upeu/sales/CorsConfig.java` (en el paquete raíz, como `OpenApiConfig`: es configuración, no un módulo) con el código de la teoría. Detalles que importan:

  | Línea | Por qué |
  |---|---|
  | `@Value("${sales.cors.allowed-origins:http://localhost:4200}") String[] allowedOrigins` | Spring parte `"a,b,c"` por comas; si la propiedad no existe, usa el frontend local |
  | `addMapping("/api/**")` | solo la API; Swagger y Actuator quedan fuera |
  | `allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE")` | `TRACE` y otros quedan prohibidos |
  | `exposedHeaders("X-Trace-ID")` | sin esto, el JavaScript **no puede leer** el id de correlación del `CorrelationIdFilter` |
  | `maxAge(3600)` | el navegador recuerda el preflight 1 hora y no lo repite en cada petición |

- [ ] **G2.** Reinicia y simula con `curl` lo que hace el navegador. **Preflight permitido:**

  ```text
  $ curl -i -X OPTIONS http://localhost:8080/api/v1/productos -H 'Origin: http://localhost:4200' -H 'Access-Control-Request-Method: POST' -H 'Access-Control-Request-Headers: content-type'
  HTTP/1.1 200
  X-Trace-ID: bd56d9bb-d8ad-473b-98bb-87f41e01cd6b
  Vary: Origin
  Vary: Access-Control-Request-Method
  Vary: Access-Control-Request-Headers
  Access-Control-Allow-Origin: http://localhost:4200
  Access-Control-Allow-Methods: GET,POST,PUT,PATCH,DELETE
  Access-Control-Allow-Headers: content-type
  Access-Control-Expose-Headers: X-Trace-ID
  Access-Control-Max-Age: 3600
  Allow: GET, HEAD, POST, PUT, DELETE, OPTIONS, PATCH
  Content-Length: 0
  ```

- [ ] **G3. Preflight rechazado** (origen extraño, o método no permitido):

  ```text
  $ curl -i -X OPTIONS http://localhost:8080/api/v1/productos -H 'Origin: http://sitio-malicioso.com' -H 'Access-Control-Request-Method: POST'
  HTTP/1.1 403
  X-Trace-ID: 70f9c13b-f93c-40f0-a86c-cd7920465d79
  Vary: Origin
  Vary: Access-Control-Request-Method
  Vary: Access-Control-Request-Headers
  Transfer-Encoding: chunked

  Invalid CORS request

  $ curl -i -X OPTIONS http://localhost:8080/api/v1/ventas -H 'Origin: http://localhost:4200' -H 'Access-Control-Request-Method: TRACE'
  HTTP/1.1 403
  ...
  Invalid CORS request
  ```

- [ ] **G4. Peticiones reales con y sin `Origin`:**

  ```text
  $ curl -i 'http://localhost:8080/api/v1/productos/stock-bajo?umbral=30' -H 'Origin: http://localhost:4200'
  HTTP/1.1 200
  X-Trace-ID: 2809a7b2-4867-47d1-92e6-312c7e8ac74b
  Vary: Origin
  Vary: Access-Control-Request-Method
  Vary: Access-Control-Request-Headers
  Access-Control-Allow-Origin: http://localhost:4200
  Access-Control-Expose-Headers: X-Trace-ID
  Content-Type: application/json

  [{"id":5,"nombre":"Detergente 2 kg","precio":18.9,"stock":25,"categoria":{"id":3,"nombre":"Limpieza"}}]

  $ curl -i 'http://localhost:8080/api/v1/productos/stock-bajo?umbral=30' -H 'Origin: http://sitio-malicioso.com'
  HTTP/1.1 403
  ...
  Invalid CORS request

  $ curl -i 'http://localhost:8080/api/v1/productos/stock-bajo?umbral=30'
  HTTP/1.1 200
  X-Trace-ID: e84b4903-24aa-4a7b-8b8b-5012d974682d
  Vary: Origin
  Vary: Access-Control-Request-Method
  Vary: Access-Control-Request-Headers
  Content-Type: application/json

  [{"id":5,"nombre":"Detergente 2 kg","precio":18.9,"stock":25,"categoria":{"id":3,"nombre":"Limpieza"}}]
  ```

  El último **no** envía `Origin` (como Postman u otro backend) y CORS no aplica: `200` sin ninguna cabecera `Access-Control-*`.

- [ ] **G5. Fuera de `/api/**`:** el preflight a Actuator responde `200` pero **sin** `Access-Control-Allow-Origin`, así que un navegador lo bloquearía:

  ```text
  $ curl -i -X OPTIONS http://localhost:8080/actuator/health -H 'Origin: http://localhost:4200' -H 'Access-Control-Request-Method: GET'
  HTTP/1.1 200
  X-Trace-ID: fa052a5b-4a79-4a4b-b21a-b90569e4e348
  Allow: GET, HEAD, POST, PUT, DELETE, OPTIONS, PATCH
  Content-Length: 0
  ```

> [!NOTE]
> La primera línea dice `HTTP/1.1 200` sin la palabra `OK`: Tomcat ya no envía el texto del estado. Y `Vary: Origin, ...` aparece siempre, para que un caché intermedio no le entregue a un origen la respuesta preparada para otro.

> [!TIP]
> **Punto de control G.** El preflight desde `http://localhost:4200` responde `200` con `Access-Control-Allow-Origin: http://localhost:4200` y `Access-Control-Max-Age: 3600`; desde `http://sitio-malicioso.com` responde `403` con `Invalid CORS request`.

### Bloque H · Pruebas automáticas

Son 27 pruebas nuevas o reescritas. Copia las clases completas de la [rama `semana-05`](https://github.com/upeu271/271-LP2-corp-sales/tree/semana-05/sales-backend/src/test/java/pe/edu/upeu/sales). Lo esencial:

- [ ] **H1. `ProductoControllerTest`** (ahora 20 pruebas). Las de `listar` se reescriben para la página. Con un `ArgumentCaptor` compruebas el `Pageable` que Spring armó desde la URL:

  ```java
  ArgumentCaptor<Pageable> pageable = ArgumentCaptor.forClass(Pageable.class);
  verify(productoService).buscar(isNull(), isNull(), pageable.capture());
  assertThat(pageable.getValue().getPageNumber()).isZero();
  assertThat(pageable.getValue().getPageSize()).isEqualTo(10);
  assertThat(pageable.getValue().getSort()).isEqualTo(Sort.by("id"));
  ```

  Otras: `size=100000` → 50, `sort` inválido → 400, stock bajo con el umbral por defecto (10, de `application.yml`), umbral negativo → `errores.umbral`.

- [ ] **H2. `VentaConsultaControllerTest`** (`@WebMvcTest`, 9 pruebas): filtros convertidos a `LocalDate` y enum, fecha mal formada, estado desconocido, `desde > hasta`, reporte 200, reporte sin `hasta`, top con límite por defecto 5, `limite` 0 y 500 → 400.

- [ ] **H3. `CorsConfigTest`** (`@WebMvcTest(ProductoController.class)`, 4 pruebas). `@WebMvcTest` carga los `WebMvcConfigurer`, así que `CorsConfig` participa:

  ```java
  @Test
  void preflight_desdeOtroOrigen_esRechazadoCon403() throws Exception {
      mockMvc.perform(options("/api/v1/productos")
                      .header(HttpHeaders.ORIGIN, "http://sitio-malicioso.com")
                      .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET"))
              .andExpect(status().isForbidden())
              .andExpect(content().string("Invalid CORS request"))
              .andExpect(header().doesNotExist(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN));
  }
  ```

  La del preflight permitido termina con `verifyNoInteractions(productoService)`: el preflight **no llega** al controlador.

- [ ] **H4. `VentaRepositoryReporteTest`** (`@DataJpaTest` contra Oracle, 5 pruebas). Prueba las consultas JPQL de verdad, con ventas del año **2031** para no mezclarse con las de ejemplo:

  ```java
  @DataJpaTest
  @AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
  class VentaRepositoryReporteTest {
      // @BeforeEach: 2 REGISTRADA en marzo (una el 31 a las 23:59:59), 1 ANULADA en marzo, 1 el 1 de abril 00:00

      @Test
      void agregar_cuentaSumaYPromediaSoloLasRegistradasDelRango() {
          VentaAgregado agregado = ventaRepository.agregar(EstadoVenta.REGISTRADA, MARZO, ABRIL);

          assertThat(agregado.cantidadVentas()).isEqualTo(2);
          assertThat(agregado.totalVendido()).isEqualByComparingTo("18.90");
          assertThat(agregado.ticketPromedio()).isEqualByComparingTo("9.45");
      }
  }
  ```

  En Spring Boot 4 los imports son `org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest` y `org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase`. `replace = NONE` significa "usa el Oracle configurado, no una base en memoria". Cada prueba hace rollback al final.

- [ ] **H5. `VentaServiceImplTest`** (+2): la conversión de días a `[00:00, día siguiente 00:00)` y que `desde > hasta` lanza `SolicitudInvalidaException` **sin** tocar el repositorio. En `VentaControllerTest`, `listar()` pasa a ser `buscar(null, null, null)`.

- [ ] **H6.** Corre todo:

  ```bash
  ./mvnw clean verify
  ```

> [!TIP]
> **Punto de control H.** `Tests run: 65, Failures: 0, Errors: 0` y `BUILD SUCCESS` (eran 38). `ModularityTests` sigue en verde con los mismos 4 módulos: `PaginaResponse` vive en `catalogo/producto/dto` (ya expuesto) y `CorsConfig` está en el paquete raíz.

## 🆘 ¿Te atascaste?

<details>
<summary><b><code>WARN ... Serializing PageImpl instances as-is is not supported</code></b></summary>

Pasó de verdad al probar la rama: devolviste un `Page<T>` (o `new PageImpl<>(...)`) directamente desde el controlador.

```text
WARN  o.s.d.w.c.SpringDataJackson3Configuration$PageModule$WarningLoggingModifier - Serializing PageImpl instances as-is is not supported, meaning that there is no guarantee about the stability of the resulting JSON structure!
	For a stable JSON structure, please use Spring Data's PagedModel (globally via @EnableSpringDataWebSupport(pageSerializationMode = VIA_DTO))
```

El JSON obtenido traía todo esto:

```json
{"content":["a","b"],"empty":false,"first":true,"last":false,"number":0,"numberOfElements":2,"pageable":{"offset":0,"pageNumber":0,"pageSize":2,"paged":true,"sort":{"empty":false,"sorted":true,"unsorted":false},"unpaged":false},"size":2,"sort":{"empty":false,"sorted":true,"unsorted":false},"totalElements":5,"totalPages":3}
```

Devuelve `PaginaResponse.de(pagina)`. Fíjate en "Jackson3" en el nombre del logger: Spring Boot 4 usa Jackson 3 (paquete `tools.jackson`).
</details>

<details>
<summary><b>La app no arranca: <code>QueryCreationException ... Missing constructor for type 'VentaAgregado'</code></b></summary>

Se provocó a propósito cambiando el constructor a `VentaAgregado(int, BigDecimal)`. Falla **al arrancar**, no al llamar al endpoint, porque Spring Data valida las `@Query`:

```text
Caused by: org.springframework.data.repository.query.QueryCreationException: Cannot create query for method [VentaRepository.agregar(pe.edu.upeu.sales.ventas.venta.entity.EstadoVenta,java.time.LocalDateTime,java.time.LocalDateTime)]; Query validation failed for 'SELECT new pe.edu.upeu.sales.ventas.venta.dto.VentaAgregado(COUNT(v), COALESCE(SUM(v.total), 0)) FROM Venta v WHERE ...'
Caused by: org.hibernate.query.SemanticException: Missing constructor for type 'VentaAgregado' [SELECT new pe.edu.upeu.sales.ventas.venta.dto.VentaAgregado(COUNT(v), COALESCE(SUM(v.total), 0)) FROM Venta v WHERE v.estado = :estado AND v.fecha >= :desde AND v.fecha < :hasta]
```

`COUNT` devuelve `Long`: el constructor debe recibir `long`. Revisa la tabla de tipos de la teoría (`SUM` de un `Integer` → `Long`, `SIZE` → `Integer`) y que el nombre en `new` lleve el **paquete completo**.
</details>

<details>
<summary><b>Las líneas de una venta salen desordenadas al filtrar</b></summary>

Pasó de verdad: con `buscar` + `@EntityGraph`, la venta 4 devolvió sus líneas como agua, jugo, gaseosa (ids de detalle 9, 8, 7) y no en el orden de registro. Una `List` de `@OneToMany` sin `@OrderBy` no tiene orden garantizado: depende de cómo Oracle resuelva el `JOIN`. Agrega `@OrderBy("id")` a `Venta.detalles` (paso D3).
</details>

<details>
<summary><b>La primera venta por la API salió con id 27 y no con 7</b></summary>

Pasó de verdad: tras aplicar el script 04 (identidad en 7) se corrió `./mvnw verify`. `VentaRepositoryReporteTest` (`@DataJpaTest`, rollback por prueba) inserta 4 ventas × 5 pruebas: el rollback deshace las **filas**, pero **no devuelve los números** de la identidad. Es normal. Un id no es un "número correlativo de boleta"; si algún día necesitas uno sin huecos, es otra columna con su propia regla.
</details>

<details>
<summary><b><code>?sort=precioo</code> responde 500, o <code>PropertyReferenceException</code> no compila</b></summary>

Sin el handler del paso F1, un `sort` por un campo inexistente terminaría en error del servidor. Agrega el `@ExceptionHandler(PropertyReferenceException.class)`. Ojo con el import: en Spring Data 4 la clase está en `org.springframework.data.core` (antes en `org.springframework.data.mapping`); un import copiado de un tutorial antiguo **no compila**.
</details>

<details>
<summary><b>El reporte del mes no incluye la venta del último día</b></summary>

Comparaste `v.fecha <= :hasta` con `hasta = 2026-11-30T00:00`: una venta del 30 a las 19:30 queda **fuera**. Usa el rango medio abierto: `v.fecha < :hasta` con `hasta = día siguiente a las 00:00` (`finDe` en el paso D2). `VentaRepositoryReporteTest` inserta una venta a las 23:59:59 del último día justamente para vigilarlo.
</details>

<details>
<summary><b><code>Port 8080 was already in use</code></b></summary>

Pasó de verdad al capturar las respuestas de esta guía. Arranca en otro puerto con `./mvnw spring-boot:run -Dspring-boot.run.arguments=--server.port=8081` y cambia `8080` por `8081` en los `curl`. Las respuestas son idénticas.
</details>

<details>
<summary><b><code>HHH90003004: firstResult/maxResults specified with collection fetch; applying in memory</code></b></summary>

Este error **no** ocurrió en la rama porque se evitó desde el diseño. Aparece si combinas `@EntityGraph` (o `JOIN FETCH`) de una **colección** con un `Pageable`, por ejemplo para paginar ventas con sus detalles. Hibernate no puede cortar en SQL (una venta ocupa varias filas del `JOIN`), así que trae **todo** y pagina en memoria. Por eso solo se pagina productos (`categoria` es `@ManyToOne`). El reto 🥇 muestra cómo paginar ventas bien.
</details>

<details>
<summary><b>El navegador dice que CORS bloqueó la petición, pero en curl y Postman funciona</b></summary>

Es lo esperado: curl y Postman no envían `Origin`, así que CORS no aplica. Diagnóstico: en DevTools → Network, busca el `OPTIONS` (preflight). Si respondió `403` o le falta `Access-Control-Allow-Origin`:

1. Revisa `sales.cors.allowed-origins`: el origen debe coincidir en **esquema, host y puerto**. `https://localhost:4200`, `http://localhost:4201` o `http://127.0.0.1:4200` son **otros orígenes** distintos de `http://localhost:4200`. (Una `/` final sí da igual: Spring la recorta al configurar y al comparar.)
2. Si el frontend corre en varias direcciones, ponlas todas separadas por comas: `allowed-origins: http://localhost:4200,http://127.0.0.1:4200`.
3. ¿La ruta está bajo `/api/**`? Fuera de ella no hay cabeceras CORS (paso G5).
4. ¿El método está en `allowedMethods`?
</details>

<details>
<summary><b><code>IllegalArgumentException: When allowCredentials is true, allowedOrigins cannot contain the special value "*"</code></b></summary>

Previsto, no ocurrió en la rama. Pasa si combinas `allowedOrigins("*")` con `allowCredentials(true)`. Con credenciales (cookies), Spring exige orígenes explícitos o `allowedOriginPatterns`. Hoy no hay cookies; en la semana 10 el JWT viajará en una cabecera, sin credenciales.
</details>

<details>
<summary><b><code>?q=%20</code> devuelve todos los productos</b></summary>

No es un error: `StringUtils.hasText(q)` trata `""` y `"   "` como "sin filtro". Si no lo hicieras, `q=" "` buscaría productos cuyo nombre contenga un espacio, que es casi todo el catálogo por accidente.
</details>

## 🏆 Retos por niveles

### 🥉 Básico · El límite que no es número

`GET /api/v1/ventas/top-productos?limite=abc` ya responde `400`, pero ninguna prueba lo cubre. Agrega a `VentaConsultaControllerTest` una prueba que verifique el código, el mensaje y que el servicio **no** se llamó.

<details>
<summary>Pista</summary>

`"abc"` no se puede convertir al `int` de `limite`: la excepción es `MethodArgumentTypeMismatchException` y el mensaje sigue el formato del handler, sin pista extra (no es fecha ni enum).
</details>

<details>
<summary>Solución</summary>

```java
@Test
void topProductos_conLimiteNoNumerico_devuelve400() throws Exception {
    mockMvc.perform(get("/api/v1/ventas/top-productos").param("limite", "abc"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value("El parámetro 'limite' tiene un valor inválido: abc"))
            .andExpect(jsonPath("$.path").value("/api/v1/ventas/top-productos"));

    verifyNoInteractions(ventaService);
}
```

Ahora son 66 pruebas.
</details>

### 🥈 Intermedio · Ventas por estado

El gerente quiere ver cuánto se registró y cuánto se anuló en un rango. Implementa `GET /api/v1/ventas/por-estado?desde=yyyy-MM-dd&hasta=yyyy-MM-dd` que devuelva una fila por estado con la cantidad de ventas y su total, usando **una sola** consulta con `GROUP BY`.

<details>
<summary>Pista</summary>

Un `record VentaPorEstado(EstadoVenta estado, long cantidad, BigDecimal total)` y una constructor expression con `COUNT(v)` y `SUM(v.total)`, agrupando por `v.estado`. Reutiliza `validarRango`, `inicioDe` y `finDe`.
</details>

<details>
<summary>Solución propuesta (no está en la rama <code>semana-05</code>)</summary>

```java
public record VentaPorEstado(EstadoVenta estado, long cantidad, BigDecimal total) {
}
```

En `VentaRepository`:

```java
@Query("""
        SELECT new pe.edu.upeu.sales.ventas.venta.dto.VentaPorEstado(v.estado, COUNT(v), SUM(v.total))
        FROM Venta v
        WHERE v.fecha >= :desde AND v.fecha < :hasta
        GROUP BY v.estado
        ORDER BY v.estado
        """)
List<VentaPorEstado> porEstado(@Param("desde") LocalDateTime desde, @Param("hasta") LocalDateTime hasta);
```

En `VentaServiceImpl`:

```java
@Override
@Transactional(readOnly = true)
public List<VentaPorEstado> porEstado(LocalDate desde, LocalDate hasta) {
    validarRango(desde, hasta);
    return ventaRepository.porEstado(inicioDe(desde), finDe(hasta));
}
```

En `VentaController`, un `@GetMapping("/por-estado")` con `desde` y `hasta` obligatorias, igual que el reporte. Con los datos de ejemplo, noviembre debería dar `ANULADA: 1 venta, 37.80` y `REGISTRADA: 3 ventas, 172.80` (cálculo a partir de `04_ventas_ejemplo.sql`; compruébalo tú). Aquí `SUM` nunca es `null`: si un estado no tiene ventas, simplemente no aparece su fila.
</details>

### 🥇 Avanzado · Paginar ventas sin paginar en memoria

`GET /api/v1/ventas` devuelve todas las ventas del rango. Hazlo paginado (`PaginaResponse<VentaResponse>`) **sin** caer en `HHH90003004`, es decir, sin pedirle a Hibernate que pagine un `JOIN` con la colección de detalles.

<details>
<summary>Pista</summary>

Hazlo en **dos consultas**: primero pagina solo los **ids** de las ventas (sin detalles, así Oracle sí puede usar `fetch first`), y después trae esas ventas con sus detalles usando `@EntityGraph` y `WHERE v.id IN :ids`. `PaginaResponse` está en `catalogo :: producto-dto`, que `ventas` ya puede usar.
</details>

<details>
<summary>Solución propuesta (no está en la rama <code>semana-05</code>)</summary>

En `VentaRepository`:

```java
@Query(value = """
        SELECT v.id FROM Venta v
        WHERE (:estado IS NULL OR v.estado = :estado)
          AND (:desde IS NULL OR v.fecha >= :desde)
          AND (:hasta IS NULL OR v.fecha < :hasta)
        """,
        countQuery = """
        SELECT COUNT(v) FROM Venta v
        WHERE (:estado IS NULL OR v.estado = :estado)
          AND (:desde IS NULL OR v.fecha >= :desde)
          AND (:hasta IS NULL OR v.fecha < :hasta)
        """)
Page<Long> buscarIds(@Param("estado") EstadoVenta estado, @Param("desde") LocalDateTime desde,
                     @Param("hasta") LocalDateTime hasta, Pageable pageable);

@EntityGraph(attributePaths = "detalles")
@Query("SELECT v FROM Venta v WHERE v.id IN :ids")
List<Venta> buscarConDetalles(@Param("ids") List<Long> ids, Sort sort);
```

En `VentaServiceImpl`:

```java
@Override
@Transactional(readOnly = true)
public PaginaResponse<VentaResponse> buscarPagina(EstadoVenta estado, LocalDate desde, LocalDate hasta,
                                                  Pageable pageable) {
    validarRango(desde, hasta);
    Page<Long> ids = ventaRepository.buscarIds(estado, inicioDe(desde), finDe(hasta), pageable);
    List<VentaResponse> ventas = ids.isEmpty() ? List.of()
            : ventaRepository.buscarConDetalles(ids.getContent(), pageable.getSort())
                    .stream().map(ventaMapper::toResponse).toList();
    return new PaginaResponse<>(ventas, ids.getNumber(), ids.getSize(), ids.getTotalElements(),
            ids.getTotalPages(), ids.isFirst(), ids.isLast());
}
```

En el controlador, `@PageableDefault(size = 10, sort = {"fecha", "id"}, direction = Sort.Direction.DESC)`. Comprueba en el log que la primera consulta lleva `fetch first ? rows only` y que **no** aparece `HHH90003004`. Es un cambio de contrato de `/api/v1/ventas`: piensa si debería ser una ruta nueva o esperar a `v2`.
</details>

## ✅ Autoevaluación

<details>
<summary><b>1. ¿Por qué devolvemos <code>PaginaResponse&lt;T&gt;</code> y no el <code>Page&lt;T&gt;</code> que entrega Spring Data?</b></summary>

Porque Spring Data no garantiza la estructura JSON de `PageImpl` (lo avisa con un `WARN` en cada serialización) y ese JSON trae ruido interno (`pageable`, `sort{empty,sorted,unsorted}`, `numberOfElements`). Un `record` propio es un contrato explícito y plano, que decide el equipo, que aparece tal cual en Swagger y que el frontend de la semana 7 puede tipar sin sorpresas. `PagedModel` también es estable, pero anida los totales y se activa con una configuración global.
</details>

<details>
<summary><b>2. Pides <code>?page=1&amp;size=5</code> y en la consola ves solo un <code>SELECT</code>, sin <code>count</code>. ¿Es un error?</b></summary>

No. Con 8 productos, la página 1 de tamaño 5 trae solo 3: como la página vino **incompleta**, Spring Data ya sabe que el total es 5 + 3 = 8 y se ahorra el `COUNT`. En la página 0 (llena) sí aparece el `select count(p1_0.id) from productos p1_0`.
</details>

<details>
<summary><b>3. ¿Por qué el reporte pide <code>COUNT</code> y <code>SUM</code> a Oracle en lugar de traer las ventas y sumarlas en Java?</b></summary>

Porque Oracle devuelve **una fila** en vez de miles: menos datos por la red, menos objetos en memoria y sin cargar detalles que no se usan. La base de datos está hecha para agregar. La constructor expression (`SELECT new ...VentaAgregado(COUNT(v), COALESCE(SUM(v.total), 0))`) entrega el resultado ya convertido en DTO, y el constructor calcula el promedio sin dividir entre cero.
</details>

<details>
<summary><b>4. <code>?umbral=-5</code> y <code>?umbral=diez</code> responden 400, pero con mensajes distintos. ¿Por qué?</b></summary>

`diez` no se puede **convertir** a `int`: falla antes de validar (`MethodArgumentTypeMismatchException`, "tiene un valor inválido: diez"). `-5` sí es un `int`, se convierte bien y luego falla la **validación** de `@PositiveOrZero` (`HandlerMethodValidationException`, `errores.umbral: "El umbral no puede ser negativo"`). Son dos etapas distintas del mismo viaje.
</details>

<details>
<summary><b>5. Tu compañero dice: "Configuré CORS, así que ya nadie de afuera puede usar mi API". ¿Qué le respondes?</b></summary>

Que CORS no protege al servidor: lo aplica el **navegador** para proteger al usuario de páginas maliciosas. Una petición sin `Origin` (curl, Postman, otro backend) recibe `200` aunque CORS esté configurado. CORS decide qué páginas web pueden leer tus respuestas desde el navegador; quién puede usar la API lo decide la **autenticación** y la autorización (JWT y roles, semana 10).
</details>

## 🏠 Actividad autónoma (1.5 h)

**Documenta el contrato de consultas y reportes, y demuestra el comportamiento de CORS.**

Entrega en tu repositorio, en `sales-backend/EVIDENCIAS-semana-05.md`:

- [ ] **Contrato de consulta:** una tabla `Método | Ruta | Parámetros (tipo, obligatorio, por defecto) | Respuesta | Errores 400 posibles` para `GET /productos`, `/productos/stock-bajo`, `/ventas`, `/ventas/reporte` y `/ventas/top-productos`, con un ejemplo real de cada error.
- [ ] **Paginación:** el JSON de las dos páginas de `?size=5&sort=precio,desc` y el fragmento de log con las 2 SQL de la primera página y la única SQL de la segunda. Explica en tus palabras por qué falta el `COUNT`.
- [ ] **Reporte verificado a mano:** el reporte de noviembre y una tabla con el cálculo (`22.80 + 91.20 + 58.80`, `/ 3`), indicando por qué la venta 3 no entra.
- [ ] **CORS:** las 4 salidas de `curl -i` del Bloque G (preflight permitido, preflight rechazado, GET con `Origin` permitido, GET sin `Origin`) con una línea que explique cada resultado.
- [ ] **Script de pruebas manuales:** `sales-backend/http/consultas.http` (o una colección de Postman) con todas las peticiones de los bloques B a G.
- [ ] **Pruebas:** la salida final de `./mvnw clean verify` (`Tests run: 65, Failures: 0`) y, si hiciste los retos, 66 o más.

> [!NOTE]
> **Para pensar (no se entrega código):** el reporte hace **dos** consultas (`agregar` y `resumir`) dentro de una transacción `readOnly`. Si entre una y otra alguien registra una venta, ¿podría el total no coincidir con la suma de la lista? Investiga qué nivel de aislamiento usa Oracle por defecto (*READ COMMITTED*) y qué cambiaría con `@Transactional(readOnly = true, isolation = Isolation.SERIALIZABLE)`.

## 🏁 Cierre

**Ya sé hacer…**

- [ ] Paginar y ordenar con `Pageable`, `@PageableDefault` y `max-page-size`, y explicar las dos SQL que genera.
- [ ] Devolver un contrato de página propio (`PaginaResponse<T>`) y justificar por qué no exponer `Page<T>`.
- [ ] Buscar con métodos derivados (`ContainingIgnoreCase`) y escribir consultas JPQL con `@Query` y `JOIN FETCH`.
- [ ] Filtrar por parámetros opcionales con `(:p IS NULL OR ...)` y por rangos de fechas medio abiertos.
- [ ] Construir reportes con constructor expressions, `COUNT`, `SUM`, `COALESCE`, `SIZE` y `GROUP BY`, cuidando los tipos que devuelve cada función.
- [ ] Responder `400` claros ante parámetros faltantes, mal formados, fuera de rango o incoherentes.
- [ ] Configurar CORS para un frontend, leer un preflight con `curl -i` y explicar por qué CORS no es autenticación.

**Guarda tu avance:**

```bash
git add sales-backend
git commit -m "Semana 5: consultas paginadas, reportes JPQL y CORS"
git push
```

Compara tu trabajo con la solución: `git fetch origin && git diff origin/semana-05 -- sales-backend/src`.

**La próxima semana:** **evaluación de la Unidad 1**. Vas a integrar todo el backend REST (catálogo, ventas, consultas, reportes, validación, manejo de errores, CORS y pruebas) y a sustentarlo. Repasa las cinco guías y ten tu rama `semana-05` en verde.
