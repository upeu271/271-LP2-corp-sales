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

### Iniciar sesión (semana 11)

Desde la semana 10 el backend exige un JWT; desde la semana 11 la SPA abre en `/login`. Usuarios de
prueba (los crea `sales-backend/db/05_seguridad.sql`):

| Usuario | Contraseña | Roles | Qué ve |
|---|---|---|---|
| `admin` | `admin123` | ADMIN, SUPERVISOR, VENDEDOR | todo, incluido crear/editar/eliminar en el catálogo |
| `supervisor` | `super123` | SUPERVISOR, VENDEDOR | ventas, anular y reporte; catálogo solo lectura |
| `vendedor` | `vende123` | VENDEDOR | registrar y consultar ventas; catálogo solo lectura |

"Salir" (barra superior) borra los tokens de esta pestaña. Ver la sección **Seguridad** más abajo.

## Compilar y probar

```bash
npx ng build                  # genera dist/sales-frontend/browser/
npx ng test --watch=false     # pruebas unitarias con Vitest (una sola pasada)
npx ng test                   # modo watch mientras programas
npm run format:check          # formato con Prettier (lo mismo que revisa la CI)
```

## Pruebas E2E con Playwright (semana 14)

Un navegador de verdad contra la aplicación de verdad (frontend + backend + Oracle), sin mocks. Están en
`e2e/` y usan el **Google Chrome instalado** (`channel: 'chrome'` en `playwright.config.ts`), así que no hace
falta `npx playwright install` (descarga ~150 MB).

| Archivo | Qué prueba |
|---|---|
| `autenticacion.spec.ts` | ruta protegida → login → vuelve a ella; clave incorrecta; menú según el rol; cerrar sesión |
| `permisos.spec.ts` | VENDEDOR en `/ventas/reporte` o `/catalogo/productos/nuevo` → "No tienes permiso"; URL inexistente → "Página no encontrada" |
| `ventas.spec.ts` | VENDEDOR registra una venta (el stock baja); pedir más que el stock muestra el 409 del backend |
| `accesibilidad.spec.ts` | axe-core (WCAG 2.1 A/AA + buenas prácticas) en cada pantalla; teclado y foco |

```bash
# Contra ng serve (http://localhost:4200) y el backend de environment.development.ts:
npm start                                   # en otra terminal
npm run e2e

# Contra la pila de producción de ../deploy (nginx en 8088, API en el mismo origen):
E2E_BASE_URL=http://localhost:8088 npm run e2e

npm run e2e -- --headed ventas              # ver el navegador; solo los archivos que contienen "ventas"
npm run e2e:reporte                         # reporte HTML (playwright-report/)
```

Variables: `E2E_BASE_URL` (dónde está la SPA), `E2E_API_URL` (dónde está la API para preparar/limpiar datos;
por defecto `http://localhost:8080` con ng serve, o el mismo origen) y `E2E_CHANNEL` (`chrome` por defecto;
`chromium` si instalaste el de Playwright).

Las pruebas comparten la base de datos, por eso corren **una a la vez** (`workers: 1`). La venta de prueba
se anula al final (`afterEach`), así el stock queda igual; la venta ANULADA queda como historial. Si una
prueba falla se guardan una captura y la traza (`npx playwright show-trace test-results/.../trace.zip`).

## Accesibilidad (semana 14)

- Regiones: `<header>` (barra), `<nav aria-label="Menú principal">` y `<main id="contenido">`.
- "Saltar al contenido": primer elemento al pulsar Tab; lleva el foco al `<main>`.
- Al cambiar de página el foco pasa al `<main>` (en una SPA el navegador no recarga y un lector de pantalla
  no se enteraría); el menú marca la opción actual con `aria-current="page"`.
- Un `<h1>` por pantalla (en formularios es el título de la tarjeta: `<h1 mat-card-title>`), barras de
  progreso con `aria-label` y la columna de botones con un encabezado solo para lectores (`.solo-lector`).
- Los colores salen del tema de Material (contraste AA comprobado con axe-core).

## Estructura

```text
src/
├── environments/                 environment.ts / environment.development.ts (apiBaseUrl)
└── app/
    ├── app.ts · app.config.ts · app.routes.ts   raíz, providers (HttpClient + interceptores) y rutas lazy
    ├── core/                     infraestructura (una sola instancia, providedIn: 'root')
    │   ├── services/api-service.ts                arma las URL con environment.apiBaseUrl
    │   ├── auth/auth-service.ts                   sesión con signals: login, logout, refrescar, roles
    │   ├── auth/jwt.ts                            lee el payload del JWT (exp, sub, roles) sin verificar firma
    │   ├── auth/si-tiene-rol.ts                   directiva estructural *siTieneRol
    │   ├── auth/testing/auth-falso.ts             AuthFalso y jwtDePrueba() para las pruebas
    │   ├── guards/auth-guard.ts · rol-guard.ts     exige sesión (/login?returnUrl=…) y data.roles (/sin-permiso)
    │   ├── guards/id-valido-guard.ts              :id entero positivo o /no-encontrado (semana 14)
    │   ├── interceptors/trace-id-interceptor.ts   agrega X-Trace-ID a cada petición
    │   ├── interceptors/auth-interceptor.ts       Bearer, refresh ante vencimiento/401, aviso de 403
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
        ├── login/                formulario reactivo de inicio de sesión
        ├── sin-permiso/          destino del rolGuard
        ├── no-encontrado/        "Página no encontrada" (URL inexistente o :id inválido, semana 14)
        └── catalogo/
            ├── categoria/        modelo, servicio, lista (mat-table) y formulario (crear/editar)
            └── producto/         modelo (Producto, ProductoRequest, Pagina<T>), servicio con filtros,
                                  lista (mat-table + mat-paginator + mat-sort) y formulario con mat-select
        └── ventas/               modelo y servicio de /api/v1/ventas, formulario cabecera–detalle
                                  (FormArray + mat-autocomplete), lista con filtros, detalle y reporte
```

## Rutas

| Ruta | Página | Roles (`data.roles`) |
|---|---|---|
| `/login` | Inicio de sesión (pública) | — |
| `/inicio` | Bienvenida | con sesión |
| `/catalogo/categorias` | Lista de categorías | con sesión |
| `/catalogo/categorias/nueva` | Formulario de creación | ADMIN |
| `/catalogo/categorias/:id/editar` | Formulario de edición | ADMIN |
| `/catalogo/productos` | Lista de productos (paginada en el servidor) | con sesión |
| `/catalogo/productos/nuevo` | Formulario de creación | ADMIN |
| `/catalogo/productos/:id/editar` | Formulario de edición | ADMIN |
| `/ventas` | Lista de ventas con filtro por rango de fechas y estado; anular (SUPERVISOR/ADMIN) | con sesión |
| `/ventas/nueva` | Formulario cabecera–detalle | con sesión |
| `/ventas/reporte` | Reporte de un rango: agregados, top 5 productos y ventas incluidas | SUPERVISOR, ADMIN |
| `/ventas/:id` | Detalle de una venta; anular (SUPERVISOR/ADMIN) | con sesión |
| `/sin-permiso` | "No tienes permiso" | con sesión |
| cualquier otra (y `:id` no numérico) | "Página no encontrada" (`idValidoGuard`, semana 14) | con sesión |

Todas se cargan de forma diferida (`loadComponent`): cada página es un chunk JS aparte.

## Seguridad (semana 11)

- **`AuthService`** (`core/auth/`): guarda `accessToken` en un `signal`; `usuario`, `roles` y
  `autenticado` son `computed` sobre los claims del token (`sub`, `nombre`, `realm_access.roles`).
  `login()` → `POST /api/v1/auth/login`; `refrescar()` → `POST /api/v1/auth/refresh` con el `refreshToken`
  (si ya hay una renovación en curso, todas las peticiones esperan **la misma**: `shareReplay(1)`);
  `logout()` borra todo y va a `/login`.
- **Almacenamiento: `sessionStorage`** (por pestaña, se borra al cerrarla) para sobrevivir a F5. Ante un
  XSS, `sessionStorage` y `localStorage` se pueden leer igual; la diferencia es cuánto tiempo queda
  expuesto el `refreshToken` (8 h) y si se comparte entre pestañas. Lo más seguro sería una cookie
  `HttpOnly` para el refresh (requiere cambios en el backend).
- **`authInterceptor`** (orden: `traceId` → `auth` → `error`): pone `Authorization: Bearer` solo en
  peticiones a `environment.apiBaseUrl` y nunca en `/auth/login` ni `/auth/refresh`; si el token ya venció
  (claim `exp`, con 10 s de margen) lo renueva **antes** de enviar; ante un 401 renueva **una vez** y
  reintenta; si la renovación falla, avisa "Tu sesión expiró…" y manda a `/login?returnUrl=<pantalla>`.
  Ante un 403 avisa "No tienes permiso para realizar esta operación." (la pantalla muestra además el
  mensaje del backend).
- **Guards**: la ruta del layout tiene `canActivate: [authGuard]` y `canActivateChild: [rolGuard]`; cada
  página declara `data: { roles: [...] }` si lo necesita.
- **Menú y botones por rol**: el menú es un `computed` (`opcionesVisibles`); los botones usan la directiva
  `*siTieneRol="'ADMIN'"` o un `@if (puedeAnular())`.
- Ocultar un botón **no** es seguridad: el backend vuelve a validar el rol en cada petición (un VENDEDOR
  que llame a `PATCH /ventas/1/anular` con `curl` recibe 403 igual).

Para ver la renovación automática, arranca el backend con
`./mvnw spring-boot:run -Dspring-boot.run.arguments="--sales.jwt.expiracion-minutos=1"`, inicia sesión,
espera más de 2 minutos (60 s de vida + 60 s de tolerancia de reloj del backend) y navega: en DevTools →
Network verás `refresh` y luego las peticiones con el token nuevo.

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

Semana 13: el bundle inicial bajó de **503.73 kB a 344.13 kB** (transferidos: 123.63 kB → 93.46 kB). Los
interceptores usan `NotificacionService`, y este importaba `MatSnackBar`, que arrastraba el overlay de CDK y
parte de Material a `main.js` (~200 kB sin comprimir). Ahora el service carga `@angular/material/snack-bar`
con `import()` la primera vez que muestra un mensaje. Con eso el presupuesto `initial` de `angular.json`
volvió a ser estricto: aviso en **400 kB** y error en **500 kB** (antes 550 kB / 1 MB), para que una
regresión así rompa el build.

Todas las rutas ya eran lazy (`loadComponent`). Se probó `@defer (on idle)` para las tablas del reporte y
se descartó: MatTable ya está en un chunk compartido con las otras listas, así que el chunk del reporte no
bajó, y el runtime de `@defer` sumó ~30 kB a `main` (344 → 374 kB). Medir antes de optimizar.

Para ver qué entra en `main`: `npx ng build --stats-json` y revisar `dist/sales-frontend/browser-stats.json`.

## Desplegar (semana 13)

La imagen Docker (`Dockerfile` multi-etapa) compila con Node 22 y sirve `dist/sales-frontend/browser/` con
nginx (`nginx.conf`):

- SPA: cualquier ruta que no sea un archivo (`/ventas/7`) responde `index.html`.
- `/api/**` se reenvía al backend (`BACKEND_URL`, por defecto `http://backend:8080`): SPA y API comparten
  origen, así que no hay CORS. Por eso `environment.ts` (producción) tiene `apiBaseUrl: ''`, y el
  `authInterceptor` solo envía el token a rutas relativas `/api/...` (`rutaDelBackend`).
- Semana 14: si el backend no responde (caído o reiniciándose), nginx contesta `503` con el mismo JSON de
  errores del backend (`error_page 502 503 504 = @api_no_disponible`) en vez de su página HTML, y la SPA
  muestra "El servidor no está disponible en este momento…".
- gzip para JS/CSS/JSON; los archivos con hash (`main-XXXXXXXX.js`) se cachean 1 año (`immutable`) e
  `index.html` nunca (`no-cache`).

```bash
docker build -t sales-frontend:semana-14 .
```

La pila completa se levanta desde [`../deploy`](../deploy/compose.yml): `docker compose up -d --build` y
luego <http://localhost:8088>.
