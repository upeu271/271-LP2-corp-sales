# Semana 9 · Formularios transaccionales cabecera–detalle

<!-- gen:encabezado -->
| Unidad | Semana | Fecha | Rama de inicio | Rama de llegada | Tiempo total |
|---|:---:|---|---|---|---|
| 2. Frontend SPA empresarial seguro | 9 de 16 | 10-05-2027 | [`semana-08`](https://github.com/upeu271/271-LP2-corp-sales/tree/semana-08) | [`semana-09`](https://github.com/upeu271/271-LP2-corp-sales/tree/semana-09) | 4 h (2 h teoría + 2 h práctica) + 1.5 h autónomas |
<!-- /gen:encabezado -->

<!-- gen:meditacion -->
## 🙏 Meditación (3–5 min) · Fiel en lo muy poco

> **Lucas 16:10 (RVR1960).** «El que es fiel en lo muy poco, también en lo más es fiel; y el que en lo muy poco es injusto, también en lo más es injusto.»

Jesús enseña que el carácter se revela en los detalles. Quien es honesto con una moneda lo será con un tesoro; quien hace trampa en lo pequeño, la hará en lo grande.

Hoy construyes un formulario de venta con cabecera y detalle: cantidades, subtotales, total, validaciones y confirmación. Un error de redondeo de unos céntimos parece poca cosa, pero repetido en miles de ventas se convierte en un problema serio para alguien. La experiencia del usuario también está hecha de detalles: un mensaje claro, un botón que no se presiona dos veces, una confirmación antes de guardar.

La fidelidad en lo poco no es perfeccionismo ansioso; es cuidado. Es revisar ese cálculo una vez más porque sabes que detrás de la pantalla hay un cajero cansado al final del día que confía en que el sistema sume bien.

**Para dialogar:** ¿Qué "detalle pequeño" de tu trabajo o de tu conducta crees que revela más de lo que parece?

**Para esta semana:** Verifica con tres ventas de prueba que el total del formulario coincide exactamente con el que guarda el backend.

<sub>Esta meditación forma parte de las [16 meditaciones del curso](../meditaciones.md).</sub>
<!-- /gen:meditacion -->

## 🎯 Meta de hoy

En la semana 4 el backend aprendió a registrar una **venta**: una cabecera (`VENTAS`) y varias líneas (`DETALLE_VENTAS`) que se guardan **todas o ninguna** en una sola transacción. Hasta hoy solo podías probarlo con `curl`. Esta semana le das a ese `POST /api/v1/ventas` su pantalla: un **formulario cabecera–detalle**, donde el usuario agrega líneas, busca productos, ve el total mientras escribe y registra todo con un clic.

Al terminar vas a tener:

- Un **`VentaForm`** con un **`FormArray` de líneas** (`LineaForm`: producto + cantidad) que crece y se encoge, con un **`mat-autocomplete` por línea que busca en el servidor** (`GET /productos?q=...` con `debounceTime(300)` + `switchMap`).
- **Cálculos reactivos** de precio, subtotal y total con **`toSignal` + `computed`**, redondeados a céntimos.
- **Validaciones** de verdad: al menos una línea (y por qué **`Validators.minLength(1)` no sirve** para eso), cantidad **entera y mayor que 0**, producto **elegido de la lista** y **no repetido**, y un **aviso** (no un bloqueo) cuando la cantidad supera el stock.
- El **409 de stock insuficiente** mostrado tal cual, **sin perder** nada de lo que el usuario escribió.
- Una **lista de ventas** con filtro por estado y por **rango de fechas** (`mat-date-range-input` con un adaptador que entiende `1/11/2026` como en Perú), un **detalle** de cada venta y la acción **Anular venta**.
- En el backend: **`PATCH /api/v1/ventas/{id}/anular`**, que cambia el estado a `ANULADA` y **repone el stock** en la misma transacción (409 si ya estaba anulada), y un **handler de 405** que deja de filtrar el stack trace.
- Un **reporte** con tarjetas (ventas, total vendido, ticket promedio) y el **top 5 de productos**, con dos peticiones en paralelo (`forkJoin`).

Partes de la rama `semana-08` y llegas a la rama `semana-09`. Casi todo lo nuevo vive en `sales-frontend/src/app/features/ventas/`; en `sales-backend/` cambian cinco archivos y se agrega una excepción.

## 🔥 Reto de arranque

Un compañero arma su formulario de ventas siguiendo un tutorial y te muestra tres cosas:

```ts
// 1. "Al menos una línea"
detalles = this.fb.array<LineaForm>([], Validators.minLength(1));
```

```text
// 2. En la consola del navegador
> 6.9 * 3
20.700000000000003
```

```text
// 3. En la pantalla, bajo la cantidad de "Detergente 2 kg"
Solo hay 25 en stock.
```

Piensa en parejas durante 3 minutos:

1. Con la línea 1, el usuario borra todas las líneas y pulsa **Registrar**. ¿El formulario es válido? ¿Qué le respondería el backend a `{"detalles":[]}`?
2. ¿Importa que `20.700000000000003` no sea `20.7` si al final se muestra con `CurrencyPipe`? ¿Y si sumas veinte líneas?
3. Si el formulario ya sabe que hay 25 unidades, ¿por qué no **bloquear** el botón Registrar cuando piden 26?

> [!NOTE]
> Lo de la pregunta 1 no es teoría: es exactamente lo que hace el proyecto de referencia y lo que se comprobó con una prueba que falla. La respuesta está en el Bloque E. La pregunta 3 se responde en el Bloque H: el aviso usa un stock que **ya puede haber cambiado**, y el único que sabe el stock real en el momento del `POST` es Oracle.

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

**Cabecera–detalle: quién pone cada dato.** Una venta tiene una cabecera (número, fecha, estado, total) y varias líneas (producto, cantidad, precio unitario, subtotal). En el formulario el usuario **solo decide qué productos y cuántos**. Todo lo demás lo pone el servidor:

| Dato | Lo decide | Por qué |
|---|---|---|
| `id`, `fecha`, `estado` | Backend (Oracle `IDENTITY`, `LocalDateTime.now()`, `REGISTRADA`) | El cliente no puede elegir su número de venta ni su fecha. |
| `precioUnitario`, `subtotal`, `total` | Backend, con el precio **vigente** del producto | Si los mandara el cliente, cualquiera podría comprar con `"precioUnitario": 0.01` usando `curl`. |
| `productoId`, `cantidad` | Usuario, en el formulario | Es lo único que viaja en `VentaRequest`. |

Por eso el formulario calcula un total **referencial** (para que el usuario vea cuánto va a pagar), pero el `POST` lleva solo esto:

```json
{"detalles":[{"productoId":1,"cantidad":3},{"productoId":2,"cantidad":3},{"productoId":5,"cantidad":2}]}
```

**`FormArray`: una lista de formularios.** Un `FormGroup` tiene campos con nombre fijo; un `FormArray` tiene **N** controles que se agregan (`push`) y se quitan (`removeAt`) en tiempo de ejecución. Cada línea es un `FormGroup` tipado:

```ts
export type LineaForm = FormGroup<{
  producto: FormControl<Producto | string | null>; // texto mientras escribe, Producto al elegir
  cantidad: FormControl<number | null>;
}>;
```

En la plantilla, `formArrayName="detalles"` + `[formGroupName]="i"` conectan cada fila con su `FormGroup`, y `@for (linea of detalles.controls; track linea)` rastrea **el objeto** de la línea, no el índice: si quitas la línea del medio, Angular no reutiliza el DOM de otra.

**Un control, dos tipos de valor.** El control `producto` guarda un **string** mientras el usuario escribe ("ag") y el **objeto `Producto`** cuando elige una opción del `mat-autocomplete`. `[displayWith]="nombreDe"` le dice al input qué texto mostrar cuando el valor es un objeto. Así no hacen falta dos controles por línea (`productoId` + `busqueda`) y el validador puede distinguir "escribió algo" de "eligió algo".

**Dónde va cada validador.** Las reglas viven en tres niveles distintos:

| Nivel | Validador | Error | Mensaje |
|---|---|---|---|
| Control `producto` | `productoElegido` (propio) | `required` / `productoNoElegido` | *Elige un producto.* / *Elige un producto de la lista.* |
| Control `cantidad` | `Validators.required`, `Validators.min(1)`, `entero` | `required` / `min` / `entero` | *Obligatoria.* / *Debe ser mayor que 0.* / *Debe ser un número entero.* |
| `FormArray` `detalles` | `Validators.required` | `required` | *Agrega al menos un producto a la venta.* |
| `FormArray` `detalles` | `sinProductosRepetidos` (propio) | `productoRepetido` | *Hay un producto repetido: deja una sola línea por producto y suma las cantidades.* |
| Ninguno (solo aviso) | `computed` `excedeStock` | — | *Solo hay 25 en stock.* |

> [!IMPORTANT]
> **`Validators.minLength(1)` no detecta un `FormArray` vacío.** `minLength` (igual que `maxLength`) **no valida valores vacíos**, y para Angular un arreglo de largo 0 es vacío: devuelve `null` (válido). Verificar que "hay algo" es trabajo de `Validators.required`, que sí devuelve `{ required: true }` para `[]`. La rama trae una prueba que lo deja escrito: `expect(Validators.minLength(1)(vacio)).toBeNull(); expect(Validators.required(vacio)).toEqual({ required: true })`.

**Cálculos con signals.** El formulario es reactivo por `valueChanges` (RxJS); la pantalla es reactiva por signals. `toSignal` es el puente: convierte `detalles.valueChanges` en un signal, y a partir de él cada `computed` se recalcula solo cuando cambia algo que lee:

```text
detalles.valueChanges ──toSignal──► valorDetalles() ──computed──► lineas()  (precio, subtotal, excedeStock por línea)
                                                                      ├──computed──► total()
                                                                      └──computed──► repetidas()  (índices con producto repetido)
```

Como `6.9 * 3 = 20.700000000000003` en JavaScript (punto flotante binario), cada monto se **redondea a céntimos** con `Math.round(monto * 100) / 100`. `CurrencyPipe` ya mostraba dos decimales, pero los signals guardan montos limpios para sumar, comparar y depurar.

**Autocomplete contra el servidor.** `GET /api/v1/productos` está **paginado** desde la semana 5, así que no tiene sentido descargar "todos los productos" para filtrar en el navegador. Cada línea busca en el servidor con el mismo patrón de la semana 8: `filter` (solo strings) → `debounceTime(300)` → `distinctUntilChanged` → `switchMap` con `catchError` **dentro**. Escribir "ag" letra por letra produce **una** petición: `GET /api/v1/productos?page=0&size=10&q=ag&sort=nombre,asc`.

**Anular no es borrar.** Una venta registrada es un documento contable: no se elimina, se **anula**. La fila sigue en `VENTAS` (historial), su estado pasa a `ANULADA` y cada producto **recupera** las unidades vendidas. Por eso el endpoint es un **`PATCH`** (cambio parcial del recurso) y no un `DELETE` (borrado) ni un `PUT` (reemplazo completo). El reporte y el top de productos de la semana 5 ya filtraban por `REGISTRADA`, así que una venta anulada deja de contar sin tocar sus consultas.

**Fechas: lo que ves no es lo que se lee.** `provideNativeDateAdapter()` **muestra** las fechas según el locale, pero al **leer** lo que el usuario escribe usa `Date.parse`, que entiende el formato de EE. UU.: `1/11/2026` es *11 de enero* y `30/11/2026` es una fecha inválida. Un `FechaAdapter` propio lee `día/mes/año` y `MAT_DATE_LOCALE = 'es-PE'` pinta el calendario en español. Al enviar, `aFechaIso` arma `"yyyy-MM-dd"` con la fecha **local**; `toISOString()` pasaría a UTC y en Perú (UTC-5) una fecha elegida de noche saldría con el día siguiente.

**Lo que construyes hoy** (frontend, con la parte del backend que lo sostiene):

```mermaid
classDiagram
    direction LR
    class VentaForm {
        <<component>>
        #detalles: FormArray~LineaForm~
        #form: FormGroup
        #lineas: Signal~LineaCalculada[]~
        #total: Signal~number~
        #repetidas: Signal~Set~
        #guardando: WritableSignal~boolean~
        #error: WritableSignal~string~
        -opcionesPorLinea: WeakMap
        -valorDetalles: Signal
        +guardar() void
        #agregarLinea() void
        #quitarLinea(i) void
        #nombreDe(valor) string
        -crearLinea() LineaForm
        -mostrarErrorDelServidor(err) void
    }
    class LineaForm {
        <<FormGroup>>
        producto: FormControl de Producto o string o null
        cantidad: FormControl de number o null
    }
    class Validadores {
        <<ValidatorFn>>
        productoElegido(control)
        sinProductosRepetidos(array)
        entero(control)
    }
    class VentaList {
        <<component>>
        #filtros: FormGroup desde hasta estado
        #ventas: WritableSignal~Venta[]~
        -recargar: Subject~void~
        +cargar() void
        +anular(venta) void
    }
    class VentaDetalle {
        <<component>>
        +id: InputSignal~string~
        #venta: WritableSignal~Venta~
        +anular(venta) void
    }
    class VentaReporteComponent {
        <<component>>
        #rango: FormGroup desde hasta
        #reporte: WritableSignal~VentaReporte~
        #top: WritableSignal~ProductoVendido[]~
    }
    class FechaAdapter {
        <<injectable>>
        +parse(valor, formato) Date o null
    }
    class NativeDateAdapter {
        <<Angular Material>>
    }
    class VentaService {
        <<service>>
        +buscar(filtro) Observable~Venta[]~
        +obtener(id) Observable~Venta~
        +crear(req) Observable~Venta~
        +anular(id) Observable~Venta~
        +reporte(desde, hasta) Observable~VentaReporte~
        +topProductos(desde, hasta, limite) Observable~ProductoVendido[]~
    }
    class ProductoService {
        <<service>>
        +buscar(filtro) Observable~Pagina~Producto~~
    }
    class Venta {
        <<interface>>
        id: number
        fecha: string
        estado: EstadoVenta
        total: number
        detalles: DetalleVenta[]
    }
    class DetalleVenta {
        <<interface>>
        productoId: number
        nombreProducto: string
        cantidad: number
        precioUnitario: number
        subtotal: number
    }
    class VentaRequest {
        <<interface>>
        detalles: DetalleVentaRequest[]
    }
    class DetalleVentaRequest {
        <<interface>>
        productoId: number
        cantidad: number
    }
    class VentaReporte {
        <<interface>>
        desde: string
        hasta: string
        agregado: VentaAgregado
        ventas: VentaResumen[]
    }
    class VentaAgregado {
        <<interface>>
        cantidadVentas: number
        totalVendido: number
        ticketPromedio: number
    }
    class ProductoVendido {
        <<interface>>
        productoId: number
        nombreProducto: string
        cantidadVendida: number
        totalVendido: number
    }
    class EstadoVenta {
        <<enumeration>>
        REGISTRADA
        ANULADA
    }

    VentaForm "1" *-- "1..*" LineaForm : detalles
    VentaForm ..> Validadores : usa
    VentaForm ..> ProductoService : autocomplete por línea
    VentaForm ..> VentaService : crear
    VentaForm ..> VentaRequest : envía
    VentaRequest "1" *-- "1..*" DetalleVentaRequest
    VentaList ..> VentaService : buscar y anular
    VentaList ..> FechaAdapter : provideFechasEs
    VentaDetalle ..> VentaService : obtener y anular
    VentaReporteComponent ..> VentaService : reporte y topProductos
    VentaReporteComponent ..> FechaAdapter : provideFechasEs
    FechaAdapter --|> NativeDateAdapter
    VentaService ..> Venta : devuelve
    VentaService ..> VentaReporte : devuelve
    VentaService ..> ProductoVendido : devuelve
    Venta "1" *-- "1..*" DetalleVenta : detalles
    Venta --> EstadoVenta
    VentaReporte "1" *-- "1" VentaAgregado
```

> [!NOTE]
> `#` es `protected` (lo usa solo la plantilla) y `o` se lee `|` (`string | null`). `Validadores` agrupa **funciones**, no es una clase. En el código el componente del reporte se llama `VentaReporte`, igual que la interfaz del modelo; por eso al importarla se renombra: `import { VentaReporte as Reporte } from './venta.model'`. En el diagrama se distinguen como `VentaReporteComponent` y `VentaReporte`. `LineaCalculada` es el objeto `{ producto, precio, subtotal, excedeStock }` que arma el `computed`.

**Flujo 1: registrar una venta.** Del teclado al `201`, con el `409` de stock en medio. Fíjate en que la validación del cliente corta **antes** del HTTP, y en que el `409` deja el formulario intacto:

```mermaid
sequenceDiagram
    autonumber
    actor U as Usuario
    participant F as VentaForm
    participant PS as ProductoService
    participant VS as VentaService
    participant API as sales-backend :8080
    participant DB as Oracle
    U->>F: escribe "a" y "ag" en la línea 1
    Note over F: valueChanges (string), debounceTime(300), distinctUntilChanged
    F->>PS: switchMap → buscar({ q: "ag", page: 0, size: 10, sort: "nombre,asc" })
    PS->>API: GET /api/v1/productos?page=0&size=10&q=ag&sort=nombre,asc
    API-->>PS: 200 Pagina con Agua mineral 625 ml (S/ 1.50, stock 120)
    PS-->>F: opciones.set(content)
    U->>F: elige "Agua mineral 625 ml" y cantidad 3
    Note over F: el control guarda el objeto Producto, toSignal y computed dan S/ 4.50 y el total
    U->>F: agrega Gaseosa x3 y Detergente x26, pulsa Registrar
    F->>F: form.invalid? no (el stock es solo aviso)
    F->>VS: crear({ detalles: [{productoId:1,cantidad:3}, {2,3}, {5,26}] })
    VS->>API: POST /api/v1/ventas
    API->>DB: VentaServiceImpl.crear @Transactional, por línea obtener y descontarStock
    alt Detergente tiene 25 y piden 26
        API->>API: StockInsuficienteException y ROLLBACK (nada se descuenta)
        API-->>VS: 409 {"message":"Stock insuficiente para Detergente 2 kg: disponible 25, solicitado 26"}
        VS-->>F: error(err)
        F-->>U: guardando false, alerta con el message, las 3 líneas intactas
    else el usuario corrige a 2 y vuelve a registrar
        API->>DB: INSERT VENTAS y DETALLE_VENTAS, UPDATE PRODUCTOS (commit)
        API-->>VS: 201 Venta (id, fecha, estado REGISTRADA, total 63.0)
        VS-->>F: next(venta)
        F-->>U: snackbar "Venta N.º 7 registrada." y navigate a /ventas/7
    end
```

**Flujo 2: anular una venta.** El backend repone el stock **dentro** de la misma transacción; si algo falla, el `ROLLBACK` deshace también el cambio de estado:

```mermaid
sequenceDiagram
    autonumber
    actor U as Usuario
    participant D as VentaDetalle
    participant CD as ConfirmDialog
    participant VS as VentaService
    participant C as VentaController
    participant SV as VentaServiceImpl
    participant PS as ProductoServiceImpl
    participant DB as Oracle
    U->>D: clic en "Anular venta" (venta 7, REGISTRADA)
    D->>CD: dialog.open(ConfirmDialog, data)
    CD-->>D: afterClosed() emite true
    D->>VS: switchMap → anular(7)
    VS->>C: PATCH /api/v1/ventas/7/anular (sin cuerpo)
    C->>SV: anular(7) @Transactional
    SV->>DB: findById(7) con JOIN a DETALLE_VENTAS
    alt la venta ya estaba ANULADA (otra persona se adelantó)
        SV-->>C: VentaYaAnuladaException (extends ConflictException)
        C-->>VS: 409 {"message":"La venta 7 ya está anulada"}
        VS-->>D: error(err)
        D-->>U: alerta con el message y cargar() muestra el estado real
    else estado REGISTRADA
        loop por cada DetalleVenta
            SV->>PS: reponerStock(productoId, cantidad)
            PS->>DB: SELECT producto, luego stock += cantidad en memoria
        end
        SV->>SV: setEstado(ANULADA) y log "Venta anulada id=7"
        Note over SV,DB: sin save(), el commit envía UPDATE VENTAS y un UPDATE PRODUCTOS por línea
        SV-->>C: VentaResponse con estado ANULADA
        C-->>VS: 200
        VS-->>D: next(anulada)
        D-->>U: venta.set(anulada) oculta el botón y snackbar "Venta N.º 7 anulada, stock repuesto."
    end
```

<!-- gen:enlaces -->
> [!TIP]
> **Explicación interactiva de la semana 9:** [ábrela en GitHub Pages](https://upeu271.github.io/271-LP2-corp-sales/interactivo/semana-09/)
> o, si clonaste el repositorio, con doble clic en [`docs/interactivo/semana-09/index.html`](../../interactivo/semana-09/index.html).
<!-- /gen:enlaces -->

## 🛠️ Práctica guiada

> [!IMPORTANT]
> Requisitos: lo mismo que la semana 8 (**Java 21**, **Node.js 22**, Chrome y Oracle **healthy** con los datos de `db/01..04`). Trabaja con dos terminales: `cd sales-backend && ./mvnw spring-boot:run` (<http://localhost:8080>) y `cd sales-frontend && npx ng serve` (<http://localhost:4200>).
>
> Datos de partida: 8 productos (1 Agua mineral 625 ml S/ 1.50 stock 120 · 2 Gaseosa 1.5 L S/ 6.90 stock 60 · 3 Arroz extra 5 kg · 4 Aceite vegetal 1 L · 5 Detergente 2 kg S/ 18.90 stock 25 · 6 Jugo de naranja 1 L · 7 Azúcar rubia 1 kg · 8 Lejía 1 L S/ 3.50 stock 50) y 6 ventas de ejemplo (la **3** está `ANULADA`). No hacen falta scripts SQL nuevos: el estado `ANULADA` y su `CHECK` existen desde `db/03_ventas.sql`.

### Bloque A · Backend: anular una venta y reponer el stock

- [ ] **A1.** En `catalogo/producto/service/ProductoService.java` agrega el método a la API pública del catálogo (el `@NamedInterface("producto-service")` de la semana 4 ya lo expone al módulo `ventas`):

  ```java
  /**
   * Devuelve unidades al stock (semana 9). Lo usa el módulo ventas al anular una venta.
   * @throws pe.edu.upeu.sales.exception.ResourceNotFoundException si el producto no existe (404)
   */
  void reponerStock(Long id, Integer cantidad);
  ```

- [ ] **A2.** Impleméntalo en `ProductoServiceImpl`, **igual que `descontarStock`**: sin `save()`.

  ```java
  /**
   * Igual que descontarStock: sin save(). El producto está "managed" dentro de la transacción y
   * Hibernate envía el UPDATE al hacer commit (dirty checking). Propagación REQUIRED: si la llama
   * VentaServiceImpl.anular, se une a su transacción y todo se confirma o se deshace junto.
   */
  @Override
  @Transactional
  public void reponerStock(Long id, Integer cantidad) {
      Producto producto = buscarOFallar(id);
      producto.setStock(producto.getStock() + cantidad);
      log.debug("Stock repuesto productoId={} cantidad={} nuevoStock={}", id, cantidad, producto.getStock());
  }
  ```

- [ ] **A3.** Crea `exception/VentaYaAnuladaException.java`. Al heredar de `ConflictException`, el `GlobalExceptionHandler` ya la responde con **409**: no hace falta otro `@ExceptionHandler`.

  ```java
  /**
   * Se lanza al intentar anular una venta que ya está ANULADA (semana 9).
   * Anularla otra vez repondría el stock dos veces: es un conflicto con el estado actual de la venta.
   */
  public class VentaYaAnuladaException extends ConflictException {
      public VentaYaAnuladaException(String mensaje) {
          super(mensaje);
      }
  }
  ```

- [ ] **A4.** En `VentaService` declara `VentaResponse anular(Long id);` y en `VentaServiceImpl`:

  ```java
  /**
   * La venta NO se borra: cambia de estado (queda como historial) y cada producto recupera las
   * unidades que se vendieron. Si reponer una línea falla, el ROLLBACK deshace también las
   * líneas anteriores y el cambio de estado. Sin save(): la venta está "managed" (dirty checking).
   */
  @Override
  @Transactional
  public VentaResponse anular(Long id) {
      Venta venta = ventaRepository.findById(id)
              .orElseThrow(() -> new ResourceNotFoundException("Venta no encontrada: " + id));
      if (venta.getEstado() == EstadoVenta.ANULADA) {
          throw new VentaYaAnuladaException("La venta " + id + " ya está anulada");
      }
      for (DetalleVenta detalle : venta.getDetalles()) {
          productoService.reponerStock(detalle.getProductoId(), detalle.getCantidad());
      }
      venta.setEstado(EstadoVenta.ANULADA);
      log.info("Venta anulada id={} lineas={} total={}", id, venta.getDetalles().size(), venta.getTotal());
      return ventaMapper.toResponse(venta);
  }
  ```

- [ ] **A5.** Expón el endpoint en `VentaController`:

  ```java
  /**
   * PATCH porque es un cambio parcial del recurso (solo el estado), no un reemplazo (PUT) ni un
   * borrado (DELETE): la venta anulada sigue existiendo como historial. Sin cuerpo.
   */
  @Operation(summary = "Anula una venta registrada y repone el stock de sus productos (todo o nada)")
  @ApiResponse(responseCode = "200", description = "Venta anulada (estado ANULADA)")
  @ApiResponse(responseCode = "404", description = "No existe una venta con ese id")
  @ApiResponse(responseCode = "409", description = "La venta ya estaba anulada; no se repone nada")
  @PatchMapping("/{id}/anular")
  public ResponseEntity<VentaResponse> anular(@PathVariable Long id) {
      return ResponseEntity.ok(ventaService.anular(id));
  }
  ```

> [!TIP]
> **Punto de control A.** Registra una venta, mira el stock, anúlala y vuelve a mirarlo:
>
> ```bash
> curl -s -w '\nHTTP %{http_code}\n' -X POST http://localhost:8080/api/v1/ventas \
>   -H 'Content-Type: application/json' \
>   -d '{"detalles":[{"productoId":1,"cantidad":2},{"productoId":2,"cantidad":3},{"productoId":8,"cantidad":4}]}'
> ```
>
> ```text
> {"id":7,"fecha":"2026-12-07T17:30:02.219741","estado":"REGISTRADA","total":37.7,"detalles":[{"productoId":1,"nombreProducto":"Agua mineral 625 ml","cantidad":2,"precioUnitario":1.5,"subtotal":3.0},{"productoId":2,"nombreProducto":"Gaseosa 1.5 L","cantidad":3,"precioUnitario":6.9,"subtotal":20.7},{"productoId":8,"nombreProducto":"Lejía 1 L","cantidad":4,"precioUnitario":3.5,"subtotal":14.0}]}
> HTTP 201
> ```
>
> ```bash
> curl -s -w '\nHTTP %{http_code}\n' -X PATCH http://localhost:8080/api/v1/ventas/7/anular   # 200, "estado":"ANULADA"
> curl -s -w '\nHTTP %{http_code}\n' -X PATCH http://localhost:8080/api/v1/ventas/7/anular   # otra vez
> ```
>
> ```text
> {"timestamp":"2026-12-07T22:31:19.273779Z","status":409,"error":"Conflict","message":"La venta 7 ya está anulada","path":"/api/v1/ventas/7/anular"}
> HTTP 409
> ```
>
> Y en Oracle (`SELECT ID, NOMBRE, STOCK FROM PRODUCTOS WHERE ID IN (1,2,8)`), el stock va y vuelve:
>
> ```text
>   ID NOMBRE                  STOCK      STOCK      STOCK
>    1 Agua mineral 625 ml       120   ->   118   ->   120
>    2 Gaseosa 1.5 L              60   ->    57   ->    60
>    8 Lejía 1 L                  50   ->    46   ->    50
> ```
>
> `PATCH .../ventas/3/anular` (la de ejemplo) responde `409 "La venta 3 ya está anulada"`; `.../ventas/99/anular`, `404 "Venta no encontrada: 99"`; y `.../ventas/abc/anular`, `400 "El parámetro 'id' tiene un valor inválido: abc"`.

> [!NOTE]
> **Tu id puede no ser 7.** La identidad de Oracle usa `CACHE 20`, y las pruebas de integración y las corridas anteriores consumen números: en la verificación de la rama la venta salió con **id 68**. Los ids no son correlativos ni sirven de contador; usa el que te devolvió el `POST`.

Mira el log del backend al anular. Los `SELECT` salen al leer, pero **todos los `UPDATE` salen en el commit**, después del `log.info`:

```text
select v1_0.id, v1_0.estado, ... from ventas v1_0 left join detalle_ventas d1_0 on v1_0.id=d1_0.id_venta where v1_0.id=? order by d1_0.id
select p1_0.id, p1_0.id_categoria, p1_0.nombre, p1_0.precio, p1_0.stock from productos p1_0 where p1_0.id=?
17:31:19.139 [6b9df264-…] DEBUG p.e.u.s.c.p.s.ProductoServiceImpl - Stock repuesto productoId=1 cantidad=2 nuevoStock=120
...
17:31:19.142 [6b9df264-…] INFO  p.e.u.s.v.v.service.VentaServiceImpl - Venta anulada id=7 lineas=3 total=37.7
update ventas set estado=?, fecha=?, total=? where id=?
update productos set id_categoria=?, nombre=?, precio=?, stock=? where id=?      (x3)
```

### Bloque B · Backend: el 405 que filtraba el stack trace

Al probar el endpoint, alguien se equivoca de método (`POST` en vez de `PATCH`). La respuesta, **antes** del arreglo:

```text
$ curl -s -w '\nHTTP %{http_code}\n' -X POST http://localhost:8080/api/v1/ventas/7/anular
{"timestamp":"2026-12-07T22:30:02.620Z","status":405,"error":"Method Not Allowed","trace":"org.springframework.web.HttpRequestMethodNotSupportedException: Request method 'POST' is not supported\n\tat org.springframework.web.servlet.mvc.method.RequestMappingInfoHandlerMapping.handleNoMatch(RequestMappingInfoHandlerMapping.java:260)\n\tat ... (≈50 líneas) ...\n\tat pe.edu.upeu.sales.filter.CorrelationIdFilter.doFilterInternal(CorrelationIdFilter.java:36)\n\tat ...","message":"Method 'POST' is not supported.","path":"/api/v1/ventas/7/anular"}
HTTP 405
```

Es la misma fuga del reto de la semana 1: ninguna `@ExceptionHandler` atrapaba `HttpRequestMethodNotSupportedException`, respondía el `/error` de Spring Boot y **DevTools** activa `include-stacktrace` en desarrollo. Hasta nombres de clases propias (`CorrelationIdFilter`) viajaban al cliente.

- [ ] **B1.** En `GlobalExceptionHandler` agrega (imports: `HttpMethod`, `HttpRequestMethodNotSupportedException`, `Set`, `Collectors`):

  ```java
  /**
   * Método HTTP equivocado (p. ej. POST /ventas/1/anular, que es PATCH). Sin este handler responde
   * el /error de Spring Boot y, con DevTools en dev, incluye el stack trace completo en "trace".
   * Se agrega la cabecera Allow con los métodos que sí acepta la ruta.
   */
  @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
  public ResponseEntity<Map<String, Object>> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex,
                                                                      HttpServletRequest request) {
      Set<HttpMethod> permitidos = ex.getSupportedHttpMethods() == null ? Set.of() : ex.getSupportedHttpMethods();
      String lista = permitidos.stream().map(HttpMethod::name).collect(Collectors.joining(", "));
      Map<String, Object> body = construir(HttpStatus.METHOD_NOT_ALLOWED,
              "El método " + ex.getMethod() + " no está permitido en esta ruta; usa " + lista, request).getBody();
      return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED)
              .allow(permitidos.toArray(HttpMethod[]::new))
              .body(body);
  }
  ```

- [ ] **B2.** Fija el comportamiento con pruebas en `VentaControllerTest` (además de `anular_registrada_devuelve200ConEstadoAnulada`, `anular_yaAnulada_devuelve409` y `anular_inexistente_devuelve404`):

  ```java
  @Test
  void anular_conPost_devuelve405SinStackTrace() throws Exception {
      mockMvc.perform(post("/api/v1/ventas/1/anular"))
              .andExpect(status().isMethodNotAllowed())
              .andExpect(header().string("Allow", "PATCH"))
              .andExpect(jsonPath("$.message").value("El método POST no está permitido en esta ruta; usa PATCH"))
              .andExpect(jsonPath("$.trace").doesNotExist());

      verifyNoInteractions(ventaService);
  }
  ```

> [!TIP]
> **Punto de control B.** El mismo `curl` ahora responde:
>
> ```text
> {"timestamp":"2026-12-07T22:31:19.336359Z","status":405,"error":"Method Not Allowed","message":"El método POST no está permitido en esta ruta; usa PATCH","path":"/api/v1/ventas/7/anular"}
> HTTP 405
> ```
>
> Y `./mvnw verify` termina en `BUILD SUCCESS` con **75 pruebas** (67 de la semana 8 + 3 de `VentaServiceImplTest` + 4 de `VentaControllerTest` + `VentaAnularTest`, que corre contra Oracle: crea una venta, la anula, verifica el stock en la BD y que la segunda anulación lanza `VentaYaAnuladaException` sin volver a sumar).

> [!NOTE]
> El navegador enviará un **preflight** antes del `PATCH` (es un método "no simple"). No hay que tocar CORS: desde la semana 5 se permite `GET, POST, PUT, PATCH, DELETE`. Compruébalo con `curl -i -X OPTIONS http://localhost:8080/api/v1/ventas/7/anular -H 'Origin: http://localhost:4200' -H 'Access-Control-Request-Method: PATCH'` → `200` con `Access-Control-Allow-Methods: GET,POST,PUT,PATCH,DELETE`.

### Bloque C · Frontend: modelos, servicio y utilidades compartidas

- [ ] **C1.** Crea `features/ventas/venta.model.ts`, espejo de los DTO del backend:

  ```ts
  /** Estados de EstadoVenta (backend). Un union type en vez de enum: es exactamente lo que viaja en el JSON. */
  export type EstadoVenta = 'REGISTRADA' | 'ANULADA';

  /** Una línea de la venta tal como la devuelve el backend (DetalleVentaResponse). */
  export interface DetalleVenta {
    productoId: number;
    nombreProducto: string;
    cantidad: number;
    precioUnitario: number;
    subtotal: number;
  }

  /** Cabecera + detalle (VentaResponse). fecha es LocalDateTime: "2026-12-07T16:42:49.151899", sin zona. */
  export interface Venta {
    id: number;
    fecha: string;
    estado: EstadoVenta;
    total: number;
    detalles: DetalleVenta[];
  }

  /** Lo que se envía al registrar: solo producto y cantidad. El precio y los totales los pone el servidor. */
  export interface DetalleVentaRequest {
    productoId: number;
    cantidad: number;
  }

  export interface VentaRequest {
    detalles: DetalleVentaRequest[];
  }

  /** Filtros de GET /api/v1/ventas. Fechas "yyyy-MM-dd"; los null no se envían. */
  export interface VentaFiltro {
    estado?: EstadoVenta | null;
    desde?: string | null;
    hasta?: string | null;
  }
  ```

  Completa el archivo con `VentaAgregado`, `VentaResumen`, `VentaReporte` y `ProductoVendido` (los campos están en el diagrama de clases y en el [modelo de la rama](https://github.com/upeu271/271-LP2-corp-sales/blob/semana-09/sales-frontend/src/app/features/ventas/venta.model.ts)).

- [ ] **C2.** Crea `features/ventas/venta-service.ts`. Lo nuevo frente a la semana 8 es el `PATCH` sin cuerpo:

  ```ts
  @Injectable({ providedIn: 'root' })
  export class VentaService {
    private readonly http = inject(HttpClient);
    private readonly api = inject(ApiService);
    private readonly recurso = '/api/v1/ventas';

    /** GET /api/v1/ventas?estado=REGISTRADA&desde=2026-11-01&hasta=2026-11-30 (más recientes primero). */
    buscar(filtro: VentaFiltro = {}): Observable<Venta[]> {
      let params = new HttpParams();
      if (filtro.estado) {
        params = params.set('estado', filtro.estado);
      }
      if (filtro.desde) {
        params = params.set('desde', filtro.desde);
      }
      if (filtro.hasta) {
        params = params.set('hasta', filtro.hasta);
      }
      return this.http.get<Venta[]>(this.api.url(this.recurso), { params });
    }

    obtener(id: number): Observable<Venta> {
      return this.http.get<Venta>(this.api.url(`${this.recurso}/${id}`));
    }

    /** POST: 201 con la venta (precios y total calculados por el servidor), 400, 404 o 409 (stock). */
    crear(venta: VentaRequest): Observable<Venta> {
      return this.http.post<Venta>(this.api.url(this.recurso), venta);
    }

    /** PATCH sin cuerpo: 200 con la venta ANULADA (y el stock repuesto) o 409 si ya estaba anulada. */
    anular(id: number): Observable<Venta> {
      return this.http.patch<Venta>(this.api.url(`${this.recurso}/${id}/anular`), null);
    }

    /** GET /api/v1/ventas/reporte?desde&hasta (ambas obligatorias): agregados de las ventas REGISTRADAS. */
    reporte(desde: string, hasta: string): Observable<VentaReporte> {
      const params = new HttpParams().set('desde', desde).set('hasta', hasta);
      return this.http.get<VentaReporte>(this.api.url(`${this.recurso}/reporte`), { params });
    }

    /** GET /api/v1/ventas/top-productos?desde&hasta&limite: ranking por unidades vendidas. */
    topProductos(desde: string, hasta: string, limite = 5): Observable<ProductoVendido[]> {
      const params = new HttpParams().set('desde', desde).set('hasta', hasta).set('limite', limite);
      return this.http.get<ProductoVendido[]>(this.api.url(`${this.recurso}/top-productos`), {
        params,
      });
    }
  }
  ```

- [ ] **C3.** Mueve el validador `entero` de `producto-form.ts` a `shared/validadores/validadores.ts` (ahora lo usan productos **y** ventas) y corrige el import en `producto-form.ts`:

  ```ts
  /** Validador propio: el stock y la cantidad son Integer en el backend; 2.5 unidades no tiene sentido. */
  export function entero(control: AbstractControl): ValidationErrors | null {
    const valor = control.value;
    return valor === null || valor === '' || Number.isInteger(valor) ? null : { entero: true };
  }
  ```

- [ ] **C4.** Crea `shared/fechas/fechas.ts`:

  ```ts
  /**
   * Fecha local -> "yyyy-MM-dd", el formato que esperan los @RequestParam LocalDate del backend.
   * No se usa toISOString(): convierte a UTC y, en Perú (UTC-5), una fecha elegida a las 20:00 o más
   * saldría como el día siguiente.
   */
  export function aFechaIso(fecha: Date): string {
    const mes = String(fecha.getMonth() + 1).padStart(2, '0');
    const dia = String(fecha.getDate()).padStart(2, '0');
    return `${fecha.getFullYear()}-${mes}-${dia}`;
  }

  /** Primer día del mes de la fecha dada (a las 00:00). */
  export function inicioDeMes(fecha: Date): Date {
    return new Date(fecha.getFullYear(), fecha.getMonth(), 1);
  }
  ```

> [!TIP]
> **Punto de control C.** `npx ng test --watch=false` sigue en verde (las pruebas de `producto-form` usan el `entero` movido). Si quieres probar `aFechaIso`, el caso que importa es `aFechaIso(new Date(2026, 10, 1, 23, 30))` → `"2026-11-01"`; con `toISOString().slice(0, 10)` daría `"2026-11-02"`.

### Bloque D · Rutas y menú

- [ ] **D1.** En `app.routes.ts`, dentro de los `children` del `Layout`, agrega cuatro rutas **lazy**. **El orden importa**:

  ```ts
  {
    path: 'ventas',
    title: 'Ventas · Sistema de Ventas',
    loadComponent: () => import('./features/ventas/venta-list').then((m) => m.VentaList),
  },
  // Las rutas fijas (nueva, reporte) van antes que :id; si no, "nueva" se tomaría como un id.
  {
    path: 'ventas/nueva',
    title: 'Nueva venta · Sistema de Ventas',
    loadComponent: () => import('./features/ventas/venta-form').then((m) => m.VentaForm),
  },
  {
    path: 'ventas/reporte',
    title: 'Reporte de ventas · Sistema de Ventas',
    loadComponent: () => import('./features/ventas/venta-reporte').then((m) => m.VentaReporte),
  },
  {
    path: 'ventas/:id',
    title: 'Detalle de venta · Sistema de Ventas',
    loadComponent: () => import('./features/ventas/venta-detalle').then((m) => m.VentaDetalle),
  },
  ```

- [ ] **D2.** En `layout/layout.ts` agrega las opciones **Ventas** (`point_of_sale`) y **Reporte de ventas** (`bar_chart`). Hay un detalle: con `routerLinkActive`, en `/ventas/reporte` se resaltan **dos** opciones, porque `/ventas` también es prefijo de esa URL. La opción activa pasa a ser la de **ruta más larga** que sea prefijo:

  ```ts
  private readonly url = toSignal(
    this.router.events.pipe(
      filter((evento) => evento instanceof NavigationEnd),
      map(() => this.router.url),
    ),
    { initialValue: this.router.url },
  );

  /**
   * Opción resaltada = la de ruta MÁS LARGA que sea prefijo de la URL. Con routerLinkActive,
   * en /ventas/reporte se marcarían dos opciones (Ventas y Reporte), porque /ventas también es prefijo.
   */
  protected readonly rutaActiva = computed(() => {
    const url = this.url().split('?')[0];
    return this.opciones
      .map((opcion) => opcion.ruta)
      .filter((ruta) => url === ruta || url.startsWith(`${ruta}/`))
      .sort((a, b) => b.length - a.length)[0];
  });
  ```

  En `layout.html`, quita `routerLinkActive` (y su import) y usa:

  ```html
  <a mat-list-item [routerLink]="opcion.ruta" [activated]="opcion.ruta === rutaActiva()">
  ```

- [ ] **D3.** En `styles.css` agrega la etiqueta de estado que usan la lista, el detalle y el reporte:

  ```css
  .estado-venta {
    padding: 2px 8px;
    border-radius: 8px;
    font: var(--mat-sys-label-medium);
    background: var(--mat-sys-primary-container);
    color: var(--mat-sys-on-primary-container);
  }

  .estado-venta.anulada {
    background: var(--mat-sys-error-container);
    color: var(--mat-sys-on-error-container);
  }
  ```

> [!TIP]
> **Punto de control D.** Con componentes vacíos (solo un `<h1>`) el menú ya navega. En `/ventas/reporte` solo **Reporte de ventas** está resaltado; en `/ventas/7`, solo **Ventas**.

### Bloque E · `VentaForm`: el `FormArray` de líneas y sus validadores

- [ ] **E1.** Crea `features/ventas/venta-form.ts` con el tipo de la línea y los tres validadores. Son **funciones exportadas**: así se prueban sin montar el componente.

  ```ts
  /** Milisegundos que se espera tras la última tecla antes de buscar productos en el servidor. */
  export const DEBOUNCE_PRODUCTO_MS = 300;

  /**
   * Una línea del detalle. "producto" vale:
   * - un string mientras el usuario escribe en el autocomplete (texto de búsqueda), o
   * - el objeto Producto cuando elige una opción de la lista.
   */
  export type LineaForm = FormGroup<{
    producto: FormControl<Producto | string | null>;
    cantidad: FormControl<number | null>;
  }>;

  /** El valor del control es un Producto elegido (no el texto escrito). Ojo: typeof null === 'object'. */
  export function productoDe(valor: Producto | string | null | undefined): Producto | null {
    return valor !== null && typeof valor === 'object' ? valor : null;
  }

  /** Validador de la línea: hay que ELEGIR un producto de la lista; escribir su nombre no basta. */
  export function productoElegido(control: AbstractControl): ValidationErrors | null {
    if (control.value === null || control.value === '') {
      return { required: true };
    }
    return productoDe(control.value) ? null : { productoNoElegido: true };
  }

  /** Validador del FormArray: el mismo producto no puede ir en dos líneas (se suma la cantidad). */
  export function sinProductosRepetidos(control: AbstractControl): ValidationErrors | null {
    const ids = (control as FormArray<LineaForm>).controls
      .map((linea) => productoDe(linea.controls.producto.value)?.id)
      .filter((id) => id !== undefined);
    return new Set(ids).size === ids.length ? null : { productoRepetido: true };
  }
  ```

- [ ] **E2.** En la clase, el `FormArray` empieza con **una** línea y lleva los validadores de "todo el detalle":

  ```ts
  export class VentaForm {
    private readonly fb = inject(NonNullableFormBuilder);
    private readonly productoService = inject(ProductoService);
    private readonly ventaService = inject(VentaService);
    private readonly notificacion = inject(NotificacionService);
    private readonly router = inject(Router);
    private readonly destroyRef = inject(DestroyRef);

    /** Opciones del autocomplete de cada línea (la clave es el FormGroup: sobrevive a quitar líneas). */
    private readonly opcionesPorLinea = new WeakMap<AbstractControl, WritableSignal<Producto[]>>();

    /**
     * Validators.required y no Validators.minLength(1): minLength NO valida valores "vacíos"
     * (un arreglo de largo 0 se considera vacío), así que un FormArray sin líneas pasaría.
     */
    protected readonly detalles = this.fb.array<LineaForm>([this.crearLinea()], {
      validators: [Validators.required, sinProductosRepetidos],
    });
    protected readonly form = this.fb.group({ detalles: this.detalles });

    protected readonly guardando = signal(false);
    protected readonly error = signal<string | null>(null);

    protected agregarLinea(): void {
      this.detalles.push(this.crearLinea());
    }

    protected quitarLinea(indice: number): void {
      this.detalles.removeAt(indice);
      this.detalles.markAsTouched(); // para que "Agrega al menos un producto" aparezca al quitar la última
    }
    // ...
  }
  ```

- [ ] **E3.** Cada línea nace con su validación (el autocomplete se agrega en el Bloque F):

  ```ts
  private crearLinea(): LineaForm {
    const linea: LineaForm = this.fb.group({
      producto: this.fb.control<Producto | string | null>(null, productoElegido),
      cantidad: this.fb.control<number | null>(1, [Validators.required, Validators.min(1), entero]),
    });
    // ... (Bloque F)
    return linea;
  }
  ```

- [ ] **E4.** Los mensajes, uno por error y en orden de prioridad:

  ```ts
  protected mensajeProducto(linea: LineaForm): string | null {
    const control = linea.controls.producto;
    if (control.hasError('required')) return 'Elige un producto.';
    if (control.hasError('productoNoElegido')) return 'Elige un producto de la lista.';
    if (control.hasError('servidor')) return control.getError('servidor');
    return null;
  }

  protected mensajeCantidad(linea: LineaForm): string | null {
    const control = linea.controls.cantidad;
    if (control.hasError('required')) return 'Obligatoria.';
    if (control.hasError('min')) return 'Debe ser mayor que 0.';
    if (control.hasError('entero')) return 'Debe ser un número entero.';
    if (control.hasError('servidor')) return control.getError('servidor');
    return null;
  }
  ```

> [!WARNING]
> **`typeof null === 'object'`** en JavaScript. Si `productoDe` solo preguntara `typeof valor === 'object'`, un control vacío (`null`) "tendría un producto" y `productoDe(null)!.id` reventaría al enviar. Por eso la condición es `valor !== null && typeof valor === 'object'`.

### Bloque F · Un `mat-autocomplete` por línea, con búsqueda en el servidor

- [ ] **F1.** Completa `crearLinea()`: cada línea tiene su propio signal de opciones, guardado en un `WeakMap` cuya clave es el `FormGroup` (al quitar la línea, el `FormGroup` deja de existir y su entrada se libera sola).

  ```ts
  const opciones = signal<Producto[]>([]);
  this.opcionesPorLinea.set(linea, opciones);

  // Autocomplete contra el servidor: GET /productos?q=... cuando el usuario deja de escribir.
  linea.controls.producto.valueChanges
    .pipe(
      filter((valor): valor is string => typeof valor === 'string'), // elegir una opción pone un Producto: no se busca
      map((texto) => texto.trim()),
      debounceTime(DEBOUNCE_PRODUCTO_MS),
      distinctUntilChanged(),
      switchMap((q) =>
        q
          ? this.productoService.buscar({ q, page: 0, size: 10, sort: 'nombre,asc' }).pipe(
              map((pagina) => pagina.content),
              catchError(() => of([])),
            )
          : of([]),
      ),
      takeUntilDestroyed(this.destroyRef),
    )
    .subscribe((productos) => opciones.set(productos));
  ```

  Y los dos ayudantes que usa la plantilla:

  ```ts
  protected opciones(linea: AbstractControl): Producto[] {
    return this.opcionesPorLinea.get(linea)?.() ?? [];
  }

  /** displayWith del mat-autocomplete: qué texto mostrar en el input cuando el valor es un Producto. */
  protected nombreDe(valor: Producto | string | null): string {
    return productoDe(valor)?.nombre ?? (valor as string | null) ?? '';
  }
  ```

> [!NOTE]
> `takeUntilDestroyed(this.destroyRef)` lleva el `DestroyRef` explícito porque `crearLinea()` también se llama desde `agregarLinea()`, **fuera** del contexto de inyección (el constructor). Sin él, Angular lanza `NG0203: takeUntilDestroyed() can only be used within an injection context`.

- [ ] **F2.** Crea `venta-form.html`. Lo esencial es la fila: `formArrayName` + `[formGroupName]="i"`, el autocomplete y los montos que vienen de `lineas()`:

  ```html
  <!-- formArrayName + [formGroupName]="i": cada fila es un FormGroup del FormArray "detalles". -->
  <div formArrayName="detalles">
    @for (linea of detalles.controls; track linea; let i = $index) {
      <div class="linea" [formGroupName]="i">
        <mat-form-field appearance="outline" subscriptSizing="dynamic">
          <mat-label>Producto</mat-label>
          <input
            matInput
            formControlName="producto"
            [matAutocomplete]="auto"
            placeholder="Escribe para buscar…"
            autocomplete="off"
          />
          <mat-autocomplete #auto="matAutocomplete" [displayWith]="nombreDe">
            @for (producto of opciones(linea); track producto.id) {
              <mat-option [value]="producto">
                <span class="opcion">
                  <span>{{ producto.nombre }}</span>
                  <small>
                    {{ producto.precio | currency: 'PEN' : 'S/ ' }} · stock {{ producto.stock }}
                  </small>
                </span>
              </mat-option>
            }
          </mat-autocomplete>
          @if (repetidas().has(i)) {
            <mat-hint class="aviso">Este producto ya está en otra línea.</mat-hint>
          }
          <mat-error>{{ mensajeProducto(linea) }}</mat-error>
        </mat-form-field>

        <span class="num monto">{{ lineas()[i]?.precio | currency: 'PEN' : 'S/ ' }}</span>

        <mat-form-field appearance="outline" subscriptSizing="dynamic">
          <mat-label>Cantidad</mat-label>
          <input matInput type="number" formControlName="cantidad" min="1" step="1" />
          @if (lineas()[i]?.excedeStock) {
            <mat-hint class="aviso">Solo hay {{ lineas()[i].producto?.stock }} en stock.</mat-hint>
          }
          <mat-error>{{ mensajeCantidad(linea) }}</mat-error>
        </mat-form-field>

        <span class="num monto">{{ lineas()[i]?.subtotal | currency: 'PEN' : 'S/ ' }}</span>

        <button
          matIconButton
          type="button"
          aria-label="Quitar línea"
          matTooltip="Quitar línea"
          (click)="quitarLinea(i)"
        >
          <mat-icon>delete</mat-icon>
        </button>
      </div>
    }
  </div>

  @if (detalles.hasError('required') && detalles.touched) {
    <p class="alerta-error" role="alert">Agrega al menos un producto a la venta.</p>
  }
  @if (detalles.hasError('productoRepetido')) {
    <p class="alerta-error" role="alert">
      Hay un producto repetido: deja una sola línea por producto y suma las cantidades.
    </p>
  }

  <div class="pie">
    <button matButton type="button" (click)="agregarLinea()">
      <mat-icon>add</mat-icon>
      Agregar producto
    </button>
    <div class="total">
      <span>Total</span>
      <strong>{{ total() | currency: 'PEN' : 'S/ ' }}</strong>
    </div>
  </div>
  <p class="nota">Total referencial: al registrar, el servidor recalcula con el precio vigente.</p>
  ```

  El resto (tarjeta, `<form [formGroup]="form" (ngSubmit)="guardar()">`, alerta de `error()`, barra de progreso y botones **Cancelar** / **Registrar venta**) sigue el mismo patrón que `producto-form.html`. La grilla de cada fila está en `venta-form.css`: `grid-template-columns: minmax(220px, 1fr) 100px 120px 110px 48px`.

> [!TIP]
> **Punto de control F.** Abre <http://localhost:4200/ventas/nueva> con la pestaña **Network** abierta. Entrar **no** hace ninguna petición (el formulario no precarga productos). Escribe "ag" en la línea 1: sale **una sola** petición, `GET /api/v1/productos?page=0&size=10&q=ag&sort=nombre,asc`, y aparece la opción con precio y stock:
>
> ![Formulario Nueva venta con "ag" escrito en la línea 1 y el panel del autocomplete mostrando "Agua mineral 625 ml, S/ 1.50 · stock 120"; precio, subtotal y total aún en S/ 0.00](img/semana-09/06-autocomplete.png)
>
> El precio sigue en S/ 0.00 porque todavía **no elegiste**: el control vale el string `"ag"`. Al hacer clic en la opción pasa a valer el objeto `Producto` y el input muestra su nombre gracias a `displayWith`.

### Bloque G · Cálculos con `toSignal` + `computed`

- [ ] **G1.** Agrega a la clase el puente y los tres `computed`:

  ```ts
  /** valueChanges -> signal: cada tecla, línea agregada o quitada recalcula los computed de abajo. */
  private readonly valorDetalles = toSignal(this.detalles.valueChanges, {
    initialValue: this.detalles.value,
  });

  /** Precio, subtotal y avisos por línea. El precio es el de la búsqueda: el servidor usa el vigente. */
  protected readonly lineas = computed(() =>
    this.valorDetalles().map((valor) => {
      const producto = productoDe(valor.producto);
      const cantidad =
        Number.isInteger(valor.cantidad) && valor.cantidad! > 0 ? valor.cantidad! : 0;
      const precio = producto?.precio ?? 0;
      return {
        producto,
        precio,
        subtotal: redondear(precio * cantidad),
        excedeStock: producto !== null && cantidad > producto.stock,
      };
    }),
  );

  protected readonly total = computed(() =>
    redondear(this.lineas().reduce((suma, linea) => suma + linea.subtotal, 0)),
  );

  /** Índices de las líneas que repiten un producto de una línea anterior. */
  protected readonly repetidas = computed(() => {
    const vistos = new Set<number>();
    const repetidas = new Set<number>();
    this.lineas().forEach((linea, i) => {
      if (!linea.producto) return;
      if (vistos.has(linea.producto.id)) repetidas.add(i);
      vistos.add(linea.producto.id);
    });
    return repetidas;
  });
  ```

  Y, fuera de la clase:

  ```ts
  /**
   * 6.9 * 3 = 20.700000000000003 en JavaScript (punto flotante). CurrencyPipe ya muestra 2 decimales,
   * pero se redondea a céntimos para que los signals guarden montos limpios (comparar, sumar, depurar).
   */
  function redondear(monto: number): number {
    return Math.round(monto * 100) / 100;
  }
  ```

> [!NOTE]
> Una cantidad inválida (vacía, `0`, `2.5`) cuenta como **0** para el subtotal: el total nunca muestra `NaN` mientras el usuario escribe. `initialValue` es obligatorio: `valueChanges` no emite hasta el primer cambio, y sin él `valorDetalles()` sería `undefined` al pintar.

> [!TIP]
> **Punto de control G.** Agua mineral × 3 y Gaseosa 1.5 L × 3 → subtotales **S/ 4.50** y **S/ 20.70**, total **S/ 25.20**. Ahora agrega Detergente 2 kg × 26 y, en una cuarta línea, otra vez Agua mineral: aparecen el aviso de stock, la marca de repetido y la alerta del `FormArray`. Pulsa **Registrar venta**: **no sale ningún `POST`** (el formulario es inválido por el repetido).
>
> ![Cuatro líneas: Agua mineral 3 (S/ 4.50), Gaseosa 3 (S/ 20.70), Detergente 26 con "Solo hay 25 en stock." (S/ 491.40) y otra vez Agua mineral con "Este producto ya está en otra línea."; alerta "Hay un producto repetido: deja una sola línea por producto y suma las cantidades." y Total S/ 518.10](img/semana-09/08-repetido-y-stock.png)
>
> Prueba también: **Registrar** sin elegir nada → *Elige un producto.*; escribir "agua" y no elegir la opción → *Elige un producto de la lista.*; cantidad `0` → *Debe ser mayor que 0.*; cantidad `2.5` → *Debe ser un número entero.*; quitar todas las líneas → *Agrega al menos un producto a la venta.*

### Bloque H · Enviar sin perder lo ingresado: 201, 400 por línea y 409

- [ ] **H1.** `guardar()` corta antes del HTTP si el formulario es inválido y arma un `VentaRequest` **solo** con `productoId` y `cantidad`:

  ```ts
  guardar(): void {
    this.error.set(null);
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    // Solo viajan productoId y cantidad: precio, subtotales y total los calcula el servidor.
    const request: VentaRequest = {
      detalles: this.detalles.controls.map((linea) => ({
        productoId: productoDe(linea.controls.producto.value)!.id,
        cantidad: linea.controls.cantidad.value!,
      })),
    };
    this.guardando.set(true);
    this.ventaService.crear(request).subscribe({
      next: (venta) => {
        this.notificacion.exito(`Venta N.º ${venta.id} registrada.`);
        this.router.navigate(['/ventas', venta.id]);
      },
      error: (err: HttpErrorResponse) => {
        // No se toca el formulario: el usuario corrige la cantidad y vuelve a enviar.
        this.guardando.set(false);
        this.mostrarErrorDelServidor(err);
      },
    });
  }
  ```

- [ ] **H2.** Los errores del servidor. Un `400` de Bean Validation trae rutas como `"detalles[1].cantidad"`: con una expresión regular se encuentra la línea y el control. Un `404` (producto borrado) o un `409` (stock) van a la alerta con el `message` real:

  ```ts
  private mostrarErrorDelServidor(err: HttpErrorResponse): void {
    const errores = apiErrorDe(err)?.errores ?? {};
    for (const [ruta, mensaje] of Object.entries(errores)) {
      const coincide = /^detalles\[(\d+)\]\.(\w+)$/.exec(ruta);
      const linea = coincide ? this.detalles.at(Number(coincide[1])) : null;
      const control =
        coincide?.[2] === 'productoId' ? linea?.controls.producto : linea?.controls.cantidad;
      control?.setErrors({ servidor: mensaje });
      control?.markAsTouched();
    }
    this.error.set(mensajeDeError(err, 'No se pudo registrar la venta.'));
  }
  ```

> [!TIP]
> **Punto de control H.** Quita la línea repetida y vuelve a **Registrar venta**. Sale `POST /api/v1/ventas`, el backend responde **409** y la pantalla **sigue en `/ventas/nueva`** con las tres líneas intactas:
>
> ![Formulario Nueva venta con la alerta roja "Stock insuficiente para Detergente 2 kg: disponible 25, solicitado 26" arriba; las líneas Agua mineral 3, Gaseosa 3 y Detergente 26 siguen ahí y el Total es S/ 516.60](img/semana-09/09-409-stock.png)
>
> En Oracle el stock **no cambió** (1: 120, 2: 60, 5: 25): el `ROLLBACK` de la semana 4 deshizo también los descuentos de Agua y Gaseosa. Cambia Detergente a **2** y registra: `POST` → **201**, snackbar *Venta N.º 7 registrada.* y la SPA navega a `/ventas/7`, que hace `GET /api/v1/ventas/7`. (En la verificación de la rama la base se reinició antes de esta prueba; si registraste la venta del Punto de control A, la tuya será la 8 o mayor. Desde aquí, cambia el 7 por tu número.) Ahora el stock es 1: 117, 2: 57, 5: 23.

> [!IMPORTANT]
> **¿Por qué el stock es un aviso y no un bloqueo?** El "stock 25" que muestra el aviso es el que devolvió la **búsqueda**, hace unos segundos. Mientras llenas el formulario, otra caja puede vender o un administrador puede reponer. Si bloquearas con ese dato, podrías impedir una venta válida o dejar pasar una inválida. La única verdad está en el `POST`, dentro de la transacción: si no alcanza, el backend responde **409** y nada se guarda.

### Bloque I · El detalle de la venta y la acción Anular

- [ ] **I1.** Crea `venta-detalle.ts`. El `:id` llega como `input()` (gracias a `withComponentInputBinding` de la semana 7), y al anular **se usa la respuesta del `PATCH`**: no hace falta otro `GET`.

  ```ts
  export class VentaDetalle implements OnInit {
    private readonly ventaService = inject(VentaService);
    private readonly dialog = inject(MatDialog);
    private readonly notificacion = inject(NotificacionService);

    /** Parámetro :id de la ruta (withComponentInputBinding). */
    readonly id = input.required<string>();

    protected readonly columnas = ['producto', 'precio', 'cantidad', 'subtotal'];
    protected readonly venta = signal<Venta | null>(null);
    protected readonly cargando = signal(false);
    protected readonly error = signal<string | null>(null);

    ngOnInit(): void {
      this.cargar();
    }

    anular(venta: Venta): void {
      const data: ConfirmDialogData = {
        titulo: 'Anular venta',
        mensaje:
          `¿Anular la venta N.º ${venta.id} por S/ ${venta.total.toFixed(2)}? ` +
          'El stock de sus productos se repondrá y la venta quedará como ANULADA.',
        textoConfirmar: 'Anular',
      };
      this.dialog
        .open(ConfirmDialog, { data })
        .afterClosed()
        .pipe(
          filter((confirmado) => confirmado === true),
          switchMap(() => this.ventaService.anular(venta.id)),
        )
        .subscribe({
          next: (anulada) => {
            this.venta.set(anulada); // la respuesta del PATCH ya trae el estado nuevo
            this.notificacion.exito(`Venta N.º ${anulada.id} anulada; stock repuesto.`);
          },
          error: (err: HttpErrorResponse) => {
            this.error.set(mensajeDeError(err, 'No se pudo anular la venta.'));
            this.cargar(); // 409: ya estaba anulada -> se muestra su estado real
          },
        });
    }

    private cargar(): void {
      this.cargando.set(true);
      this.ventaService.obtener(Number(this.id())).subscribe({
        next: (venta) => {
          this.venta.set(venta);
          this.cargando.set(false);
        },
        error: (err: HttpErrorResponse) => {
          this.error.set(mensajeDeError(err, 'No se pudo cargar la venta.'));
          this.cargando.set(false);
        },
      });
    }
  }
  ```

- [ ] **I2.** En `venta-detalle.html`, un `mat-table` de las líneas con **fila de pie** para el total y el botón solo si la venta está `REGISTRADA`:

  ```html
  <ng-container matColumnDef="subtotal">
    <th mat-header-cell *matHeaderCellDef class="num">Subtotal</th>
    <td mat-cell *matCellDef="let d" class="num">{{ d.subtotal | currency: 'PEN' : 'S/ ' }}</td>
    <td mat-footer-cell *matFooterCellDef class="num total">
      {{ venta.total | currency: 'PEN' : 'S/ ' }}
    </td>
  </ng-container>
  <!-- ... producto, precio y cantidad igual, con su <td mat-footer-cell> ("Total" en la primera) -->
  <tr mat-header-row *matHeaderRowDef="columnas"></tr>
  <tr mat-row *matRowDef="let fila; columns: columnas"></tr>
  <tr mat-footer-row *matFooterRowDef="columnas"></tr>
  ```

  ```html
  @if (venta.estado === 'REGISTRADA') {
    <mat-card-actions align="end">
      <button matButton="outlined" class="boton-anular" (click)="anular(venta)">
        <mat-icon>block</mat-icon>
        Anular venta
      </button>
    </mat-card-actions>
  }
  ```

  La cabecera de la tarjeta: `Venta N.º {{ venta.id }}` y `{{ venta.fecha | date: 'dd/MM/yyyy HH:mm' }} ·` con la etiqueta `.estado-venta`.

> [!TIP]
> **Punto de control I.** En `/ventas/7`: *Venta N.º 7 · 07/12/2026 17:43 · REGISTRADA*, tres líneas y el pie **Total S/ 63.00**. Clic en **Anular venta** → el diálogo dice *¿Anular la venta N.º 7 por S/ 63.00? El stock de sus productos se repondrá y la venta quedará como ANULADA.* → **Anular** → sale **un solo** `PATCH /api/v1/ventas/7/anular` (sin `GET` después), la etiqueta pasa a **ANULADA**, el botón desaparece y el snackbar dice *Venta N.º 7 anulada; stock repuesto.* Stock en Oracle: 1: 120, 2: 60, 5: 25. Y `/ventas/99` muestra *Venta no encontrada: 99*.

### Bloque J · La lista: filtros reactivos y un datepicker que habla peruano

- [ ] **J1.** Crea `core/i18n/fecha-adapter.ts`:

  ```ts
  /**
   * NativeDateAdapter muestra la fecha según el locale (es-PE: "1/11/2026"), pero al LEER lo escrito
   * usa Date.parse, que entiende "1/11/2026" como 11 de enero (formato de EE. UU.) y "30/11/2026" como
   * fecha inválida. Este adaptador lee día/mes/año, como se escribe en Perú.
   */
  @Injectable()
  export class FechaAdapter extends NativeDateAdapter {
    override parse(valor: unknown, formato?: object): Date | null {
      if (typeof valor === 'string') {
        const partes = /^(\d{1,2})\/(\d{1,2})\/(\d{4})$/.exec(valor.trim());
        if (partes) {
          const [dia, mes, anio] = partes.slice(1).map(Number);
          const fecha = new Date(anio, mes - 1, dia);
          // new Date(2026, 1, 31) "se desborda" al 3 de marzo: eso es una fecha inválida.
          return fecha.getMonth() === mes - 1 ? fecha : this.invalid();
        }
      }
      return super.parse(valor, formato);
    }
  }

  /**
   * Providers del datepicker en español (Perú). Se registran en los componentes que usan
   * mat-datepicker (no en app.config) para que el código viaje en sus chunks lazy.
   */
  export function provideFechasEs(): Provider[] {
    return [
      provideNativeDateAdapter(),
      { provide: DateAdapter, useClass: FechaAdapter },
      { provide: MAT_DATE_LOCALE, useValue: 'es-PE' },
    ];
  }
  ```

- [ ] **J2.** Crea `venta-list.ts` con `providers: [provideFechasEs()]` en el `@Component`. Los filtros son un `FormGroup`, y la lista se recarga cuando cambia un filtro **o** cuando alguien pide recargar (tras anular). Es el patrón de la semana 8 con `merge`:

  ```ts
  protected readonly filtros = this.fb.group({
    desde: this.fb.control<Date | null>(null),
    hasta: this.fb.control<Date | null>(null),
    estado: this.fb.control<EstadoVenta | null>(null),
  });

  protected readonly ventas = signal<Venta[]>([]);
  protected readonly cargando = signal(false);
  protected readonly error = signal<string | null>(null);

  private readonly recargar = new Subject<void>();

  constructor() {
    // Cambiar un filtro o pedir recarga -> GET /ventas. switchMap cancela la consulta anterior.
    merge(
      this.filtros.valueChanges.pipe(debounceTime(300)),
      this.recargar.pipe(map(() => this.filtros.value)),
    )
      .pipe(
        filter(() => this.filtros.valid), // fecha mal escrita (matDatepickerParse): no se consulta
        map((valor) => this.aFiltro(valor)),
        tap(() => {
          this.cargando.set(true);
          this.error.set(null);
        }),
        switchMap((filtro) =>
          this.ventaService.buscar(filtro).pipe(
            catchError((err: HttpErrorResponse) => {
              this.error.set(mensajeDeError(err, 'No se pudo cargar la lista de ventas.'));
              return of(null);
            }),
          ),
        ),
        takeUntilDestroyed(),
      )
      .subscribe((ventas) => {
        this.cargando.set(false);
        if (ventas) {
          this.ventas.set(ventas);
        }
      });
    this.cargar();
  }

  cargar(): void {
    this.recargar.next();
  }

  private aFiltro(valor: typeof this.filtros.value): VentaFiltro {
    return {
      estado: valor.estado ?? null,
      desde: valor.desde ? aFechaIso(valor.desde) : null,
      hasta: valor.hasta ? aFechaIso(valor.hasta) : null,
    };
  }
  ```

- [ ] **J3.** Anular desde la lista es igual que en el detalle, salvo el manejo del error. **Ojo con el orden**:

  ```ts
  error: (err: HttpErrorResponse) => {
    // 409: otra persona ya la anuló -> se refresca la lista para ver su estado real.
    // Primero recargar y DESPUÉS poner el error: la recarga limpia this.error al empezar.
    if (err.status === 409 || err.status === 404) {
      this.cargar();
    }
    this.error.set(mensajeDeError(err, 'No se pudo anular la venta.'));
  },
  ```

  En el `next` va `this.notificacion.exito(...)` y `this.cargar()`.

- [ ] **J4.** En `venta-list.html`, el rango de fechas y el estado:

  ```html
  <form class="filtros" [formGroup]="filtros">
    <mat-form-field appearance="outline" subscriptSizing="dynamic">
      <mat-label>Rango de fechas</mat-label>
      <mat-date-range-input [rangePicker]="rango">
        <input matStartDate formControlName="desde" placeholder="Desde" />
        <input matEndDate formControlName="hasta" placeholder="Hasta" />
      </mat-date-range-input>
      <mat-datepicker-toggle matIconSuffix [for]="rango" />
      <mat-date-range-picker #rango />
    </mat-form-field>

    <mat-form-field appearance="outline" subscriptSizing="dynamic">
      <mat-label>Estado</mat-label>
      <mat-select formControlName="estado">
        <mat-option [value]="null">Todos</mat-option>
        @for (estado of estados; track estado) {
          <mat-option [value]="estado">{{ estado }}</mat-option>
        }
      </mat-select>
    </mat-form-field>

    <button matButton type="button" (click)="limpiarFiltros()">Limpiar filtros</button>
  </form>
  ```

  La tabla (`mat-table [dataSource]="ventas()"`) tiene las columnas `id`, `fecha` (`date: 'dd/MM/yyyy HH:mm'`), `estado` (etiqueta `.estado-venta`), `lineas` (`venta.detalles.length`), `total` y `acciones`: **Ver detalle** siempre y **Anular** solo `@if (venta.estado === 'REGISTRADA')`. Las filas anuladas llevan `[class.fila-anulada]`.

> [!TIP]
> **Punto de control J.** En `/ventas`: las ventas más recientes primero; las de ejemplo van de la 6 a la 1 (la 3, *ANULADA*, sin botón Anular), y encima las que registraste hoy. **Estado = ANULADA** → `GET /api/v1/ventas?estado=ANULADA`. Abre el calendario: dice **DIC. 2026** y **D L M M J V S**. Escribe a mano `1/11/2026` – `30/11/2026` → `GET /api/v1/ventas?desde=2026-11-01&hasta=2026-11-30` y quedan las ventas 4, 3, 2 y 1. Para probar el 409: con la lista abierta, anula una venta por `curl` y luego intenta anularla desde la pantalla: alerta *La venta 8 ya está anulada* (con tu id) y la fila aparece como ANULADA.

### Bloque K · El reporte: tarjetas, top 5 y dos peticiones en paralelo

- [ ] **K1.** Crea `venta-reporte.ts` (también con `providers: [provideFechasEs()]`). El rango empieza en "del 1 del mes a hoy", y `forkJoin` lanza las dos peticiones **a la vez** y espera a que terminen ambas:

  ```ts
  /** Cuántos productos muestra el ranking. */
  export const LIMITE_TOP = 5;

  export class VentaReporte {
    private readonly fb = inject(NonNullableFormBuilder);
    private readonly ventaService = inject(VentaService);

    /** Por defecto: del 1 del mes actual a hoy. Ambas fechas son obligatorias en el backend. */
    protected readonly rango = this.fb.group({
      desde: this.fb.control<Date | null>(inicioDeMes(new Date()), Validators.required),
      hasta: this.fb.control<Date | null>(new Date(), Validators.required),
    });

    protected readonly reporte = signal<Reporte | null>(null);
    protected readonly top = signal<ProductoVendido[]>([]);
    protected readonly cargando = signal(false);
    protected readonly error = signal<string | null>(null);

    constructor() {
      this.rango.valueChanges
        .pipe(
          debounceTime(300),
          startWith(this.rango.value),
          filter(() => this.rango.valid), // rango incompleto (solo "desde") o fecha mal escrita
          map((valor) => ({ desde: aFechaIso(valor.desde!), hasta: aFechaIso(valor.hasta!) })),
          tap(() => {
            this.cargando.set(true);
            this.error.set(null);
          }),
          // Dos peticiones en paralelo; forkJoin espera a que terminen ambas.
          switchMap(({ desde, hasta }) =>
            forkJoin({
              reporte: this.ventaService.reporte(desde, hasta),
              top: this.ventaService.topProductos(desde, hasta, LIMITE_TOP),
            }).pipe(
              catchError((err: HttpErrorResponse) => {
                this.error.set(mensajeDeError(err, 'No se pudo cargar el reporte.'));
                return of(null);
              }),
            ),
          ),
          takeUntilDestroyed(),
        )
        .subscribe((resultado) => {
          this.cargando.set(false);
          if (resultado) {
            this.reporte.set(resultado.reporte);
            this.top.set(resultado.top);
          }
        });
    }
  }
  ```

- [ ] **K2.** En `venta-reporte.html`: el mismo `mat-date-range-input`, una nota con el rango, tres `mat-card` (**Ventas**, **Total vendido**, **Ticket promedio** desde `r.agregado`), una tabla **Top N productos** (`#`, Producto, Unidades, Total) y otra **Ventas del rango** con el número como enlace al detalle (`[routerLink]="['/ventas', v.id]"`). Los agregados **los calcula Oracle** con los endpoints de la semana 5; el navegador no suma nada.

> [!TIP]
> **Punto de control K.** En `/ventas/reporte` (el 7 de diciembre de 2026) salen en paralelo `GET /api/v1/ventas/reporte?desde=2026-12-01&hasta=2026-12-07` y `GET /api/v1/ventas/top-productos?desde=2026-12-01&hasta=2026-12-07&limite=5`, y en el menú solo se resalta **Reporte de ventas**:
>
> ![Reporte de ventas del 1/12/2026 al 7/12/2026: tarjetas Ventas 2, Total vendido S/ 87.10 y Ticket promedio S/ 43.55; Top 5 productos Lejía 1 L (5), Agua mineral 625 ml (4), Gaseosa 1.5 L (2), Azúcar rubia 1 kg (2) y Arroz extra 5 kg (1); y Ventas del rango 6 y 5](img/semana-09/15-reporte-diciembre.png)
>
> La venta 7 que registraste y anulaste **no cuenta**: el reporte solo suma ventas `REGISTRADA`. Si en tu base la dejaste registrada, verás *Ventas 3* y un total mayor. Cambia **desde** a `1/11/2026`: *Ventas 6 · Total vendido S/ 322.90 · Ticket promedio S/ 53.82* (la 3, anulada, tampoco cuenta).

### Bloque L · Pruebas, build y el presupuesto del bundle

- [ ] **L1.** La prueba más corta y más instructiva de la semana documenta la trampa de `minLength`:

  ```ts
  it('Validators.minLength(1) NO detecta un FormArray vacío; Validators.required sí', () => {
    const vacio = new FormArray<FormControl<number>>([]);
    expect(Validators.minLength(1)(vacio)).toBeNull(); // trata [] como "vacío" y no lo valida
    expect(Validators.required(vacio)).toEqual({ required: true });
  });
  ```

  Haz la mutación: cambia `Validators.required` por `Validators.minLength(1)` en `detalles` y corre las pruebas. Falla *sin líneas pide al menos un producto*:

  ```text
  AssertionError: expected 'Nueva ventaLa fecha, el número y el e…' to contain 'Agrega al menos un producto a la vent…'
  ```

  Otros trucos de los specs: el autocomplete se prueba con `input.focus()` + evento `input`, se espera `DEBOUNCE_PRODUCTO_MS + 50` ms de verdad (la app es *zoneless*) y se hace clic en la `mat-option` buscada en **`document`** (el panel vive en el overlay). Para llenar líneas rápido: `fixture.componentInstance['detalles'].at(i).setValue({ producto, cantidad })`. El reporte usa un reloj falso: `vi.useFakeTimers({ toFake: ['Date'] })` + `vi.setSystemTime(new Date(2026, 11, 7, 10, 0))`.

- [ ] **L2.** Corre todo:

  ```bash
  npx ng test --watch=false
  npx ng build
  ```

  Con las cuatro pantallas nuevas, el build avisa:

  ```text
  main-DK5L72TV.js | main | 499.54 kB | 122.36 kB
                   | Initial total | 508.15 kB | 123.77 kB
  ▲ [WARNING] bundle initial exceeded maximum budget. Budget 500.00 kB was not met by 8.15 kB with a total of 508.15 kB.
  ```

  Es el aviso que anunció la semana 8. Antes de subir el límite, **diagnostica**: `npx ng build --stats-json` y compara los `inputs` de `main` con los de la semana 8. El mayor aumento es `+11503 B` de `@angular/common/fesm2022/_common_module-chunk.mjs`: el formateador de fechas del **`DatePipe`**, que usan los chunks lazy de ventas pero esbuild deja en `main` porque pertenece a un módulo que `main` ya incluye. No hay nada mal importado. Decisión: en `angular.json`, `"maximumWarning": "500kB"` → **`"550kB"`** (el error sigue en 1 MB), justificado en `sales-frontend/README.md`. Lo que viaja por la red son ≈124 kB comprimidos.

> [!TIP]
> **Punto de control L.** **17 archivos, 78 pruebas** (48 de la semana 8 + 30 nuevas: 10 del formulario, 7 del servicio, 5 de la lista, 2 del detalle, 1 del reporte, 4 del adaptador de fechas y la del menú en `/ventas/reporte`):
>
> ```text
>  Test Files  17 passed (17)
>       Tests  78 passed (78)
> ```
>
> Y el build, sin warnings:
>
> ```text
> Initial chunk files | Names          |  Raw size | Estimated transfer size
> main-5U7F5KSH.js    | main           | 499.54 kB |               122.40 kB
> styles-…css         | styles         |   8.62 kB |                 1.41 kB
>                     | Initial total  | 508.15 kB |               123.81 kB
> Lazy chunk files
> chunk-…js           | venta-form     |  29.71 kB |                 8.92 kB
> chunk-…js           | venta-list     |   8.95 kB |                 3.19 kB
> chunk-…js           | venta-reporte  |   8.78 kB |                 2.86 kB
> ```

## 🆘 ¿Te atascaste?

<details>
<summary><b>Borro todas las líneas, pulso Registrar y el formulario se envía (o no sale ningún mensaje)</b></summary>

Pusiste `Validators.minLength(1)` en el `FormArray`. `minLength` no valida valores vacíos y para Angular `[]` es vacío, así que devuelve `null`. Usa `Validators.required`. Si el `POST` llega a salir, el backend lo frena con `400 {"errores":{"detalles":"La venta debe tener al menos un detalle"}}`, pero el usuario no debería llegar ahí. Si el mensaje no aparece aunque el validador esté bien, falta `this.detalles.markAsTouched()` en `quitarLinea` (la plantilla lo muestra solo con `detalles.touched`).
</details>

<details>
<summary><b><code>POST /ventas/7/anular</code> devuelve un <code>"trace"</code> de 50 líneas</b></summary>

Falta el handler de `HttpRequestMethodNotSupportedException` del Bloque B. Sin él responde el `/error` de Spring Boot y DevTools incluye el stack trace en desarrollo. Con el handler: `405 "El método POST no está permitido en esta ruta; usa PATCH"` y la cabecera `Allow: PATCH`. Y recuerda: el endpoint es **PATCH**.
</details>

<details>
<summary><b>Escribo <code>1/11/2026</code> – <code>30/11/2026</code> en el rango y no sale ninguna petición</b></summary>

Estás usando `provideNativeDateAdapter()` solo. Lee con `Date.parse` (formato de EE. UU.): `30/11/2026` es inválida, el control queda con el error `matDatepickerParse`, `filtros.valid` es `false` y el `filter` no deja pasar la consulta. Con ese adaptador, `11/1/2026` – `11/30/2026` sí funcionaba. Registra `provideFechasEs()` en `providers` del **componente** (Bloque J). Después del arreglo, `1/11/2026 30/11/2026` → `GET ...desde=2026-11-01&hasta=2026-11-30`, y `11/1/2026 11/30/2026` → no consulta (mes 30 no existe).
</details>

<details>
<summary><b>El rango que elegí viaja con un día de más</b></summary>

Estás armando la fecha con `fecha.toISOString().slice(0, 10)`. `toISOString` convierte a **UTC**: en Perú (UTC-5), cualquier fecha a partir de las 19:00 sale como el día siguiente. Usa `aFechaIso` (Bloque C), que usa `getFullYear`, `getMonth` y `getDate` locales.
</details>

<details>
<summary><b>En una prueba, <code>new FechaAdapter('es-PE')</code> da <code>TS2554: Expected 0 arguments, but got 1</code></b></summary>

En Angular Material 22 el adaptador obtiene el locale con `inject()`, no por constructor. Obtenlo de `TestBed`: `TestBed.configureTestingModule({ providers: provideFechasEs() })` y `adapter = TestBed.inject(DateAdapter)`. Ojo también: `parse()` exige **dos** argumentos (`adapter.parse('1/11/2026', null)`); con uno solo, *An argument for 'parseFormat' was not provided*.
</details>

<details>
<summary><b><code>ng build</code> avisa <code>bundle initial exceeded maximum budget ... by 8.15 kB</code></b></summary>

Es el aviso anunciado en la semana 8. Revisa con `npx ng build --stats-json` que no importaste algo pesado en `app.config.ts` (por ejemplo, el datepicker). Si lo nuevo en `main` es código compartido (como el `DatePipe`), sube `maximumWarning` a `550kB` y deja la justificación en el README (Bloque L). Si en cambio registraste `provideFechasEs()` en `app.config.ts`, muévelo a `providers` de `VentaList` y `VentaReporte`.
</details>

<details>
<summary><b>El <code>POST</code> devolvió el id 68, no el 7</b></summary>

No es un error. La identidad de Oracle reserva números de a 20 (`CACHE 20`) y las pruebas de integración (`VentaAnularTest` crea y borra una venta) consumen ids. Los ids identifican, no cuentan. Usa el que devolvió el backend.
</details>

<details>
<summary><b>Al anular desde la lista con un 409, la alerta aparece y desaparece al instante</b></summary>

Pusiste `this.error.set(mensaje)` y **después** `this.cargar()`. La recarga pasa por el `tap` que hace `error.set(null)` al empezar, así que borra el mensaje. Recarga primero y pon el error después (Bloque J3). Este bug lo atrapó la prueba *un 409 (ya anulada por otra persona) muestra el mensaje del backend y refresca*.
</details>

<details>
<summary><b>Elijo un producto y el precio sigue en S/ 0.00</b></summary>

El control tiene un **string**, no un `Producto`: escribiste el nombre completo pero no hiciste clic en la opción, o la `mat-option` tiene `[value]="producto.id"` o `[value]="producto.nombre"`. Debe ser `[value]="producto"` (el objeto) con `[displayWith]="nombreDe"` en el `mat-autocomplete`. Al enviar, el validador muestra *Elige un producto de la lista.*
</details>

<details>
<summary><b>El autocomplete funciona en la primera línea pero no en las que agrego</b></summary>

Si ves `NG0203: takeUntilDestroyed() can only be used within an injection context`, te falta pasar `this.destroyRef` a `takeUntilDestroyed`: `agregarLinea()` corre en un clic, no en el constructor. Si no hay error pero tampoco opciones, revisa que la plantilla use `opciones(linea)` (el signal de **esa** línea) y no un signal compartido.
</details>

<details>
<summary><b>Después de un error, el autocomplete de una línea ya no busca nunca más</b></summary>

El `catchError` está **fuera** del `switchMap`: el primer error (backend caído un momento) completa el flujo de `valueChanges` de esa línea. Ponlo dentro, envolviendo solo `productoService.buscar(...)`, y devuelve `of([])`. Es la misma regla de la semana 8.
</details>

<details>
<summary><b>Abro <code>/ventas/nueva</code> y sale "No se pudo cargar la venta" (o un detalle vacío)</b></summary>

La ruta `ventas/:id` está **antes** que `ventas/nueva` en `app.routes.ts`. El router prueba en orden y toma "nueva" como un id (`Number('nueva')` es `NaN`). Pon las rutas fijas (`nueva`, `reporte`) antes de `:id`.
</details>

<details>
<summary><b>En <code>/ventas/reporte</code> se resaltan dos opciones del menú</b></summary>

Sigues usando `routerLinkActive`, que marca toda opción cuya ruta sea prefijo de la URL: `/ventas` lo es de `/ventas/reporte`. Usa el `computed` `rutaActiva` del Bloque D (la ruta más larga gana).
</details>

<details>
<summary><b>Mi prueba e2e hace clic en "Anular" pero no sale el <code>PATCH</code></b></summary>

Con selectores por texto es fácil hacer clic en el botón **de la tarjeta** ("Anular venta", que sigue detrás del diálogo) en vez del botón **del diálogo**. Pasó en la verificación de la rama. Busca el botón dentro de `mat-dialog-container`.
</details>

## 🏆 Retos por niveles

### 🥉 Básico · Unidades en el pie del formulario

Junto al total, muestra un resumen como **"3 líneas · 8 unidades"** que se actualice mientras el usuario escribe. Las cantidades inválidas no suman.

<details>
<summary>Pista</summary>

Otro `computed` sobre `valorDetalles()`, con la misma regla que usa `lineas()` para la cantidad.
</details>

<details>
<summary>Solución</summary>

En `venta-form.ts`:

```ts
protected readonly unidades = computed(() =>
  this.valorDetalles().reduce(
    (suma, valor) =>
      suma + (Number.isInteger(valor.cantidad) && valor.cantidad! > 0 ? valor.cantidad! : 0),
    0,
  ),
);
```

En `venta-form.html`, dentro de `.total`:

```html
<small>{{ detalles.length }} líneas · {{ unidades() }} unidades</small>
```

Con Agua × 3, Gaseosa × 3 y Detergente × 2: *3 líneas · 8 unidades*. Una prueba: llena dos líneas con `setValue` y verifica el texto.
</details>

### 🥈 Intermedio · Unir las líneas repetidas con un clic

Cuando aparece la alerta de producto repetido, ofrece un botón **Unir líneas** que sume las cantidades en la primera línea de cada producto y quite las demás.

<details>
<summary>Pista</summary>

Recorre `detalles.controls` con un `Map<number, LineaForm>` (id del producto → primera línea). Cuidado al quitar elementos de un arreglo mientras lo recorres: no avances el índice cuando haces `removeAt`.
</details>

<details>
<summary>Solución</summary>

```ts
protected unirRepetidas(): void {
  const primeras = new Map<number, LineaForm>();
  let i = 0;
  while (i < this.detalles.length) {
    const linea = this.detalles.at(i);
    const producto = productoDe(linea.controls.producto.value);
    const primera = producto ? primeras.get(producto.id) : undefined;
    if (producto && primera) {
      const suma = (primera.controls.cantidad.value ?? 0) + (linea.controls.cantidad.value ?? 0);
      primera.controls.cantidad.setValue(suma);
      this.detalles.removeAt(i); // no se avanza: el siguiente ocupó la posición i
    } else {
      if (producto) primeras.set(producto.id, linea);
      i++;
    }
  }
}
```

```html
@if (detalles.hasError('productoRepetido')) {
  <p class="alerta-error" role="alert">
    Hay un producto repetido: deja una sola línea por producto y suma las cantidades.
    <button matButton type="button" (click)="unirRepetidas()">Unir líneas</button>
  </p>
}
```

Con la pantalla del Bloque G (Agua 3 y Agua 1): queda una sola línea de Agua con **4**, el total no cambia (S/ 518.10) y la alerta desaparece porque `sinProductosRepetidos` vuelve a dar `null`.
</details>

### 🥇 Avanzado · No perder una venta a medio llenar

Si el usuario tiene líneas cargadas y hace clic en otra opción del menú, pregúntale con el `ConfirmDialog` si quiere salir sin registrar. Después de registrar (201) **no** debe preguntar.

<details>
<summary>Pista</summary>

Un guard funcional `CanDeactivateFn<VentaForm>` en la ruta `ventas/nueva`. El componente expone un método público que dice si se puede salir (`form.dirty` y una bandera que se activa en el `next` del `crear`). Un guard puede devolver `true` o un `Observable<boolean>`.
</details>

<details>
<summary>Solución</summary>

En `venta-form.ts`:

```ts
private registrada = false;

/** Lo consulta el guard confirmarSalida. */
puedeSalir(): boolean {
  return this.registrada || !this.form.dirty;
}
// en guardar(), dentro de next y antes de navigate:
//   this.registrada = true;
```

`features/ventas/confirmar-salida.guard.ts`:

```ts
import { inject } from '@angular/core';
import { CanDeactivateFn } from '@angular/router';
import { MatDialog } from '@angular/material/dialog';
import { map } from 'rxjs';
import { ConfirmDialog, ConfirmDialogData } from '../../shared/confirm-dialog/confirm-dialog';
import type { VentaForm } from './venta-form';

export const confirmarSalida: CanDeactivateFn<VentaForm> = (formulario) => {
  if (formulario.puedeSalir()) {
    return true;
  }
  const data: ConfirmDialogData = {
    titulo: 'Salir sin registrar',
    mensaje: 'La venta tiene líneas sin registrar. Si sales, se perderán.',
    textoConfirmar: 'Salir',
  };
  return inject(MatDialog)
    .open(ConfirmDialog, { data })
    .afterClosed()
    .pipe(map((confirmado) => confirmado === true));
};
```

En `app.routes.ts`, en la ruta `ventas/nueva`: `canDeactivate: [confirmarSalida]`. El `import type` evita que el guard arrastre el componente al bundle inicial. Pruebas mínimas: con una línea llena, navegar a `/ventas` abre el diálogo y "Cancelar" mantiene la URL; tras un `201` simulado, navega sin diálogo.
</details>

## ✅ Autoevaluación

<details>
<summary><b>1. El formulario calcula el total. ¿Por qué el <code>POST</code> no lo envía, ni los precios?</b></summary>

Porque el cliente no es confiable: cualquiera puede llamar al endpoint con `curl` y mandar `"precioUnitario": 0.01`. El backend toma el precio **vigente** de cada producto, calcula subtotales y total dentro de la transacción y lo devuelve en el `201`. El total del formulario es referencial (por eso dice "el servidor recalcula con el precio vigente").
</details>

<details>
<summary><b>2. ¿Por qué el <code>FormArray</code> usa <code>Validators.required</code> y no <code>Validators.minLength(1)</code>?</b></summary>

Porque `minLength` (y `maxLength`) no validan valores vacíos, y un arreglo de largo 0 cuenta como vacío: `Validators.minLength(1)([])` devuelve `null`, es decir, válido. `Validators.required` sí devuelve `{ required: true }` para `[]`. La prueba de la rama lo deja documentado y la mutación lo confirma.
</details>

<details>
<summary><b>3. El formulario ya sabe que Detergente tiene 25. ¿Por qué solo avisa en vez de bloquear cuando piden 26?</b></summary>

Porque ese 25 es una foto de cuando se hizo la búsqueda. Mientras se llena el formulario el stock puede cambiar (otra venta, una reposición). La verdad está en el backend, dentro de la transacción del `POST`: si no alcanza, responde `409 "Stock insuficiente para Detergente 2 kg: disponible 25, solicitado 26"`, hace `ROLLBACK` y la SPA muestra el mensaje **sin borrar** lo ingresado.
</details>

<details>
<summary><b>4. ¿Por qué anular es <code>PATCH /ventas/{id}/anular</code> y no <code>DELETE /ventas/{id}</code>? ¿Qué pasa si se anula dos veces?</b></summary>

Porque la venta no desaparece: cambia su estado a `ANULADA` y queda como historial (y el reporte la excluye porque filtra `REGISTRADA`). `PATCH` es un cambio parcial; `DELETE` sería borrar y `PUT` reemplazar el recurso completo. La segunda anulación responde `409 "La venta N ya está anulada"` sin reponer nada: si se repusiera de nuevo, el stock quedaría inflado.
</details>

<details>
<summary><b>5. Escribes <code>1/11/2026</code> en el datepicker. ¿Qué entiende <code>NativeDateAdapter</code>, qué entiende <code>FechaAdapter</code> y cómo viaja al backend?</b></summary>

`NativeDateAdapter` lee con `Date.parse` (formato de EE. UU.): 11 de enero de 2026. `FechaAdapter` lee día/mes/año: 1 de noviembre. Al backend viaja como `desde=2026-11-01`, armado por `aFechaIso` con la fecha **local** (no con `toISOString`, que pasa a UTC y en Perú puede correr un día).
</details>

## 🏠 Actividad autónoma (1.5 h)

**Demuestra que la venta es una sola transacción de punta a punta, desde la pantalla hasta Oracle.**

Entrega en tu repositorio, en `sales-frontend/EVIDENCIAS-semana-09.md`:

- [ ] **Registrar con 409 y con 201:** captura del formulario con la alerta del 409 y las líneas intactas, y del detalle de la venta registrada. Al lado, el `SELECT ID, STOCK FROM PRODUCTOS` antes, después del 409 (sin cambios) y después del 201.
- [ ] **Anular:** el `PATCH` en la pestaña Network (uno solo, sin `GET` después), el `SELECT` del stock repuesto y la línea `Venta anulada id=...` del log. Luego provoca el 409 de "ya está anulada" desde la lista (anulando antes por `curl`).
- [ ] **Validaciones:** una tabla `Qué haces | Mensaje en pantalla | ¿Sale petición?` con al menos: Registrar sin elegir, escribir sin elegir, cantidad 0, cantidad 2.5, producto repetido, quitar todas las líneas, cantidad mayor que el stock.
- [ ] **Network del autocomplete:** captura escribiendo "deter" rápido: debe verse **una** petición.
- [ ] **Fechas:** el `GET` que sale al escribir `1/11/2026` – `30/11/2026` en la lista y, si quieres, el que salía con `provideNativeDateAdapter()` solo.
- [ ] **Pruebas y build:** `Tests 78 passed (78)`, el `Initial total` de tu build y un párrafo que justifique tu decisión sobre el presupuesto.
- [ ] **Para pensar** (un párrafo): dos cajeros venden el último Detergente al mismo tiempo. ¿Qué evita que el stock quede en -1? ¿Qué vería cada uno en su pantalla?

## 🏁 Cierre

**Ya sé hacer…**

- [ ] Modelar un formulario cabecera–detalle con un `FormArray` de `FormGroup` tipados que crece y se encoge.
- [ ] Usar un `mat-autocomplete` por línea que busca en el servidor con `debounceTime` + `switchMap`, y guardar el objeto elegido con `displayWith`.
- [ ] Calcular subtotales y total con `toSignal` + `computed`, redondeando a céntimos.
- [ ] Escribir validadores de control y de `FormArray`, y explicar por qué `minLength(1)` no detecta un arreglo vacío.
- [ ] Distinguir un aviso de un bloqueo, y mostrar un `409` del backend sin perder lo ingresado.
- [ ] Anular una venta con `PATCH` en una transacción que repone el stock, y responder `405` sin stack trace.
- [ ] Filtrar por rango de fechas con `mat-date-range-input`, un `DateAdapter` en español de Perú y fechas `yyyy-MM-dd` locales.
- [ ] Combinar dos peticiones en paralelo con `forkJoin` para un reporte.

**Guarda tu avance:**

```bash
git add sales-frontend sales-backend
git commit -m "Semana 9: formulario cabecera–detalle de ventas, anulación con reposición de stock y reporte"
git push
```

Compara tu trabajo con la solución: `git fetch origin && git diff origin/semana-09 -- sales-frontend/src sales-backend/src`.

**La próxima semana:** **seguridad del backend con JWT y roles**. Hoy cualquiera que conozca la URL puede registrar o anular una venta. Vas a agregar Spring Security, un login que entrega un token JWT y reglas por rol (por ejemplo, que solo un administrador pueda anular).
