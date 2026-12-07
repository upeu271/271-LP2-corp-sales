# Semana 7 · Creación y arquitectura de la SPA

<!-- gen:encabezado -->
| Unidad | Semana | Fecha | Rama de inicio | Rama de llegada | Tiempo total |
|---|:---:|---|---|---|---|
| 2. Frontend SPA empresarial seguro | 7 de 16 | 26-04-2027 | [`semana-06`](https://github.com/upeu271/271-LP2-corp-sales/tree/semana-06) | [`semana-07`](https://github.com/upeu271/271-LP2-corp-sales/tree/semana-07) | 4 h (2 h teoría + 2 h práctica) + 1.5 h autónomas |
<!-- /gen:encabezado -->

<!-- gen:meditacion -->
## 🙏 Meditación (3–5 min) · Decentemente y con orden

> **1 Corintios 14:40 (RVR1960).** «pero hágase todo decentemente y con orden.»

La iglesia de Corinto tenía muchos dones, pero sus reuniones eran confusas: todos hablaban a la vez y nadie entendía. Pablo no apaga los dones; les da orden para que edifiquen a todos.

Hoy creas la SPA: un layout, un menú, rutas, módulos y servicios. Una aplicación sin estructura puede funcionar al principio, pero pronto nadie sabe dónde está cada cosa ni qué componente hace qué. El orden no es rigidez: es lo que permite que el sistema crezca y que otros puedan entenderlo y servir a través de él. Un menú claro también es una forma de respeto hacia el usuario, que no debería perderse buscando una opción.

El orden externo suele reflejar un orden interno. Planificar la semana, separar tiempo para estudiar, descansar y adorar, y cuidar tu cuerpo, también es parte de "hacer todo con orden". En la tradición adventista, el descanso del sábado recuerda que el orden incluye detenerse.

**Para dialogar:** ¿Qué área de tu vida necesita hoy un "layout" más claro?

**Para esta semana:** Antes de crear un componente, dibuja en papel el árbol de rutas y módulos de tu SPA.

<sub>Esta meditación forma parte de las [16 meditaciones del curso](../meditaciones.md).</sub>
<!-- /gen:meditacion -->

## 🎯 Meta de hoy

Durante seis semanas tu backend solo habló con `curl`, Swagger y las pruebas. Hoy le das **una cara**: creas `sales-frontend`, una **SPA** (*Single Page Application*) en **Angular 22** con **Angular Material**, que consume `GET/POST/PUT/DELETE /api/v1/categorias` del `sales-backend`.

Al terminar vas a tener:

- Un proyecto Angular moderno: **componentes standalone**, estado con **signals**, **sin `zone.js`** (zoneless) y todas las páginas en **rutas lazy** (cada una es un archivo JS que se descarga solo cuando entras).
- Una arquitectura por carpetas que se va a mantener hasta la semana 16: **`core/`** (infraestructura), **`shared/`** (piezas reutilizables), **`layout/`** (barra + menú) y **`features/`** (las pantallas del negocio).
- Un `ApiService` que arma las URL con **`environment.apiBaseUrl`** y dos **interceptores HTTP**: uno agrega el `X-Trace-ID` que ya entiende tu backend y otro avisa los errores que ninguna pantalla puede resolver (**status 0** y **5xx**).
- El CRUD de categorías: lista con **`mat-table`**, formulario reactivo para crear y editar, y un **diálogo de confirmación** al eliminar que muestra el **`409`** real del backend: *"No se puede eliminar la categoría 'Bebidas' porque tiene 3 producto(s) asociado(s)"*.

Partes de la rama `semana-06` y llegas a la rama `semana-07`. **El backend no cambia esta semana**: todo lo nuevo vive en la carpeta `sales-frontend/`.

## 🔥 Reto de arranque

Un compañero levantó el frontend con `npx ng serve --port 4300` porque el 4200 lo tenía ocupado. La pantalla de categorías le muestra esto:

![La pantalla de categorías con la alerta "No se pudo conectar con el servidor. Verifica que el backend esté arriba y que permita este origen (CORS)." y un snackbar con la traza 9e556029](img/semana-07/09-cors-4300.png)

Y la consola de Chrome dice:

```text
Access to fetch at 'http://localhost:8080/api/v1/categorias' from origin 'http://localhost:4300' has been blocked by CORS policy: Response to preflight request doesn't pass access control check: No 'Access-Control-Allow-Origin' header is present on the requested resource.
Failed to load resource: net::ERR_FAILED http://localhost:8080/api/v1/categorias
```

Él jura que el backend está bien, porque `curl http://localhost:8080/api/v1/categorias` le devuelve las 4 categorías. Piensa en parejas durante 3 minutos:

1. ¿Por qué `curl` funciona y el navegador no? ¿Quién está bloqueando, el backend o Chrome?
2. Es un simple `GET`. En la semana 5 viste que un `GET` sin cabeceras raras **no** necesita *preflight*. Entonces, ¿por qué aquí sí hubo un `OPTIONS` antes?
3. El snackbar dice `(traza 9e556029)`. Si buscas `9e556029` en el log del backend, ¿la vas a encontrar?

> [!NOTE]
> Vas a provocar exactamente este error en el Bloque I. Pista para la pregunta 2: hoy escribes un **interceptor** que le agrega a **todas** las peticiones una cabecera que el navegador no considera "simple".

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

**Una SPA es una sola página que cambia de contenido.** El navegador descarga **una vez** `index.html` y los archivos JavaScript de Angular. Desde ahí, cuando haces clic en "Categorías", **no** se pide otra página al servidor: el **router** de Angular cambia el componente que se pinta y actualiza la URL. Los datos se piden aparte, como **JSON**, a la API. Por eso el frontend (`ng serve` en `http://localhost:4200`) y el backend (`http://localhost:8080`) son **dos procesos y dos orígenes distintos**, y por eso configuraste CORS en la semana 5.

**Angular 22, estilo moderno.** El proyecto usa lo que Angular trae por defecto hoy:

| Idea | Qué significa en tu código |
|---|---|
| **Componentes standalone** | No hay `NgModule`. Cada componente declara en `imports: [...]` lo que usa su plantilla (`RouterLink`, `MatTableModule`...). |
| **`inject()`** | Las dependencias se piden con `private readonly http = inject(HttpClient)`, sin constructor. |
| **Signals** | El estado de la pantalla es `signal(...)`: se lee llamándolo (`cargando()`) y se cambia con `.set()` o `.update()`. `computed()` deriva valores e `input()` recibe datos de fuera (por ejemplo, el `:id` de la ruta). |
| **Zoneless** | No existe `zone.js`. Angular repinta cuando cambia un signal o cuando ocurre un evento de la plantilla. Regla práctica: **todo lo que la vista muestra va en un signal**. |
| **Control de flujo** | `@if (...) { }` y `@for (x of lista; track x.id) { }` en la plantilla, en lugar de `*ngIf` y `*ngFor`. |

**Arquitectura por carpetas: cada cosa en su sitio.** Igual que el backend tiene capas, la SPA tiene zonas con una responsabilidad:

| Carpeta | Qué contiene | Regla | Se parece a... (backend) |
|---|---|---|---|
| `core/` | `ApiService`, interceptores, modelo de error | Una sola instancia (`providedIn: 'root'`); no conoce ninguna pantalla | `CorrelationIdFilter`, `GlobalExceptionHandler` |
| `shared/` | `ConfirmDialog`, `NotificacionService` | Reutilizable por cualquier feature; no conoce el negocio | utilidades comunes |
| `layout/` | `mat-toolbar` + `mat-sidenav` + `<router-outlet>` | El marco de todas las pantallas | — |
| `features/` | `inicio/`, `catalogo/categoria/` | Una carpeta por caso de uso; un feature **no** importa a otro | un módulo de Spring Modulith |

**Rutas lazy.** En `app.routes.ts` cada página se declara con `loadComponent: () => import('./...')`. El compilador corta el código en **chunks**: `categoria-list` (94 kB) solo se descarga cuando alguien entra a `/catalogo/categorias`. La primera carga es más liviana y cada feature crece sin engordar a los demás.

**La URL del backend no se escribe en los componentes.** Vive en `src/environments/`: `environment.development.ts` (lo usa `ng serve`) y `environment.ts` (lo usa `ng build`). `ApiService.url('/api/v1/categorias')` la completa. Si mañana el backend se publica en otro dominio, cambias **un archivo**.

**Interceptores: un filtro, pero del lado del cliente.** Un `HttpInterceptorFn` ve **todas** las peticiones que salen por `HttpClient` y todas las respuestas que vuelven, en el orden en que los registras en `provideHttpClient(withInterceptors([...]))`:

- `traceIdInterceptor` agrega `X-Trace-ID: <uuid>`. El `CorrelationIdFilter` del backend (semana 2) lo reutiliza y lo escribe en **cada línea del log**: un error que ve el usuario se busca en el servidor por ese id.
- `errorInterceptor` decide **quién** avisa un error. Los que ninguna pantalla puede resolver (**status 0**: no hubo respuesta legible, porque el servidor está caído o CORS la bloqueó; y **5xx**) se avisan **aquí**, con un snackbar que trae los 8 primeros caracteres de la traza. Los **4xx** (400, 404, 409) se **re-lanzan** sin aviso, porque cada pantalla sabe dónde mostrar *"Ya existe una categoría con el nombre 'bebidas'"*.

**El formulario es espejo del DTO, no su reemplazo.** El formulario reactivo repite las reglas de `CategoriaRequest` (`@NotBlank` → `Validators.required`, `@Size(max = 80)` → `Validators.maxLength(80)`) para avisar **antes** de enviar. Pero la validación del cliente es **comodidad**, no seguridad: cualquiera puede saltársela con `curl`. El backend sigue validando y, si responde `400` con `errores`, la SPA los pinta bajo cada campo.

**Mapa de carpetas y de la carga diferida** (los tamaños son los reales de `npx ng build`):

```mermaid
flowchart LR
    subgraph INICIAL["Carga inicial · main.js 461 kB"]
        MAIN["main.ts<br/>bootstrapApplication(App, appConfig)"]
        CFG["app.config.ts<br/>provideRouter · provideHttpClient"]
        CORE["core/<br/>ApiService · traceIdInterceptor<br/>errorInterceptor · api-error"]
        SH["shared/<br/>NotificacionService (MatSnackBar)"]
        MAIN --> CFG
        CFG --> CORE
        CORE --> SH
    end
    subgraph LAZY["Chunks lazy · loadComponent"]
        LAY["layout/ · 63 kB<br/>toolbar + sidenav + router-outlet"]
        INI["features/inicio · 1 kB<br/>/inicio"]
        LIS["features/catalogo/categoria · 94 kB<br/>/catalogo/categorias"]
        FRM["features/catalogo/categoria · 76 kB<br/>/catalogo/categorias/nueva<br/>/catalogo/categorias/:id/editar"]
        DLG["shared/confirm-dialog<br/>(se carga junto con categoria-list)"]
    end
    CFG -->|"ruta ''"| LAY
    LAY -->|"router-outlet"| INI
    LAY -->|"router-outlet"| LIS
    LAY -->|"router-outlet"| FRM
    LIS -.-> DLG
    LIS -->|"HttpClient"| API[("sales-backend<br/>localhost:8080/api/v1")]
    FRM -->|"HttpClient"| API
```

**Lo que construyes hoy** (componentes, servicios, interceptores y modelos):

```mermaid
classDiagram
    direction LR
    class App {
        <<component>>
        template: router-outlet
    }
    class Layout {
        <<component>>
        #menuAbierto: WritableSignal~boolean~
        #opciones: OpcionMenu[]
        #alternarMenu() void
    }
    class Inicio {
        <<component>>
    }
    class CategoriaList {
        <<component>>
        #categorias: WritableSignal~Categoria[]~
        #cargando: WritableSignal~boolean~
        #error: WritableSignal~string~
        #columnas: string[]
        +ngOnInit() void
        +cargar() void
        +eliminar(categoria) void
    }
    class CategoriaForm {
        <<component>>
        +id: InputSignal~string~
        #esEdicion: Signal~boolean~
        #form: FormGroup
        +ngOnInit() void
        +guardar() void
        -mostrarErrorDelServidor(err) void
    }
    class ConfirmDialog {
        <<component>>
        #data: ConfirmDialogData
    }
    class ConfirmDialogData {
        <<interface>>
        titulo: string
        mensaje: string
        textoConfirmar: string
    }
    class CategoriaService {
        <<service>>
        -http: HttpClient
        -api: ApiService
        +listar() Observable~Categoria[]~
        +obtener(id) Observable~Categoria~
        +crear(req) Observable~Categoria~
        +actualizar(id, req) Observable~Categoria~
        +eliminar(id) Observable~void~
    }
    class ApiService {
        <<service>>
        -baseUrl: string
        +url(path) string
    }
    class NotificacionService {
        <<service>>
        +exito(mensaje) void
        +error(mensaje) void
    }
    class traceIdInterceptor {
        <<HttpInterceptorFn>>
        agrega X-Trace-ID
    }
    class errorInterceptor {
        <<HttpInterceptorFn>>
        avisa status 0 y 5xx
        re-lanza 4xx
    }
    class Categoria {
        <<interface>>
        id: number
        nombre: string
        descripcion: string o null
    }
    class CategoriaRequest {
        <<interface>>
        nombre: string
        descripcion: string o null
    }
    class ApiError {
        <<interface>>
        status: number
        message: string
        path: string
        errores: Record
    }

    App --> Layout : router-outlet
    Layout --> Inicio : router-outlet lazy
    Layout --> CategoriaList : router-outlet lazy
    Layout --> CategoriaForm : router-outlet lazy
    CategoriaList ..> CategoriaService : inject
    CategoriaList ..> ConfirmDialog : MatDialog.open
    CategoriaList ..> NotificacionService : inject
    CategoriaForm ..> CategoriaService : inject
    CategoriaForm ..> NotificacionService : inject
    CategoriaForm ..> ApiError : apiErrorDe
    ConfirmDialog --> ConfirmDialogData
    CategoriaService ..> ApiService : inject
    CategoriaService ..> CategoriaRequest : envía
    CategoriaList "1" o-- "0..*" Categoria : categorias
    traceIdInterceptor ..> CategoriaService : intercepta su HttpClient
    errorInterceptor ..> NotificacionService : inject
    errorInterceptor ..> ApiError : mensajeDeError
```

> [!NOTE]
> En el diagrama, `#` es `protected` (solo la plantilla del componente lo usa) y `string o null` es el tipo TypeScript `string | null`. `traceIdInterceptor` y `errorInterceptor` no son clases sino **funciones**: se dibujan como clase solo para ver con quién se relacionan.

**El flujo estrella de hoy: eliminar una categoría que tiene productos.** Fíjate en quién decide mostrar el error y en que el `errorInterceptor` **deja pasar** el 409:

```mermaid
sequenceDiagram
    autonumber
    actor U as Usuario
    participant L as CategoriaList
    participant D as ConfirmDialog
    participant S as CategoriaService
    participant T as traceIdInterceptor
    participant E as errorInterceptor
    participant API as sales-backend :8080
    U->>L: clic en el ícono Eliminar de "Bebidas"
    L->>D: dialog.open(ConfirmDialog, data)
    D-->>U: ¿Seguro que deseas eliminar la categoría "Bebidas"?
    alt Cancelar
        D-->>L: afterClosed() emite false
        Note over L: filter(confirmado === true) corta el flujo y no sale ninguna petición
    else Eliminar y la categoría tiene productos
        D-->>L: afterClosed() emite true
        L->>S: switchMap → eliminar(1)
        S->>T: DELETE /api/v1/categorias/1
        T->>E: next(req con X-Trace-ID a08e23f2...)
        E->>API: OPTIONS (preflight) y luego DELETE
        API->>API: countByCategoriaId(1) = 3 → ConflictException
        API-->>E: 409 Conflict + message
        Note over E: es 4xx: no muestra snackbar, solo throwError(err)
        E-->>T: HttpErrorResponse 409
        T-->>S: HttpErrorResponse 409
        S-->>L: error(err)
        L->>L: error.set(mensajeDeError(err))
        L-->>U: alerta roja "No se puede eliminar la categoría 'Bebidas' porque tiene 3 producto(s) asociado(s)"
    else Eliminar y la categoría no tiene productos
        D-->>L: afterClosed() emite true
        L->>S: switchMap → eliminar(5)
        S->>API: DELETE /api/v1/categorias/5 (pasa por los dos interceptores)
        API-->>S: 204 No Content
        S-->>L: next()
        L-->>U: snackbar "Categoría "Congelados" eliminada." y cargar() repinta la tabla
    end
```

<!-- gen:enlaces -->
> [!TIP]
> **Explicación interactiva de la semana 7:** [ábrela en GitHub Pages](https://upeu271.github.io/271-LP2-corp-sales/interactivo/semana-07/)
> o, si clonaste el repositorio, con doble clic en [`docs/interactivo/semana-07/index.html`](../../interactivo/semana-07/index.html).
<!-- /gen:enlaces -->

## 🛠️ Práctica guiada

> [!IMPORTANT]
> Requisitos: **Node.js 22 LTS** con npm (`node -v` debe decir `v22.x`), **Google Chrome**, y el **backend de la semana 6 corriendo en `http://localhost:8080`** con Oracle encendido (`docker ps` muestra `sales-oracle` **healthy**). No necesitas instalar Angular CLI de forma global: todo se ejecuta con `npx`.
>
> Trabaja con **dos terminales**: una para el backend (`cd sales-backend && ./mvnw spring-boot:run`) y otra para el frontend.

### Bloque A · Crear el proyecto

- [ ] **A1.** Desde la **raíz de tu repositorio** (al lado de `sales-backend/`), genera el proyecto:

  ```bash
  npx @angular/cli@22 new sales-frontend --style=css --ssr=false --routing --skip-git --defaults --ai-config=none
  cd sales-frontend
  ```

  | Opción | Por qué |
  |---|---|
  | `--ssr=false` | Una SPA pura: todo se pinta en el navegador. No necesitamos renderizado en el servidor. |
  | `--skip-git` | Tu repositorio ya tiene Git en la raíz; no queremos un repositorio dentro de otro. |
  | `--defaults` | Acepta lo moderno por defecto: standalone, **sin `zone.js`**, Vitest para las pruebas. |
  | `--ai-config=none` | No genera archivos de configuración para asistentes de IA. |

- [ ] **A2.** Agrega Angular Material (tema Material 3, fuente Roboto e íconos **Material Symbols**):

  ```bash
  npx ng add @angular/material --skip-confirmation --defaults
  ```

  Crea `src/material-theme.scss`, lo registra en `angular.json` y agrega a `src/index.html` las fuentes Roboto y **Material Symbols Outlined**.

- [ ] **A3.** Genera los archivos de ambiente:

  ```bash
  npx ng generate environments
  ```

  Crea `src/environments/environment.ts` y `environment.development.ts`, y agrega en `angular.json` un `fileReplacements` para que `ng serve` use el de desarrollo.

- [ ] **A4.** Limpia lo que no vas a usar: borra la carpeta `.vscode/` generada y la página de bienvenida `src/app/app.html` (y `src/app/app.css` si existe). Cambia en `src/index.html` el idioma y el título:

  ```html
  <html lang="es">
    <head>
      <meta charset="utf-8" />
      <title>Sistema de Ventas</title>
  ```

- [ ] **A5.** Deja el componente raíz **solo** con el router. Todo el marco visual irá en `layout/`. `src/app/app.ts`:

  ```ts
  import { Component } from '@angular/core';
  import { RouterOutlet } from '@angular/router';

  /** Componente raíz: solo aloja el router. El marco visual vive en layout/. */
  @Component({
    selector: 'app-root',
    imports: [RouterOutlet],
    template: '<router-outlet />',
  })
  export class App {}
  ```

> [!TIP]
> **Punto de control A.** En `package.json` tienes `@angular/core` y `@angular/material` **22.3.x**, `vitest` y **ningún** `zone.js`. `npx ng build` termina con `Application bundle generation complete.` Las versiones con las que se probó la rama: Angular 22.3, Angular Material 22.3.2, TypeScript 6.0.3, Vitest 5.1.2, Node 22.22.3 y npm 10.9.8.

### Bloque B · Ambientes, `ApiService` y providers

- [ ] **B1.** `src/environments/environment.development.ts` (lo usa `ng serve`):

  ```ts
  // Configuración de DESARROLLO (ng serve). angular.json la usa en lugar de environment.ts
  // gracias a "fileReplacements" de la configuración development.
  export const environment = {
    production: false,
    apiBaseUrl: 'http://localhost:8080',
  };
  ```

  Y `src/environments/environment.ts` (lo usa `ng build`), igual pero con `production: true` y el comentario *"Cambia apiBaseUrl por la URL pública del backend al desplegar"*.

- [ ] **B2.** `src/app/core/services/api-service.ts`:

  ```ts
  import { Injectable } from '@angular/core';
  import { environment } from '../../../environments/environment';

  /** Arma las URL absolutas del backend a partir de environment.apiBaseUrl. */
  @Injectable({ providedIn: 'root' })
  export class ApiService {
    private readonly baseUrl = environment.apiBaseUrl;

    url(path: string): string {
      const normalizado = path.startsWith('/') ? path : `/${path}`;
      return `${this.baseUrl}${normalizado}`;
    }
  }
  ```

  > [!IMPORTANT]
  > Importa **siempre** `environments/environment` (sin `.development`). El reemplazo lo hace `angular.json` al compilar; si importas el de desarrollo a mano, tu build de producción apuntará a `localhost`.

- [ ] **B3.** `src/app/app.config.ts`, el "`application.yml`" de Angular: aquí se registran el router, `HttpClient` con sus interceptores y la fuente de los íconos. Los interceptores los creas en el Bloque C; si tu IDE marca error en los `import`, es normal por ahora.

  ```ts
  import { ApplicationConfig, provideBrowserGlobalErrorListeners } from '@angular/core';
  import { provideHttpClient, withInterceptors } from '@angular/common/http';
  import { provideRouter, withComponentInputBinding } from '@angular/router';
  import { MAT_ICON_DEFAULT_OPTIONS } from '@angular/material/icon';
  import { routes } from './app.routes';
  import { errorInterceptor } from './core/interceptors/error-interceptor';
  import { traceIdInterceptor } from './core/interceptors/trace-id-interceptor';

  export const appConfig: ApplicationConfig = {
    providers: [
      provideBrowserGlobalErrorListeners(),
      provideRouter(routes, withComponentInputBinding()),
      // Orden: primero se agrega el X-Trace-ID y luego se vigilan los errores de la respuesta.
      provideHttpClient(withInterceptors([traceIdInterceptor, errorInterceptor])),
      // index.html carga la fuente "Material Symbols Outlined" (la agregó ng add @angular/material).
      { provide: MAT_ICON_DEFAULT_OPTIONS, useValue: { fontSet: 'material-symbols-outlined' } },
    ],
  };
  ```

  | Provider | Para qué |
  |---|---|
  | `withComponentInputBinding()` | El parámetro `:id` de la ruta llega al componente como un `input()`. Ya no necesitas `ActivatedRoute.snapshot`. |
  | `withInterceptors([a, b])` | La petición pasa por `a` y luego por `b`; la respuesta vuelve en orden inverso. |
  | `MAT_ICON_DEFAULT_OPTIONS` | `<mat-icon>delete</mat-icon>` usa la fuente Material Symbols que cargó `index.html`. |

> [!TIP]
> **Punto de control B.** Tienes `environment.ts`, `environment.development.ts`, `core/services/api-service.ts` y `app.config.ts`. Abre `angular.json` y busca `fileReplacements`: debe reemplazar `src/environments/environment.ts` por `src/environments/environment.development.ts` dentro de la configuración `development`.

### Bloque C · El núcleo HTTP: error del backend e interceptores

- [ ] **C1.** `src/app/core/http/api-error.ts`. El modelo `ApiError` es **el mismo cuerpo** que devuelve tu `GlobalExceptionHandler` desde la semana 2:

  ```ts
  import { HttpErrorResponse } from '@angular/common/http';

  /** Cuerpo de error que devuelve el GlobalExceptionHandler del backend. */
  export interface ApiError {
    timestamp: string;
    status: number;
    error: string;
    message: string;
    path: string;
    /** Solo en errores de validación (400): mensaje por campo. */
    errores?: Record<string, string>;
  }

  function esApiError(body: unknown): body is ApiError {
    return typeof body === 'object' && body !== null && 'message' in body && 'status' in body;
  }

  /** Devuelve el cuerpo ApiError si el backend lo envió. */
  export function apiErrorDe(err: unknown): ApiError | null {
    return err instanceof HttpErrorResponse && esApiError(err.error) ? err.error : null;
  }

  /** Traduce cualquier error HTTP a un mensaje que el usuario pueda leer. */
  export function mensajeDeError(err: unknown, porDefecto = 'Ocurrió un error inesperado.'): string {
    if (!(err instanceof HttpErrorResponse)) {
      return porDefecto;
    }
    if (err.status === 0) {
      // status 0 = la petición ni siquiera obtuvo respuesta legible: servidor caído o CORS rechazado.
      return 'No se pudo conectar con el servidor. Verifica que el backend esté arriba y que permita este origen (CORS).';
    }
    const body = apiErrorDe(err);
    if (body?.message) {
      return body.message;
    }
    return err.status >= 500 ? 'Error interno del servidor.' : porDefecto;
  }
  ```

  Recuerda cómo luce ese cuerpo con un 409 real (semana 3):

  ```json
  {"timestamp":"2026-12-07T21:35:37.995161Z","status":409,"error":"Conflict","message":"No se puede eliminar la categoría 'Bebidas' porque tiene 3 producto(s) asociado(s)","path":"/api/v1/categorias/1"}
  ```

- [ ] **C2.** `src/app/shared/notificacion/notificacion-service.ts`, mensajes breves al pie de la pantalla:

  ```ts
  import { Injectable, inject } from '@angular/core';
  import { MatSnackBar } from '@angular/material/snack-bar';

  /** Mensajes breves al pie de la pantalla (MatSnackBar), reutilizables por cualquier feature. */
  @Injectable({ providedIn: 'root' })
  export class NotificacionService {
    private readonly snackBar = inject(MatSnackBar);

    exito(mensaje: string): void {
      this.snackBar.open(mensaje, 'OK', { duration: 3000 });
    }

    error(mensaje: string): void {
      this.snackBar.open(mensaje, 'Cerrar', { duration: 8000, panelClass: 'snack-error' });
    }
  }
  ```

  Y en `src/styles.css` las dos clases globales que usan la alerta y el snackbar de error (con los colores del tema Material 3):

  ```css
  html,
  body {
    height: 100%;
  }

  .alerta-error {
    padding: 12px 16px;
    border-radius: 8px;
    background: var(--mat-sys-error-container);
    color: var(--mat-sys-on-error-container);
  }

  .snack-error {
    --mat-snack-bar-container-color: var(--mat-sys-error-container);
    --mat-snack-bar-supporting-text-color: var(--mat-sys-on-error-container);
  }
  ```

- [ ] **C3.** `src/app/core/interceptors/trace-id-interceptor.ts`:

  ```ts
  import { HttpInterceptorFn } from '@angular/common/http';

  export const TRACE_ID_HEADER = 'X-Trace-ID';

  /**
   * Agrega a cada petición un identificador de traza. El CorrelationIdFilter del backend lo reutiliza,
   * lo escribe en cada línea de log y lo devuelve en la respuesta: así un error que ve el usuario
   * se puede buscar en el log del servidor.
   */
  export const traceIdInterceptor: HttpInterceptorFn = (req, next) => {
    if (req.headers.has(TRACE_ID_HEADER)) {
      return next(req);
    }
    return next(req.clone({ setHeaders: { [TRACE_ID_HEADER]: crypto.randomUUID() } }));
  };
  ```

  > [!NOTE]
  > Las peticiones de Angular son **inmutables**: no se modifica `req`, se crea una copia con `req.clone(...)`. Y como `X-Trace-ID` no es una cabecera "simple", **cada** petición, incluso un `GET`, dispara un *preflight* `OPTIONS`. Tu `CorsConfig` lo permite (`allowedHeaders("*")`) y el navegador recuerda la respuesta una hora (`maxAge(3600)`).

- [ ] **C4.** `src/app/core/interceptors/error-interceptor.ts`:

  ```ts
  import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
  import { inject } from '@angular/core';
  import { catchError, throwError } from 'rxjs';
  import { mensajeDeError } from '../http/api-error';
  import { NotificacionService } from '../../shared/notificacion/notificacion-service';
  import { TRACE_ID_HEADER } from './trace-id-interceptor';

  /**
   * Manejo GLOBAL de errores HTTP: los que ninguna pantalla puede resolver (sin conexión/CORS = 0,
   * error del servidor = 5xx) se avisan aquí con un snackbar que incluye el X-Trace-ID.
   * Los 4xx (400 validación, 404, 409 conflicto) se re-lanzan sin aviso para que cada componente
   * muestre el mensaje del backend donde corresponde.
   */
  export const errorInterceptor: HttpInterceptorFn = (req, next) => {
    const notificacion = inject(NotificacionService);
    return next(req).pipe(
      catchError((err: unknown) => {
        if (err instanceof HttpErrorResponse && (err.status === 0 || err.status >= 500)) {
          const traza = err.headers.get(TRACE_ID_HEADER) ?? req.headers.get(TRACE_ID_HEADER);
          notificacion.error(`${mensajeDeError(err)}${traza ? ` (traza ${traza.slice(0, 8)})` : ''}`);
        }
        return throwError(() => err);
      }),
    );
  };
  ```

  Fíjate en `err.headers.get(TRACE_ID_HEADER) ?? req.headers.get(TRACE_ID_HEADER)`: primero se intenta leer la traza **de la respuesta** (solo es posible porque tu `CorsConfig` tiene `exposedHeaders("X-Trace-ID")`). Con status 0 no hay respuesta, así que se usa la que se envió.

- [ ] **C5.** Prueba el interceptor sin backend. Así se ve el caso "4xx no avisa" en `error-interceptor.spec.ts` (la rama trae también el de 5xx y el de status 0):

  ```ts
  beforeEach(() => {
    notificacion.error.mockClear();
    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(withInterceptors([errorInterceptor])),
        provideHttpClientTesting(),
        { provide: NotificacionService, useValue: notificacion },
      ],
    });
    http = TestBed.inject(HttpClient);
    httpMock = TestBed.inject(HttpTestingController);
  });

  it('NO avisa los 4xx: los resuelve cada pantalla', () => {
    const recibido = vi.fn();
    http.delete('/x').subscribe({ error: recibido });
    httpMock
      .expectOne('/x')
      .flush({ status: 409, message: 'conflicto' }, { status: 409, statusText: 'Conflict' });
    expect(notificacion.error).not.toHaveBeenCalled();
    expect(recibido).toHaveBeenCalled();
  });
  ```

> [!TIP]
> **Punto de control C.** `npx ng test --watch=false` muestra en verde, entre otras, estas líneas:
>
> ```text
>  ✓ src/app/core/http/api-error.spec.ts (4)
>  ✓ src/app/core/interceptors/trace-id-interceptor.spec.ts (2)
>  ✓ src/app/core/interceptors/error-interceptor.spec.ts (3)
> ```
>
> Las pruebas del interceptor **no** necesitan el backend: `HttpTestingController` responde lo que tú le dices con `flush(...)`.

### Bloque D · Layout, inicio y rutas lazy

- [ ] **D1.** `src/app/layout/layout.ts`. El estado del menú es un `signal`:

  ```ts
  interface OpcionMenu {
    ruta: string;
    icono: string;
    texto: string;
  }

  /** Marco de la aplicación: barra superior + menú lateral + <router-outlet> para las páginas hijas. */
  @Component({
    selector: 'app-layout',
    imports: [
      RouterOutlet,
      RouterLink,
      RouterLinkActive,
      MatToolbarModule,
      MatSidenavModule,
      MatListModule,
      MatIconModule,
      MatButtonModule,
    ],
    templateUrl: './layout.html',
    styleUrl: './layout.css',
  })
  export class Layout {
    protected readonly menuAbierto = signal(true);

    protected readonly opciones: OpcionMenu[] = [
      { ruta: '/inicio', icono: 'home', texto: 'Inicio' },
      { ruta: '/catalogo/categorias', icono: 'category', texto: 'Categorías' },
    ];

    protected alternarMenu(): void {
      this.menuAbierto.update((abierto) => !abierto);
    }
  }
  ```

- [ ] **D2.** `src/app/layout/layout.html`. `routerLinkActive` resalta la opción de la ruta actual:

  ```html
  <mat-toolbar class="toolbar">
    <button matIconButton aria-label="Mostrar u ocultar el menú" (click)="alternarMenu()">
      <mat-icon>menu</mat-icon>
    </button>
    <a routerLink="/inicio" class="marca">Sistema de Ventas</a>
  </mat-toolbar>

  <mat-sidenav-container class="contenedor">
    <mat-sidenav mode="side" [opened]="menuAbierto()" class="sidenav">
      <mat-nav-list>
        @for (opcion of opciones; track opcion.ruta) {
          <a
            mat-list-item
            [routerLink]="opcion.ruta"
            routerLinkActive
            #rla="routerLinkActive"
            [activated]="rla.isActive"
          >
            <mat-icon matListItemIcon>{{ opcion.icono }}</mat-icon>
            <span matListItemTitle>{{ opcion.texto }}</span>
          </a>
        }
      </mat-nav-list>
    </mat-sidenav>

    <mat-sidenav-content class="contenido">
      <router-outlet />
    </mat-sidenav-content>
  </mat-sidenav-container>
  ```

  Copia `layout.css` de la [rama `semana-07`](https://github.com/upeu271/271-LP2-corp-sales/blob/semana-07/sales-frontend/src/app/layout/layout.css): la barra usa `var(--mat-sys-primary)`, el menú mide 220 px y el contenido tiene 24 px de margen.

- [ ] **D3.** `src/app/features/inicio/inicio.ts`: una bienvenida con un `mat-card` que lleva a categorías. Cópialo de la [rama](https://github.com/upeu271/271-LP2-corp-sales/blob/semana-07/sales-frontend/src/app/features/inicio/inicio.ts) (plantilla y estilos *inline*, sin archivos aparte).

- [ ] **D4.** `src/app/app.routes.ts`. El `Layout` es la **ruta padre** y las páginas son sus **hijas**; todas lazy:

  ```ts
  import { Routes } from '@angular/router';

  export const routes: Routes = [
    {
      path: '',
      loadComponent: () => import('./layout/layout').then((m) => m.Layout),
      children: [
        { path: '', pathMatch: 'full', redirectTo: 'inicio' },
        {
          path: 'inicio',
          title: 'Inicio · Sistema de Ventas',
          loadComponent: () => import('./features/inicio/inicio').then((m) => m.Inicio),
        },
        {
          path: 'catalogo/categorias',
          title: 'Categorías · Sistema de Ventas',
          loadComponent: () =>
            import('./features/catalogo/categoria/categoria-list').then((m) => m.CategoriaList),
        },
        {
          path: 'catalogo/categorias/nueva',
          title: 'Nueva categoría · Sistema de Ventas',
          loadComponent: () =>
            import('./features/catalogo/categoria/categoria-form').then((m) => m.CategoriaForm),
        },
        {
          path: 'catalogo/categorias/:id/editar',
          title: 'Editar categoría · Sistema de Ventas',
          loadComponent: () =>
            import('./features/catalogo/categoria/categoria-form').then((m) => m.CategoriaForm),
        },
      ],
    },
    { path: '**', redirectTo: '' },
  ];
  ```

  > [!NOTE]
  > `nueva` y `:id/editar` cargan **el mismo componente**. El componente sabe en qué modo está porque `id` llega `undefined` en `/nueva`. Las rutas de categorías fallarán hasta que crees esos componentes en los bloques F y G: si quieres ver el layout ya, comenta temporalmente esas tres rutas.

- [ ] **D5.** Arranca el frontend (y déjalo corriendo):

  ```bash
  npx ng serve          # http://localhost:4200
  ```

> [!TIP]
> **Punto de control D.** Abre <http://localhost:4200>. Te redirige a `/inicio`, la pestaña del navegador dice **"Inicio · Sistema de Ventas"** y ves la barra azul, el menú con **Inicio** y **Categorías**, y el texto *"Bienvenido al Sistema de Ventas"*. El botón ☰ oculta y muestra el menú. En DevTools → **Network** → filtro **JS**, entra y sal de las rutas: los chunks de cada página aparecen **solo** la primera vez que visitas esa página.

### Bloque E · Modelo y servicio de categorías

- [ ] **E1.** `src/app/features/catalogo/categoria/categoria.model.ts`. Son los **mismos** DTO del backend, escritos en TypeScript:

  ```ts
  /** Lo que devuelve el backend (CategoriaResponse). */
  export interface Categoria {
    id: number;
    nombre: string;
    descripcion: string | null;
  }

  /** Lo que se envía al crear o actualizar (CategoriaRequest). */
  export interface CategoriaRequest {
    nombre: string;
    descripcion: string | null;
  }
  ```

- [ ] **E2.** `src/app/features/catalogo/categoria/categoria-service.ts`. Un método por endpoint, sin estado:

  ```ts
  /** Acceso HTTP a /api/v1/categorias. No guarda estado: cada método devuelve un Observable. */
  @Injectable({ providedIn: 'root' })
  export class CategoriaService {
    private readonly http = inject(HttpClient);
    private readonly api = inject(ApiService);
    private readonly recurso = '/api/v1/categorias';

    listar(): Observable<Categoria[]> {
      return this.http.get<Categoria[]>(this.api.url(this.recurso));
    }

    obtener(id: number): Observable<Categoria> {
      return this.http.get<Categoria>(this.api.url(`${this.recurso}/${id}`));
    }

    crear(categoria: CategoriaRequest): Observable<Categoria> {
      return this.http.post<Categoria>(this.api.url(this.recurso), categoria);
    }

    actualizar(id: number, categoria: CategoriaRequest): Observable<Categoria> {
      return this.http.put<Categoria>(this.api.url(`${this.recurso}/${id}`), categoria);
    }

    eliminar(id: number): Observable<void> {
      return this.http.delete<void>(this.api.url(`${this.recurso}/${id}`));
    }
  }
  ```

  > [!IMPORTANT]
  > Un `Observable` de `HttpClient` es **perezoso**: `listar()` **no** envía nada. La petición sale recién cuando alguien hace `.subscribe(...)`. Si olvidas suscribirte, en la pestaña Network no aparece ninguna petición.

- [ ] **E3.** `categoria-service.spec.ts`, con `HttpTestingController`:

  ```ts
  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    service = TestBed.inject(CategoriaService);
    httpMock = TestBed.inject(HttpTestingController);
  });
  afterEach(() => httpMock.verify()); // falla si quedó una petición sin atender o hubo una inesperada

  it('listar hace GET /api/v1/categorias y devuelve el arreglo', () => {
    let recibido: Categoria[] | undefined;
    service.listar().subscribe((c) => (recibido = c));
    const req = httpMock.expectOne(url);
    expect(req.request.method).toBe('GET');
    req.flush(datos);
    expect(recibido).toEqual(datos);
  });
  ```

  Completa los casos de `obtener`, `crear` (POST), `actualizar` (PUT) y `eliminar` que **propaga el 409**, o cópialos de la rama.

> [!TIP]
> **Punto de control E.** `npx ng test --watch=false` muestra `✓ src/app/features/catalogo/categoria/categoria-service.spec.ts (5)`.

### Bloque F · Lista con `mat-table` y eliminación con confirmación

- [ ] **F1.** `src/app/shared/confirm-dialog/confirm-dialog.ts`, un diálogo Sí/No reutilizable. `[mat-dialog-close]` cierra el diálogo y **entrega ese valor** a quien lo abrió:

  ```ts
  export interface ConfirmDialogData {
    titulo: string;
    mensaje: string;
    textoConfirmar?: string;
  }

  /** Diálogo genérico Sí/No. Se abre con MatDialog y devuelve true si el usuario confirma. */
  @Component({
    selector: 'app-confirm-dialog',
    imports: [MatDialogModule, MatButtonModule],
    template: `
      <h2 mat-dialog-title>{{ data.titulo }}</h2>
      <mat-dialog-content>{{ data.mensaje }}</mat-dialog-content>
      <mat-dialog-actions align="end">
        <button matButton [mat-dialog-close]="false">Cancelar</button>
        <button matButton="filled" [mat-dialog-close]="true">
          {{ data.textoConfirmar ?? 'Aceptar' }}
        </button>
      </mat-dialog-actions>
    `,
  })
  export class ConfirmDialog {
    protected readonly data = inject<ConfirmDialogData>(MAT_DIALOG_DATA);
  }
  ```

- [ ] **F2.** `src/app/features/catalogo/categoria/categoria-list.ts`. El estado son **tres signals** y la eliminación encadena diálogo → filtro → petición:

  ```ts
  @Component({
    selector: 'app-categoria-list',
    imports: [RouterLink, MatTableModule, MatButtonModule, MatIconModule, MatProgressBarModule, MatTooltipModule],
    templateUrl: './categoria-list.html',
    styleUrl: './categoria-list.css',
  })
  export class CategoriaList implements OnInit {
    private readonly categoriaService = inject(CategoriaService);
    private readonly dialog = inject(MatDialog);
    private readonly notificacion = inject(NotificacionService);

    /** Estado de la pantalla como signals: la vista se actualiza sola cuando cambian. */
    protected readonly categorias = signal<Categoria[]>([]);
    protected readonly cargando = signal(false);
    protected readonly error = signal<string | null>(null);

    protected readonly columnas = ['id', 'nombre', 'descripcion', 'acciones'];

    ngOnInit(): void {
      this.cargar();
    }

    cargar(): void {
      this.cargando.set(true);
      this.error.set(null);
      this.categoriaService.listar().subscribe({
        next: (datos) => {
          this.categorias.set(datos);
          this.cargando.set(false);
        },
        error: (err: HttpErrorResponse) => {
          this.error.set(mensajeDeError(err, 'No se pudo cargar la lista de categorías.'));
          this.cargando.set(false);
        },
      });
    }

    eliminar(categoria: Categoria): void {
      const data: ConfirmDialogData = {
        titulo: 'Eliminar categoría',
        mensaje: `¿Seguro que deseas eliminar la categoría "${categoria.nombre}"?`,
        textoConfirmar: 'Eliminar',
      };
      this.dialog
        .open(ConfirmDialog, { data })
        .afterClosed()
        .pipe(
          filter((confirmado) => confirmado === true),
          switchMap(() => this.categoriaService.eliminar(categoria.id)),
        )
        .subscribe({
          next: () => {
            this.notificacion.exito(`Categoría "${categoria.nombre}" eliminada.`);
            this.cargar();
          },
          // 409: el backend explica por qué (tiene productos asociados); se muestra tal cual.
          error: (err: HttpErrorResponse) =>
            this.error.set(mensajeDeError(err, 'No se pudo eliminar la categoría.')),
        });
    }
  }
  ```

  | Operador | Qué hace aquí |
  |---|---|
  | `afterClosed()` | Emite **una vez** el valor de `[mat-dialog-close]` (`true`, `false`) o `undefined` si cierras con Esc o clic afuera. |
  | `filter(c => c === true)` | Si no fue `true`, el flujo termina ahí: **no** sale ninguna petición. |
  | `switchMap(...)` | Cambia el "sí" del diálogo por el `Observable` del `DELETE`. |

- [ ] **F3.** `categoria-list.html`. A la tabla se le pasa el **valor** del signal (`categorias()`, con paréntesis):

  ```html
  <div class="encabezado">
    <h1>Categorías</h1>
    <a matButton="filled" routerLink="/catalogo/categorias/nueva">
      <mat-icon>add</mat-icon>
      Nueva categoría
    </a>
  </div>

  @if (cargando()) {
    <mat-progress-bar mode="indeterminate" />
  }

  @if (error(); as mensaje) {
    <p class="alerta-error" role="alert">{{ mensaje }}</p>
  }

  <table mat-table [dataSource]="categorias()" class="mat-elevation-z1">
    <ng-container matColumnDef="id">
      <th mat-header-cell *matHeaderCellDef>ID</th>
      <td mat-cell *matCellDef="let categoria">{{ categoria.id }}</td>
    </ng-container>

    <ng-container matColumnDef="nombre">
      <th mat-header-cell *matHeaderCellDef>Nombre</th>
      <td mat-cell *matCellDef="let categoria">{{ categoria.nombre }}</td>
    </ng-container>

    <ng-container matColumnDef="descripcion">
      <th mat-header-cell *matHeaderCellDef>Descripción</th>
      <td mat-cell *matCellDef="let categoria">{{ categoria.descripcion ?? '—' }}</td>
    </ng-container>

    <ng-container matColumnDef="acciones">
      <th mat-header-cell *matHeaderCellDef></th>
      <td mat-cell *matCellDef="let categoria" class="acciones">
        <a
          matIconButton
          [routerLink]="['/catalogo/categorias', categoria.id, 'editar']"
          matTooltip="Editar"
          [attr.aria-label]="'Editar ' + categoria.nombre"
        >
          <mat-icon>edit</mat-icon>
        </a>
        <button
          matIconButton
          (click)="eliminar(categoria)"
          matTooltip="Eliminar"
          [attr.aria-label]="'Eliminar ' + categoria.nombre"
        >
          <mat-icon>delete</mat-icon>
        </button>
      </td>
    </ng-container>

    <tr mat-header-row *matHeaderRowDef="columnas"></tr>
    <tr mat-row *matRowDef="let fila; columns: columnas"></tr>

    <tr class="mat-row" *matNoDataRow>
      <td class="mat-cell sin-datos" [attr.colspan]="columnas.length">
        @if (!cargando() && !error()) {
          No hay categorías registradas.
        }
      </td>
    </tr>
  </table>
  ```

  Copia `categoria-list.css` de la [rama](https://github.com/upeu271/271-LP2-corp-sales/blob/semana-07/sales-frontend/src/app/features/catalogo/categoria/categoria-list.css) (encabezado en fila, tabla al 100 %, acciones a la derecha).

> [!TIP]
> **Punto de control F.** Entra a **Categorías**. Ves las 4 categorías del backend:
>
> ![Lista de categorías con mat-table: 1 Bebidas, 2 Abarrotes, 3 Limpieza y 4 Lácteos, cada una con los íconos de editar y eliminar](img/semana-07/02-lista-categorias.png)
>
> Haz clic en el ícono 🗑 de **Bebidas**. Se abre el diálogo:
>
> ![Diálogo "Eliminar categoría" con el texto ¿Seguro que deseas eliminar la categoría "Bebidas"? y los botones Cancelar y Eliminar](img/semana-07/03-confirmar-eliminar.png)
>
> Primero pulsa **Cancelar**: en Network **no** aparece ningún `DELETE`. Repite y pulsa **Eliminar**: el backend responde **`409`** y la pantalla muestra su mensaje tal cual, sin adivinar nada:
>
> ![Lista de categorías con la alerta roja "No se puede eliminar la categoría 'Bebidas' porque tiene 3 producto(s) asociado(s)"](img/semana-07/04-eliminar-409.png)
>
> En DevTools → Network verás **dos** filas para `categorias/1`: el preflight `OPTIONS` y el `DELETE` con estado `409`. Abre el `DELETE` → **Headers**: la petición lleva `X-Trace-ID`. Busca ese id en el log del backend y encontrarás la misma operación:
>
> ```text
> 2026-12-07 17:09:27.430 [a08e23f2-3eff-4bd2-a4b9-c85e78edb37b] WARN  o.s.w.s.m.m.a.ExceptionHandlerExceptionResolver - Resolved [pe.edu.upeu.sales.exception.ConflictException: No se puede eliminar la categoría 'Bebidas' porque tiene 3 producto(s) asociado(s)]
> ```

> [!NOTE]
> La consola de Chrome mostrará `Failed to load resource: the server responded with a status of 409 ()`. **No es un error de tu app**: el navegador escribe esa línea para **cualquier** respuesta 4xx o 5xx. Lo importante es que no haya excepciones de Angular (líneas `ERROR` ni `NG0...`).

### Bloque G · Formulario reactivo para crear y editar

- [ ] **G1.** `src/app/features/catalogo/categoria/categoria-form.ts`. Un solo componente para los dos modos:

  ```ts
  type Campo = 'nombre' | 'descripcion';

  /** Un solo formulario para crear (/nueva) y editar (/:id/editar). */
  @Component({
    selector: 'app-categoria-form',
    imports: [
      ReactiveFormsModule,
      RouterLink,
      MatCardModule,
      MatFormFieldModule,
      MatInputModule,
      MatButtonModule,
      MatProgressBarModule,
    ],
    templateUrl: './categoria-form.html',
    styleUrl: './categoria-form.css',
  })
  export class CategoriaForm implements OnInit {
    private readonly fb = inject(NonNullableFormBuilder);
    private readonly categoriaService = inject(CategoriaService);
    private readonly notificacion = inject(NotificacionService);
    private readonly router = inject(Router);

    /** Parámetro :id de la ruta (withComponentInputBinding). Es undefined en /nueva. */
    readonly id = input<string>();

    protected readonly esEdicion = computed(() => this.id() !== undefined);
    protected readonly cargando = signal(false);
    protected readonly guardando = signal(false);
    protected readonly error = signal<string | null>(null);

    /** Las mismas reglas que CategoriaRequest en el backend (@NotBlank, @Size). */
    protected readonly form = this.fb.group({
      nombre: ['', [Validators.required, Validators.maxLength(80)]],
      descripcion: ['', [Validators.maxLength(200)]],
    });

    ngOnInit(): void {
      const id = this.id();
      if (id === undefined) {
        return;
      }
      this.cargando.set(true);
      this.categoriaService.obtener(Number(id)).subscribe({
        next: (categoria) => {
          this.form.setValue({ nombre: categoria.nombre, descripcion: categoria.descripcion ?? '' });
          this.cargando.set(false);
        },
        error: (err: HttpErrorResponse) => {
          this.error.set(mensajeDeError(err, 'No se pudo cargar la categoría.'));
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

      const { nombre: n, descripcion: d } = this.form.getRawValue();
      const request: CategoriaRequest = { nombre: n, descripcion: d.trim() || null };
      const id = this.id();
      const peticion =
        id === undefined
          ? this.categoriaService.crear(request)
          : this.categoriaService.actualizar(Number(id), request);

      this.guardando.set(true);
      peticion.subscribe({
        next: (categoria) => {
          this.notificacion.exito(`Categoría "${categoria.nombre}" guardada.`);
          this.router.navigate(['/catalogo/categorias']);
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
        return 'El nombre es obligatorio.';
      }
      if (control.hasError('maxlength')) {
        return `Máximo ${control.getError('maxlength').requiredLength} caracteres.`;
      }
      if (control.hasError('servidor')) {
        return control.getError('servidor');
      }
      return null;
    }

    /** 400 con "errores" por campo -> se pintan bajo cada campo; el resto (404, 409...) arriba. */
    private mostrarErrorDelServidor(err: HttpErrorResponse): void {
      const errores = apiErrorDe(err)?.errores;
      if (err.status === 400 && errores) {
        for (const [campo, mensaje] of Object.entries(errores)) {
          const control = this.form.get(campo);
          control?.setErrors({ servidor: mensaje });
          control?.markAsTouched();
        }
      }
      this.error.set(mensajeDeError(err, 'No se pudo guardar la categoría.'));
    }
  }
  ```

  | Detalle | Por qué |
  |---|---|
  | `NonNullableFormBuilder` | `form.getRawValue()` tiene tipo `{ nombre: string; descripcion: string }`, sin `null` colados. |
  | `nombre.value.trim()` antes de validar | `"   "` cuenta como vacío, igual que `@NotBlank` en el backend. |
  | `d.trim() \|\| null` | Una descripción vacía se envía como `null`, que es lo que guarda Oracle. |
  | `form.disable()` en el 404 | Si la categoría no existe, no tiene sentido dejar guardar. |

- [ ] **G2.** `categoria-form.html`. `<mat-error>` solo aparece cuando el campo es inválido **y** fue tocado:

  ```html
  <mat-card appearance="outlined" class="tarjeta">
    <mat-card-header>
      <mat-card-title>{{ esEdicion() ? 'Editar categoría' : 'Nueva categoría' }}</mat-card-title>
    </mat-card-header>

    @if (cargando() || guardando()) {
      <mat-progress-bar mode="indeterminate" />
    }

    <form [formGroup]="form" (ngSubmit)="guardar()">
      <mat-card-content>
        @if (error(); as mensaje) {
          <p class="alerta-error" role="alert">{{ mensaje }}</p>
        }

        <mat-form-field appearance="outline">
          <mat-label>Nombre</mat-label>
          <input matInput formControlName="nombre" maxlength="80" autocomplete="off" />
          <mat-hint align="end">{{ form.controls.nombre.value.length }}/80</mat-hint>
          <mat-error>{{ mensajeValidacion('nombre') }}</mat-error>
        </mat-form-field>

        <mat-form-field appearance="outline">
          <mat-label>Descripción</mat-label>
          <textarea matInput formControlName="descripcion" rows="3" maxlength="200"></textarea>
          <mat-hint align="end">{{ form.controls.descripcion.value.length }}/200</mat-hint>
          <mat-error>{{ mensajeValidacion('descripcion') }}</mat-error>
        </mat-form-field>
      </mat-card-content>

      <mat-card-actions align="end">
        <a matButton routerLink="/catalogo/categorias">Cancelar</a>
        <button
          matButton="filled"
          type="submit"
          [disabled]="cargando() || guardando() || form.disabled"
        >
          Guardar
        </button>
      </mat-card-actions>
    </form>
  </mat-card>
  ```

  Copia `categoria-form.css` de la [rama](https://github.com/upeu271/271-LP2-corp-sales/blob/semana-07/sales-frontend/src/app/features/catalogo/categoria/categoria-form.css).

> [!TIP]
> **Punto de control G.** Prueba estos cuatro casos, uno por uno:
>
> | Haces | Ves |
> |---|---|
> | **Nueva categoría** → **Guardar** sin escribir nada | Bajo Nombre: *"El nombre es obligatorio."* En Network **no** sale ningún `POST`. |
> | Nombre `bebidas` → **Guardar** | `POST` → **409** y arriba la alerta *"Ya existe una categoría con el nombre 'bebidas'"*. El contador dice `7/80`. |
> | Nombre `Congelados`, descripción `Helados y productos congelados` → **Guardar** | `POST` → **201**, vuelves a la lista, aparece **Congelados** y el snackbar *Categoría "Congelados" guardada.* |
> | Edita Congelados, cambia la descripción a `Helados, hielo y comida congelada` → **Guardar** | `PUT` → **200** y la lista muestra la nueva descripción. La URL fue `/catalogo/categorias/5/editar`. |
>
> Luego elimina **Congelados** (no tiene productos): `DELETE` → **204**, snackbar *Categoría "Congelados" eliminada.* y la lista vuelve a las 4 categorías. Por último, entra a <http://localhost:4200/catalogo/categorias/99/editar>: la alerta dice *"Categoría no encontrada: 99"* y el formulario y **Guardar** quedan deshabilitados.

> [!NOTE]
> El id de Congelados será **5** si la identidad de `CATEGORIAS` no avanzó. Si en semanas anteriores creaste y borraste categorías, Oracle no reutiliza números y verás uno mayor (por ejemplo, `21`). Es normal: una identidad no rellena huecos.

### Bloque H · Pruebas de componentes y build de producción

- [ ] **H1.** Los specs de componentes **no** usan el backend real: reemplazan el servicio y el diálogo por dobles de prueba. Así se prueba en `categoria-list.spec.ts` que un 409 muestra el mensaje y **no** recarga:

  ```ts
  const servicio = { listar: vi.fn(), eliminar: vi.fn() };
  const dialogo = { open: vi.fn() };
  const notificacion = { exito: vi.fn(), error: vi.fn() };

  beforeEach(() => {
    vi.resetAllMocks();
    TestBed.configureTestingModule({
      imports: [CategoriaList],
      providers: [
        provideRouter([]),
        { provide: CategoriaService, useValue: servicio },
        { provide: MatDialog, useValue: dialogo },
        { provide: NotificacionService, useValue: notificacion },
      ],
    });
  });
  ```

  El diálogo falso responde "sí" con `dialogo.open.mockReturnValue({ afterClosed: () => of(true) })`, y en el formulario el `:id` se fija con `fixture.componentRef.setInput('id', '1')`. Como la app es **zoneless**, se espera con `await fixture.whenStable()` (no hay `fakeAsync`).

- [ ] **H2.** Corre todas las pruebas:

  ```bash
  npx ng test --watch=false
  ```

- [ ] **H3.** Compila para producción y mira cómo quedaron los chunks:

  ```bash
  npx ng build
  ```

> [!TIP]
> **Punto de control H.** Las pruebas: **8 archivos, 26 pruebas**, todas en verde, en poco más de un segundo:
>
> ```text
>  ✓ src/app/app.spec.ts > App > crea el componente raíz con su router-outlet
>  ✓ src/app/core/http/api-error.spec.ts (4)
>  ✓ src/app/core/interceptors/trace-id-interceptor.spec.ts (2)
>  ✓ src/app/core/interceptors/error-interceptor.spec.ts (3)
>  ✓ src/app/layout/layout.spec.ts > muestra la barra superior y el menú con Inicio y Categorías
>  ✓ src/app/features/catalogo/categoria/categoria-service.spec.ts (5)
>  ✓ src/app/features/catalogo/categoria/categoria-list.spec.ts (5)
>  ✓ src/app/features/catalogo/categoria/categoria-form.spec.ts (5)
>  Test Files  8 passed (8)
>       Tests  26 passed (26)
> ```
>
> El build (los hashes de los nombres cambian en tu máquina):
>
> ```text
> Initial chunk files | Names          |  Raw size | Estimated transfer size
> main-WUULRWAK.js    | main           | 461.48 kB |               112.55 kB
> styles-OGHAVXZA.css | styles         |   8.35 kB |                 1.37 kB
>                     | Initial total  | 469.82 kB |               113.93 kB
> Lazy chunk files    | Names          |  Raw size | Estimated transfer size
> chunk-BZSFtQ6R.js   | categoria-list |  94.46 kB |                20.33 kB
> chunk-C4T_IeMw.js   | categoria-form |  76.50 kB |                13.80 kB
> chunk-CBh21JJW.js   | layout         |  63.03 kB |                10.29 kB
> chunk-CAKp1zzB.js   | -              |  44.01 kB |                 9.59 kB
> chunk-CnM516yN.js   | -              |  12.85 kB |                 2.80 kB
> chunk-BtShkFRu.js   | -              |   7.79 kB |                 1.58 kB
> chunk-0iQkWF25.js   | inicio         |   1.04 kB |               605 bytes
> Application bundle generation complete. [1.909 seconds]
> ```
>
> Cada página es su propio chunk. Los que no tienen nombre (`-`) son código de Material **compartido** por varias páginas.

> [!NOTE]
> `angular.json` avisa si la carga inicial pasa de **500 kB** (`maximumWarning`) y falla a partir de **1 MB**. Estás en 461 kB: `MatSnackBar` entra en `main` porque el `errorInterceptor`, registrado en `app.config.ts`, depende de `NotificacionService`. Todo lo que registres en `app.config.ts` va a la carga inicial; lo que solo usa una página, mejor dentro de esa página.

### Bloque I · Rómpelo a propósito: CORS y backend caído

- [ ] **I1. Origen no permitido.** Detén `ng serve` y levántalo en otro puerto:

  ```bash
  npx ng serve --port 4300
  ```

  Entra a <http://localhost:4300/catalogo/categorias>. Verás la pantalla del reto de arranque: la alerta, el snackbar con la traza y en la consola `Access to fetch at 'http://localhost:8080/api/v1/categorias' from origin 'http://localhost:4300' has been blocked by CORS policy: Response to preflight request doesn't pass access control check...`

- [ ] **I2.** Reproduce el preflight con `curl` y compáralo con el de la semana 5:

  ```text
  $ curl -i -X OPTIONS http://localhost:8080/api/v1/categorias -H 'Origin: http://localhost:4300' -H 'Access-Control-Request-Method: GET' -H 'Access-Control-Request-Headers: x-trace-id'
  HTTP/1.1 403
  X-Trace-ID: dd430d26-8cf1-4b45-b004-6715a475e28d
  Vary: Origin
  Vary: Access-Control-Request-Method
  Vary: Access-Control-Request-Headers
  ```

  `403` y **ninguna** cabecera `Access-Control-Allow-Origin`: el backend no autoriza ese origen, y el navegador ni siquiera envía el `GET` real. Por eso la traza del snackbar **no** aparece en el log del backend. Vuelve a `npx ng serve` (4200).

- [ ] **I3. Backend apagado.** Detén el backend (`Ctrl+C`) y recarga la lista. La pantalla es **idéntica** a la de CORS, pero la consola dice otra cosa:

  ```text
  Failed to load resource: net::ERR_CONNECTION_REFUSED http://localhost:8080/api/v1/categorias
  ```

  En los dos casos Angular recibe un `HttpErrorResponse` con **status 0**: el navegador no le deja ver ninguna respuesta. Por eso `mensajeDeError` menciona las dos causas, y por eso **la consola es la que te dice cuál de las dos es**. Vuelve a levantar el backend.

> [!TIP]
> **Punto de control I.** Sabes explicar con tus palabras por qué un `GET` dispara preflight en esta app (la cabecera `X-Trace-ID`), por qué el mensaje dice *"Access to **fetch**"* (en Angular 22, `HttpClient` usa `fetch` por defecto, no `XMLHttpRequest`) y cómo distinguir CORS de servidor caído mirando la consola.

## 🆘 ¿Te atascaste?

<details>
<summary><b><code>has been blocked by CORS policy: Response to preflight request doesn't pass access control check</code></b></summary>

El backend solo permite los orígenes de `sales.cors.allowed-origins` (por defecto `http://localhost:4200`). Un origen es **esquema + host + puerto**: `http://localhost:4300` y `http://127.0.0.1:4200` son orígenes **distintos** de `http://localhost:4200`.

- Lo más simple: sirve el frontend en 4200 (`npx ng serve` sin `--port`) y ábrelo como `http://localhost:4200`.
- Si de verdad necesitas otro origen, agrégalo en el backend sin recompilar, con la variable de entorno `SALES_CORS_ALLOWED_ORIGINS=http://localhost:4200,http://localhost:4300`, y reinicia el backend.

En Angular este error llega como **status 0**. La traza que muestra el snackbar no estará en el log del backend, porque el `GET` real nunca salió del navegador.
</details>

<details>
<summary><b>"No se pudo conectar con el servidor..." y en la consola <code>net::ERR_CONNECTION_REFUSED</code></b></summary>

No hay nadie escuchando en la URL de `apiBaseUrl`. Revisa que el backend esté corriendo (`curl -i http://localhost:8080/actuator/health`) y que Oracle esté **healthy**. Si ves `ERR_FAILED` con un mensaje de CORS, es el problema anterior, no este.
</details>

<details>
<summary><b>El puerto 8080 lo usa otra aplicación y mi backend corre en 8081</b></summary>

Arranca el backend en otro puerto con `./mvnw spring-boot:run -Dspring-boot.run.arguments=--server.port=8081` y cambia `apiBaseUrl` a `'http://localhost:8081'` **solo** en `src/environments/environment.development.ts`, **sin subir ese cambio** al repositorio (el de todos debe decir 8080). `ng serve` detecta el cambio y recarga solo. Para dejarlo como estaba: `git checkout -- src/environments/environment.development.ts`.
</details>

<details>
<summary><b>Una prueba falla con <code>NG0201: No provider found for `ActivatedRoute`</code></b></summary>

```text
ɵNotFound: NG0201: No provider found for `ActivatedRoute`. Source: Standalone[_CategoriaList]. Find more at https://v22.angular.dev/errors/NG0201
 ❯ NodeInjectorFactory.RouterLink_Factory [as factory] ng:/RouterLink/ɵfac.js:5:92
```

La plantilla usa `routerLink`, y `RouterLink` necesita `ActivatedRoute`, que solo existe si hay un router configurado. En el `TestBed` agrega `providers: [provideRouter([])]`. Todos los specs de componentes con enlaces (`App`, `Layout`, `CategoriaList`, `CategoriaForm`) lo hacen.
</details>

<details>
<summary><b>La app funciona, pero las peticiones no llevan <code>X-Trace-ID</code> y los errores no muestran snackbar</b></summary>

Revisa `app.config.ts`: debe decir `provideHttpClient(withInterceptors([traceIdInterceptor, errorInterceptor]))`. Si quitaste `provideHttpClient(...)` o lo dejaste sin `withInterceptors`, **la app sigue funcionando sin dar ningún error**: en Angular 22 `HttpClient` es `providedIn: 'root'` y se puede inyectar igual. Lo que se pierde, en silencio, son los interceptores.

El clásico `NullInjectorError: No provider for HttpClient` de tutoriales antiguos ya **no** aparece. En los specs de servicio sí se sigue usando `provideHttpClient(), provideHttpClientTesting()`, para que `HttpTestingController` intercepte las peticiones.
</details>

<details>
<summary><b>La consola muestra <code>Failed to load resource: the server responded with a status of 409 ()</code></b></summary>

Eso lo escribe **el navegador** para toda respuesta 4xx o 5xx; no es una excepción de tu aplicación. Si la pantalla muestra el mensaje del backend en la alerta roja, todo funciona como se diseñó. Preocúpate si ves líneas `ERROR` o códigos `NG0...` de Angular.
</details>

<details>
<summary><b>Al eliminar una categoría con productos aparece "Error interno del servidor."</b></summary>

Tu backend está devolviendo `500` en vez de `409`: probablemente le falta la verificación `countByCategoriaId` de la semana 3 y la FK de Oracle (`ORA-02292`) es la que corta el borrado. **No** lo "arregles" en el frontend escribiendo `if (err.status === 500) mostrar('tiene productos')`: adivinar la causa por el código es frágil. Corrige el backend para que responda `409` con su `message`; el frontend solo muestra `error.message`.
</details>

<details>
<summary><b>Edito <code>/catalogo/categorias/1/editar</code> y el formulario aparece vacío</b></summary>

El `id` no está llegando al componente. Revisa que `app.config.ts` tenga `provideRouter(routes, withComponentInputBinding())` y que el nombre del input sea **igual** al parámetro de la ruta: `readonly id = input<string>()` para `:id`. Sin `withComponentInputBinding()`, `id()` siempre vale `undefined` y el componente cree que está en modo "nueva".
</details>

## 🏆 Retos por niveles

### 🥉 Básico · Contador de categorías

Haz que el título de la lista diga **"Categorías (4)"** y que el número se actualice solo al crear o eliminar.

<details>
<summary>Pista</summary>

Un valor que se **deriva** de otro signal es un `computed`.
</details>

<details>
<summary>Solución</summary>

En `categoria-list.ts`:

```ts
protected readonly total = computed(() => this.categorias().length);
```

En `categoria-list.html`:

```html
<h1>Categorías ({{ total() }})</h1>
```

Agrega `computed` al `import` de `@angular/core`. Como `cargar()` hace `categorias.set(datos)` después de cada alta o baja, `total()` se recalcula y la vista se repinta, sin ningún código extra.
</details>

### 🥈 Intermedio · Lista de productos (solo lectura)

Agrega la ruta `/catalogo/productos` con una `mat-table` de **ID, Nombre, Categoría, Precio y Stock**, y su opción en el menú. Ojo: desde la semana 5, `GET /api/v1/productos` **no** devuelve una lista, sino una **página**.

<details>
<summary>Pista</summary>

El backend responde `PaginaResponse<ProductoResponse>`: `{"content":[...],"page","size","totalElements","totalPages","first","last"}`, y cada producto trae `categoria: {id, nombre}` (`CategoriaResumen`). Modela eso en TypeScript con un genérico y pinta `content`.
</details>

<details>
<summary>Solución</summary>

`features/catalogo/producto/producto.model.ts`:

```ts
export interface Pagina<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  first: boolean;
  last: boolean;
}

export interface Producto {
  id: number;
  nombre: string;
  precio: number;
  stock: number;
  categoria: { id: number; nombre: string };
}
```

`producto-service.ts`:

```ts
@Injectable({ providedIn: 'root' })
export class ProductoService {
  private readonly http = inject(HttpClient);
  private readonly api = inject(ApiService);

  listar(page = 0, size = 20): Observable<Pagina<Producto>> {
    return this.http.get<Pagina<Producto>>(this.api.url('/api/v1/productos'), {
      params: { page, size },
    });
  }
}
```

En `producto-list.ts`, `productos = signal<Producto[]>([])` y en el `next` del `subscribe`: `this.productos.set(pagina.content)`. En la plantilla, la columna de categoría es `{{ p.categoria.nombre }}` y la de precio `{{ p.precio | number: '1.2-2' }}` (importa `DecimalPipe`). Agrega la ruta lazy en `app.routes.ts` y `{ ruta: '/catalogo/productos', icono: 'inventory_2', texto: 'Productos' }` en el menú del `Layout`.
</details>

### 🥇 Avanzado · Barra de carga global con un tercer interceptor

Muestra una `mat-progress-bar` debajo de la barra superior **mientras haya cualquier petición HTTP en curso**, sin tocar `CategoriaList` ni `CategoriaForm`.

<details>
<summary>Pista</summary>

Un servicio en `core/` con un contador en un signal; un interceptor que lo sube al salir la petición y lo baja cuando termina **por cualquier motivo** (éxito, error o cancelación). El operador de RxJS para "pase lo que pase" es `finalize`.
</details>

<details>
<summary>Solución</summary>

`core/services/carga-service.ts`:

```ts
@Injectable({ providedIn: 'root' })
export class CargaService {
  private readonly pendientes = signal(0);
  readonly activa = computed(() => this.pendientes() > 0);

  iniciar(): void {
    this.pendientes.update((n) => n + 1);
  }

  terminar(): void {
    this.pendientes.update((n) => Math.max(0, n - 1));
  }
}
```

`core/interceptors/carga-interceptor.ts`:

```ts
export const cargaInterceptor: HttpInterceptorFn = (req, next) => {
  const carga = inject(CargaService);
  carga.iniciar();
  return next(req).pipe(finalize(() => carga.terminar()));
};
```

Regístralo en `app.config.ts`: `withInterceptors([traceIdInterceptor, cargaInterceptor, errorInterceptor])`. En `Layout`, `protected readonly carga = inject(CargaService);` (importa `MatProgressBarModule`) y, justo después de `</mat-toolbar>`:

```html
@if (carga.activa()) {
  <mat-progress-bar mode="indeterminate" />
}
```

Es un contador y no un `boolean` porque puede haber **varias** peticiones a la vez: la barra se oculta cuando termina la última.
</details>

## ✅ Autoevaluación

<details>
<summary><b>1. ¿Por qué un simple <code>GET /api/v1/categorias</code> desde la SPA dispara un preflight <code>OPTIONS</code>?</b></summary>

Porque el `traceIdInterceptor` le agrega `X-Trace-ID`, que no es una cabecera "simple" para el navegador. Con esa cabecera la petición deja de ser simple y el navegador pregunta primero con `OPTIONS` si el origen, el método y la cabecera están permitidos. Gracias a `maxAge(3600)` del `CorsConfig`, el navegador recuerda esa respuesta durante una hora.
</details>

<details>
<summary><b>2. ¿Por qué el <code>errorInterceptor</code> muestra un snackbar con un 500 pero no con un 409?</b></summary>

Porque con un 5xx o un status 0 ninguna pantalla puede hacer nada útil: es un problema de infraestructura, y conviene darle al usuario la traza para reportarlo. Un 4xx, en cambio, es un problema **del dato que envió el usuario** (nombre duplicado, categoría con productos, campo vacío) y cada pantalla sabe dónde mostrarlo: en una alerta arriba o bajo el campo. Si el interceptor también avisara los 4xx, el usuario vería el mensaje dos veces.
</details>

<details>
<summary><b>3. Tu app muestra "No se pudo conectar con el servidor..." ¿Cómo sabes si es CORS o el backend apagado?</b></summary>

Para Angular las dos cosas son **status 0**, así que la pantalla no lo puede distinguir. Lo dice la consola del navegador: `blocked by CORS policy` con `net::ERR_FAILED` es CORS; `net::ERR_CONNECTION_REFUSED` es que no hay servidor. Otra pista: con CORS, `curl` al backend sí responde.
</details>

<details>
<summary><b>4. ¿Qué ganas con <code>loadComponent</code> en vez de <code>component</code> en las rutas?</b></summary>

Cada página se compila en un chunk aparte que el navegador descarga **solo** cuando alguien entra a esa ruta. La carga inicial es más pequeña y el sistema puede crecer (productos, ventas, reportes) sin que cada nueva pantalla haga más lenta la primera carga. En el build se ve: `categoria-list` 94 kB e `inicio` 1 kB, fuera del `main`.
</details>

<details>
<summary><b>5. Si el formulario ya valida <code>required</code> y <code>maxLength(80)</code>, ¿por qué el backend sigue validando con <code>@NotBlank</code> y <code>@Size</code>?</b></summary>

Porque el frontend corre en la máquina del usuario y cualquiera puede saltárselo con `curl`, Postman o las DevTools. La validación del cliente es **comodidad** (avisa antes y ahorra una petición); la del servidor es la **garantía**. Por eso el formulario además sabe pintar los `errores` de un `400` bajo cada campo.
</details>

## 🏠 Actividad autónoma (1.5 h)

**Documenta la arquitectura de la SPA y demuestra el manejo de errores de punta a punta.**

Entrega en tu repositorio, en `sales-frontend/EVIDENCIAS-semana-07.md`:

- [ ] **Arquitectura:** el árbol de `src/app/` con una línea por carpeta (`core`, `shared`, `layout`, `features`) que explique qué va ahí y **qué no**. Agrega una tabla `Ruta | Componente | Chunk | Tamaño` con los datos de tu `npx ng build`.
- [ ] **Trazabilidad:** una captura de DevTools → Network con el `DELETE` de Bebidas (estado 409 y la cabecera `X-Trace-ID` visible) y la línea del log del backend con **ese mismo** id.
- [ ] **Matriz de errores:** una tabla `Caso | Código HTTP | ¿Quién lo muestra? (interceptor / pantalla) | Dónde | Mensaje exacto` con al menos: nombre vacío, nombre duplicado, eliminar con productos, editar id 99, origen 4300 y backend apagado. Incluye una captura de cada uno.
- [ ] **Pruebas:** la salida de `npx ng test --watch=false` (`Tests 26 passed (26)`, o más si hiciste los retos).
- [ ] **Para pensar** (un párrafo): si mañana despliegas el frontend en `https://ventas.miempresa.pe`, ¿qué **dos** archivos o variables tienes que cambiar, uno en cada proyecto? Pista: `environment.ts` y `sales.cors.allowed-origins`.

## 🏁 Cierre

**Ya sé hacer…**

- [ ] Crear una SPA Angular 22 con Angular Material y explicar qué significa standalone, signals y zoneless.
- [ ] Organizar el código en `core/`, `shared/`, `layout/` y `features/`, y decidir dónde va una pieza nueva.
- [ ] Declarar rutas hijas y lazy con `loadComponent`, y comprobar los chunks en el build.
- [ ] Separar la URL del backend en `environments/` y centralizarla en `ApiService`.
- [ ] Escribir interceptores funcionales para agregar el `X-Trace-ID` y manejar los errores globales (status 0 y 5xx).
- [ ] Construir un CRUD con `mat-table`, un formulario reactivo espejo del DTO y un diálogo de confirmación que muestra el 409 real.
- [ ] Diagnosticar CORS, backend caído y `NG0201` leyendo la consola y la pestaña Network.

**Guarda tu avance:**

```bash
git add sales-frontend
git commit -m "Semana 7: SPA Angular con layout, interceptores y CRUD de categorías"
git push
```

> [!WARNING]
> Verifica antes de hacer commit que `sales-frontend/.gitignore` excluye `node_modules/` y `dist/` (el que genera Angular CLI ya lo hace). Nunca subas `node_modules`: se reconstruye con `npm ci` a partir de `package-lock.json`.

Compara tu trabajo con la solución: `git fetch origin && git diff origin/semana-07 -- sales-frontend/src`.

**La próxima semana:** **CRUD de tablas dependientes**. Vas a construir la pantalla de **productos**, que depende de categorías: un `mat-select` para elegir la categoría, la página de `/api/v1/productos` con paginación y la misma arquitectura de hoy, reutilizando `ApiService`, los interceptores y el `ConfirmDialog`.
