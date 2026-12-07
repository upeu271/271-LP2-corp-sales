# Semana 8 · CRUD de tablas dependientes

<!-- gen:encabezado -->
| Unidad | Semana | Fecha | Rama de inicio | Rama de llegada | Tiempo total |
|---|:---:|---|---|---|---|
| 2. Frontend SPA empresarial seguro | 8 de 16 | 03-05-2027 | [`semana-07`](https://github.com/upeu271/271-LP2-corp-sales/tree/semana-07) | [`semana-08`](https://github.com/upeu271/271-LP2-corp-sales/tree/semana-08) | 4 h (2 h teoría + 2 h práctica) + 1.5 h autónomas |
<!-- /gen:encabezado -->

<!-- gen:meditacion -->
## 🙏 Meditación (3–5 min) · Permanecer en la vid

> **Juan 15:5 (RVR1960).** «Yo soy la vid, vosotros los pámpanos; el que permanece en mí, y yo en él, éste lleva mucho fruto; porque separados de mí nada podéis hacer.»

Un pámpano (una rama) no produce fruto por esfuerzo propio: lo produce porque está unido a la vid que le da vida. Si se separa, se seca. Jesús usa esta imagen para hablar de una dependencia que no humilla, sino que da vida.

Esta semana trabajas con tablas dependientes: un producto depende de su categoría. Por eso la lista desplegable solo ofrece categorías existentes, y por eso el sistema impide eliminar una categoría que todavía tiene productos. Romper una dependencia sin cuidado deja "ramas secas": registros huérfanos que ya no tienen sentido.

En la vida espiritual, el mensaje es similar. Hay dependencias sanas que nos sostienen: la relación con Dios, la familia, la comunidad. Reconocer que no lo hacemos todo solos no es debilidad; es sabiduría. Los mejores profesionales también saben de qué dependen y cuidan esas conexiones.

**Para dialogar:** ¿De qué o de quién dependes para "llevar fruto" este ciclo? ¿Cómo cuidas esa conexión?

**Para esta semana:** Prueba eliminar una categoría con productos y verifica que el sistema lo impida con un mensaje claro.

<sub>Esta meditación forma parte de las [16 meditaciones del curso](../meditaciones.md).</sub>
<!-- /gen:meditacion -->

## 🎯 Meta de hoy

La semana pasada la SPA aprendió a hablar con **una** tabla: `CATEGORIAS`. Hoy construyes la pantalla de **productos**, que **depende** de categorías: cada producto pertenece a una categoría (FK `ID_CATEGORIA`) y no puede existir sin ella. Eso cambia tres cosas en el frontend:

- **Leer:** el backend devuelve el producto con su categoría **anidada** (`"categoria": {"id": 1, "nombre": "Bebidas"}`) y la lista no es un arreglo, sino una **página** (`PaginaResponse` de la semana 5). La tabla se **pagina, ordena y filtra en el servidor**.
- **Escribir:** el formulario muestra el **nombre** de la categoría en un `mat-select`, pero envía solo su **id** (`categoriaId`), que es lo que espera `ProductoRequest`.
- **Borrar:** un producto que ya aparece en una venta no se puede eliminar. El backend tiene que decirlo claro, con un `409`, y la pantalla tiene que mostrarlo tal cual.

Al terminar vas a tener:

- Los modelos `Producto`, `ProductoRequest`, **`Pagina<T>`** (espejo de `PaginaResponse<T>`) y `ProductoFiltro`, y un `ProductoService.buscar(filtro)` que arma `HttpParams` **solo con los parámetros que tienen valor**.
- Una lista con **`mat-table` + `mat-sort` + `mat-paginator`** que pide al servidor **solo la página que se ve**, una **búsqueda con `debounceTime` + `switchMap`** (escribir "ja" dispara **una sola** petición), un **filtro por categoría** con `mat-select` y un aviso de **stock bajo**.
- Un formulario de alta y edición con la categoría en un `mat-select`, un **validador propio `entero`** para el stock y los errores del servidor en su sitio: **400** bajo cada campo, **404** si la categoría desapareció y **409** en una alerta.
- **Dos bugs reales del backend** corregidos al probar el frontend: el `409` genérico (y un log que mentía) al eliminar un producto con ventas, y un `{"stock": 2.5}` que se guardaba como `2`.

Partes de la rama `semana-07` y llegas a la rama `semana-08`. Casi todo lo nuevo vive en `sales-frontend/`; en `sales-backend/` cambian **un método** y **una línea** de `application.yml`.

## 🔥 Reto de arranque

Con la pantalla de productos recién hecha, un compañero intenta eliminar "Agua mineral 625 ml". La alerta dice:

```text
La operación entra en conflicto con los datos existentes
```

Y el log del backend, con el mismo `X-Trace-ID` del navegador, dice esto (en este orden):

```text
17:21:06.192 [3739f682-…] INFO  p.e.u.s.c.p.s.ProductoServiceImpl - Producto eliminado id=1
17:21:06.197 [3739f682-…] WARN  org.hibernate.orm.jdbc.error - ORA-02292: restricción de integridad (SALES_APP.FK_DETALLE_VENTAS_PRODUCTO) violada - registro secundario encontrado
17:21:06.200 [3739f682-…] WARN  p.e.u.s.e.GlobalExceptionHandler - Restricción de base de datos violada: ORA-02292: ...
```

Piensa en parejas durante 3 minutos:

1. El log dice `Producto eliminado id=1`… y **5 ms después** Oracle rechaza el `DELETE`. ¿Se eliminó o no? ¿Cómo puede el log escribir "eliminado" **antes** de que la base de datos responda?
2. Con categorías (semana 3) el backend preguntaba antes de borrar: `countByCategoriaId(1) = 3` → 409 con mensaje claro. ¿Por qué no hacer lo mismo aquí con un `ventaRepository.countBy...`? Pista: ¿qué módulo depende de cuál?
3. El usuario lee "La operación entra en conflicto con los datos existentes". ¿Qué debería leer?

> [!NOTE]
> Vas a corregir este bug en el Bloque F. La lección de fondo: en JPA, **`delete()` y `save()` no ejecutan el SQL en el momento**; lo encolan hasta el `commit` o hasta un `flush()`.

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

**Tabla dependiente = tabla hija con FK.** `PRODUCTOS.ID_CATEGORIA` apunta a `CATEGORIAS.ID`. En la SPA eso se nota en dos direcciones:

| Dirección | Qué viaja | Modelo TypeScript |
|---|---|---|
| Backend → SPA (`GET`) | El producto con la categoría **anidada y resumida**: `{"id":1,"nombre":"Agua mineral 625 ml","precio":1.50,"stock":120,"categoria":{"id":1,"nombre":"Bebidas"}}` | `Producto` con `categoria: CategoriaResumen` |
| SPA → Backend (`POST`/`PUT`) | Solo el **id** del padre: `{"nombre":"...","precio":7.5,"stock":5,"categoriaId":4}` | `ProductoRequest` con `categoriaId: number` |

El usuario nunca escribe un id: elige "Lácteos" en un `mat-select` cuyas opciones son `<mat-option [value]="categoria.id">{{ categoria.nombre }}</mat-option>`. **Muestra el nombre, guarda el id.** Para editar, basta con poner `categoriaId: producto.categoria.id` en el formulario y el `mat-select` preselecciona la opción con ese valor.

**Paginación en el cliente vs. en el servidor.** En categorías (4 filas) la tabla recibía **todo** el arreglo. Con productos eso no escala: en un minimarket real hay miles. Desde la semana 5 el backend ya pagina:

```text
GET /api/v1/productos?page=1&size=5&sort=precio,desc
→ {"content":[...3 productos...],"page":1,"size":5,"totalElements":8,"totalPages":2,"first":false,"last":true}
```

| | En el cliente (`MatTableDataSource` + `.paginator` + `.sort`) | En el servidor (lo de hoy) |
|---|---|---|
| Qué descarga | Todas las filas | Solo la página visible |
| Quién ordena y filtra | El navegador, en memoria | Oracle (`ORDER BY`, `WHERE`, `OFFSET/FETCH`) |
| `mat-paginator [length]` | `datos.length` | `totalElements` que manda el backend |
| Cada clic en la flecha o en el encabezado | No hace HTTP | Hace **un `GET`** nuevo |

Por eso hoy la tabla recibe solo `productos()` (la página actual) y el paginador recibe `[length]="totalElementos()"`. El `pageIndex` de `mat-paginator` **empieza en 0**, igual que `page` de Spring Data: se pasan sin sumar ni restar.

**`Pagina<T>`: un genérico, como en Java.** `PaginaResponse<T>` del backend tiene su espejo en TypeScript, `Pagina<T>`. Hoy se usa como `Pagina<Producto>`; cualquier otro endpoint paginado que consumas después lo reutiliza sin escribir otro modelo.

**El estado de la consulta en un solo signal.** Página, tamaño, orden, texto y categoría viven juntos en `filtro = signal<ProductoFiltro>(...)`. Cada control de la pantalla solo **cambia una parte** (`aplicar({ page: 1 })`) y pide recargar. Así el `GET` siempre lleva **todos** los criterios: si estás en la página 2 ordenada por precio y eliges "Limpieza", la URL conserva el orden y vuelve a `page=0`.

**RxJS para no inundar al servidor.**

| Operador | Problema que resuelve |
|---|---|
| `debounceTime(300)` | Escribir "jabón" son 5 teclas: sin él serían 5 `GET`. Espera 300 ms de silencio y emite solo el último texto. |
| `distinctUntilChanged()` | Si el texto (ya recortado con `trim`) no cambió, no repite la consulta: "ja" → "ja " no hace HTTP. |
| `switchMap` | Si sale una consulta nueva mientras la anterior sigue en vuelo, **cancela** la anterior. Evita que una respuesta vieja y lenta pise a la nueva. |
| `catchError` **dentro** del `switchMap` | Un error (backend caído) se convierte en `of(null)` y el flujo sigue vivo. Si lo pones **afuera**, el primer error mata el `Subject` y la lista no vuelve a cargar nunca. |

**El servidor sigue siendo la fuente de verdad.** El formulario repite las reglas de `ProductoRequest` (`@NotBlank @Size(max=120)` → `required` + `maxLength(120)`; `@DecimalMin("0")` → `min(0)`; `@PositiveOrZero Integer stock` → `min(0)` + **`entero`**; `@NotNull categoriaId` → `required`) para avisar antes. Pero el backend decide: si responde **400** con `errores`, cada mensaje va bajo su campo (los nombres coinciden con los `formControlName`); si responde **404** (la categoría se borró mientras llenabas el formulario) o **409**, la pantalla muestra su `message` **tal cual**, sin adivinar.

**Lo que construyes hoy** (componentes, servicio y modelos del frontend):

```mermaid
classDiagram
    direction LR
    class ProductoList {
        <<component>>
        #filtro: WritableSignal~ProductoFiltro~
        #productos: WritableSignal~Producto[]~
        #totalElementos: WritableSignal~number~
        #categorias: WritableSignal~Categoria[]~
        #stockBajo: WritableSignal~Producto[]~
        #idsStockBajo: Signal~Set~
        #busqueda: FormControl~string~
        -consultas: Subject~ProductoFiltro~
        +ngOnInit() void
        +cargar() void
        +eliminar(producto) void
        #ordenar(Sort) void
        #cambiarPagina(PageEvent) void
        #filtrarPorCategoria(id) void
        -aplicar(cambios) void
    }
    class ProductoForm {
        <<component>>
        +id: InputSignal~string~
        #esEdicion: Signal~boolean~
        #categorias: WritableSignal~Categoria[]~
        #form: FormGroup
        +ngOnInit() void
        +guardar() void
        #mensajeValidacion(campo) string
        -mostrarErrorDelServidor(err) void
    }
    class entero {
        <<ValidatorFn>>
        rechaza 2.5
    }
    class PaginadorEs {
        <<injectable>>
        itemsPerPageLabel = Filas por página
        +getRangeLabel(page, size, length) string
    }
    class MatPaginatorIntl {
        <<Angular Material>>
    }
    class ProductoService {
        <<service>>
        -http: HttpClient
        -api: ApiService
        +buscar(filtro) Observable~Pagina~Producto~~
        +listarStockBajo(umbral?) Observable~Producto[]~
        +obtener(id) Observable~Producto~
        +crear(req) Observable~Producto~
        +actualizar(id, req) Observable~Producto~
        +eliminar(id) Observable~void~
    }
    class CategoriaService {
        <<service>>
        +listar() Observable~Categoria[]~
    }
    class ConfirmDialog {
        <<component>>
    }
    class Pagina~T~ {
        <<interface>>
        content: T[]
        page: number
        size: number
        totalElements: number
        totalPages: number
        first: boolean
        last: boolean
    }
    class ProductoFiltro {
        <<interface>>
        q?: string
        categoriaId?: number o null
        page: number
        size: number
        sort?: string
    }
    class Producto {
        <<interface>>
        id: number
        nombre: string
        precio: number
        stock: number
        categoria: CategoriaResumen
    }
    class ProductoRequest {
        <<interface>>
        nombre: string
        precio: number
        stock: number
        categoriaId: number
    }
    class CategoriaResumen {
        <<interface>>
        id: number
        nombre: string
    }
    class Categoria {
        <<interface>>
        id: number
        nombre: string
        descripcion: string o null
    }

    PaginadorEs --|> MatPaginatorIntl
    ProductoList ..> PaginadorEs : providers del componente
    ProductoList ..> ProductoService : inject
    ProductoList ..> CategoriaService : inject
    ProductoList ..> ConfirmDialog : MatDialog.open
    ProductoList --> ProductoFiltro : filtro
    ProductoList "1" o-- "0..50" Producto : página actual
    ProductoForm ..> ProductoService : inject
    ProductoForm ..> CategoriaService : opciones del mat-select
    ProductoForm ..> entero : stock
    ProductoForm ..> ProductoRequest : envía
    ProductoService ..> Pagina : devuelve Pagina de Producto
    ProductoService ..> ProductoFiltro : recibe
    Pagina "1" *-- "0..*" Producto : content
    Producto "0..*" --> "1" CategoriaResumen : categoria
    ProductoRequest ..> Categoria : categoriaId
    CategoriaService ..> Categoria : lista
```

> [!NOTE]
> `#` es `protected` (lo usa solo la plantilla), `number o null` es `number | null` y `entero` es una **función**, no una clase: se dibuja así para ver quién la usa. El `0..50` sale de `max-page-size: 50` del backend (semana 5): aunque pidas `size=100000`, Spring recorta a 50.

**Flujo 1: buscar, ordenar y paginar en el servidor.** Fíjate en que tres teclas producen **un** `GET` y en que todo termina en el mismo `consultas.next(...)`:

```mermaid
sequenceDiagram
    autonumber
    actor U as Usuario
    participant B as busqueda (FormControl)
    participant L as ProductoList
    participant S as ProductoService
    participant API as sales-backend :8080
    participant DB as Oracle
    U->>B: escribe "j" y "ja" (80 ms entre teclas)
    Note over B: debounceTime(300) descarta "j", map(trim), distinctUntilChanged
    B->>L: emite "ja" una sola vez
    L->>L: aplicar({ q: "ja", page: 0 }) → filtro.update(...)
    L->>L: consultas.next(filtro())
    L->>S: switchMap → buscar(filtro)
    S->>API: GET /api/v1/productos?page=0&size=5&q=ja&sort=precio,desc
    API->>DB: findByNombreContainingIgnoreCase · LIKE con ORDER BY PRECIO DESC y FETCH 5, más COUNT
    DB-->>API: 1 fila, total 1
    API-->>S: 200 {"content":[Jugo de naranja 1 L],"totalElements":1,...}
    S-->>L: Pagina de Producto
    L-->>U: productos.set(content) · totalElementos.set(1) · "1 – 1 de 1"
    U->>L: clic en "página siguiente" (otra consulta)
    L->>S: switchMap → buscar({ page: 1, ... })
    alt el backend está apagado
        S-->>L: HttpErrorResponse status 0
        L->>L: catchError dentro del switchMap → error.set(...) y of(null)
        L-->>U: alerta "No se pudo conectar con el servidor..." y el flujo sigue vivo
    else el usuario escribe otra vez antes de que responda
        L->>S: switchMap cancela el GET anterior y envía el nuevo
    end
```

**Flujo 2: eliminar un producto que ya se vendió.** Aquí está el arreglo del backend: `flush()` hace que el `DELETE` salga **dentro** del método, donde se puede atrapar:

```mermaid
sequenceDiagram
    autonumber
    actor U as Usuario
    participant L as ProductoList
    participant D as ConfirmDialog
    participant S as ProductoService
    participant C as ProductoController
    participant SV as ProductoServiceImpl
    participant DB as Oracle
    U->>L: clic en Eliminar de "Agua mineral 625 ml"
    L->>D: dialog.open(ConfirmDialog, data)
    D-->>L: afterClosed() emite true
    L->>S: switchMap → eliminar(1)
    S->>C: DELETE /api/v1/productos/1
    C->>SV: eliminar(1) @Transactional
    SV->>SV: buscarOFallar(1) y productoRepository.delete(producto)
    Note over SV: delete() solo encola el DELETE en el contexto de persistencia
    SV->>DB: productoRepository.flush() envía DELETE FROM PRODUCTOS WHERE ID = 1
    alt el producto aparece en DETALLE_VENTAS
        DB-->>SV: ORA-02292 FK_DETALLE_VENTAS_PRODUCTO
        SV->>SV: catch DataIntegrityViolationException → throw ConflictException
        SV-->>C: ConflictException (rollback, el log "eliminado" no se escribe)
        C-->>S: 409 {"message":"No se puede eliminar el producto 'Agua mineral 625 ml' porque tiene ventas registradas"}
        Note over S: errorInterceptor: es 4xx, no muestra snackbar
        S-->>L: error(err)
        L-->>U: alerta roja con el message del backend · la lista no se recarga
    else sin ventas (Yogurt de fresa 1 L, id 9)
        DB-->>SV: 1 fila eliminada
        SV-->>C: log "Producto eliminado id=9" y commit
        C-->>S: 204 No Content
        S-->>L: next()
        L-->>U: snackbar "Producto "Yogurt de fresa 1 L" eliminado." · cargar() y cargarStockBajo()
    end
```

<!-- gen:enlaces -->
> [!TIP]
> **Explicación interactiva de la semana 8:** [ábrela en GitHub Pages](https://upeu271.github.io/271-LP2-corp-sales/interactivo/semana-08/)
> o, si clonaste el repositorio, con doble clic en [`docs/interactivo/semana-08/index.html`](../../interactivo/semana-08/index.html).
<!-- /gen:enlaces -->

## 🛠️ Práctica guiada

> [!IMPORTANT]
> Requisitos: lo mismo que la semana 7 (**Node.js 22**, Chrome, Oracle **healthy** con los datos de `db/01..04`) y el **backend corriendo en `http://localhost:8080`**. Trabaja con dos terminales: `cd sales-backend && ./mvnw spring-boot:run` y `cd sales-frontend && npx ng serve` (<http://localhost:4200>).
>
> Datos de partida: 4 categorías (1 Bebidas, 2 Abarrotes, 3 Limpieza, 4 Lácteos) y 8 productos (ids 1 a 8). "Agua mineral 625 ml" (id 1) ya aparece en las ventas de ejemplo de la semana 4.

### Bloque A · Modelos: lo que llega y lo que se envía

- [ ] **A1.** En `features/catalogo/categoria/categoria.model.ts` agrega la versión corta de la categoría, la que viaja **dentro** de otros recursos (`CategoriaResumen` del backend):

  ```ts
  /** Versión corta que viaja dentro de otros recursos, p. ej. producto.categoria (CategoriaResumen). */
  export interface CategoriaResumen {
    id: number;
    nombre: string;
  }
  ```

- [ ] **A2.** Crea `features/catalogo/producto/producto.model.ts`:

  ```ts
  import { CategoriaResumen } from '../categoria/categoria.model';

  /** Lo que devuelve el backend (ProductoResponse). La categoría viene anidada: es la tabla padre. */
  export interface Producto {
    id: number;
    nombre: string;
    precio: number;
    stock: number;
    categoria: CategoriaResumen;
  }

  /** Lo que se envía al crear o actualizar (ProductoRequest). De la categoría solo viaja el id. */
  export interface ProductoRequest {
    nombre: string;
    precio: number;
    stock: number;
    categoriaId: number;
  }

  /** Página de resultados: espejo del record PaginaResponse<T> del backend. */
  export interface Pagina<T> {
    content: T[];
    /** Número de página, empieza en 0 (igual que pageIndex de mat-paginator). */
    page: number;
    size: number;
    totalElements: number;
    totalPages: number;
    first: boolean;
    last: boolean;
  }

  /** Criterios de GET /api/v1/productos. Los vacíos no se envían. */
  export interface ProductoFiltro {
    q?: string;
    categoriaId?: number | null;
    page: number;
    size: number;
    /** Formato de Spring Data: "campo,asc" o "campo,desc" (p. ej. "categoria.nombre,asc"). */
    sort?: string;
  }
  ```

> [!TIP]
> **Punto de control A.** Compara `Pagina<T>` con el JSON real de `curl -s 'http://localhost:8080/api/v1/productos?page=1&size=5'`: deben coincidir **los siete** nombres de campo. Si en el backend se llamara `totalElementos`, TypeScript no te avisaría (solo es una "promesa" de tipo) y el paginador mostraría `undefined`.

### Bloque B · `ProductoService`: query params solo si tienen valor

- [ ] **B1.** Crea `features/catalogo/producto/producto-service.ts`:

  ```ts
  import { Injectable, inject } from '@angular/core';
  import { HttpClient, HttpParams } from '@angular/common/http';
  import { Observable } from 'rxjs';
  import { ApiService } from '../../../core/services/api-service';
  import { Pagina, Producto, ProductoFiltro, ProductoRequest } from './producto.model';

  /** Acceso HTTP a /api/v1/productos. */
  @Injectable({ providedIn: 'root' })
  export class ProductoService {
    private readonly http = inject(HttpClient);
    private readonly api = inject(ApiService);
    private readonly recurso = '/api/v1/productos';

    /**
     * GET /api/v1/productos?page=0&size=10&sort=nombre,asc&q=agua&categoriaId=1
     * La paginación, el orden y el filtro los hace el servidor: aquí solo se arman los parámetros.
     */
    buscar(filtro: ProductoFiltro): Observable<Pagina<Producto>> {
      let params = new HttpParams().set('page', filtro.page).set('size', filtro.size);
      const q = filtro.q?.trim();
      if (q) {
        params = params.set('q', q);
      }
      if (filtro.categoriaId != null) {
        params = params.set('categoriaId', filtro.categoriaId);
      }
      if (filtro.sort) {
        params = params.set('sort', filtro.sort);
      }
      return this.http.get<Pagina<Producto>>(this.api.url(this.recurso), { params });
    }

    /** GET /api/v1/productos/stock-bajo: sin umbral usa el del backend (sales.inventario.umbral-stock-bajo). */
    listarStockBajo(umbral?: number): Observable<Producto[]> {
      const params = umbral === undefined ? undefined : new HttpParams().set('umbral', umbral);
      return this.http.get<Producto[]>(this.api.url(`${this.recurso}/stock-bajo`), { params });
    }

    obtener(id: number): Observable<Producto> {
      return this.http.get<Producto>(this.api.url(`${this.recurso}/${id}`));
    }

    crear(producto: ProductoRequest): Observable<Producto> {
      return this.http.post<Producto>(this.api.url(this.recurso), producto);
    }

    actualizar(id: number, producto: ProductoRequest): Observable<Producto> {
      return this.http.put<Producto>(this.api.url(`${this.recurso}/${id}`), producto);
    }

    eliminar(id: number): Observable<void> {
      return this.http.delete<void>(this.api.url(`${this.recurso}/${id}`));
    }
  }
  ```

  | Detalle | Por qué |
  |---|---|
  | `HttpParams` es **inmutable** | `params.set(...)` devuelve un objeto **nuevo**; por eso se reasigna `params = params.set(...)`. Si escribes solo `params.set('q', q)`, el `q` se pierde sin error. |
  | `q` vacío no se envía | `?q=` haría que el backend filtre por `LIKE '%%'` (inútil) y ensucia la URL. |
  | `categoriaId != null` (no `if (filtro.categoriaId)`) | Cubre `null` y `undefined`. Un `if` "truthy" también descartaría un id `0`. |
  | `listarStockBajo()` sin umbral | El umbral (`10`) vive **solo** en `application.yml` del backend. El frontend no lo copia. |

> [!TIP]
> **Punto de control B.** En `producto-service.spec.ts` la prueba comprueba la URL **exacta**: `buscar({ q: '  agua ', categoriaId: 1, page: 1, size: 5, sort: 'precio,desc' })` debe pedir `.../api/v1/productos?page=1&size=5&q=agua&categoriaId=1&sort=precio,desc` (con `agua` recortado) y `buscar({ q: '   ', categoriaId: null, page: 0, size: 10 })` solo `?page=0&size=10`.

### Bloque C · Rutas, menú y paginador en español

- [ ] **C1.** En `app.routes.ts`, dentro de los `children` del `Layout`, agrega las tres rutas lazy (la de alta y la de edición usan el **mismo** componente):

  ```ts
  {
    path: 'catalogo/productos',
    title: 'Productos · Sistema de Ventas',
    loadComponent: () =>
      import('./features/catalogo/producto/producto-list').then((m) => m.ProductoList),
  },
  {
    path: 'catalogo/productos/nuevo',
    title: 'Nuevo producto · Sistema de Ventas',
    loadComponent: () =>
      import('./features/catalogo/producto/producto-form').then((m) => m.ProductoForm),
  },
  {
    path: 'catalogo/productos/:id/editar',
    title: 'Editar producto · Sistema de Ventas',
    loadComponent: () =>
      import('./features/catalogo/producto/producto-form').then((m) => m.ProductoForm),
  },
  ```

- [ ] **C2.** En `layout/layout.ts` agrega la opción del menú, y en `features/inicio/inicio.ts` un botón `<a matButton routerLink="/catalogo/productos">Ir a productos</a>`:

  ```ts
  { ruta: '/catalogo/productos', icono: 'inventory_2', texto: 'Productos' },
  ```

- [ ] **C3.** `mat-paginator` viene en inglés ("Items per page", "1 – 5 of 8"). Crea `core/i18n/paginador-es.ts`:

  ```ts
  import { Injectable } from '@angular/core';
  import { MatPaginatorIntl } from '@angular/material/paginator';

  /** Textos de mat-paginator en español (por defecto vienen en inglés: "Items per page", "of"...). */
  @Injectable()
  export class PaginadorEs extends MatPaginatorIntl {
    override itemsPerPageLabel = 'Filas por página';
    override nextPageLabel = 'Página siguiente';
    override previousPageLabel = 'Página anterior';
    override firstPageLabel = 'Primera página';
    override lastPageLabel = 'Última página';

    override getRangeLabel = (page: number, pageSize: number, length: number): string => {
      if (length === 0) {
        return '0 de 0';
      }
      const inicio = page * pageSize;
      const fin = Math.min(inicio + pageSize, length);
      return `${inicio + 1} – ${fin} de ${length}`;
    };
  }
  ```

  > [!WARNING]
  > **No** lo registres en `app.config.ts`. Lo vas a proveer en el componente `ProductoList` (Bloque D). En la rama se probó registrarlo de forma global y el build de producción avisó: `bundle initial exceeded maximum budget. Budget 500.00 kB was not met by 183.97 kB with a total of 683.97 kB`. Todo lo que pones en `app.config.ts` (y lo que arrastra: `mat-paginator` trae `mat-select`, overlay…) viaja en la carga inicial.

> [!TIP]
> **Punto de control C.** El menú lateral muestra **Inicio, Categorías y Productos**. Al entrar a `/catalogo/productos` la pestaña del navegador dice *Productos · Sistema de Ventas* (por ahora la página puede fallar al compilar: el componente lo creas ahora).

### Bloque D · La lista: `mat-table` con paginación y orden del servidor

- [ ] **D1.** Crea `features/catalogo/producto/producto-list.ts`. Lee primero los comentarios: el corazón es el `Subject` `consultas` con `switchMap`.

  ```ts
  import { Component, OnInit, computed, inject, signal } from '@angular/core';
  import { CurrencyPipe } from '@angular/common';
  import { HttpErrorResponse } from '@angular/common/http';
  import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
  import { FormControl, ReactiveFormsModule } from '@angular/forms';
  import { RouterLink } from '@angular/router';
  import {
    Subject, catchError, debounceTime, distinctUntilChanged, filter, map, of, switchMap, tap,
  } from 'rxjs';
  import { MatButtonModule } from '@angular/material/button';
  import { MatDialog } from '@angular/material/dialog';
  import { MatFormFieldModule } from '@angular/material/form-field';
  import { MatIconModule } from '@angular/material/icon';
  import { MatInputModule } from '@angular/material/input';
  import { MatPaginatorIntl, MatPaginatorModule, PageEvent } from '@angular/material/paginator';
  import { MatProgressBarModule } from '@angular/material/progress-bar';
  import { MatSelectModule } from '@angular/material/select';
  import { MatSortModule, Sort } from '@angular/material/sort';
  import { MatTableModule } from '@angular/material/table';
  import { MatTooltipModule } from '@angular/material/tooltip';
  import { PaginadorEs } from '../../../core/i18n/paginador-es';
  import { mensajeDeError } from '../../../core/http/api-error';
  import { ConfirmDialog, ConfirmDialogData } from '../../../shared/confirm-dialog/confirm-dialog';
  import { NotificacionService } from '../../../shared/notificacion/notificacion-service';
  import { CategoriaService } from '../categoria/categoria-service';
  import { Categoria } from '../categoria/categoria.model';
  import { ProductoService } from './producto-service';
  import { Producto, ProductoFiltro } from './producto.model';

  /** Milisegundos que se espera tras la última tecla antes de buscar en el servidor. */
  export const DEBOUNCE_BUSQUEDA_MS = 300;

  @Component({
    selector: 'app-producto-list',
    imports: [
      CurrencyPipe, ReactiveFormsModule, RouterLink, MatTableModule, MatPaginatorModule,
      MatSortModule, MatFormFieldModule, MatInputModule, MatSelectModule, MatButtonModule,
      MatIconModule, MatProgressBarModule, MatTooltipModule,
    ],
    templateUrl: './producto-list.html',
    styleUrl: './producto-list.css',
    // Textos del paginador en español. Se registra aquí (no en app.config) para que el código de
    // mat-paginator viaje en el chunk lazy de esta página y no engorde el bundle inicial.
    providers: [{ provide: MatPaginatorIntl, useClass: PaginadorEs }],
  })
  export class ProductoList implements OnInit {
    private readonly productoService = inject(ProductoService);
    private readonly categoriaService = inject(CategoriaService);
    private readonly dialog = inject(MatDialog);
    private readonly notificacion = inject(NotificacionService);

    /** Página, tamaño, orden y filtros actuales: lo que se envía al backend. */
    protected readonly filtro = signal<ProductoFiltro>({
      q: '', categoriaId: null, page: 0, size: 10, sort: 'id,asc',
    });

    protected readonly productos = signal<Producto[]>([]);
    protected readonly totalElementos = signal(0);
    protected readonly categorias = signal<Categoria[]>([]);
    protected readonly stockBajo = signal<Producto[]>([]);
    /** Ids con stock bajo según el backend: así el umbral vive en un solo lugar (application.yml). */
    protected readonly idsStockBajo = computed(() => new Set(this.stockBajo().map((p) => p.id)));
    protected readonly cargando = signal(false);
    protected readonly error = signal<string | null>(null);

    protected readonly busqueda = new FormControl('', { nonNullable: true });
    protected readonly columnas = ['id', 'nombre', 'categoria', 'precio', 'stock', 'acciones'];
    protected readonly tamanos = [5, 10, 20, 50];

    /** Cada next() es una consulta; switchMap cancela la anterior si aún no respondió. */
    private readonly consultas = new Subject<ProductoFiltro>();

    constructor() {
      this.consultas
        .pipe(
          tap(() => {
            this.cargando.set(true);
            this.error.set(null);
          }),
          switchMap((f) =>
            this.productoService.buscar(f).pipe(
              // catchError DENTRO del switchMap: un error no mata el flujo de consultas.
              catchError((err: HttpErrorResponse) => {
                this.error.set(mensajeDeError(err, 'No se pudo cargar la lista de productos.'));
                return of(null);
              }),
            ),
          ),
          takeUntilDestroyed(),
        )
        .subscribe((pagina) => {
          this.cargando.set(false);
          if (!pagina) {
            return;
          }
          // Se borró el último producto de la última página: retrocede a la que ahora es la última.
          if (pagina.content.length === 0 && pagina.page > 0 && pagina.totalPages > 0) {
            this.aplicar({ page: pagina.totalPages - 1 });
            return;
          }
          this.productos.set(pagina.content);
          this.totalElementos.set(pagina.totalElements);
        });

      // Búsqueda por nombre: espera a que el usuario deje de escribir y no repite el mismo texto.
      this.busqueda.valueChanges
        .pipe(
          debounceTime(DEBOUNCE_BUSQUEDA_MS),
          map((texto) => texto.trim()),
          distinctUntilChanged(),
          takeUntilDestroyed(),
        )
        .subscribe((q) => this.aplicar({ q, page: 0 }));
    }

    ngOnInit(): void {
      this.categoriaService.listar().subscribe({
        next: (categorias) => this.categorias.set(categorias),
        error: (err: HttpErrorResponse) =>
          this.error.set(mensajeDeError(err, 'No se pudieron cargar las categorías.')),
      });
      this.cargarStockBajo();
      this.cargar();
    }

    cargar(): void {
      this.consultas.next(this.filtro());
    }

    protected filtrarPorCategoria(categoriaId: number | null): void {
      this.aplicar({ categoriaId, page: 0 });
    }

    protected cambiarPagina(evento: PageEvent): void {
      this.aplicar({ page: evento.pageIndex, size: evento.pageSize });
    }

    protected ordenar(orden: Sort): void {
      const sort = orden.direction ? `${orden.active},${orden.direction}` : 'id,asc';
      this.aplicar({ sort, page: 0 });
    }

    protected limpiarBusqueda(): void {
      this.busqueda.setValue('');
    }

    // eliminar(producto) lo escribes en el Bloque F.

    private aplicar(cambios: Partial<ProductoFiltro>): void {
      this.filtro.update((actual) => ({ ...actual, ...cambios }));
      this.cargar();
    }

    private cargarStockBajo(): void {
      this.productoService.listarStockBajo().subscribe({
        next: (productos) => this.stockBajo.set(productos),
        error: () => this.stockBajo.set([]), // el indicador es secundario: no bloquea la lista
      });
    }
  }
  ```

  | Pieza | Qué hace |
  |---|---|
  | `aplicar(cambios)` | Mezcla los cambios con el filtro actual (`{ ...actual, ...cambios }`) y recarga. **Todos** los controles pasan por aquí. |
  | `page: 0` al ordenar, buscar o filtrar | Si estabas en la página 2 y filtras "Limpieza" (2 productos), la página 2 ya no existe. |
  | `takeUntilDestroyed()` | Cierra las suscripciones cuando sales de la página. Debe ir en el **constructor** (contexto de inyección). |
  | Retroceder si la página quedó vacía | Borras el único producto de la página 2: el backend responde `content: []`, `totalPages: 1`, y la lista pide la página 1 (índice 0). |

- [ ] **D2.** La tabla en `producto-list.html`. Las columnas **ID, Nombre y Categoría** en la plantilla:

  ```html
  <table
    mat-table
    [dataSource]="productos()"
    matSort
    matSortActive="id"
    matSortDirection="asc"
    matSortDisableClear
    (matSortChange)="ordenar($event)"
  >
    <ng-container matColumnDef="id">
      <th mat-header-cell *matHeaderCellDef mat-sort-header>ID</th>
      <td mat-cell *matCellDef="let producto">{{ producto.id }}</td>
    </ng-container>

    <ng-container matColumnDef="nombre">
      <th mat-header-cell *matHeaderCellDef mat-sort-header>Nombre</th>
      <td mat-cell *matCellDef="let producto">{{ producto.nombre }}</td>
    </ng-container>

    <!-- El id del sort-header es la propiedad que entiende Spring Data: categoria.nombre -->
    <ng-container matColumnDef="categoria">
      <th mat-header-cell *matHeaderCellDef mat-sort-header="categoria.nombre">Categoría</th>
      <td mat-cell *matCellDef="let producto">{{ producto.categoria.nombre }}</td>
    </ng-container>

    <ng-container matColumnDef="precio">
      <th mat-header-cell *matHeaderCellDef mat-sort-header arrowPosition="before" class="num">Precio</th>
      <td mat-cell *matCellDef="let producto" class="num">
        {{ producto.precio | currency: 'PEN' : 'S/ ' }}
      </td>
    </ng-container>
    <!-- stock y acciones: Bloques E y F -->

    <tr mat-header-row *matHeaderRowDef="columnas"></tr>
    <tr mat-row *matRowDef="let fila; columns: columnas"></tr>
    <tr class="mat-row" *matNoDataRow>
      <td class="mat-cell sin-datos" [attr.colspan]="columnas.length">
        @if (!cargando() && !error()) {
          No hay productos que coincidan con la búsqueda.
        }
      </td>
    </tr>
  </table>

  <!-- Paginación del SERVIDOR: length = totalElements; cada cambio dispara una nueva consulta. -->
  <mat-paginator
    [length]="totalElementos()"
    [pageIndex]="filtro().page"
    [pageSize]="filtro().size"
    [pageSizeOptions]="tamanos"
    (page)="cambiarPagina($event)"
    showFirstLastButtons
    aria-label="Paginación de productos"
  />
  ```

  | Atributo | Por qué |
  |---|---|
  | `mat-sort-header="categoria.nombre"` | El **id** del sort-header es lo que viaja en `sort=`. Sin argumento usaría el nombre de la columna (`categoria`) y enviaría `sort=categoria,asc`, que no es "por nombre de categoría". `categoria.nombre` ya lo probaste en la semana 5. |
  | `matSortDisableClear` | Sin él, el tercer clic quita el orden (`direction: ''`). Con él alterna `asc` ↔ `desc`. Por si acaso, `ordenar()` vuelve a `id,asc` si llega vacío. |
  | `currency: 'PEN' : 'S/ '` | Pinta `S/ 1.50`. El backend manda `1.50` como número (`BigDecimal` → JSON). |
  | `arrowPosition="before"` + `class="num"` | Las columnas numéricas se alinean a la derecha y la flecha no tapa el número. |

> [!TIP]
> **Punto de control D.** Abre <http://localhost:4200/catalogo/productos> con la pestaña **Network** (filtro `Fetch/XHR`). Al entrar ves `GET /api/v1/categorias`, `GET /api/v1/productos/stock-bajo` y `GET /api/v1/productos?page=0&size=10&sort=id,asc`, y abajo **"1 – 8 de 8"**. Dos clics en **Precio** → `sort=precio,asc` y luego `sort=precio,desc` (Arroz 22.50 primero, Agua 1.50 al final). **Filas por página = 5** → `size=5`; flecha siguiente → `page=1&size=5&sort=precio,desc` y **"6 – 8 de 8"**:
>
> ![La lista de productos ordenada por precio descendente, página 2 con 5 filas por página: Azúcar rubia 1 kg, Lejía 1 L y Agua mineral 625 ml, y el paginador "6 – 8 de 8"](img/semana-08/03-pagina-2.png)

### Bloque E · Búsqueda, filtro por categoría y stock bajo

- [ ] **E1.** Encima de la tabla, los dos filtros. La búsqueda es un `FormControl` suelto (no hace falta un `FormGroup`); la categoría es un `mat-select` cuyas opciones vienen de la **tabla padre**:

  ```html
  <div class="filtros">
    <mat-form-field appearance="outline" class="campo-busqueda" subscriptSizing="dynamic">
      <mat-label>Buscar por nombre</mat-label>
      <mat-icon matPrefix>search</mat-icon>
      <input matInput [formControl]="busqueda" autocomplete="off" />
      @if (busqueda.value) {
        <button matIconButton matSuffix aria-label="Limpiar búsqueda" (click)="limpiarBusqueda()">
          <mat-icon>close</mat-icon>
        </button>
      }
    </mat-form-field>

    <mat-form-field appearance="outline" subscriptSizing="dynamic">
      <mat-label>Categoría</mat-label>
      <mat-select [value]="filtro().categoriaId" (selectionChange)="filtrarPorCategoria($event.value)">
        <mat-option [value]="null">Todas</mat-option>
        @for (categoria of categorias(); track categoria.id) {
          <mat-option [value]="categoria.id">{{ categoria.nombre }}</mat-option>
        }
      </mat-select>
    </mat-form-field>
  </div>
  ```

- [ ] **E2.** Prueba el **debounce**: escribe `ja` rápido. En Network aparece **una sola** petición, `GET /api/v1/productos?page=0&size=5&q=ja&sort=precio,desc`, y la tabla muestra solo **6 · Jugo de naranja 1 L** ("1 – 1 de 1"). Borra con la ✕ y vuelve la petición sin `q`.

- [ ] **E3.** Elige **Limpieza**: `GET ...?page=0&size=5&categoriaId=3&sort=precio,desc` y quedan **Detergente 2 kg** y **Lejía 1 L**. El orden por precio se conservó y la página volvió a 0:

  ![Filtro de categoría Limpieza activo: Detergente 2 kg (S/ 18.90, stock 25) y Lejía 1 L (S/ 3.50, stock 50), paginador "1 – 2 de 2"](img/semana-08/05-filtro-categoria.png)

  Vuelve a **Todas** y haz clic en el encabezado **Categoría**: `sort=categoria.nombre,asc` → primero los Abarrotes (3, 7, 4), luego Bebidas.

- [ ] **E4.** **Stock bajo.** Arriba de la tabla, el aviso; y en la columna Stock, el número en rojo con un ícono para los ids que el backend marcó:

  ```html
  @if (stockBajo().length > 0) {
    <p class="alerta-stock" role="status">
      <mat-icon>warning</mat-icon>
      {{ stockBajo().length }} producto(s) con stock bajo:
      @for (p of stockBajo(); track p.id) {
        <strong>{{ p.nombre }} ({{ p.stock }})</strong>{{ $last ? '' : ', ' }}
      }
    </p>
  }

  @if (error(); as mensaje) {
    <p class="alerta-error" role="alert">{{ mensaje }}</p>
  }
  ```

  ```html
  <ng-container matColumnDef="stock">
    <th mat-header-cell *matHeaderCellDef mat-sort-header arrowPosition="before" class="num">Stock</th>
    <td mat-cell *matCellDef="let producto" class="num">
      @if (idsStockBajo().has(producto.id)) {
        <span class="stock-bajo" matTooltip="Stock bajo: conviene reponer">
          <mat-icon inline>warning</mat-icon>
          {{ producto.stock }}
        </span>
      } @else {
        {{ producto.stock }}
      }
    </td>
  </ng-container>
  ```

  Y en `producto-list.css`:

  ```css
  .filtros { display: flex; flex-wrap: wrap; gap: 16px; margin-bottom: 16px; }
  .campo-busqueda { flex: 1 1 280px; }
  .alerta-stock {
    display: flex; align-items: center; flex-wrap: wrap; gap: 4px;
    padding: 8px 16px; border-radius: 8px;
    background: var(--mat-sys-tertiary-container); color: var(--mat-sys-on-tertiary-container);
  }
  .num { text-align: right; }
  .stock-bajo { color: var(--mat-sys-error); font-weight: 500; }
  ```

  > [!NOTE]
  > ¿Por qué no `@if (producto.stock < 10)`? Porque entonces el **10** estaría en dos lugares: `sales.inventario.umbral-stock-bajo: 10` en el backend y la plantilla. El día que el negocio lo cambie a 15, la tabla y el endpoint dirían cosas distintas. `idsStockBajo` es un `computed` sobre lo que respondió `GET /stock-bajo`: **una sola fuente de verdad**.

> [!TIP]
> **Punto de control E.** Con los datos iniciales **no** aparece el aviso: el stock más bajo es Detergente con 25 y el umbral es 10. Lo verás en el Bloque G, al crear un producto con stock 5. Y el `mat-select` en "Todas" muestra solo la etiqueta *Categoría* (no "Todas"): Material trata `null` como "sin selección". No es un error.

### Bloque F · Eliminar: diálogo, 409 y el arreglo del backend

- [ ] **F1.** En `ProductoList`, el método `eliminar` reutiliza el `ConfirmDialog` de la semana 7:

  ```ts
  eliminar(producto: Producto): void {
    const data: ConfirmDialogData = {
      titulo: 'Eliminar producto',
      mensaje: `¿Seguro que deseas eliminar el producto "${producto.nombre}"?`,
      textoConfirmar: 'Eliminar',
    };
    this.dialog
      .open(ConfirmDialog, { data })
      .afterClosed()
      .pipe(
        filter((confirmado) => confirmado === true),
        switchMap(() => this.productoService.eliminar(producto.id)),
      )
      .subscribe({
        next: () => {
          this.notificacion.exito(`Producto "${producto.nombre}" eliminado.`);
          this.cargar();
          this.cargarStockBajo();
        },
        error: (err: HttpErrorResponse) => {
          // 409: tiene ventas registradas; el backend dice por qué y se muestra tal cual.
          this.error.set(mensajeDeError(err, 'No se pudo eliminar el producto.'));
          if (err.status === 404) {
            this.cargar(); // otro usuario ya lo borró: refresca la página
          }
        },
      });
  }
  ```

  Y la columna de acciones:

  ```html
  <ng-container matColumnDef="acciones">
    <th mat-header-cell *matHeaderCellDef></th>
    <td mat-cell *matCellDef="let producto" class="acciones">
      <a matIconButton [routerLink]="['/catalogo/productos', producto.id, 'editar']"
         matTooltip="Editar" [attr.aria-label]="'Editar ' + producto.nombre">
        <mat-icon>edit</mat-icon>
      </a>
      <button matIconButton (click)="eliminar(producto)"
              matTooltip="Eliminar" [attr.aria-label]="'Eliminar ' + producto.nombre">
        <mat-icon>delete</mat-icon>
      </button>
    </td>
  </ng-container>
  ```

- [ ] **F2.** Elimina **Agua mineral 625 ml**. Con el backend de la semana 7 verás el problema del reto de arranque:

  ```text
  $ curl -s -w '\nHTTP %{http_code}\n' -X DELETE http://localhost:8080/api/v1/productos/1
  {"timestamp":"2026-12-07T22:18:34.851848Z","status":409,"error":"Conflict","message":"La operación entra en conflicto con los datos existentes","path":"/api/v1/productos/1"}
  HTTP 409
  ```

  ¿Qué pasó? `ProductoServiceImpl.eliminar` hacía `productoRepository.delete(...)` y luego `log.info("Producto eliminado id={}")`. Pero `delete()` **no** envía el SQL: lo deja pendiente en el contexto de persistencia de Hibernate. El `DELETE` real sale recién al **commit**, cuando el método `@Transactional` ya terminó (y ya escribió el log). Ahí Oracle lanza `ORA-02292` por la FK `FK_DETALLE_VENTAS_PRODUCTO`, y el `GlobalExceptionHandler` lo atrapa como `DataIntegrityViolationException` genérica.

- [ ] **F3.** Corrige `sales-backend/.../catalogo/producto/service/ProductoServiceImpl.java`:

  ```java
  @Override
  @Transactional
  public void eliminar(Long id) {
      Producto producto = buscarOFallar(id);
      try {
          productoRepository.delete(producto);
          // flush() envía el DELETE ahora y no al hacer commit: si la FK de DETALLE_VENTAS lo impide,
          // el error ocurre aquí dentro (y el log de abajo no miente diciendo "eliminado").
          productoRepository.flush();
      } catch (DataIntegrityViolationException e) {
          // Catálogo no consulta el módulo ventas (dependería de él): la FK de Oracle es quien avisa.
          throw new ConflictException("No se puede eliminar el producto '" + producto.getNombre()
                  + "' porque tiene ventas registradas");
      }
      log.info("Producto eliminado id={}", id);
  }
  ```

  Agrega los `import` de `org.springframework.dao.DataIntegrityViolationException` y `pe.edu.upeu.sales.exception.ConflictException`, y documenta el nuevo código en `ProductoController`:

  ```java
  @ApiResponse(responseCode = "409", description = "El producto tiene ventas registradas")
  ```

  > [!IMPORTANT]
  > **¿Por qué no un `if (ventas.countByProductoId(id) > 0)` como en categorías?** Porque el módulo `ventas` **ya depende** de `catalogo` (una venta usa productos). Si `catalogo` consultara a `ventas`, habría un **ciclo** entre módulos y `ModularityTests` de Spring Modulith fallaría. La FK de Oracle es la fuente de verdad: dejas que la base de datos diga "no" y traduces su respuesta a un mensaje de negocio.

- [ ] **F4.** Reinicia el backend y repite:

  ```text
  $ curl -s -w '\nHTTP %{http_code}\n' -X DELETE http://localhost:8080/api/v1/productos/1
  {"timestamp":"2026-12-07T22:23:21.763795Z","status":409,"error":"Conflict","message":"No se puede eliminar el producto 'Agua mineral 625 ml' porque tiene ventas registradas","path":"/api/v1/productos/1"}
  HTTP 409
  ```

  En el log ya **no** aparece `Producto eliminado id=1`:

  ```text
  WARN  org.hibernate.orm.jdbc.error - ORA-02292: restricción de integridad (SALES_APP.FK_DETALLE_VENTAS_PRODUCTO) violada - registro secundario encontrado
  WARN  ... Resolved [pe.edu.upeu.sales.exception.ConflictException: No se puede eliminar el producto 'Agua mineral 625 ml' porque tiene ventas registradas]
  ```

  La prueba de integración `ProductoEliminarTest.eliminar_productoConVentas_lanzaConflictConMensajeClaroYNoLoBorra` (contra Oracle, **sin** `@Transactional` para que el método abra y cierre su propia transacción como en una petición real) lo deja fijado.

> [!TIP]
> **Punto de control F.** En la SPA, Eliminar **Agua mineral 625 ml** → diálogo → Eliminar → `DELETE /api/v1/productos/1` **409** y la alerta con el mensaje del backend. La lista **no** se recarga (no hay `GET` después del `DELETE`):
>
> ![Lista de productos con la alerta roja "No se puede eliminar el producto 'Agua mineral 625 ml' porque tiene ventas registradas" sobre la tabla](img/semana-08/12-eliminar-409.png)

### Bloque G · El formulario: `mat-select` de la tabla padre y validador `entero`

- [ ] **G1.** Crea `features/catalogo/producto/producto-form.ts`. Un solo componente para `/nuevo` y `/:id/editar`, como en categorías:

  ```ts
  type Campo = 'nombre' | 'precio' | 'stock' | 'categoriaId';

  /** Validador propio: el stock es Integer en el backend, 2.5 unidades no tiene sentido. */
  export function entero(control: AbstractControl): ValidationErrors | null {
    const valor = control.value;
    return valor === null || valor === '' || Number.isInteger(valor) ? null : { entero: true };
  }

  /** Un solo formulario para crear (/nuevo) y editar (/:id/editar) productos. */
  @Component({
    selector: 'app-producto-form',
    imports: [
      ReactiveFormsModule, RouterLink, MatCardModule, MatFormFieldModule, MatInputModule,
      MatSelectModule, MatButtonModule, MatProgressBarModule,
    ],
    templateUrl: './producto-form.html',
    styleUrl: './producto-form.css',
  })
  export class ProductoForm implements OnInit {
    private readonly fb = inject(NonNullableFormBuilder);
    private readonly productoService = inject(ProductoService);
    private readonly categoriaService = inject(CategoriaService);
    private readonly notificacion = inject(NotificacionService);
    private readonly router = inject(Router);

    /** Parámetro :id de la ruta (withComponentInputBinding). Es undefined en /nuevo. */
    readonly id = input<string>();

    protected readonly esEdicion = computed(() => this.id() !== undefined);
    /** Opciones del mat-select: la tabla padre (CATEGORIAS) de la que depende el producto. */
    protected readonly categorias = signal<Categoria[]>([]);
    protected readonly categoriasCargadas = signal(false);
    protected readonly cargando = signal(false);
    protected readonly guardando = signal(false);
    protected readonly error = signal<string | null>(null);

    /** Mismas reglas que ProductoRequest: @NotBlank @Size(120), @DecimalMin(0), @PositiveOrZero, @NotNull. */
    protected readonly form = this.fb.group({
      nombre: ['', [Validators.required, Validators.maxLength(120)]],
      precio: this.fb.control<number | null>(null, [Validators.required, Validators.min(0)]),
      stock: this.fb.control<number | null>(null, [Validators.required, Validators.min(0), entero]),
      categoriaId: this.fb.control<number | null>(null, Validators.required),
    });

    ngOnInit(): void {
      this.cargarCategorias();
      const id = this.id();
      if (id === undefined) {
        return;
      }
      this.cargando.set(true);
      this.productoService.obtener(Number(id)).subscribe({
        next: (producto) => {
          this.form.setValue({
            nombre: producto.nombre,
            precio: producto.precio,
            stock: producto.stock,
            categoriaId: producto.categoria.id, // el select muestra la opción con ese id
          });
          this.cargando.set(false);
        },
        error: (err: HttpErrorResponse) => {
          this.error.set(mensajeDeError(err, 'No se pudo cargar el producto.'));
          this.form.disable();
          this.cargando.set(false);
        },
      });
    }

    guardar(): void {
      this.error.set(null);
      const nombre = this.form.controls.nombre;
      nombre.setValue(nombre.value.trim());
      if (this.form.invalid) {
        this.form.markAllAsTouched();
        return;
      }
      const valor = this.form.getRawValue();
      // Tras la validación, precio/stock/categoriaId ya no son null.
      const request: ProductoRequest = {
        nombre: valor.nombre,
        precio: valor.precio!,
        stock: valor.stock!,
        categoriaId: valor.categoriaId!,
      };
      const id = this.id();
      const peticion = id === undefined
        ? this.productoService.crear(request)
        : this.productoService.actualizar(Number(id), request);

      this.guardando.set(true);
      peticion.subscribe({
        next: (producto) => {
          this.notificacion.exito(`Producto "${producto.nombre}" guardado.`);
          this.router.navigate(['/catalogo/productos']);
        },
        error: (err: HttpErrorResponse) => {
          this.guardando.set(false);
          this.mostrarErrorDelServidor(err);
        },
      });
    }

    protected mensajeValidacion(campo: Campo): string | null {
      const control = this.form.controls[campo];
      if (control.hasError('required')) {
        return campo === 'categoriaId' ? 'Selecciona una categoría.' : 'Este campo es obligatorio.';
      }
      if (control.hasError('maxlength')) {
        return `Máximo ${control.getError('maxlength').requiredLength} caracteres.`;
      }
      if (control.hasError('min')) {
        return 'No puede ser negativo.';
      }
      if (control.hasError('entero')) {
        return 'Debe ser un número entero.';
      }
      if (control.hasError('servidor')) {
        return control.getError('servidor');
      }
      return null;
    }

    private cargarCategorias(): void {
      this.categoriaService.listar().subscribe({
        next: (categorias) => {
          this.categorias.set(categorias);
          this.categoriasCargadas.set(true);
        },
        error: (err: HttpErrorResponse) =>
          this.error.set(mensajeDeError(err, 'No se pudieron cargar las categorías.')),
      });
    }

    /**
     * 400 con "errores" -> bajo cada campo (los nombres coinciden con ProductoRequest).
     * 404 al guardar -> la categoría elegida ya no existe: se limpia y se recargan las opciones.
     * El resto (409...) -> alerta con el mensaje del backend.
     */
    private mostrarErrorDelServidor(err: HttpErrorResponse): void {
      const errores = apiErrorDe(err)?.errores;
      if (err.status === 400 && errores) {
        for (const [campo, mensaje] of Object.entries(errores)) {
          const control = this.form.get(campo);
          control?.setErrors({ servidor: mensaje });
          control?.markAsTouched();
        }
      }
      if (err.status === 404) {
        this.form.controls.categoriaId.setValue(null);
        this.form.controls.categoriaId.markAsTouched();
        this.cargarCategorias();
      }
      this.error.set(mensajeDeError(err, 'No se pudo guardar el producto.'));
    }
  }
  ```

  (Los `import` son los de `categoria-form.ts` más `AbstractControl`, `ValidationErrors`, `MatSelectModule`, `CategoriaService`, `Categoria` y `ProductoRequest`.)

- [ ] **G2.** `producto-form.html`. La parte nueva es el `mat-select` con `formControlName`:

  ```html
  <mat-card appearance="outlined" class="tarjeta">
    <mat-card-header>
      <mat-card-title>{{ esEdicion() ? 'Editar producto' : 'Nuevo producto' }}</mat-card-title>
    </mat-card-header>

    @if (cargando() || guardando()) {
      <mat-progress-bar mode="indeterminate" />
    }

    <form [formGroup]="form" (ngSubmit)="guardar()">
      <mat-card-content>
        @if (error(); as mensaje) {
          <p class="alerta-error" role="alert">{{ mensaje }}</p>
        }
        @if (categoriasCargadas() && categorias().length === 0) {
          <p class="alerta-error" role="alert">
            No hay categorías registradas. Un producto necesita una categoría:
            <a routerLink="/catalogo/categorias/nueva">crea una primero</a>.
          </p>
        }

        <mat-form-field appearance="outline">
          <mat-label>Nombre</mat-label>
          <input matInput formControlName="nombre" maxlength="120" autocomplete="off" />
          <mat-hint align="end">{{ form.controls.nombre.value.length }}/120</mat-hint>
          <mat-error>{{ mensajeValidacion('nombre') }}</mat-error>
        </mat-form-field>

        <!-- La tabla dependiente: el usuario elige el NOMBRE, el formulario guarda el ID. -->
        <mat-form-field appearance="outline">
          <mat-label>Categoría</mat-label>
          <mat-select formControlName="categoriaId">
            @for (categoria of categorias(); track categoria.id) {
              <mat-option [value]="categoria.id">{{ categoria.nombre }}</mat-option>
            }
          </mat-select>
          <mat-error>{{ mensajeValidacion('categoriaId') }}</mat-error>
        </mat-form-field>

        <div class="fila">
          <mat-form-field appearance="outline">
            <mat-label>Precio</mat-label>
            <span matTextPrefix>S/&nbsp;</span>
            <input matInput type="number" formControlName="precio" min="0" step="0.01" />
            <mat-error>{{ mensajeValidacion('precio') }}</mat-error>
          </mat-form-field>

          <mat-form-field appearance="outline">
            <mat-label>Stock</mat-label>
            <input matInput type="number" formControlName="stock" min="0" step="1" />
            <mat-hint>Unidades disponibles</mat-hint>
            <mat-error>{{ mensajeValidacion('stock') }}</mat-error>
          </mat-form-field>
        </div>
      </mat-card-content>

      <mat-card-actions align="end">
        <a matButton routerLink="/catalogo/productos">Cancelar</a>
        <button matButton="filled" type="submit" [disabled]="cargando() || guardando() || form.disabled">
          Guardar
        </button>
      </mat-card-actions>
    </form>
  </mat-card>
  ```

  Y `producto-form.css`: `.tarjeta { max-width: 560px; }`, `mat-form-field { display: block; margin-top: 8px; }` y `.fila { display: flex; gap: 16px; }` con `.fila mat-form-field { flex: 1; }`.

  > [!NOTE]
  > `step="1"` y `min="0"` del `<input type="number">` **no validan nada** en un formulario reactivo: solo cambian las flechitas del navegador. Quien valida es `Validators.min(0)` y `entero`. Por eso escribir `2.5` a mano pasa el input pero no el formulario.

- [ ] **G3.** Entra a **+ Nuevo producto** y pulsa **Guardar** sin llenar nada: los cuatro campos se marcan (*Este campo es obligatorio.* y *Selecciona una categoría.*) y Network no muestra ningún `POST`. Ahora escribe **Yogurt de fresa 1 L**, precio **-2** y stock **2.5**:

  ![Formulario Nuevo producto: nombre "Yogurt de fresa 1 L" (19/120), Categoría con "Selecciona una categoría.", Precio S/ -2 con "No puede ser negativo." y Stock 2,5 con "Debe ser un número entero."](img/semana-08/07-validacion-numeros.png)

  Chrome en español muestra `2,5` en el input; el valor que lee Angular es el número `2.5`.

- [ ] **G4.** Corrige: precio **7.5**, stock **5**, categoría **Lácteos** → Guardar. Network: `POST /api/v1/productos` **201** con `{"nombre":"Yogurt de fresa 1 L","precio":7.5,"stock":5,"categoriaId":4}`, y la lista recarga (`categorias`, `stock-bajo` y `productos?page=0&size=10&sort=id,asc`). Ahora sí aparece el aviso:

  ```text
  ⚠ 1 producto(s) con stock bajo: Yogurt de fresa 1 L (5)
  ...
  9   Yogurt de fresa 1 L   Lácteos   S/ 7.50   ⚠ 5        1 – 9 de 9
  [snackbar] Producto "Yogurt de fresa 1 L" guardado.  OK
  ```

- [ ] **G5.** Edítalo (`/catalogo/productos/9/editar`): la categoría **Lácteos** aparece preseleccionada. Cambia stock a **30** y categoría a **Bebidas** → `PUT /api/v1/productos/9` **200**. La fila queda `9 Yogurt de fresa 1 L Bebidas S/ 7.50 30`, sin ⚠, y el aviso desaparece. Luego elimínalo: `DELETE /api/v1/productos/9` **204**, snackbar *Producto "Yogurt de fresa 1 L" eliminado.* y la lista vuelve a "1 – 8 de 8".

> [!TIP]
> **Punto de control G.** Los nombres de los `formControlName` (`nombre`, `precio`, `stock`, `categoriaId`) son **los mismos** que las claves de `errores` del backend. Compruébalo saltándote el formulario:
>
> ```text
> $ curl -s -X POST http://localhost:8080/api/v1/productos -H 'Content-Type: application/json' \
>     -d '{"nombre":"","precio":-1,"stock":null,"categoriaId":null}'
> {"timestamp":"2026-12-07T22:18:34.901143Z","status":400,"error":"Bad Request","message":"Error de validación en los datos enviados","path":"/api/v1/productos","errores":{"categoriaId":"La categoría es obligatoria","nombre":"El nombre es obligatorio","stock":"El stock es obligatorio","precio":"El precio no puede ser negativo"}}
> ```
>
> Por eso `this.form.get(campo)` encuentra cada control **sin** una tabla de traducción.

### Bloque H · Segundo bug del backend: `2.5` se guardaba como `2`

- [ ] **H1.** Mientras escribías el validador `entero`, pregúntate: ¿y si alguien se lo salta? Prueba con `curl` contra el backend de la semana 7:

  ```text
  $ curl -s -w '\nHTTP %{http_code}\n' -X POST http://localhost:8080/api/v1/productos -H 'Content-Type: application/json' \
      -d '{"nombre":"X","precio":1,"stock":2.5,"categoriaId":1}'
  {"id":21,"nombre":"X","precio":1,"stock":2,"categoria":{"id":1,"nombre":"Bebidas"}}
  HTTP 201
  ```

  **201** y `stock: 2`. Jackson, por defecto, **trunca** un decimal cuando el destino es un `Integer` (`ACCEPT_FLOAT_AS_INT`). `@PositiveOrZero` no lo detecta porque cuando valida ya es un `2`. El backend guardó un dato **que nadie envió**. (Borra ese producto de prueba con `DELETE`.)

- [ ] **H2.** En `sales-backend/src/main/resources/application.yml`, dentro de `spring:`:

  ```yaml
    jackson:
      deserialization:
        # Sin esto Jackson TRUNCA {"stock": 2.5} a 2 en un Integer y guarda un valor que nadie envió
        # (semana 8, lo descubrió el formulario de productos). Ahora responde 400.
        accept-float-as-int: false
  ```

- [ ] **H3.** Reinicia y repite:

  ```text
  {"timestamp":"2026-12-07T22:21:52.885919Z","status":400,"error":"Bad Request","message":"El cuerpo de la petición no es un JSON válido","path":"/api/v1/productos"}
  HTTP 400
  ```

  El log explica la causa: `JSON parse error: Cannot coerce Floating-point value (2.5) to `java.lang.Integer` value`. La prueba `ProductoControllerTest.crear_conStockDecimal_devuelve400SinTruncar` lo deja fijado: si quitas la línea del `yml`, falla con `Status expected:<400> but was:<201>`.

> [!TIP]
> **Punto de control H.** `./mvnw verify` (con Oracle arriba) termina en `BUILD SUCCESS` con **67 pruebas** (65 de la semana 5 + las dos nuevas).

### Bloque I · Pruebas del frontend y build

- [ ] **I1.** Lo más interesante de los specs: probar el **debounce** sin `fakeAsync` (la app es zoneless), esperando de verdad:

  ```ts
  it('la búsqueda espera el debounce y vuelve a la página 0', async () => {
    await crear();
    const input = el.querySelector('input[matinput]') as HTMLInputElement;
    for (const texto of ['a', 'ag', 'agua ']) {
      input.value = texto;
      input.dispatchEvent(new Event('input'));
    }
    expect(servicio.buscar).toHaveBeenCalledTimes(1); // aún no: está esperando
    await new Promise((r) => setTimeout(r, DEBOUNCE_BUSQUEDA_MS + 50));
    expect(servicio.buscar).toHaveBeenCalledTimes(2); // una sola consulta por las 3 teclas
    expect(ultimoFiltro()).toMatchObject({ q: 'agua', page: 0 });
  });
  ```

  Otros trucos: para ordenar, clic en `th.mat-column-categoria .mat-sort-header-container`; para paginar, clic en `button.mat-mdc-paginator-navigation-next`; para el `mat-select`, clic en el `mat-select` y luego en la `mat-option` buscada en **`document`** (el panel se pinta en el overlay, fuera del componente).

- [ ] **I2.** Corre todo:

  ```bash
  npx ng test --watch=false
  npx ng build
  ```

> [!TIP]
> **Punto de control I.** **11 archivos, 48 pruebas** (26 de la semana 7 + 22 nuevas: 7 del servicio, 7 de la lista, 8 del formulario):
>
> ```text
>  Test Files  11 passed (11)
>       Tests  48 passed (48)
> ```
>
> Y el build, **sin warnings**:
>
> ```text
> Initial chunk files | Names          |  Raw size | Estimated transfer size
> main-A44VUBFM.js    | main           | 489.82 kB |               119.81 kB
> styles-OGHAVXZA.css | styles         |   8.35 kB |                 1.37 kB
>                     | Initial total  | 498.16 kB |               121.18 kB
> Lazy chunk files    | Names          |  Raw size | Estimated transfer size
> chunk-CGbERNZw.js   | producto-list  |  33.14 kB |                 8.68 kB
> chunk-B5XFQhQH.js   | producto-form  |   6.42 kB |                 2.44 kB
> ```

> [!WARNING]
> La carga inicial quedó en **498.16 kB**, a 1.8 kB del límite de 500 kB (la semana 7 estaba en 469.82 kB). Parte del aumento es código de Material compartido que esbuild sube a `main`. La próxima pantalla probablemente dispare el aviso: o se sube el *budget* en `angular.json` con una justificación, o se revisa qué entra en `main` con `npx ng build --stats-json` (lo más pesado: `@angular/core` 134 kB, `router` 90 kB, `cdk/overlay` 55 kB).

## 🆘 ¿Te atascaste?

<details>
<summary><b>Al eliminar un producto con ventas la alerta dice "La operación entra en conflicto con los datos existentes"</b></summary>

Tu backend todavía no tiene el arreglo del Bloque F. El `DELETE` sale al **commit** y el `GlobalExceptionHandler` traduce el `ORA-02292` con el mensaje genérico de `DataIntegrityViolationException`. Agrega `productoRepository.flush()` dentro de un `try` y traduce a `ConflictException` con el nombre del producto. **No** lo arregles en el frontend con `if (err.status === 409) mostrar('tiene ventas')`: un 409 también podría ser otra regla de negocio.
</details>

<details>
<summary><b>El log dice <code>Producto eliminado id=1</code>, pero el producto sigue ahí</b></summary>

Mismo origen: `delete()` de JPA no ejecuta el SQL, solo lo encola. El `log.info` corre **antes** del commit, que es donde falla. Con `flush()` el SQL sale dentro del método, y si falla la excepción salta antes del `log.info`. Lección para todo el curso: después de `save`/`delete`, **no** des por hecho que la base de datos aceptó el cambio hasta el commit (o un `flush()`).
</details>

<details>
<summary><b><code>{"stock": 2.5}</code> responde 201 y se guarda <code>2</code></b></summary>

Falta `spring.jackson.deserialization.accept-float-as-int: false` en `application.yml` (Bloque H). Revisa la indentación: va **dentro** de `spring:`, al mismo nivel que `data:`. Con la línea bien puesta responde `400` *"El cuerpo de la petición no es un JSON válido"*.
</details>

<details>
<summary><b><code>ng build</code> avisa <code>bundle initial exceeded maximum budget</code></b></summary>

```text
main-FXYU3N6R.js | main | 675.63 kB | 150.46 kB
▲ [WARNING] bundle initial exceeded maximum budget. Budget 500.00 kB was not met by 183.97 kB with a total of 683.97 kB.
```

Registraste `{ provide: MatPaginatorIntl, useClass: PaginadorEs }` en `app.config.ts`. Eso arrastra `@angular/material/paginator` (y `mat-select`, overlay…) a la carga inicial. Muévelo a `providers` del componente `ProductoList`: viaja en su chunk lazy y `main` vuelve a 489.82 kB.
</details>

<details>
<summary><b>El paginador sigue en inglés: "Items per page", "1 – 5 of 8"</b></summary>

`PaginadorEs` no está registrado o lo registraste en otro componente. Debe estar en `providers: [{ provide: MatPaginatorIntl, useClass: PaginadorEs }]` del **mismo** componente que pinta el `mat-paginator` (o de uno de sus ancestros), y `PaginadorEs` necesita `@Injectable()`.
</details>

<details>
<summary><b>Escribo en la búsqueda y la lista ya no vuelve a cargar nunca (ni al paginar)</b></summary>

Pusiste el `catchError` **fuera** del `switchMap`. Cuando un `GET` falla (por ejemplo, backend apagado un momento), el error llega al `Subject` `consultas` y el flujo **termina**: los siguientes `next()` no hacen nada. El `catchError` debe envolver solo el `buscar(f)`, dentro del `switchMap`, y devolver `of(null)`.
</details>

<details>
<summary><b>Cada tecla de la búsqueda hace una petición</b></summary>

Falta `debounceTime(DEBOUNCE_BUSQUEDA_MS)` antes de `distinctUntilChanged()` en `busqueda.valueChanges`, o te suscribiste a `(input)` en la plantilla en lugar de usar `[formControl]="busqueda"`.
</details>

<details>
<summary><b>Ordeno por Categoría y el orden no es alfabético por nombre de categoría</b></summary>

El encabezado tiene `mat-sort-header` sin argumento, así que envía `sort=categoria,asc` (el nombre de la columna). Usa `mat-sort-header="categoria.nombre"`: el id del sort-header es lo que viaja en `sort=` y Spring Data lo traduce a `ORDER BY` sobre el `nombre` de la categoría.
</details>

<details>
<summary><b>Al guardar aparece "Categoría no encontrada: 5" y la categoría se borró del select</b></summary>

No es un bug: alguien (o tú, en otra pestaña) eliminó la categoría "Congelados" mientras llenabas el formulario. El backend respondió `404` y `mostrarErrorDelServidor` limpió `categoriaId`, lo marcó con *Selecciona una categoría.* y recargó las opciones, que ya no la traen. Elige otra y vuelve a guardar.
</details>

<details>
<summary><b>Abro <code>/catalogo/productos/99/editar</code> y el formulario está gris</b></summary>

Correcto: `GET /api/v1/productos/99` respondió `404` *"Producto no encontrado: 99"*, se muestra la alerta y `form.disable()` deshabilita todo, incluido **Guardar**. La consola muestra `Failed to load resource: the server responded with a status of 404 ()`: lo escribe Chrome para cualquier 4xx, no es una excepción de Angular.
</details>

## 🏆 Retos por niveles

### 🥉 Básico · Mostrar "Todas" en el filtro de categoría

Con "Todas" elegida, el `mat-select` muestra solo la etiqueta *Categoría*, porque Material trata `null` como "sin selección". Haz que se vea **Todas** sin cambiar lo que se envía al backend (sin `categoriaId`).

<details>
<summary>Pista</summary>

Usa un valor centinela que **no** sea `null` (por ejemplo `0`, que ningún id de Oracle tendrá) y tradúcelo a "sin filtro" en un solo lugar.
</details>

<details>
<summary>Solución</summary>

En `producto-list.html`:

```html
<mat-select [value]="filtro().categoriaId ?? 0" (selectionChange)="filtrarPorCategoria($event.value)">
  <mat-option [value]="0">Todas</mat-option>
  ...
```

En `producto-list.ts`:

```ts
protected filtrarPorCategoria(categoriaId: number): void {
  this.aplicar({ categoriaId: categoriaId === 0 ? null : categoriaId, page: 0 });
}
```

El filtro interno sigue siendo `null`, así que `ProductoService.buscar` no envía `categoriaId` y sus pruebas no cambian.
</details>

### 🥈 Intermedio · Recordar el filtro en la URL

Si estás en la página 2 de "Limpieza" ordenada por precio, editas un producto y vuelves, la lista arranca de cero (`page=0&size=10&sort=id,asc`). Haz que la URL sea `/catalogo/productos?page=1&size=5&sort=precio,desc&categoriaId=3` y que al volver se restaure.

<details>
<summary>Pista</summary>

Con `withComponentInputBinding()` los **query params** también llegan como `input()`. En `aplicar()`, además de recargar, actualiza la URL con `router.navigate([], { queryParams, replaceUrl: true })`.
</details>

<details>
<summary>Solución</summary>

```ts
readonly page = input<string>();
readonly size = input<string>();
readonly sort = input<string>();
readonly categoriaId = input<string>();
private readonly router = inject(Router);

ngOnInit(): void {
  this.filtro.update((f) => ({
    ...f,
    page: Number(this.page() ?? 0),
    size: Number(this.size() ?? 10),
    sort: this.sort() ?? 'id,asc',
    categoriaId: this.categoriaId() ? Number(this.categoriaId()) : null,
  }));
  // ...lo de siempre: categorías, stock bajo y cargar()
}

private aplicar(cambios: Partial<ProductoFiltro>): void {
  this.filtro.update((actual) => ({ ...actual, ...cambios }));
  const { page, size, sort, categoriaId, q } = this.filtro();
  this.router.navigate([], {
    queryParams: { page, size, sort, categoriaId, q: q || null },
    replaceUrl: true,
  });
  this.cargar();
}
```

`replaceUrl: true` evita llenar el historial con una entrada por cada clic. Para que `matSort` muestre la flecha correcta, enlaza `[matSortActive]` y `[matSortDirection]` a partes del `sort` (`filtro().sort.split(',')`). Y en el formulario, vuelve con `router.navigate(['/catalogo/productos'], { queryParams: ... })` o con `history.back()`.
</details>

### 🥇 Avanzado · Producto con ventas: desactivar en vez de borrar

En un sistema real, un producto que ya se vendió no se borra: se **desactiva**. Diseña el cambio de punta a punta: columna `ACTIVO` en Oracle, el `GET` paginado que por defecto solo trae activos, y en la SPA un botón "Desactivar" que aparece cuando el `DELETE` responde 409.

<details>
<summary>Pista</summary>

Backend: `ALTER TABLE PRODUCTOS ADD ACTIVO NUMBER(1) DEFAULT 1 NOT NULL`, `boolean activo` en la entidad, `PATCH /api/v1/productos/{id}/desactivar` y que las consultas derivadas de `buscar` (`findAll`, `findByCategoriaId`, `findByNombreContainingIgnoreCase`…) pasen a sus versiones `...ActivoTrue...`. Frontend: en el `error` de `eliminar()`, si `err.status === 409`, ofrecer un segundo `ConfirmDialog`.
</details>

<details>
<summary>Solución (esquema)</summary>

1. `db/05_producto_activo.sql` con el `ALTER TABLE` anterior.
2. `Producto.activo` (`@Column(nullable = false) private boolean activo = true;`) y `ProductoResponse.activo`.
3. `ProductoService.desactivar(id)`: `buscarOFallar(id).setActivo(false)` dentro de `@Transactional` (sin `save`: la entidad está gestionada y el *dirty checking* genera el `UPDATE` al commit).
4. `@PatchMapping("/{id}/desactivar") @ResponseStatus(NO_CONTENT)`.
5. En `ProductoRepository`, versiones con `ActivoTrue` de las cuatro consultas paginadas (p. ej. `Page<Producto> findByActivoTrueAndNombreContainingIgnoreCase(String nombre, Pageable pageable)`), y `ProductoServiceImpl.buscar` las usa. **Ojo:** `GET /stock-bajo` y la venta (semana 4) también deberían ignorar los inactivos.
6. En la SPA: `ProductoService.desactivar(id)` → `this.http.patch<void>(...)`, y en `eliminar()`:

```ts
error: (err: HttpErrorResponse) => {
  if (err.status !== 409) { /* lo de siempre */ return; }
  this.dialog.open(ConfirmDialog, { data: {
    titulo: 'No se puede eliminar',
    mensaje: `${mensajeDeError(err)}. ¿Deseas desactivarlo para que no se pueda vender?`,
    textoConfirmar: 'Desactivar',
  } }).afterClosed().pipe(
    filter((ok) => ok === true),
    switchMap(() => this.productoService.desactivar(producto.id)),
  ).subscribe(() => { this.notificacion.exito('Producto desactivado.'); this.cargar(); });
}
```

Pruebas mínimas: `desactivar_productoConVentas_loOcultaDeLaBusqueda` (backend) y "al eliminar con 409 ofrece desactivar" (spec de la lista).
</details>

## ✅ Autoevaluación

<details>
<summary><b>1. ¿Por qué <code>mat-paginator</code> recibe <code>[length]="totalElementos()"</code> y no <code>productos().length</code>?</b></summary>

Porque la tabla solo tiene **la página actual** (por ejemplo 5 filas), pero el paginador necesita el total para calcular cuántas páginas hay y pintar "6 – 8 de 8". Ese total solo lo sabe el servidor (`SELECT COUNT(*)`) y llega en `totalElements` de `Pagina<T>`.
</details>

<details>
<summary><b>2. Escribes "ja" rápido en la búsqueda. ¿Cuántas peticiones salen y qué operadores lo deciden?</b></summary>

**Una**: `GET /api/v1/productos?page=0&size=5&q=ja&sort=precio,desc`. `debounceTime(300)` espera 300 ms sin teclas y descarta "j"; `distinctUntilChanged()` evita repetir el mismo texto; y si aun así sale otra consulta antes de que llegue la respuesta, `switchMap` cancela la anterior.
</details>

<details>
<summary><b>3. En el formulario el usuario elige "Lácteos". ¿Qué se envía al backend y por qué no el objeto categoría?</b></summary>

Se envía `categoriaId: 4`. `ProductoRequest` solo necesita la FK; el backend busca la categoría con `categoriaRepository.findById(4)` y responde 404 si no existe. Enviar el objeto completo invitaría a pensar que se puede **modificar** la categoría desde el producto, y duplicaría datos que el servidor no va a usar.
</details>

<details>
<summary><b>4. ¿Por qué hacía falta <code>flush()</code> para que el 409 de eliminar un producto con ventas fuera claro?</b></summary>

Porque `delete()` de JPA solo encola el `DELETE`; el SQL sale al commit, **después** de que el método terminó. Ahí el `ORA-02292` ya no se puede atrapar dentro del servicio y llega al handler global como un conflicto genérico (y el log ya había dicho "eliminado"). Con `flush()` el SQL se ejecuta dentro del `try`, se atrapa la `DataIntegrityViolationException` y se lanza una `ConflictException` con el nombre del producto.
</details>

<details>
<summary><b>5. Si el formulario ya tiene el validador <code>entero</code>, ¿para qué <code>accept-float-as-int: false</code> en el backend?</b></summary>

Porque cualquiera puede saltarse el formulario con `curl`. Sin esa línea, Jackson truncaba `2.5` a `2` **antes** de que Bean Validation lo viera, y el backend guardaba con `201` un valor que nadie envió. La validación del cliente es comodidad; la del servidor es la garantía.
</details>

## 🏠 Actividad autónoma (1.5 h)

**Demuestra que la paginación es del servidor y que la tabla dependiente se respeta en ambos sentidos.**

Entrega en tu repositorio, en `sales-frontend/EVIDENCIAS-semana-08.md`:

- [ ] **Network de la lista:** una tabla `Acción en pantalla | URL exacta del GET | Rango del paginador` con al menos: entrar, ordenar por Precio (2 clics), 5 filas por página, página siguiente, buscar "ja", filtrar Limpieza y ordenar por Categoría. Captura de la pestaña Network con la búsqueda mostrando **una sola** petición.
- [ ] **Tabla padre → hija:** capturas del alta del producto de stock bajo (aviso ⚠ y fila en rojo), de la edición con la categoría preseleccionada y del cambio de categoría.
- [ ] **Hija → padre:** intenta eliminar la categoría **Lácteos** mientras tiene tu producto: ¿qué `409` responde? Compáralo con el `409` de eliminar "Agua mineral 625 ml". ¿Por qué uno se decide con un `count` y el otro con la FK?
- [ ] **Los dos bugs:** para cada uno, el `curl` **antes** y **después** del arreglo y la prueba que lo fija (`ProductoEliminarTest`, `crear_conStockDecimal_devuelve400SinTruncar`).
- [ ] **Pruebas y build:** `Tests 48 passed (48)` y el `Initial total` de tu `npx ng build`.
- [ ] **Para pensar** (un párrafo): ¿qué pasaría con la paginación si dos usuarios agregan productos mientras tú pasas de la página 1 a la 2? ¿Podrías ver un producto repetido o saltarte uno? ¿Ordenar por `id` ayuda?

## 🏁 Cierre

**Ya sé hacer…**

- [ ] Modelar en TypeScript una respuesta con objeto anidado (`Producto.categoria`) y un request con FK (`categoriaId`).
- [ ] Escribir un genérico `Pagina<T>` espejo de `PaginaResponse<T>` y un servicio que arma `HttpParams` solo con los criterios que tienen valor.
- [ ] Conectar `mat-table`, `mat-sort` y `mat-paginator` a una paginación **del servidor**, incluido el orden por una propiedad de la relación (`categoria.nombre`).
- [ ] Usar `debounceTime`, `distinctUntilChanged` y `switchMap` (con `catchError` dentro) para no saturar al backend.
- [ ] Llenar un `mat-select` con la tabla padre, preseleccionarlo al editar y escribir un validador propio.
- [ ] Mostrar 400 por campo, 404 y 409 con el mensaje real del backend.
- [ ] Explicar por qué `delete()` de JPA no ejecuta el SQL al instante y cuándo usar `flush()`.

**Guarda tu avance:**

```bash
git add sales-frontend sales-backend
git commit -m "Semana 8: CRUD de productos con paginación en el servidor y mat-select de categoría"
git push
```

Compara tu trabajo con la solución: `git fetch origin && git diff origin/semana-08 -- sales-frontend/src sales-backend/src`.

**La próxima semana:** **formularios transaccionales cabecera–detalle**. Vas a construir la pantalla de **ventas**: una cabecera y un detalle de varias líneas (producto, cantidad, subtotal) con `FormArray`, que se envía en un solo `POST /api/v1/ventas` (el `VentaRequest` de la semana 4, con su lista de `detalles`). Reutilizarás `ProductoService` para elegir productos y el mismo manejo de errores (incluido el `409` de stock insuficiente).
