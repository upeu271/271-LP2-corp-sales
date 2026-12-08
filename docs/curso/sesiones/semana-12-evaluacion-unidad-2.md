# Semana 12 · Evaluación U2: integración de la SPA segura

<!-- gen:encabezado -->
| Unidad | Semana | Fecha | Rama de inicio | Rama de llegada | Tiempo total |
|---|:---:|---|---|---|---|
| 2. Frontend SPA empresarial seguro | 12 de 16 | 31-05-2027 | [`semana-11`](https://github.com/upeu271/271-LP2-corp-sales/tree/semana-11) | [`semana-12`](https://github.com/upeu271/271-LP2-corp-sales/tree/semana-12) | 4 h (2 h teoría + 2 h práctica) + 1.5 h autónomas |
<!-- /gen:encabezado -->

<!-- gen:meditacion -->
## 🙏 Meditación (3–5 min) · Buenos administradores

> **1 Pedro 4:10 (RVR1960).** «Cada uno según el don que ha recibido, minístrelo a los otros, como buenos administradores de la multiforme gracia de Dios.»

Pedro dice que cada persona recibió un don, y que ese don no es para lucirse sino para servir. La palabra "administradores" también se traduce como mayordomos: personas a quienes se les confía algo que no es solo suyo.

Hoy sustentas la SPA segura de la Unidad 2, donde los roles deciden quién puede vender, quién supervisa y quién administra. Cada rol es una responsabilidad confiada, no un privilegio para presumir. Un administrador del sistema tiene más permisos porque debe cuidar más, no porque valga más.

En tu equipo pasa lo mismo: alguien es bueno en el diseño, otro en el backend, otro explicando. La mayordomía, un principio central en la fe adventista, nos recuerda que talentos, tiempo y oportunidades son dones que administramos para el bien de otros. Una buena sustentación muestra lo que hiciste y también cómo tu aporte sirvió al equipo.

**Para dialogar:** ¿Qué don has descubierto en ti durante este curso? ¿Cómo podría servir a otros?

**Para esta semana:** En tu sustentación, menciona un aporte concreto de cada integrante del equipo.

<sub>Esta meditación forma parte de las [16 meditaciones del curso](../meditaciones.md).</sub>
<!-- /gen:meditacion -->

## 🎯 Objetivo de la evaluación

Hoy no aprendes algo nuevo: **demuestras lo que ya construiste**. En una sola sesión vas a ampliar el `sales-frontend` de las semanas 7 a 11 con una pantalla que todavía no existe, **Gestión de usuarios**, que solo puede usar el ADMIN. Para eso agregas al backend un recurso pequeño y bien especificado. Al final sustentas tu trabajo ante el docente.

Al terminar debes poder demostrar, en el navegador y con tu propio código, que sabes:

- Organizar una funcionalidad nueva en la SPA por capas (modelo, servicio HTTP, componentes de lista y formulario, rutas *lazy*).
- Paginar, ordenar y buscar **en el servidor** con `mat-table`, `mat-paginator` y `mat-sort`.
- Construir un **formulario reactivo tipado** con validaciones espejo de las del backend, que sirva para crear y editar.
- Proteger una funcionalidad por rol en **las dos puntas**: `rolGuard`, menú y botones en la SPA; `SecurityConfig` en el backend.
- Mostrarle al usuario el resultado correcto ante **400, 401, 403, 404 y 409**.
- Probar todo de forma automática con **Vitest** (`npx ng test`) y con `./mvnw verify`.

> [!IMPORTANT]
> Esta evaluación es el **Producto de la Unidad 2** y vale **20 %** de la nota final. La **evaluación de sesiones** de la unidad vale otro **5 %**. En total, la Unidad 2 pesa **25 %** del curso (ver [Evaluación en el README](../../../README.md#evaluación)). La nota mínima aprobatoria es **13**.

## 🔁 Repaso integrador

Antes de escribir una línea de código, explícale a tu compañero (2 minutos cada uno) qué pasa **pieza por pieza** en este registro real de la pestaña Network. El accessToken ya venció y el usuario hace clic en "Productos", que dispara tres peticiones a la vez:

```text
23:24:57 POST /api/v1/auth/refresh  [sin Authorization]     <- 200
23:24:57 GET /api/v1/categorias  [Authorization: Bearer …GfbW1TocFQ]
23:24:57 GET /api/v1/productos/stock-bajo  [Authorization: Bearer …GfbW1TocFQ]
23:24:57 GET /api/v1/productos?page=0&size=10&sort=id,asc  [Authorization: Bearer …GfbW1TocFQ]
23:24:57   <- 200 / 200 / 200
```

¿Por qué hay **un solo** `refresh` y no tres? ¿Por qué el `refresh` sale **sin** `Authorization`? ¿Por qué no aparece ningún 401? Y si el `refresh` también fallara, ¿a qué URL llegaría el usuario y qué mensaje vería?

Si puedes nombrar `ProductoList`, `ProductoService`, `traceIdInterceptor`, `authInterceptor` con `accessTokenVencido()`, `AuthService.refrescar()` con `shareReplay(1)`, `necesitaToken`, `errorInterceptor`, `SecurityConfig` y el mensaje `Tu sesión expiró. Vuelve a iniciar sesión.`, estás listo. Si no, abre la explicación interactiva de esta semana y recorre la arquitectura completa.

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
| Verificación del producto | El docente revisa tu [checklist previo](#-checklist-previo): rama base, Oracle sano, backend y SPA arriba, `./mvnw verify` y `npx ng test` en verde. |
| Evaluación teórico-práctica | Resuelves el [caso práctico](#-caso-práctico-gestión-de-usuarios-en-la-spa) en tu rama. |
| Sustentaciones | Pasas por turnos (6–8 min). Mientras esperas, sigues avanzando. Último `git push`: al terminar este bloque. |
| Retroalimentación y cierre | Resultados generales y errores frecuentes. |

## 📚 Alcance evaluado: la SPA segura de la Unidad 2

Todo lo que se evalúa ya existe en la rama `semana-11` (y en `semana-12`, que es la misma más `EVALUACION-U2.md`). Lo construiste tú en estas semanas:

| Semana | Lo que aporta al producto | Lo que se evalúa hoy |
|:---:|---|---|
| 7 | `sales-frontend` con Angular 22 y Material, `core/`, `shared/`, `features/`, `ApiService`, `traceIdInterceptor`, `errorInterceptor`, `mensajeDeError`, CRUD de categorías | Estructura por carpetas, servicio HTTP, rutas *lazy*, errores 400 por campo |
| 8 | CRUD de productos (tabla dependiente): `mat-table`, paginación, orden y búsqueda **en el servidor**, `Pagina<T>`, `ConfirmDialog`, `PaginadorEs` | Lista paginada con `Subject` + `switchMap`, `debounceTime`, eliminar con confirmación |
| 9 | Venta cabecera–detalle con `FormArray`, validadores propios, autocomplete, anular, reporte | Formularios reactivos tipados y validadores; acciones con confirmación |
| 10 | Backend con JWT RS256, roles, `/auth/login`, `/auth/refresh`, `/auth/registro`, 401 y 403 en JSON | Reglas de `SecurityConfig`, pruebas con `TokensDePrueba` |
| 11 | Login, `AuthService` con signals, `authInterceptor` con *refresh*, `authGuard`, `rolGuard`, `*siTieneRol`, menú por rol | Control por rol en ruta, menú y botones; manejo de 401 y 403 |

### Diagrama de clases de la SPA de la U2

Los interceptores y los guards son **funciones**, no clases; aparecen con su estereotipo para ver de quién dependen. Los componentes de categoría y los modelos se omiten para que el diagrama sea legible.

```mermaid
classDiagram
    direction LR
    namespace core {
        class ApiService {
            <<Injectable root>>
            +url(string path) string
        }
        class AuthService {
            <<Injectable root>>
            -token WritableSignal
            -refrescoEnCurso Observable
            +accessToken Signal
            +usuario Signal~UsuarioSesion~
            +roles Signal
            +autenticado Signal~boolean~
            +login(LoginRequest c) Observable~UsuarioSesion~
            +refrescar() Observable~string~
            +logout(string returnUrl) void
            +tieneRol(Rol roles) boolean
            +accessTokenVencido() boolean
            +puedeRefrescar() boolean
        }
        class traceIdInterceptor {
            <<HttpInterceptorFn>>
            X-Trace-ID por petición
        }
        class authInterceptor {
            <<HttpInterceptorFn>>
            Bearer, refresh, 401 y 403
        }
        class errorInterceptor {
            <<HttpInterceptorFn>>
            avisa 0 y 5xx
        }
        class authGuard {
            <<CanActivateFn>>
        }
        class rolGuard {
            <<CanActivateChildFn>>
            lee data.roles
        }
        class SiTieneRol {
            <<Directive>>
            +siTieneRol InputSignal
        }
    }
    namespace shared {
        class NotificacionService {
            <<Injectable root>>
            +exito(string m) void
            +error(string m) void
        }
        class ConfirmDialog {
            <<Component>>
        }
    }
    namespace features {
        class Login {
            <<Component>>
            +returnUrl InputSignal
            +ingresar() void
        }
        class Layout {
            <<Component>>
            #opcionesVisibles Signal
            #salir() void
        }
        class ProductoList {
            <<Component>>
            #filtro WritableSignal~ProductoFiltro~
            -consultas Subject~ProductoFiltro~
            +cargar() void
            +eliminar(Producto p) void
        }
        class ProductoForm {
            <<Component>>
            +id InputSignal
            #form FormGroup
            +guardar() void
        }
        class ProductoService {
            <<Injectable root>>
            +buscar(ProductoFiltro f) Observable~Pagina~
            +obtener(number id) Observable~Producto~
            +crear(ProductoRequest r) Observable~Producto~
            +actualizar(number id, ProductoRequest r) Observable~Producto~
            +eliminar(number id) Observable~void~
        }
        class VentaForm {
            <<Component>>
            #form FormGroup con FormArray detalles
            +guardar() void
        }
        class VentaList {
            <<Component>>
            +anular(Venta v) void
        }
        class VentaService {
            <<Injectable root>>
            +buscar(VentaFiltro f) Observable
            +crear(VentaRequest r) Observable~Venta~
            +anular(number id) Observable~Venta~
            +reporte(string desde, string hasta) Observable~VentaReporte~
        }
    }

    authInterceptor --> AuthService : token y refrescar
    authInterceptor --> NotificacionService : 401 y 403
    errorInterceptor --> NotificacionService : 0 y 5xx
    authGuard --> AuthService : autenticado
    rolGuard --> AuthService : tieneRol
    SiTieneRol --> AuthService : roles
    AuthService --> ApiService
    Login --> AuthService : login
    Layout --> AuthService : menú por rol
    ProductoList --> ProductoService
    ProductoList --> ConfirmDialog
    ProductoList ..> SiTieneRol : Nuevo producto
    ProductoForm --> ProductoService
    VentaForm --> VentaService
    VentaForm --> ProductoService : autocomplete
    VentaList --> VentaService
    VentaList --> ConfirmDialog
    ProductoService --> ApiService
    VentaService --> ApiService
```

Fíjate en dos decisiones que el caso de hoy te obliga a repetir: **ningún componente** pone el token ni decide qué hacer con un 401; eso vive en un solo lugar (`authInterceptor`). Y el rol se comprueba **tres veces** con la misma fuente (`AuthService.tieneRol`): en la ruta (`rolGuard`), en el menú (`Layout`) y en los botones (`*siTieneRol` o un `computed`). El backend lo comprueba **una cuarta vez**, y esa es la que de verdad protege.

### Diagrama de secuencia: login, guard y petición con el interceptor

Es el flujo más exigente de la unidad: el usuario abre una pantalla protegida sin sesión, inicia sesión, el guard lo deja pasar, la pantalla pide datos y el interceptor se encarga del token, incluso cuando vence.

```mermaid
sequenceDiagram
    autonumber
    actor U as Usuario
    participant R as Router + guards
    participant L as Login
    participant A as AuthService
    participant P as ProductoList
    participant I as authInterceptor
    participant B as Backend (SecurityConfig)

    U->>R: abre /ventas/reporte sin sesión
    R->>A: authGuard: autenticado()?
    A-->>R: false
    R-->>U: UrlTree /login?returnUrl=%2Fventas%2Freporte
    U->>L: usuario y contraseña
    L->>A: login(credenciales)
    A->>B: POST /api/v1/auth/login (sin Authorization)
    alt credenciales incorrectas
        B-->>A: 401 "Usuario o contraseña incorrectos"
        A-->>L: error
        L-->>U: alerta con el mensaje del backend
    else credenciales correctas
        B-->>A: 200 TokenResponse
        A->>A: guarda tokens (signal + sessionStorage)
        L->>R: navigateByUrl(destinoSeguro(returnUrl))
        R->>A: rolGuard: tieneRol(SUPERVISOR, ADMIN)?
        alt VENDEDOR
            R-->>U: /sin-permiso (sin ninguna petición)
        else SUPERVISOR o ADMIN
            R-->>U: pantalla del reporte
        end
    end
    U->>P: clic en Productos (accessToken ya vencido)
    P->>I: GET /api/v1/productos?page=0&size=10&sort=id,asc
    I->>A: accessTokenVencido()?
    A-->>I: true
    I->>A: refrescar() (compartido con shareReplay)
    A->>B: POST /api/v1/auth/refresh {refreshToken}
    alt refreshToken válido
        B-->>A: 200 tokens nuevos
        I->>B: GET /productos + Authorization: Bearer nuevo
        B-->>P: 200 Pagina de productos
    else refreshToken vencido o inválido
        B-->>A: 401
        I->>U: snackbar "Tu sesión expiró. Vuelve a iniciar sesión."
        I->>A: logout(router.url)
        A-->>U: /login?returnUrl=%2Fcatalogo%2Fproductos
    end
    Note over P,B: Con sesión pero sin rol (PATCH anular como VENDEDOR): 403 y snackbar "No tienes permiso para realizar esta operación."
```

### Lo que ya existe (rama `semana-11`)

| Pantalla (SPA) | Roles (`data.roles`) | API que usa | Regla en `SecurityConfig` |
|---|---|---|---|
| `/login` | pública | `POST /api/v1/auth/login`, `POST /api/v1/auth/refresh` | `permitAll` |
| `/inicio`, `/catalogo/categorias`, `/catalogo/productos` | con sesión | `GET /api/v1/categorias`, `GET /api/v1/productos` | `authenticated` |
| `/catalogo/.../nueva`, `/nuevo`, `/:id/editar` | `SOLO_ADMIN` | `POST`, `PUT`, `DELETE` del catálogo | `hasRole("ADMIN")` |
| `/ventas`, `/ventas/nueva`, `/ventas/:id` | con sesión | `GET /api/v1/ventas`, `POST /api/v1/ventas` | `authenticated` / los tres roles |
| `/ventas/reporte` y botón Anular | `SUPERVISOR_O_ADMIN` | `GET /ventas/reporte`, `/top-productos`, `PATCH /ventas/{id}/anular` | `hasAnyRole("SUPERVISOR", "ADMIN")` |
| (sin pantalla) | — | `POST /api/v1/auth/registro` | `hasRole("ADMIN")` |

<!-- gen:enlaces -->
> [!TIP]
> **Explicación interactiva de la semana 12:** [ábrela en GitHub Pages](https://upeu271.github.io/271-LP2-corp-sales/interactivo/semana-12/)
> o, si clonaste el repositorio, con doble clic en [`docs/interactivo/semana-12/index.html`](../../interactivo/semana-12/index.html).
<!-- /gen:enlaces -->

## 🧩 Caso práctico: gestión de usuarios en la SPA

### Contexto

El minimarket contrató a dos cajeros nuevos y hoy cada alta de usuario se hace con `curl` contra `/api/v1/auth/registro`. La gerencia te pide:

1. Una pantalla **Usuarios** en la SPA, visible **solo para el ADMIN**, para ver, buscar, crear y editar usuarios.
2. Poder **desactivar** a un usuario que deja la empresa (y reactivarlo si vuelve). No se borra: sus ventas guardan su `username` en la columna `VENDEDOR` y el historial debe seguir intacto.
3. Que nadie, ni siquiera desde `curl`, pueda hacer eso sin el rol ADMIN.

El trabajo principal está en `sales-frontend`. En `sales-backend` agregas **solo** el recurso mínimo que la pantalla necesita.

### Punto de partida

La rama `semana-12` es la `semana-11` sin cambios en el código, más el archivo `EVALUACION-U2.md`. Parte de ella:

```bash
git fetch origin
git switch -c evaluacion-u2-<tu-codigo> origin/semana-12

cd sales-backend
docker compose -f compose-dev.yml up -d          # Oracle healthy
./mvnw verify                                    # 107 pruebas en verde antes de empezar
./mvnw spring-boot:run                           # en otra terminal: queda en el 8080

cd ../sales-frontend
npm ci
npx ng test --watch=false                        # 114 pruebas en 22 archivos, en verde
npx ng serve                                     # http://localhost:4200 -> /login
```

> [!WARNING]
> Si `./mvnw verify` o `npx ng test --watch=false` no están en verde **antes** de empezar, avisa al docente en el bloque de verificación. No empieces el caso sobre una base rota: no podrás distinguir tus errores de los que ya estaban.

### Datos de prueba

No necesitas scripts nuevos: la tabla `USUARIOS` ya existe (`db/05_seguridad.sql`). Con la base recién creada el estado es:

| ID | Usuario | Contraseña | Nombre | Correo | Roles | Activo |
|:---:|---|---|---|---|---|:---:|
| 1 | `admin` | `admin123` | Ana Administradora | `admin@minimarket.pe` | ADMIN, SUPERVISOR, VENDEDOR | sí |
| 2 | `supervisor` | `super123` | Sergio Supervisor | `supervisor@minimarket.pe` | SUPERVISOR, VENDEDOR | sí |
| 3 | `vendedor` | `vende123` | Valeria Vendedora | `vendedor@minimarket.pe` | VENDEDOR | sí |

Las identidades empiezan después del último id cargado, así que el primer usuario que registres será el **4**.

### Requisitos

Cada requisito tiene un código (R1…R10) que usarás en tus commits, en el README y en las evidencias.

**Backend mínimo** (módulo `seguridad`, sin dependencias nuevas)

- **R1. Lectura de usuarios.** Un `UsuarioController` nuevo en `pe.edu.upeu.sales.seguridad.usuario.controller`, con base `/api/v1/usuarios`:
  - `GET /api/v1/usuarios?q=&page=&size=&sort=` devuelve una **página** con el mismo JSON que `PaginaResponse` (`content`, `page`, `size`, `totalElements`, `totalPages`, `first`, `last`). `content` es una lista de `UsuarioResponse` (el DTO que ya existe; **nunca** la entidad ni el hash). `q` es opcional y busca, sin distinguir mayúsculas, dentro del `username`, el `nombre` o el `email`. Sin `sort`, el orden es por `id` ascendente.
  - `GET /api/v1/usuarios/{id}` devuelve un `UsuarioResponse` o 404 `Usuario no encontrado: {id}`.
- **R2. Edición y estado.** En el mismo controlador:
  - `PUT /api/v1/usuarios/{id}` con `UsuarioActualizarRequest(email, nombre, roles)`: mismas validaciones que `RegistroRequest` para esos tres campos. El `username` y la contraseña **no** se cambian aquí. Responde 200 con el `UsuarioResponse`; 400 (validación o `Rol desconocido: ...`); 404; 409 `Ya existe un usuario con el correo {email}` si el correo es de **otro** usuario.
  - `PATCH /api/v1/usuarios/{id}/activo` con `{"activo": false}` o `{"activo": true}` responde 200 con el `UsuarioResponse`; 400 si falta `activo`; 404.
  - **Regla de negocio** (409): un ADMIN no puede desactivarse a sí mismo (`No puedes desactivar tu propio usuario`) ni quitarse el rol ADMIN (`No puedes quitarte el rol ADMIN a ti mismo`). Compara con `authentication.getName()`, que es el `sub` del token.
  - El alta **no** es un endpoint nuevo: la SPA usa el `POST /api/v1/auth/registro` que ya existe (201, 400, 409).
- **R3. Seguridad y pruebas del backend.** En `SecurityConfig`, `/api/v1/usuarios/**` exige `hasRole("ADMIN")` (sin token: 401; con otro rol: 403 con el JSON de siempre). `seguridad` sigue dependiendo **solo** de `exception`: no importes `PaginaResponse` de `catalogo`, crea tu propio `record` de página en `seguridad`. `UsuarioControllerTest` (`@WebMvcTest` + `@Import(SecurityConfig.class)` + `TokensDePrueba`) con al menos 6 casos: sin token 401, VENDEDOR 403, ADMIN lista 200, obtener 404, `PUT` 409 y `PATCH` sobre sí mismo 409. `./mvnw verify` en verde, con `ModularityTests`.

**SPA** (`sales-frontend/src/app/features/usuarios/`)

- **R4. Modelo y servicio.** `usuario.model.ts` reutiliza `UsuarioResponse` y `Rol` de `core/auth/auth.model.ts` y define `UsuarioRegistro`, `UsuarioActualizar` y `UsuarioFiltro` (`q`, `page`, `size`, `sort`). `UsuarioService` (`providedIn: 'root'`, usa `ApiService`) con `buscar(filtro)`, `obtener(id)`, `registrar(datos)` → `POST /api/v1/auth/registro`, `actualizar(id, datos)` y `cambiarEstado(id, activo)`. `buscar` no envía `q` vacío y reutiliza `Pagina<T>` (no la copies).
- **R5. Rutas, menú y control por rol.** Rutas *lazy* hijas del layout: `usuarios`, `usuarios/nuevo` y `usuarios/:id/editar`, **las tres** con `data: { roles: SOLO_ADMIN }` y un `title`. Opción **Usuarios** en el menú (ícono `manage_accounts`) con `roles: SOLO_ADMIN`. Un VENDEDOR o un SUPERVISOR no ve la opción y, si escribe la URL, termina en `/sin-permiso` **sin** que salga ninguna petición a `/api/v1/usuarios`.
- **R6. Lista.** `UsuarioList` con `mat-table` (columnas ID, Usuario, Nombre, Correo, Roles, Estado y acciones), paginación, orden y búsqueda **en el servidor** (`mat-paginator` con 5/10/20, `matSort`, búsqueda con `debounceTime(300)` + `distinctUntilChanged` + `switchMap`), barra de progreso mientras carga y botón **Nuevo usuario**. Acciones por fila: **Editar** y **Desactivar/Activar** con `ConfirmDialog`. En la fila del usuario que tiene la sesión, el botón de desactivar aparece deshabilitado con un *tooltip* que explica por qué.
- **R7. Formulario reactivo.** `UsuarioForm`, un solo componente para `/nuevo` y `/:id/editar` (`id = input<string>()`), con `NonNullableFormBuilder` y validaciones espejo de `RegistroRequest`: `username` obligatorio y con el patrón `[a-z0-9._-]{3,50}`; `email` obligatorio, con formato válido y máximo 150; `nombre` obligatorio y máximo 120; `password` obligatoria entre 8 y 72 caracteres; `roles` con al menos uno (un `mat-select` múltiple o casillas). En edición, `username` se ve pero **no** se edita y `password` no existe o está deshabilitada; lo que se envía es exactamente un `UsuarioActualizar`. Mensajes de error bajo cada campo y botón deshabilitado con "Guardando…" mientras espera.
- **R8. Manejo de errores HTTP.** Cada código termina donde corresponde:
  - **400** con `errores` → bajo cada campo (`setErrors({ servidor: mensaje })`); 400 sin `errores` → alerta con el `message`.
  - **401** → no escribes nada nuevo: lo resuelve `authInterceptor` (renueva o te manda al login). Debes **comprobarlo**.
  - **403** → el *snackbar* del interceptor y, además, una alerta en la pantalla con el mensaje del backend.
  - **404** al cargar la edición → alerta con el mensaje y formulario deshabilitado; 404 al desactivar → alerta y recarga de la lista.
  - **409** → alerta con el mensaje del backend, tal cual.
  - Nunca un `[object Object]`, una pantalla en blanco ni un error en la consola de Angular.
- **R9. Pruebas con Vitest.** Todas las anteriores siguen pasando y agregas, como mínimo:
  - `usuario-service.spec.ts` (con `HttpTestingController`): parámetros de `buscar` (y que no envía `q` vacío), `registrar` va a `/api/v1/auth/registro`, `PUT` y `PATCH` con el cuerpo exacto.
  - `usuario-list.spec.ts`: pide la primera página `page=0&size=10&sort=id,asc`; desactivar pide confirmación y llama a `cambiarEstado(id, false)`; un 409 se muestra en la alerta.
  - `usuario-form.spec.ts`: no envía si el formulario es inválido; un 400 con `errores` aparece bajo el campo; en edición `username` está deshabilitado y no se envía `password`.
  - Una prueba de control por rol: el menú **no** muestra "Usuarios" a un VENDEDOR (`proveerAuthFalso(['VENDEDOR'])`), o el `rolGuard` desvía `/usuarios` a `/sin-permiso`.
- **R10. Documentación y evidencias.** Sección "Gestión de usuarios (evaluación U2)" en `sales-frontend/README.md` (rutas, roles y decisiones) y la tabla de endpoints nuevos en `sales-backend/README.md`. Anotaciones OpenAPI (`@Tag`, `@Operation`, `@ApiResponse`) en `UsuarioController`. Evidencias según [Entregables](#-entregables).

> [!TIP]
> **Orden sugerido para los 90 minutos:** R1–R3 (20 min, compruébalos con `curl` antes de tocar Angular) → R4–R5 (15 min) → R6 (20 min) → R7–R8 (25 min) → R9–R10 (10 min y lo que quede del bloque de sustentaciones). Si no te alcanza el tiempo, una pantalla de lista que funciona de punta a punta vale más que tres pantallas a medias.

### Diagrama de clases esperado de la solución

Lo nuevo está marcado como `nuevo`. En lo que ya existe solo cambian `SecurityConfig`, `app.routes.ts` y `Layout`.

```mermaid
classDiagram
    direction LR
    namespace backend_seguridad {
        class UsuarioController {
            <<RestController nuevo>>
            +listar(String q, Pageable p) UsuarioPagina
            +obtener(Long id) UsuarioResponse
            +actualizar(Long id, UsuarioActualizarRequest r, Authentication a) UsuarioResponse
            +cambiarEstado(Long id, EstadoRequest r, Authentication a) UsuarioResponse
        }
        class UsuarioAdminService {
            <<Service nuevo>>
            +listar(String q, Pageable p) UsuarioPagina
            +obtener(Long id) UsuarioResponse
            +actualizar(Long id, UsuarioActualizarRequest r, String actual) UsuarioResponse
            +cambiarEstado(Long id, boolean activo, String actual) UsuarioResponse
        }
        class UsuarioRepository {
            <<JpaRepository>>
            +buscar(String q, Pageable p) Page~Usuario~
            +existsByEmailIgnoreCaseAndIdNot(String e, Long id) boolean
        }
        class UsuarioActualizarRequest {
            <<record nuevo>>
            +String email
            +String nombre
            +Set~String~ roles
        }
        class UsuarioPagina {
            <<record nuevo>>
            +List~UsuarioResponse~ content
            +int page
            +int size
            +long totalElements
            +int totalPages
            +boolean first
            +boolean last
        }
        class SecurityConfig {
            <<Configuration>>
            /api/v1/usuarios/** hasRole ADMIN
        }
    }
    namespace frontend_usuarios {
        class UsuarioService {
            <<Injectable nuevo>>
            +buscar(UsuarioFiltro f) Observable~Pagina~
            +obtener(number id) Observable~UsuarioResponse~
            +registrar(UsuarioRegistro d) Observable~UsuarioResponse~
            +actualizar(number id, UsuarioActualizar d) Observable~UsuarioResponse~
            +cambiarEstado(number id, boolean activo) Observable~UsuarioResponse~
        }
        class UsuarioList {
            <<Component nuevo>>
            #filtro WritableSignal~UsuarioFiltro~
            #usuarios WritableSignal
            #totalElementos WritableSignal~number~
            #esYo(UsuarioResponse u) boolean
            +cambiarEstado(UsuarioResponse u) void
        }
        class UsuarioForm {
            <<Component nuevo>>
            +id InputSignal
            #esEdicion Signal~boolean~
            #form FormGroup
            +guardar() void
        }
        class Rutas {
            <<app.routes.ts>>
            usuarios, usuarios/nuevo, usuarios/:id/editar
            data.roles = SOLO_ADMIN
        }
    }

    UsuarioController --> UsuarioAdminService
    UsuarioAdminService --> UsuarioRepository
    UsuarioController ..> UsuarioActualizarRequest
    UsuarioController ..> UsuarioPagina
    SecurityConfig ..> UsuarioController : protege
    UsuarioList --> UsuarioService
    UsuarioForm --> UsuarioService
    Rutas ..> UsuarioList : loadComponent
    Rutas ..> UsuarioForm : loadComponent
    UsuarioService ..> UsuarioController : GET, PUT, PATCH /api/v1/usuarios
```

### Criterios de aceptación

Ejecútalos **en este orden**, con la base recién creada, el backend en el 8080 y `ng serve` en el 4200. Los `timestamp` cambian; el resto de la respuesta debe coincidir. Los del navegador se comprueban con la pestaña **Network** de DevTools abierta (filtro `api/v1`).

> [!TIP]
> Guárdalos en tu archivo de evidencias a medida que los compruebas (ver [Entregables](#-entregables)). Para los `curl`, obtén los tokens una sola vez con el login (comandos al final de la tabla).

| # | Requisito | Dónde | Acción | Resultado esperado |
|---|:---:|---|---|---|
| CA-01 | R1, R3 | `curl` | `GET /api/v1/usuarios` sin token | 401 `Debes iniciar sesión: envía el token...` |
| CA-02 | R3 | `curl` | `GET /api/v1/usuarios` como `supervisor` | 403 `El usuario 'supervisor' no tiene permiso para esta operación`. |
| CA-03 | R1 | `curl` | `GET /api/v1/usuarios?size=2` como `admin` | 200: `admin` y `supervisor`, `totalElements` 3, `totalPages` 2, sin `password`. |
| CA-04 | R5 | navegador | Inicia sesión como `vendedor`; luego escribe `/usuarios` en la barra | El menú **no** tiene "Usuarios"; la URL termina en `/sin-permiso`; ninguna petición a `/api/v1/usuarios` en Network. |
| CA-05 | R5, R6 | navegador | Sal e inicia sesión como `admin`; clic en **Usuarios** | Menú con "Usuarios"; tabla con los 3 usuarios; paginador "1 – 3 de 3"; Network: `GET /api/v1/usuarios?page=0&size=10&sort=id,asc` con `Authorization: Bearer …`. |
| CA-06 | R6 | navegador | Escribe `vend` en la búsqueda | Una sola petición con `q=vend` tras dejar de escribir; solo queda Valeria Vendedora. |
| CA-07 | R6 | navegador | Borra la búsqueda, tamaño de página 5 → ordena por Nombre (descendente) | `sort=nombre,desc&page=0`; el orden es Valeria, Sergio, Ana. |
| CA-08 | R6 | navegador | En la fila de `admin` | El botón de desactivar está deshabilitado y su *tooltip* explica por qué. |
| CA-09 | R7 | navegador | **Nuevo usuario** → **Guardar** sin llenar nada; luego `username` = `Cajero 2` | Mensajes bajo cada campo y "al menos un rol"; el patrón rechaza mayúsculas y espacios; **ninguna** petición en Network. |
| CA-10 | R4, R7 | navegador | Registra `cajero2`, `cajero2@minimarket.pe`, Carlos Cajero, `cajero123`, rol VENDEDOR | `POST /api/v1/auth/registro` → 201; *snackbar*; vuelves a la lista con 4 usuarios. |
| CA-11 | R8 | navegador | Repite el registro de `cajero2` | 409: alerta `Ya existe el usuario 'cajero2'`; te quedas en el formulario con los datos. |
| CA-12 | R7 | navegador | **Editar** `cajero2`: cambia el nombre a Carlos Cajero Ríos y agrega SUPERVISOR | `username` visible pero no editable; el `PUT /api/v1/usuarios/4` lleva solo `email`, `nombre` y `roles`; 200; la lista muestra `SUPERVISOR, VENDEDOR`. |
| CA-13 | R2, R8 | navegador | Edita `cajero2` con el correo `admin@minimarket.pe` | 409: alerta `Ya existe un usuario con el correo admin@minimarket.pe`. |
| CA-14 | R8 | navegador | Abre `/usuarios/99/editar` | Alerta `Usuario no encontrado: 99`; formulario deshabilitado. |
| CA-15 | R2, R6 | navegador | **Desactivar** `cajero2` → confirmar | `PATCH /api/v1/usuarios/4/activo` `{"activo":false}` → 200; la fila dice "Inactivo" y el botón cambia a "Activar". |
| CA-16 | R2 | navegador | En otra pestaña (la sesión es por pestaña) inicia sesión como `cajero2` | 401: `Usuario o contraseña incorrectos`. Reactívalo y vuelve a intentar: entra, con el menú de SUPERVISOR. |
| CA-17 | R2 | `curl` | `PATCH /api/v1/usuarios/1/activo` `{"activo":false}` como `admin` | 409 `No puedes desactivar tu propio usuario`. |
| CA-18 | R8 | navegador | Backend con tokens de 1 minuto; espera más de 1 minuto en `/usuarios` y cambia de página | Network: `POST /api/v1/auth/refresh` → 200 y después `GET /api/v1/usuarios?page=1...` → 200. Ningún código nuevo en tu pantalla. |
| CA-19 | R3, R9 | terminal | `./mvnw verify` y `npx ng test --watch=false` | `BUILD SUCCESS` con más de 107 pruebas; Vitest con más de 114 pruebas, todas en verde; `npx ng build` sin errores. |

<details>
<summary><b>Comandos y respuestas esperadas de los criterios con <code>curl</code></b></summary>

```bash
login() {   # login <usuario> <contraseña>  -> imprime el accessToken
  curl -s -X POST http://localhost:8080/api/v1/auth/login -H 'Content-Type: application/json' \
    -d "{\"username\":\"$1\",\"password\":\"$2\"}" | jq -r .accessToken
}
TOKEN_A=$(login admin admin123)
TOKEN_S=$(login supervisor super123)

# CA-01
curl -s -w '\nHTTP %{http_code}\n' http://localhost:8080/api/v1/usuarios
```

```json
{"timestamp":"...","status":401,"error":"Unauthorized","message":"Debes iniciar sesión: envía el token en la cabecera Authorization: Bearer <token>","path":"/api/v1/usuarios"}
HTTP 401
```

```bash
# CA-02
curl -s -w '\nHTTP %{http_code}\n' http://localhost:8080/api/v1/usuarios -H "Authorization: Bearer $TOKEN_S"
```

```json
{"timestamp":"...","status":403,"error":"Forbidden","message":"El usuario 'supervisor' no tiene permiso para esta operación","path":"/api/v1/usuarios"}
HTTP 403
```

Si en CA-02 recibes **200**, tu regla quedó después de `.anyRequest().authenticated()` o no coincide con la ruta. Es el error más grave del caso: la pantalla "funciona", pero cualquiera con sesión puede leer los usuarios.

```bash
# CA-03
curl -s -w '\nHTTP %{http_code}\n' 'http://localhost:8080/api/v1/usuarios?size=2' -H "Authorization: Bearer $TOKEN_A"
```

```json
{"content":[{"id":1,"username":"admin","email":"admin@minimarket.pe","nombre":"Ana Administradora","activo":true,"roles":["ADMIN","SUPERVISOR","VENDEDOR"]},{"id":2,"username":"supervisor","email":"supervisor@minimarket.pe","nombre":"Sergio Supervisor","activo":true,"roles":["SUPERVISOR","VENDEDOR"]}],"page":0,"size":2,"totalElements":3,"totalPages":2,"first":true,"last":false}
HTTP 200
```

Los roles salen ordenados porque `UsuarioResponse` se arma igual que en `AuthServiceImpl.toResponse` (`.sorted()`).

```bash
# Otros casos que tu UsuarioControllerTest también debe cubrir
curl -s 'http://localhost:8080/api/v1/usuarios?q=VEND' -H "Authorization: Bearer $TOKEN_A"          # solo vendedor
curl -s -w '\nHTTP %{http_code}\n' http://localhost:8080/api/v1/usuarios/99 -H "Authorization: Bearer $TOKEN_A"
# {"timestamp":"...","status":404,"error":"Not Found","message":"Usuario no encontrado: 99","path":"/api/v1/usuarios/99"}

curl -s -w '\nHTTP %{http_code}\n' -X PUT http://localhost:8080/api/v1/usuarios/3 -H "Authorization: Bearer $TOKEN_A" \
  -H 'Content-Type: application/json' -d '{"email":"","nombre":"","roles":[]}'
# 400 "Error de validación en los datos enviados" con errores.email, errores.nombre y errores.roles

curl -s -w '\nHTTP %{http_code}\n' -X PUT http://localhost:8080/api/v1/usuarios/1 -H "Authorization: Bearer $TOKEN_A" \
  -H 'Content-Type: application/json' -d '{"email":"admin@minimarket.pe","nombre":"Ana Administradora","roles":["SUPERVISOR"]}'
# 409 "No puedes quitarte el rol ADMIN a ti mismo"

# CA-17
curl -s -w '\nHTTP %{http_code}\n' -X PATCH http://localhost:8080/api/v1/usuarios/1/activo \
  -H "Authorization: Bearer $TOKEN_A" -H 'Content-Type: application/json' -d '{"activo":false}'
```

```json
{"timestamp":"...","status":409,"error":"Conflict","message":"No puedes desactivar tu propio usuario","path":"/api/v1/usuarios/1/activo"}
HTTP 409
```

```bash
# CA-18: backend con accessToken de 1 minuto
./mvnw spring-boot:run -Dspring-boot.run.arguments="--sales.jwt.expiracion-minutos=1"
```

</details>

> [!NOTE]
> En CA-16, el `cajero2` desactivado recibe el **mismo** mensaje que una contraseña equivocada. Es a propósito (semana 10): `DaoAuthenticationProvider` revisa `disabled` y `AuthServiceImpl` convierte cualquier fallo en `Usuario o contraseña incorrectos` para no revelar que la cuenta existe. Y si `cajero2` ya tenía una sesión abierta, su accessToken sigue sirviendo hasta que vence; el siguiente `refresh` responde 401 (`El usuario ya no existe o está desactivado`) y el interceptor lo manda al login.

## 📦 Entregables

Todo va en **tu repositorio**, en la rama `evaluacion-u2-<tu-codigo>`, con el último `git push` antes de que termine el bloque de sustentaciones.

- [ ] **Código** del backend (R1–R3) y de `features/usuarios/` en la SPA, más los cambios en `app.routes.ts` y `layout.ts` (R4–R8).
- [ ] **Pruebas** nuevas en verde: `UsuarioControllerTest` y los `*.spec.ts` de `features/usuarios/` (R3, R9).
- [ ] **Commits pequeños y descriptivos**, al menos uno por grupo de requisitos, con el código del requisito. Ejemplo: `R5: rutas y menú de usuarios solo para ADMIN`. Un único commit al final con todo **no** cuenta como evidencia de proceso.
- [ ] **README**: sección "Gestión de usuarios (evaluación U2)" en `sales-frontend/README.md` (rutas con sus roles, qué hace cada código HTTP en la pantalla y por qué se desactiva en vez de borrar) y la tabla `Método | Ruta | Respuestas` de `/api/v1/usuarios` en `sales-backend/README.md`.
- [ ] **Evidencias** en `sales-frontend/EVIDENCIAS-evaluacion-u2.md`:
  - El resumen de `./mvnw verify` (`Tests run: ...` y `BUILD SUCCESS`) y de `npx ng test --watch=false` (`Test Files ... passed`, `Tests ... passed`).
  - La salida real de CA-01, CA-02, CA-03 y CA-17 con su código HTTP.
  - Capturas de CA-04 (vendedor en `/sin-permiso`), CA-05 (lista con Network abierto), CA-09 (errores bajo los campos), CA-11 o CA-13 (alerta 409), CA-14 (404) y CA-18 (Network con el `refresh` y el reintento).
  - Si algo no funciona, **dilo**: qué falla, qué intentaste y qué harías. Vale más que esconderlo.

## 📊 Rúbrica

Cada criterio se califica en un nivel (A = 20, B = 15, C = 10, D = 5 puntos; 0 si no se presenta). La nota es la suma de `peso / 100 × puntos del nivel`, sobre 20. La columna **Máx.** muestra cuánto aporta cada criterio si alcanzas el nivel A.

| Criterio | Peso | Máx. | A · 20 | B · 15 | C · 10 | D · 5 |
|---|---:|---:|---|---|---|---|
| 1. Backend mínimo y seguridad de la API (R1, R2, R3) | 15 | 3.0 | Los cuatro endpoints con DTO, página propia y búsqueda `q`. Las dos reglas de "a sí mismo" dan 409. `/api/v1/usuarios/**` solo ADMIN. `UsuarioControllerTest` con 401 y 403. `ModularityTests` en verde. Pasan CA-01 a CA-03 y CA-17. | Endpoints correctos, pero falta una regla de "a sí mismo", el 409 por correo al editar o algún caso de la prueba. | La regla de seguridad falta o está mal ubicada (CA-02 da 200), o se devuelve la entidad con el hash. | Solo un endpoint de lectura o el backend no arranca. |
| 2. Integración en la SPA y control por rol (R4, R5) | 15 | 3.0 | `UsuarioService` completo, reutiliza `Pagina<T>`, `UsuarioResponse` y `Rol`. Tres rutas *lazy* con `SOLO_ADMIN` y `title`. Menú filtrado. Pasan CA-04 y CA-05. | Funciona, pero una ruta no tiene `data.roles` (se entra por URL hasta el 403 del backend) o se duplicaron modelos. | Solo se oculta el menú: no hay guard por ruta. O el servicio arma las URL a mano sin `ApiService`. | La pantalla existe, pero no está integrada al layout ni a la seguridad. |
| 3. Lista con paginación, orden y búsqueda en el servidor (R6) | 15 | 3.0 | Página, tamaño, orden y búsqueda viajan al backend; `switchMap` cancela la consulta anterior; *debounce*. Desactivar/activar con confirmación y la fila propia protegida. Pasan CA-05 a CA-08 y CA-15. | Funciona, pero falta el *debounce*, el orden o la confirmación. | Pagina u ordena **en el navegador** sobre una página del servidor, o no hay acción de estado. | Solo muestra la primera página. |
| 4. Formulario reactivo crear/editar (R7) | 15 | 3.0 | Un componente para crear y editar, tipado, con las 5 validaciones espejo, mensajes por campo, `username` no editable y sin `password` en edición. Pasan CA-09, CA-10 y CA-12. | Funciona, pero falta una validación o en edición se envía `username` o `password` (que el backend ignora). | Validación solo en el backend, o dos componentes casi idénticos para crear y editar. | Formulario de plantilla (`ngModel`) sin validaciones o que no guarda. |
| 5. Manejo de errores HTTP (R8) | 10 | 2.0 | 400 bajo cada campo, 403 con aviso, 404 con formulario deshabilitado, 409 con el mensaje exacto. El 401 lo resuelve el interceptor y lo demuestras (CA-18). Pasan CA-11, CA-13, CA-14 y CA-18. | Falla uno de los casos (p. ej. 404 deja el formulario editable). | Un mensaje genérico para todo, o se repite en el componente lógica que ya hace el interceptor. | Errores en la consola o pantalla en blanco ante un 4xx. |
| 6. Pruebas, documentación y evidencias (R9, R10, entregables) | 15 | 3.0 | Las pruebas pedidas en backend y frontend, todo en verde y `ng build` limpio. README y evidencias completas con capturas de Network. Commits por requisito. | Falta una de las pruebas pedidas o una parte de las evidencias. | Pocas pruebas nuevas o evidencias sin salidas reales. Un solo commit. | Sin pruebas nuevas o alguna suite en rojo. |
| 7. Sustentación | 15 | 3.0 | Explica y modifica su código en vivo con lenguaje técnico preciso. Responde las preguntas con argumentos y muestra en su producto lo que el caso no ejercita: el CRUD de productos con su categoría y la venta cabecera–detalle con cálculos y reporte (semanas 8 y 9). | Explica su código con pequeñas imprecisiones. | Explica parcialmente; duda en partes centrales de su propio código. | No puede explicar lo que entregó. |
| **Total** | **100** | **20.0** | | | | |

**Correspondencia con los criterios del [sílabo](../../silabo_lp2_2026_2.md)** (Unidad 2; detalle en el [producto de la U2](../../proyecto-sello/u2-producto.md)):

| Criterio del sílabo | Se califica en |
|---|---|
| 1. SPA con layout, navegación, rutas, servicios HTTP y CRUD de una tabla independiente | Criterios 2, 3 y 4 |
| 2. CRUD de tablas dependientes con datos relacionados, listas desplegables y validación de dependencias | Criterio 4 (roles del usuario) y criterio 7 (productos con su categoría) |
| 3. Formularios transaccionales cabecera–detalle, cálculos, validaciones, confirmación, consultas y reportes | Criterios 3 y 4 (consulta y validaciones) y criterio 7 (venta y reporte) |
| 4. Backend con usuarios, hash, JWT, roles, permisos y endpoints protegidos | Criterio 1 |
| 5. Login, sesión, token, guards, interceptores, menú por permisos, rutas protegidas y 401/403 | Criterios 2 y 5 |
| Presentar y sustentar el Frontend SPA seguro integrado al backend | Criterio 7 (las pruebas y evidencias, en el 6) |

**Subaspectos que el docente observa en la sustentación** (criterio 7):

| Subaspecto | Qué se observa |
|---|---|
| Aporte individual | Demuestras que **tú** escribiste lo que entregas: lo navegas, lo explicas y lo cambias. |
| Comunicación y orden | Claridad, estructura, tiempo y lenguaje técnico. |
| Presentación personal y actitud | Puntualidad, actitud profesional, honestidad y coherencia con los valores institucionales. |
| Repositorio y estándares | Rama, commits por requisito, README y topics del repositorio en orden. |
| Demo ejecutiva | En 1 minuto: qué pidió el negocio, qué construiste y un recorrido en el navegador que lo demuestre (admin crea y desactiva; vendedor no puede entrar). |

> [!NOTE]
> El umbral de logro de la competencia en esta unidad es **70 % de los estudiantes en nivel B o superior** en cada criterio técnico ([matriz de competencias](../../proyecto-sello/matriz-competencias.md)). El **5 % de evaluación de sesiones** de la U2 sale de tus actividades autónomas y de los quizzes de las semanas 7 a 11. No se recupera hoy.

## ✅ Checklist previo

Hazlo **antes** de la sesión (en casa) y otra vez al llegar. El docente lo revisa en el bloque "Verificación del producto". En la explicación interactiva tienes este mismo checklist con casillas que se guardan en tu navegador.

**Ambiente**

- [ ] `java -version` dice 21, `node -v` dice 22 y `docker ps` muestra `sales-oracle` **(healthy)**.
- [ ] El backend arranca en el 8080 y `curl http://localhost:8080/actuator/health` responde `UP`.
- [ ] `npx ng serve` abre `http://localhost:4200` y te lleva a `/login`.
- [ ] Si el 8080 está ocupado, sabes cambiar **los dos lados**: `--server.port=8081` en el backend y `apiBaseUrl` en `environment.development.ts` (sin commitear ese cambio).
- [ ] Sabes arrancar el backend con tokens de 1 minuto: `-Dspring-boot.run.arguments="--sales.jwt.expiracion-minutos=1"`.

**Base de código**

- [ ] Tienes la rama `semana-12` descargada (`git fetch origin`), `./mvnw verify` da 107 pruebas y `npx ng test --watch=false` da 114, todo en verde.
- [ ] Inicias sesión con `admin/admin123`, `supervisor/super123` y `vendedor/vende123` y ves un menú distinto con cada uno.
- [ ] Sabes abrir DevTools → Network, filtrar por `api/v1` y ver la cabecera `Authorization` de una petición.

**Conceptos** (si dudas en alguno, repasa la guía de esa semana)

- [ ] Puedes explicar `signal`, `computed` y por qué el menú cambia solo al cambiar de usuario (semanas 7 y 11).
- [ ] Sabes por qué la lista de productos usa un `Subject` con `switchMap` y la búsqueda un `debounceTime` (semana 8).
- [ ] Sabes armar un formulario con `NonNullableFormBuilder`, `Validators` y un validador propio, y mostrar un 400 bajo el campo (semanas 7 a 9).
- [ ] Sabes en qué orden corren `traceIdInterceptor`, `authInterceptor` y `errorInterceptor`, y quién maneja cada código (semana 11).
- [ ] Sabes qué devuelven `authGuard` y `rolGuard` cuando no dejan pasar (un `UrlTree`) y de dónde sale `data.roles` (semana 11).
- [ ] Sabes por qué ocultar un botón **no** protege nada y quién responde el 403 (semanas 10 y 11).

**Entrega**

- [ ] Tu repositorio remoto acepta `git push` (prueba con un commit vacío en una rama de práctica).
- [ ] Tienes `jq` instalado o sabes copiar el token a mano para los `curl`.

## 🎤 Preguntas de sustentación

El docente elige 3 o 4 preguntas y te pide **al menos un cambio en vivo**. Responde con tu código y el navegador abiertos.

**Arquitectura de la SPA**

1. Muéstrame el camino desde el clic en "página siguiente" del paginador hasta la fila que aparece en la tabla. ¿Qué pieza agrega el `Authorization`? ¿Qué pasa con la petición anterior si haces dos clics seguidos?
2. ¿Por qué `UsuarioService` usa `ApiService.url(...)` en vez de escribir `http://localhost:8080`? ¿Qué cambia al desplegar en producción?
3. Tu búsqueda usa `debounceTime(300)` y `distinctUntilChanged()`. Quita uno de los dos y muéstrame en Network qué cambia.
4. ¿Por qué un solo `UsuarioForm` sirve para crear y editar? ¿De dónde sale el `id` y por qué es `undefined` en `/usuarios/nuevo`?

**Seguridad**

5. Un VENDEDOR escribe `/usuarios` en la barra. ¿Qué pieza lo detiene, en qué momento y por qué no sale ninguna petición? Si borras el `data.roles` de la ruta, ¿qué ve el vendedor y quién lo protege entonces?
6. Escondiste el botón "Desactivar" en tu propia fila. ¿Por qué igual tuviste que poner la regla en el backend? Demuéstralo con `curl`.
7. Le quitas el rol ADMIN a un usuario que tiene la sesión abierta. ¿Cuándo pierde el acceso a `/usuarios` y por qué no es inmediato? ¿Qué tiene que ver la duración del accessToken (15 min) con eso?
8. ¿Por qué tu pantalla no tiene ni una línea para manejar el 401? Muestra en Network (CA-18) quién lo resolvió.
9. ¿Por qué un usuario desactivado recibe "Usuario o contraseña incorrectos" y no "Tu usuario está desactivado"?
10. Tu endpoint acepta `sort`. ¿Qué pasa con `?sort=password,asc`? ¿Es un problema? ¿Cómo lo evitarías?

**Formularios y errores**

11. Envía el formulario de alta con el `username` `Cajero 2`. ¿Quién lo rechaza, la SPA o el backend? ¿Por qué validar en los dos lados?
12. Tras un 409 al registrar, ¿qué hace tu pantalla con los datos que el usuario ya escribió? ¿Y si el error fuera un 400 con `errores.email`?

**Cambios en vivo** (el docente elige uno)

- Agrega un filtro "Solo activos" a la lista que viaje al backend como `?activo=true`.
- Muestra los roles como `mat-chip` de colores en la tabla.
- Pon el mensaje del 409 de usuario o correo repetido **bajo el campo** correspondiente, no en la alerta.
- Agrega la columna "Correo" al orden del `mat-sort` y su prueba.

## ⚖️ Integridad académica

- La evaluación es **individual**. Puedes consultar tus guías, la documentación oficial (Angular, Angular Material, Spring) y **tu propio** repositorio.
- No está permitido copiar código de compañeros ni compartir el tuyo durante la sesión. Tampoco puedes pedirle a un asistente de IA que resuelva el caso. Si el docente autoriza alguna herramienta, decláralo en el README con lo que te ayudó a hacer.
- Reutilizar tu propio código de las semanas 7 a 11 (por ejemplo, `ProductoList` como base de `UsuarioList`) **está permitido y se espera**: es tu código. Debes poder explicar cada línea que conserves.
- Si reutilizas un fragmento de una fuente externa, cítalo en un comentario o en el README.
- Tus commits son tu evidencia de proceso. Un repositorio con un solo commit al final, o con código que no puedes explicar, se califica en **D** en los criterios afectados, aunque funcione.
- Dos entregas con la misma estructura no trivial (nombres, comentarios, errores idénticos) se revisan en una sustentación ampliada. Se aplica el Reglamento de Estudios de la UPeU.
- Lo honesto se premia: reportar en tus evidencias lo que **no** te funcionó vale más que ocultarlo.

> [!TIP]
> Hoy construyes la pantalla que decide **quién puede hacer qué** en el sistema. Es la funcionalidad que más confianza exige: que tu entrega muestre la misma integridad que esperas de quien la va a usar.

## 🆘 ¿Te atascaste?

<details>
<summary><b>La app no arranca: <i>Can't configure requestMatchers after anyRequest</i></b></summary>

Agregaste `.requestMatchers("/api/v1/usuarios/**").hasRole("ADMIN")` **después** de `.anyRequest().authenticated()`. Spring Security evalúa las reglas en orden y no permite reglas después de la que atrapa todo. Muévela antes de `anyRequest()`, junto a las de administración (`/actuator/**`, `/api/v1/auth/registro`).
</details>

<details>
<summary><b><code>UsuarioControllerTest</code>: todo responde 401 o 403, incluso como ADMIN</b></summary>

Es el error 1 de la semana 10: `@WebMvcTest` no carga tu `SecurityConfig` y rige la seguridad por defecto (todo autenticado y **CSRF activo**: el 403 de los `PUT` y `PATCH` es el token CSRF que falta, no un rol). Agrega `@Import(SecurityConfig.class)` y envía el usuario con `.with(TokensDePrueba.admin())`. Para la regla "a sí mismo", el `username` del token de prueba es el que compara tu servicio.
</details>

<details>
<summary><b><code>ModularityTests</code> falla porque <code>seguridad</code> usa <code>PaginaResponse</code></b></summary>

`PaginaResponse` vive en `catalogo` y `seguridad` declara `allowedDependencies = {"exception"}`. No abras esa dependencia: un módulo de seguridad no debería depender del catálogo. Crea un `record` de página en `seguridad/usuario/dto/` con los mismos siete campos. El JSON es idéntico, así que la SPA reutiliza su `Pagina<T>` sin cambios.
</details>

<details>
<summary><b>Al cambiar a otro componente, 12 pruebas viejas fallan con <code>Cannot read properties of null (reading 'click')</code></b></summary>

Es el error 2 de la semana 11. Si tu componente (o el `Layout` con la opción nueva) inyecta el `AuthService` real, en la prueba arranca **sin sesión** y los botones protegidos no existen. Agrega `proveerAuthFalso()` a los `providers` (todos los roles por defecto) y, para probar a un VENDEDOR, `proveerAuthFalso(['VENDEDOR'])` o `(TestBed.inject(AuthService) as unknown as AuthFalso).comoUsuario(['VENDEDOR'])`.
</details>

<details>
<summary><b>El formulario de roles acepta "ningún rol"</b></summary>

Con un `mat-select` múltiple el valor es un arreglo. `Validators.required` sí marca como vacío un arreglo de largo 0 (es la misma lección del `FormArray` de la semana 9, donde `Validators.minLength(1)` **no** lo detectaba). Declara el control como `this.fb.control<Rol[]>([], Validators.required)`.
</details>

<details>
<summary><b>En edición se envían <code>username</code> y <code>password</code></b></summary>

Si deshabilitas esos controles, `form.value` los excluye, pero `form.getRawValue()` los incluye. Arma el cuerpo a mano (`{ email, nombre, roles }`) con el tipo `UsuarioActualizar`: el compilador te avisa si se cuela un campo. El backend ignoraría los campos de más, pero mandar una contraseña que nadie va a usar es justamente lo que no queremos.
</details>

<details>
<summary><b>Tras un 409 el campo contraseña queda en rojo</b></summary>

Es el error 4 de la semana 11: si haces `password.reset()` después de un error, Material pinta el campo porque el formulario ya fue **enviado** (`ErrorStateMatcher` mira `form.submitted`). No borres los datos: la alerta con el mensaje basta.
</details>

<details>
<summary><b>La lista de usuarios hace muchas consultas de roles, o Hibernate avisa que pagina en memoria</b></summary>

`roles` es `@ManyToMany` LAZY. Si en la consulta paginada usas `@EntityGraph(attributePaths = "roles")`, Hibernate no puede aplicar `page` y `size` en SQL a un JOIN con una colección y lo hace en memoria (te avisa en el log). Con 10 usuarios por página, la carga diferida dentro de un `@Transactional(readOnly = true)` es aceptable; si quieres menos consultas, agrega `@BatchSize(size = 20)` a `roles`. Deja el `@EntityGraph` para las búsquedas de un solo usuario, como ya hace `findByUsername`.
</details>

<details>
<summary><b>CA-18 no muestra el <code>refresh</code> después de un minuto</b></summary>

El interceptor renueva el token **antes** de que venza (margen de 10 s sobre `exp`), así que basta esperar unos 50 s; pero el backend todavía acepta el token viejo hasta `exp` + 60 s (tolerancia de relojes, error 7 de la semana 10). Si no ves el `refresh`, revisa que arrancaste el backend con `--sales.jwt.expiracion-minutos=1` y que iniciaste sesión **después** de arrancarlo. Verás `refresh` dos veces: una de tipo `preflight` y otra `fetch`; no es un refresh duplicado.
</details>

<details>
<summary><b>El <code>PATCH</code> falla por CORS desde el navegador, pero funciona con <code>curl</code></b></summary>

No debería: `CorsConfig` ya permite `GET,POST,PUT,PATCH,DELETE` y la cabecera `authorization` desde `http://localhost:4200` (el `PATCH` de anular ventas lo usa desde la semana 9). Si ves un error de CORS, revisa que la SPA llame al mismo host y puerto que configuraste (un `apiBaseUrl` con `127.0.0.1` es **otro** origen que `localhost`) y que el backend esté arriba: un backend caído también se ve como `status 0`.
</details>

## 👩‍🏫 Para el docente: solución de referencia

<details>
<summary><b>Estructura de la solución, endpoints y pruebas (resumen, sin código completo)</b></summary>

**Backend** (bajo `sales-backend/src/main/java/pe/edu/upeu/sales/seguridad/`):

```text
usuario/
├── controller/UsuarioController.java     @Tag("Usuarios"), /api/v1/usuarios; Authentication en PUT y PATCH
├── dto/UsuarioActualizarRequest.java     @NotBlank @Email @Size(150) email; @NotBlank @Size(120) nombre;
│                                         @NotEmpty Set<String> roles   (mismos mensajes que RegistroRequest)
├── dto/EstadoRequest.java                @NotNull Boolean activo
├── dto/UsuarioPagina.java                record (content, page, size, totalElements, totalPages, first, last)
│                                         + static de(Page<UsuarioResponse>)
├── repository/UsuarioRepository.java     + Page<Usuario> buscar(q, Pageable) con
│                                           WHERE (:q IS NULL OR LOWER(u.username) LIKE ... OR LOWER(u.nombre) ...)
│                                         + existsByEmailIgnoreCaseAndIdNot(email, id)
├── service/UsuarioAdminService.java
└── service/UsuarioAdminServiceImpl.java  @Transactional; toResponse compartido con AuthServiceImpl
config/SecurityConfig.java                + .requestMatchers("/api/v1/usuarios/**").hasRole("ADMIN")
```

> Si un estudiante extrae `toResponse` y la resolución de roles (`Rol desconocido: ...`) a una clase común que usan `AuthServiceImpl` y `UsuarioAdminServiceImpl`, suma en el criterio 1. Copiarlas también es válido para la evaluación.

Reglas en `UsuarioAdminServiceImpl`:

- `obtener`/`actualizar`/`cambiarEstado`: `findById(id).orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: " + id))`.
- `actualizar`: `existsByEmailIgnoreCaseAndIdNot` → `ConflictException("Ya existe un usuario con el correo " + email)`; si `usuario.getUsername().equals(actual)` y los roles nuevos no contienen `ADMIN` → `ConflictException("No puedes quitarte el rol ADMIN a ti mismo")`; roles con `rolRepository.findByNombreIn` y el mismo `SolicitudInvalidaException` de `registrar`.
- `cambiarEstado`: si `!activo` y es el propio usuario → `ConflictException("No puedes desactivar tu propio usuario")`. Sin `save()`: *dirty checking* dentro de la transacción.

**Endpoints finales:**

| Método | Ruta | Éxito | Errores |
|---|---|:---:|---|
| `GET` | `/api/v1/usuarios?q=&page=&size=&sort=` | 200 | 400 (`sort` inválido), 401, 403 |
| `GET` | `/api/v1/usuarios/{id}` | 200 | 400 (id no numérico), 401, 403, 404 |
| `PUT` | `/api/v1/usuarios/{id}` | 200 | 400, 401, 403, 404, 409 (correo, quitarse ADMIN) |
| `PATCH` | `/api/v1/usuarios/{id}/activo` | 200 | 400, 401, 403, 404, 409 (desactivarse) |
| `POST` | `/api/v1/auth/registro` (ya existía) | 201 | 400, 401, 403, 409 |

**SPA** (bajo `sales-frontend/src/app/`):

```text
features/usuarios/
├── usuario.model.ts        UsuarioRegistro, UsuarioActualizar, UsuarioFiltro (UsuarioResponse y Rol de core/auth)
├── usuario-service.ts      buscar (HttpParams sin q vacío), obtener, registrar -> /auth/registro, actualizar, cambiarEstado
├── usuario-list.ts|html|css    copia adaptada de ProductoList: filtro signal, Subject + switchMap, debounce 300,
│                               PaginadorEs en providers, ConfirmDialog, esYo(u) = u.username === auth.usuario()?.username
└── usuario-form.ts|html|css    fb.group: username [required, pattern], email [required, email, maxLength(150)],
                                nombre [required, maxLength(120)], password [required, minLength(8), maxLength(72)],
                                roles fb.control<Rol[]>([], required); en edición username.disable() y password.disable()
app.routes.ts               3 rutas con data: { roles: SOLO_ADMIN }
layout/layout.ts            { ruta: '/usuarios', icono: 'manage_accounts', texto: 'Usuarios', roles: SOLO_ADMIN }
```

> Se acepta (y suma) mover `Pagina<T>` de `producto.model.ts` a `core/http/pagina.ts` y actualizar los imports, siempre que las 114 pruebas sigan en verde.

**Secuencia de desactivar:**

```mermaid
sequenceDiagram
    autonumber
    actor A as ADMIN
    participant UL as UsuarioList
    participant CD as ConfirmDialog
    participant US as UsuarioService
    participant I as authInterceptor
    participant UC as UsuarioController
    participant S as UsuarioAdminServiceImpl
    A->>UL: clic en Desactivar (fila de cajero2)
    UL->>CD: open(titulo, mensaje)
    CD-->>UL: afterClosed() = true
    UL->>US: cambiarEstado(4, false)
    US->>I: PATCH /api/v1/usuarios/4/activo {"activo":false}
    I->>UC: + Authorization: Bearer token de admin
    UC->>S: cambiarEstado(4, false, "admin")
    alt es el propio usuario
        S-->>UC: ConflictException
        UC-->>UL: 409 "No puedes desactivar tu propio usuario"
        UL-->>A: alerta con el mensaje
    else otro usuario
        S->>S: setActivo(false) (dirty checking)
        S-->>UC: UsuarioResponse activo=false
        UC-->>UL: 200
        UL->>UL: notificacion.exito y cargar()
    end
```

**Pruebas de referencia** (además de las 107 del backend y las 114 de la SPA):

- `UsuarioControllerTest` (9): sin token 401, VENDEDOR 403, SUPERVISOR 403, ADMIN lista 200 con `content` y `totalElements`, `q` llega al servicio, obtener 404, `PUT` 400 con `errores`, `PUT` 409 por correo, `PATCH` sobre sí mismo 409.
- `UsuarioAdminServiceImplTest` (3, Mockito): quitarse ADMIN lanza `ConflictException` y no cambia roles; desactivar a otro pone `activo = false`; correo de otro usuario lanza 409.
- `usuario-service.spec.ts` (5), `usuario-list.spec.ts` (5: primera página, búsqueda tras el *debounce*, orden, desactivar con confirmación, 409 en la alerta), `usuario-form.spec.ts` (6: inválido no envía, patrón de `username`, sin roles no envía, 400 por campo, 409 en la alerta, edición carga y no envía `username` ni `password`), `layout.spec.ts` (+1: VENDEDOR sin "Usuarios").

**Señales de alerta al corregir:** regla de seguridad ausente o después de `anyRequest()` (CA-02 da 200), la entidad `Usuario` o el hash en la respuesta, paginación con `slice` en el navegador, `if (auth.tieneRol('ADMIN'))` dentro del componente como **única** protección, manejo propio de 401 o *refresh* en el componente (duplica el interceptor), `password` enviada en el `PUT`, y `seguridad` dependiendo de `catalogo`.

</details>

## 🏁 Cierre

**Ya sé hacer…**

- [ ] Agregar una funcionalidad completa a una SPA existente sin romper lo anterior.
- [ ] Paginar, ordenar y buscar en el servidor desde una tabla de Angular Material.
- [ ] Construir un formulario reactivo tipado que crea y edita, con las mismas reglas que el backend.
- [ ] Proteger una funcionalidad por rol en la ruta, el menú, los botones y, sobre todo, en el backend.
- [ ] Mostrar a cada error HTTP el mensaje correcto en el lugar correcto, y dejar el 401 en manos del interceptor.
- [ ] Demostrar con pruebas automáticas y evidencias del navegador que mi SPA cumple lo pedido.

**Entrega final:**

```bash
git add sales-backend sales-frontend
git commit -m "R9-R10: pruebas, README y evidencias de la evaluación U2"
git push -u origin evaluacion-u2-<tu-codigo>
```

**La próxima semana** empieza la Unidad 3: el **Proyecto Integrador**. Llevas el sistema hacia producción: carga diferida optimizada, caché, logs, monitoreo y auditoría. La pantalla de usuarios que hoy construiste será la primera candidata a auditar: quién desactivó a quién y cuándo.
