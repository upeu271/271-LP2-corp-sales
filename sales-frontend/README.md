# sales-frontend

Frontend SPA del **Sistema de Ventas** del curso Lenguaje de Programación II:
Angular 22 (standalone components, signals, zoneless), Angular Material 22 y Vitest.
Consume la API REST de `sales-backend`.

## Requisitos

- **Node.js 22** (LTS) y npm.
- El backend `sales-backend` corriendo en `http://localhost:8080` (ver `../sales-backend/README.md`).
  El backend ya permite el origen `http://localhost:4200` por CORS (`sales.cors.allowed-origins`).

## Arrancar

```bash
npm ci                 # instala exactamente lo de package-lock.json
npx ng serve           # http://localhost:4200 (recarga al guardar)
```

Abre <http://localhost:4200>: verás la barra superior, el menú lateral y la página de inicio.
En **Categorías** se listan, crean, editan y eliminan las categorías del backend. En **Productos** la
tabla se pagina, ordena y filtra **en el servidor** (búsqueda por nombre, filtro por categoría, aviso de
stock bajo) y el formulario elige la categoría con un `mat-select`. En **Ventas** se registran ventas con
varios productos (formulario cabecera–detalle), se filtran por fechas y estado, se anulan y se consulta el
**Reporte de ventas** de un rango.

### ¿El backend corre en otro puerto?

La URL de la API sale de `src/environments/`:

| Archivo | Se usa en | `apiBaseUrl` |
|---|---|---|
| `environment.development.ts` | `ng serve` (configuración `development`) | `http://localhost:8080` |
| `environment.ts` | `ng build` (configuración `production`) | `http://localhost:8080` (cámbiala por la URL pública al desplegar) |

Si tu backend corre en `8081`, cambia `apiBaseUrl` en `environment.development.ts` **solo en tu máquina**
(no lo subas al repositorio).

### Todas las pantallas muestran "Debes iniciar sesión" (semana 10)

Desde la semana 10 el backend exige un JWT en `Authorization: Bearer ...` y responde **401** a cada
petición de esta SPA, que todavía no inicia sesión. Es lo esperado: la semana 11 agrega la pantalla de
login, el interceptor que envía el token y la renovación con el `refreshToken`. Mientras tanto la API se
prueba con `curl` o con Swagger UI (ver `sales-backend/README.md`, sección Seguridad).

## Compilar y probar

```bash
npx ng build                  # genera dist/sales-frontend/browser/
npx ng test --watch=false     # pruebas unitarias con Vitest (una sola pasada)
npx ng test                   # modo watch mientras programas
```

## Estructura

```text
src/
├── environments/                 environment.ts / environment.development.ts (apiBaseUrl)
└── app/
    ├── app.ts · app.config.ts · app.routes.ts   raíz, providers (HttpClient + interceptores) y rutas lazy
    ├── core/                     infraestructura (una sola instancia, providedIn: 'root')
    │   ├── services/api-service.ts                arma las URL con environment.apiBaseUrl
    │   ├── interceptors/trace-id-interceptor.ts   agrega X-Trace-ID a cada petición
    │   ├── interceptors/error-interceptor.ts      avisa errores 0 (sin conexión/CORS) y 5xx
    │   ├── http/api-error.ts                      modelo del error del backend y mensajeDeError()
    │   ├── i18n/paginador-es.ts                   textos de mat-paginator en español
    │   └── i18n/fecha-adapter.ts                  datepicker en es-PE que lee fechas día/mes/año
    ├── shared/                   piezas reutilizables por cualquier feature
    │   ├── confirm-dialog/                        diálogo Sí/No (MatDialog)
    │   ├── notificacion/                          MatSnackBar (éxito / error)
    │   ├── validadores/validadores.ts             validador entero (stock, cantidad)
    │   └── fechas/fechas.ts                       Date -> "yyyy-MM-dd" sin pasar por UTC
    ├── layout/                   mat-toolbar + mat-sidenav + <router-outlet>
    └── features/
        ├── inicio/
        └── catalogo/
            ├── categoria/        modelo, servicio, lista (mat-table) y formulario (crear/editar)
            └── producto/         modelo (Producto, ProductoRequest, Pagina<T>), servicio con filtros,
                                  lista (mat-table + mat-paginator + mat-sort) y formulario con mat-select
        └── ventas/               modelo y servicio de /api/v1/ventas, formulario cabecera–detalle
                                  (FormArray + mat-autocomplete), lista con filtros, detalle y reporte
```

## Rutas

| Ruta | Página |
|---|---|
| `/inicio` | Bienvenida |
| `/catalogo/categorias` | Lista de categorías |
| `/catalogo/categorias/nueva` | Formulario de creación |
| `/catalogo/categorias/:id/editar` | Formulario de edición |
| `/catalogo/productos` | Lista de productos (paginada en el servidor) |
| `/catalogo/productos/nuevo` | Formulario de creación |
| `/catalogo/productos/:id/editar` | Formulario de edición |
| `/ventas` | Lista de ventas con filtro por rango de fechas y estado; anular |
| `/ventas/nueva` | Formulario cabecera–detalle |
| `/ventas/reporte` | Reporte de un rango: agregados, top 5 productos y ventas incluidas |
| `/ventas/:id` | Detalle de una venta; anular |

Todas se cargan de forma diferida (`loadComponent`): cada página es un chunk JS aparte.

## Paginación en el servidor (productos)

La lista no descarga todos los productos: cada cambio de página, tamaño, orden, búsqueda o categoría
arma una petición como

```text
GET /api/v1/productos?page=1&size=5&q=agua&categoriaId=1&sort=precio,desc
```

y el backend responde `{ content, page, size, totalElements, totalPages, first, last }`. El
`mat-paginator` usa `totalElements` como `length`; la búsqueda espera 300 ms sin teclear (`debounceTime`)
antes de consultar, y `switchMap` descarta la respuesta de una consulta vieja si llega una nueva.

## Formulario cabecera–detalle (ventas)

- Cada línea es un `FormGroup` (`producto`, `cantidad`) dentro de un `FormArray`; "Agregar producto" hace
  `push` y el ícono de la papelera `removeAt`.
- El producto se elige con `mat-autocomplete` que busca en el servidor
  (`GET /api/v1/productos?q=...&size=10&sort=nombre,asc`, con `debounceTime(300)` y `switchMap`). El
  control guarda el **objeto** `Producto` (con `displayWith` se muestra su nombre); si el usuario solo
  escribe texto, la línea es inválida ("Elige un producto de la lista").
- Precio, subtotales y total son `computed` sobre `toSignal(detalles.valueChanges)`; el total es
  referencial: el backend recalcula con el precio vigente y es el único que descuenta stock.
- Validaciones: al menos una línea (`Validators.required` en el `FormArray`: `minLength(1)` **no** detecta
  un arreglo vacío), cantidad entera mayor que 0 y sin productos repetidos. Si la cantidad supera el stock
  que mostró la búsqueda, aparece un aviso pero se deja enviar: el 409 real del backend
  ("Stock insuficiente para ...") se muestra arriba y el formulario conserva todo lo ingresado.
- Al registrar (201) navega a `/ventas/:id`. Anular (lista o detalle) pide confirmación y hace
  `PATCH /api/v1/ventas/:id/anular`.

## Presupuesto del bundle inicial

En `angular.json` el aviso (`maximumWarning`) del presupuesto `initial` subió de **500 kB a 550 kB**
(el error sigue en 1 MB). Todas las pantallas nuevas son lazy, pero el bundle inicial pasó de 498 kB a
508 kB (≈124 kB transferidos con compresión): el `DatePipe` de las pantallas de ventas usa código de
`@angular/common` (el formateador de fechas) y esbuild lo ubica en `main` porque `main` ya incluye ese
mismo módulo de `@angular/common`. Se acepta porque es código de Angular que se descarga una sola vez; las
pantallas siguen siendo chunks aparte (`venta-form` 30 kB, `venta-list` 9 kB, `venta-reporte` 9 kB).
Para ver qué entra en `main`: `npx ng build --stats-json` y revisar `dist/sales-frontend/browser-stats.json`.

## Desplegar

`ng build` deja HTML/JS/CSS estáticos en `dist/sales-frontend/browser/`; solo eso se publica (sin `node_modules`).
Antes, apunta `environment.ts` a la URL pública del backend y agrega ese origen a `sales.cors.allowed-origins`.
