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
stock bajo) y el formulario elige la categoría con un `mat-select`.

### ¿El backend corre en otro puerto?

La URL de la API sale de `src/environments/`:

| Archivo | Se usa en | `apiBaseUrl` |
|---|---|---|
| `environment.development.ts` | `ng serve` (configuración `development`) | `http://localhost:8080` |
| `environment.ts` | `ng build` (configuración `production`) | `http://localhost:8080` (cámbiala por la URL pública al desplegar) |

Si tu backend corre en `8081`, cambia `apiBaseUrl` en `environment.development.ts` **solo en tu máquina**
(no lo subas al repositorio).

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
    │   └── i18n/paginador-es.ts                   textos de mat-paginator en español
    ├── shared/                   piezas reutilizables por cualquier feature
    │   ├── confirm-dialog/                        diálogo Sí/No (MatDialog)
    │   └── notificacion/                          MatSnackBar (éxito / error)
    ├── layout/                   mat-toolbar + mat-sidenav + <router-outlet>
    └── features/
        ├── inicio/
        └── catalogo/
            ├── categoria/        modelo, servicio, lista (mat-table) y formulario (crear/editar)
            └── producto/         modelo (Producto, ProductoRequest, Pagina<T>), servicio con filtros,
                                  lista (mat-table + mat-paginator + mat-sort) y formulario con mat-select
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

## Desplegar

`ng build` deja HTML/JS/CSS estáticos en `dist/sales-frontend/browser/`; solo eso se publica (sin `node_modules`).
Antes, apunta `environment.ts` a la URL pública del backend y agrega ese origen a `sales.cors.allowed-origins`.
