# Semana 11 · Seguridad frontend: login, guards e interceptores

<!-- gen:encabezado -->
| Unidad | Semana | Fecha | Rama de inicio | Rama de llegada | Tiempo total |
|---|:---:|---|---|---|---|
| 2. Frontend SPA empresarial seguro | 11 de 16 | 24-05-2027 | [`semana-10`](https://github.com/upeu271/271-LP2-corp-sales/tree/semana-10) | [`semana-11`](https://github.com/upeu271/271-LP2-corp-sales/tree/semana-11) | 4 h (2 h teoría + 2 h práctica) + 1.5 h autónomas |
<!-- /gen:encabezado -->

<!-- gen:meditacion -->
## 🙏 Meditación (3–5 min) · Guardar el corazón

> **Proverbios 4:23 (RVR1960).** «Sobre toda cosa guardada, guarda tu corazón; porque de él mana la vida.»

El sabio dice que, de todo lo que hay que proteger, lo más importante es el corazón: el centro de los pensamientos, las decisiones y los afectos. Lo que entra en él termina saliendo en forma de vida.

Hoy agregas *guards* e interceptores en la SPA. Un *guard* decide quién puede entrar a una ruta; un interceptor revisa cada petición, agrega el token y reacciona ante un 401 o un 403. Son guardianes que trabajan en silencio para que nada indebido entre ni salga. Sin ellos, cualquiera podría escribir una URL y llegar a donde no debe.

También necesitamos guardianes personales. Lo que miramos, lo que escuchamos y las conversaciones que alimentamos moldean quiénes somos. Guardar el corazón no es aislarse del mundo, sino elegir con sabiduría qué dejamos entrar, igual que un buen *guard* no bloquea todo: deja pasar lo que corresponde.

**Para dialogar:** ¿Qué "interceptores" sanos podrías poner en tu rutina digital (redes, horarios, contenidos)?

**Para esta semana:** Intenta entrar por URL directa a una ruta protegida sin sesión y comprueba que tu *guard* te redirige.

<sub>Esta meditación forma parte de las [16 meditaciones del curso](../meditaciones.md).</sub>
<!-- /gen:meditacion -->

## 🎯 Meta de hoy

En la semana 10 el backend aprendió a decir **401** (no sé quién eres) y **403** (sé quién eres, pero no puedes). Desde entonces la SPA de la semana 9 recibe **401 en todas sus pantallas**. Esta semana le enseñas a la SPA a **iniciar sesión, llevar el token en cada petición, renovarlo sin que el usuario lo note y mostrar solo lo que a cada rol le corresponde**.

Al terminar vas a tener:

- Un **`AuthService` con signals**: el token es un `signal` privado, y el usuario, sus roles y si hay sesión son **`computed` que salen de los claims del accessToken**. No hay un "usuario" guardado aparte que se pueda desincronizar.
- Los tokens en **`sessionStorage`** (y sabrás explicar por qué no `localStorage`, y por qué lo ideal sería una cookie **HttpOnly**).
- Un **`authInterceptor`** que pone `Authorization: Bearer` **solo** a las peticiones a `environment.apiBaseUrl`, **nunca** a `/auth/login` ni a `/auth/refresh`. Renueva el token **antes** de que venza (margen de 10 s); ante un **401** renueva **una vez** y reintenta; si la renovación falla, cierra la sesión y te manda a `/login?returnUrl=…`; ante un **403**, avisa *"No tienes permiso para realizar esta operación."*
- Un **refresh compartido**: si tres peticiones descubren a la vez que el token venció, sale **un solo** `POST /api/v1/auth/refresh` (lo verás en la pestaña Network).
- El orden de interceptores **`[traceIdInterceptor, authInterceptor, errorInterceptor]`**, y el porqué de ese orden.
- **`authGuard`** (sin sesión → `/login?returnUrl=…`) y **`rolGuard`** (lee `data: { roles }` de la ruta; sin el rol → `/sin-permiso`), registrado **una sola vez** como `canActivateChild` del layout.
- Una **pantalla de login** con formulario reactivo y un `returnUrl` **protegido contra open redirect**, y la página **`/sin-permiso`**.
- Una **directiva estructural `*siTieneRol`** para mostrar u ocultar botones según el rol, y su alternativa con `@if` + `computed`.
- **114 pruebas** en verde, después de ver fallar **12 pruebas** que ya existían.

Partes de la rama `semana-10` y llegas a la rama `semana-11`. Todo el trabajo es en `sales-frontend/`. El backend **no cambia ni una línea de código**: usas tal cual `POST /api/v1/auth/login` y `POST /api/v1/auth/refresh` de la semana 10.

## 🔥 Reto de arranque

Un compañero ya "resolvió" la seguridad de su SPA en 20 minutos. Te muestra su interceptor y su plantilla:

```ts
export const tokenInterceptor: HttpInterceptorFn = (req, next) => {
  const token = localStorage.getItem('token');
  return next(req.clone({ setHeaders: { Authorization: `Bearer ${token}` } })).pipe(
    catchError((err) => {
      if (err.status === 401) {
        return inject(HttpClient)
          .post<TokenResponse>(`${API}/api/v1/auth/refresh`, { refreshToken: localStorage.getItem('refresh') })
          .pipe(switchMap((r) => { localStorage.setItem('token', r.accessToken); return next(req); }));
      }
      return throwError(() => err);
    }),
  );
};
```

```html
<!-- "El vendedor no puede anular: el botón no aparece" -->
@if (rol === 'SUPERVISOR') {
  <button (click)="anular(venta)">Anular</button>
}
```

Piensa en parejas durante 3 minutos:

1. Su pantalla de productos hace **tres** peticiones al abrirse. Si el token venció, ¿cuántos `POST /auth/refresh` salen? ¿Y a dónde va la cabecera `Authorization` cuando la SPA pide algo a un CDN?
2. Después del refresh, el reintento `next(req)` ¿lleva el token nuevo? ¿Y qué pasa si el **mismo** refresh responde 401?
3. Si el botón "Anular" no aparece, ¿el vendedor ya no puede anular ventas?

> [!NOTE]
> Las tres tienen respuesta con capturas reales de la rama `semana-11`. La 1 está en el Bloque H (Network: **un solo** `refresh` para `categorias`, `stock-bajo` y `productos`). La 2 es justo el primer error que apareció al programar el interceptor de la rama ([¿Te atascaste?](#-te-atascaste)). La 3 está en el Bloque I: con el botón "abierto" a la fuerza, el backend responde **403**.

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

**La seguridad la pone el backend; el frontend pone la experiencia.** Todo lo que corre en el navegador lo controla el usuario: puede abrir DevTools, cambiar un `signal`, borrar un `@if` o llamar a la API con `curl`. Por eso, en una SPA, ocultar un botón o bloquear una ruta **no protege ningún dato**: solo evita que el usuario se tope con pantallas que igual le darían 403. Las reglas que valen son las de `SecurityConfig` (semana 10). Lo que sí es responsabilidad del frontend:

| Responsabilidad de la SPA | Pieza de esta semana |
|---|---|
| Obtener los tokens y guardarlos con el menor riesgo posible | `Login`, `AuthService` (`sessionStorage`) |
| Enviar el accessToken **solo** a tu backend y **solo** donde corresponde | `authInterceptor` (`necesitaToken`) |
| Renovarlo sin molestar al usuario y sin tormentas de refresh | `AuthService.refrescar()` + `shareReplay(1)` |
| Reaccionar bien al 401 (renovar o cerrar sesión) y al 403 (avisar) | `authInterceptor` (`manejarError`) |
| No mostrar pantallas ni botones que el rol no puede usar | `authGuard`, `rolGuard`, `*siTieneRol` |
| No convertirse en trampolín hacia otro sitio | `destinoSeguro(returnUrl)` |

**¿Dónde guardar los tokens?** No hay opción perfecta. Los dos "storage" los puede leer **cualquier** JavaScript de la página, así que ante un XSS (un script inyectado) los dos se pueden robar. La diferencia es **cuánto dura el daño**:

| | Memoria (solo un `signal`) | **`sessionStorage`** (elegido) | `localStorage` | Cookie `HttpOnly; Secure; SameSite` |
|---|---|---|---|---|
| ¿Lo lee JavaScript (XSS)? | Sí, mientras la página está abierta | Sí | Sí | **No** |
| ¿Sobrevive a F5? | No: login en cada recarga | **Sí** | Sí | Sí |
| ¿Se comparte entre pestañas? | No | **No**: cada pestaña nueva pide login | Sí | Sí |
| ¿Queda en el disco al cerrar el navegador? | No | **No** | **Sí**: el refreshToken de 8 h queda ahí | Según `Max-Age` |
| ¿Cambia el backend? | No | No | No | **Sí**: emitir la cookie, CORS con credenciales, cuidar CSRF |

La rama elige **`sessionStorage`** (claves `sales.accessToken` y `sales.refreshToken`): sobrevive a F5, no deja el refreshToken en una PC compartida y no exige cambios en el backend. El comentario sobre `ALMACEN` en `auth-service.ts` documenta este trade-off para quien venga después. La cookie HttpOnly es el reto 🥇.

**El estado de la sesión se deriva del token.** El `AuthService` guarda **un solo dato reactivo**: el accessToken. Todo lo demás se calcula:

```text
token (signal privado) ──► usuario = computed(decodificarJwt(token) → sub, nombre, email, realm_access.roles)
                                  ├─► roles       = computed(usuario()?.roles ?? [])
                                  └─► autenticado = computed(usuario() !== null)
```

Cuando el refresh trae un token nuevo, o cuando haces logout y el token pasa a `null`, el menú, la barra superior y los botones se actualizan solos, porque todos leen esos `computed`. Ojo: **`decodificarJwt` no verifica la firma** (solo el backend tiene la clave). El payload sirve para **mostrar** el nombre, decidir qué **ocultar** y saber cuándo vence (`exp`). Nunca sirve para "dar permisos": si alguien edita el token en `sessionStorage` y se pone `ADMIN`, verá más botones, y el backend le responderá **401 `Invalid signature`** en la primera petición.

**El interceptor y su orden.** Un `HttpInterceptorFn` recibe la petición y `next` (el resto de la cadena). El orden de `withInterceptors([...])` es el orden **de ida**; la respuesta vuelve en orden inverso:

```mermaid
flowchart LR
    P["Pantalla<br/>ProductoList"] --> T["traceIdInterceptor<br/>X-Trace-ID"]
    T --> A["authInterceptor<br/>Bearer, refresh, 401 y 403"]
    A --> E["errorInterceptor<br/>avisa 0 y 5xx"]
    E --> B[("sales-backend<br/>:8080")]
    B -.->|"respuesta"| E
    E -.-> A
    A -.->|"reintento con token nuevo: vuelve a pasar por error"| E
    A -.-> T
    T -.-> P
```

- **`traceId` primero**: el reintento después de un refresh sale con el **mismo** `X-Trace-ID`. Es una sola operación para el usuario, y en el log del backend la ves junta.
- **`auth` antes que `error`**: `auth` envuelve a `error`, así que `error` ve **cada** respuesta real del backend (también la del reintento) y sigue avisando solo `0` y `5xx`. Los 401 y 403 los decide `auth`.
- El propio `POST /auth/refresh` también recorre la cadena, pero `authInterceptor` lo deja pasar **sin Bearer** (`SIN_TOKEN`). En la semana 10 viste por qué: un Bearer vencido en `/auth/refresh` daba 401 antes de que el backend agregara su `BearerTokenResolver`.

**Renovar: antes, una sola vez y para todos.** El accessToken dura 15 min (`expiresIn: 900`) y el refreshToken, 8 h. El interceptor combina tres ideas:

1. **Renovación preventiva.** Antes de enviar, mira el claim `exp`. Si faltan **menos de 10 s** (`MARGEN_VENCIMIENTO_SEGUNDOS`), renueva primero. Así se ahorra un 401 y una petición desperdiciada.
2. **401 → refresh → un solo reintento.** Si igual llega un 401 (reloj desfasado, firma dañada, token revocado), renueva **una vez** y reintenta. Si el reintento también da 401, o si el refresh falla, **se acabó la sesión**: aviso, `logout(router.url)` y `/login?returnUrl=<pantalla actual>`.
3. **Refresh compartido.** `refrescar()` guarda la petición en curso (`refrescoEnCurso`) con `shareReplay(1)`. La segunda y la tercera llamada reciben **el mismo** observable, así que tres 401 simultáneos producen **un** `POST /auth/refresh` y tres reintentos. `finalize` lo limpia al terminar, para que la próxima renovación sea una petición nueva.

> [!TIP]
> El cliente considera vencido el token a los **`exp − 10 s`**, pero el backend lo sigue aceptando hasta **`exp + 60 s`** (la tolerancia de relojes de `JwtTimestampValidator`, semana 10). Por eso, en condiciones normales, **nunca verás un 401 por vencimiento**: el interceptor renueva mucho antes. Para ver el camino del 401 en el Bloque H vas a "dañar" la firma del token a mano.

**Guards: qué pantalla puede abrir quién.** Un guard es una función que el router ejecuta antes de activar una ruta. Devuelve `true` (pasa) o un **`UrlTree`** (redirige). Esta semana hay dos, y los dos van en la ruta del layout, de la que cuelgan todas las páginas:

| Guard | Dónde | Pregunta | Si falla |
|---|---|---|---|
| `authGuard` | `canActivate` del layout | ¿Hay sesión? (`auth.autenticado()`) | `/login?returnUrl=<url pedida>` |
| `rolGuard` | `canActivateChild` del layout | ¿Tiene alguno de los `data.roles` de la página hija? | `/sin-permiso` |

Las rutas declaran sus roles con **datos**, no con código: `data: { roles: SOLO_ADMIN }` en crear/editar categorías y productos, y `data: { roles: SUPERVISOR_O_ADMIN }` en `/ventas/reporte`. Una ruta sin `data.roles` admite a cualquiera con sesión (por ejemplo `/ventas/nueva`: los tres roles venden). Las mismas constantes (`SOLO_ADMIN`, `SUPERVISOR_O_ADMIN`) se usan en el menú y en los botones, así que las tres cosas no se contradicen.

**`returnUrl` sin open redirect.** El login vuelve a la pantalla que pediste (`?returnUrl=%2Fventas%2Freporte`). Pero un `returnUrl` es un dato que **cualquiera** puede poner en un enlace: `…/login?returnUrl=https://sitio-falso.com` sería un trampolín perfecto para un phishing ("inicia sesión en el sistema real y te llevo al falso"). `destinoSeguro()` solo acepta rutas internas: que empiecen con `/` y **no** con `//` (que el navegador interpreta como "otro dominio"). Cualquier otra cosa termina en `/inicio`. Además, el `returnUrl` **vuelve a pasar por los guards**: si un vendedor llega con `returnUrl=/ventas/reporte`, después del login termina en `/sin-permiso`.

**Mostrar u ocultar según el rol.** Dos estilos; los dos leen `auth.tieneRol(...)`, que lee un `signal` y por eso se actualiza solo:

| | Directiva `*siTieneRol` | `@if` + `computed` |
|---|---|---|
| Uso | `<a *siTieneRol="'ADMIN'">…</a>` | `@if (venta.estado === 'REGISTRADA' && puedeAnular()) {…}` |
| Ventaja | Una sola línea, reutilizable, sin código en el componente | Combina el rol con otras condiciones del componente |
| En la rama | Nueva categoría, Nuevo producto, Reporte y Anular de la lista | Anular del detalle, columna `acciones` del catálogo, menú |

**Lo que construyes hoy:**

```mermaid
classDiagram
    direction LR
    class AuthService {
        <<Injectable root>>
        -token: WritableSignal~string~
        -refreshToken: string
        -refrescoEnCurso: Observable~string~
        +accessToken: Signal~string~
        +usuario: Signal~UsuarioSesion~
        +roles: Signal~Rol[]~
        +autenticado: Signal~boolean~
        +login(LoginRequest) Observable~UsuarioSesion~
        +refrescar() Observable~string~
        +puedeRefrescar() boolean
        +accessTokenVencido() boolean
        +tieneRol(roles) boolean
        +logout(returnUrl) void
        -guardar(TokenResponse) void
        -limpiar() void
        -restaurarSesion() void
    }
    class Jwt {
        <<jwt.ts>>
        +decodificarJwt(token) JwtPayload
        +tokenVencido(token, margenSegundos, ahoraMs) boolean
    }
    class authInterceptor {
        <<HttpInterceptorFn>>
        -necesitaToken(req) boolean
        -enviar(token)
        -renovarYEnviar()
        -manejarError(err)
    }
    class authGuard {
        <<CanActivateFn>>
    }
    class rolGuard {
        <<CanActivateFn y CanActivateChildFn>>
    }
    class SiTieneRol {
        <<Directive>>
        +siTieneRol: InputSignal~Rol[]~
        -visible: boolean
    }
    class Login {
        <<Component>>
        +returnUrl: InputSignal~string~
        #form: FormGroup
        #cargando: Signal~boolean~
        #error: Signal~string~
        #verPassword: Signal~boolean~
        +ingresar() void
    }
    class SinPermiso {
        <<Component>>
    }
    class Layout {
        <<Component>>
        #opcionesVisibles: Signal~OpcionMenu[]~
        #rolesTexto: Signal~string~
        #salir() void
    }
    class NotificacionService {
        <<Injectable root>>
        +error(mensaje) void
    }
    class LoginRequest {
        <<interface>>
        username: string
        password: string
    }
    class TokenResponse {
        <<interface>>
        accessToken: string
        tokenType: Bearer
        expiresIn: number
        refreshToken: string
        usuario: UsuarioResponse
    }
    class UsuarioResponse {
        <<interface>>
        id: number
        username: string
        email: string
        nombre: string
        activo: boolean
        roles: Rol[]
    }
    class UsuarioSesion {
        <<interface>>
        username: string
        nombre: string
        email: string
        roles: Rol[]
    }
    class JwtPayload {
        <<interface>>
        sub: string
        exp: number
        iat: number
        tipo: access o refresh
        nombre: string
        email: string
        realm_access: roles
    }
    class Rol {
        <<type>>
        ADMIN
        SUPERVISOR
        VENDEDOR
    }

    AuthService ..> Jwt : decodifica claims
    AuthService ..> LoginRequest
    AuthService ..> TokenResponse : guardar()
    AuthService "1" --> "0..1" UsuarioSesion : usuario (computed)
    TokenResponse "1" *-- "1" UsuarioResponse : usuario
    Jwt ..> JwtPayload
    UsuarioSesion "1" --> "1..*" Rol : roles
    authInterceptor --> AuthService : accessToken, refrescar, logout
    authInterceptor --> NotificacionService : 401 y 403
    authGuard --> AuthService : autenticado()
    rolGuard --> AuthService : tieneRol(data.roles)
    rolGuard ..> SinPermiso : UrlTree /sin-permiso
    authGuard ..> Login : UrlTree /login?returnUrl
    SiTieneRol --> AuthService : tieneRol()
    Login --> AuthService : login()
    Layout --> AuthService : usuario, roles, logout
```

**Flujo 1: token vencido, varias peticiones a la vez, un solo refresh.** Es lo que pasa cuando abres **Productos** y la pantalla pide `categorias`, `stock-bajo` y `productos` al mismo tiempo. El diagrama muestra el camino del 401 (en la práctica, la renovación preventiva lo evita casi siempre, pero el mecanismo de "un solo refresh" es el mismo):

```mermaid
sequenceDiagram
    autonumber
    participant P as ProductoList
    participant AI as authInterceptor
    participant AS as AuthService
    participant EI as errorInterceptor
    participant B as sales-backend 8080
    P->>AI: GET categorias, stock-bajo y productos (3 a la vez)
    Note over AI: necesitaToken = true (empieza con apiBaseUrl y no es /auth/login ni /auth/refresh)
    AI->>EI: 3 peticiones con Authorization Bearer (token viejo)
    EI->>B: GET /api/v1/... Bearer ...GfbW1TAAAA
    B-->>AI: 401 x3 "Token inválido o vencido"
    Note over AI: manejarError: 401, renovado = false, puedeRefrescar() = true
    AI->>AS: refrescar() x3
    Note over AS: la 1.a crea refrescoEnCurso con shareReplay(1), la 2.a y la 3.a reciben el MISMO observable
    AS->>B: POST /api/v1/auth/refresh {refreshToken} SIN Authorization (una sola vez)
    alt refresh 200
        B-->>AS: 200 TokenResponse (accessToken nuevo)
        AS->>AS: guardar(): token.set(...) y sessionStorage
        AS-->>AI: accessToken nuevo (a los 3)
        AI->>EI: 3 reintentos con Bearer nuevo y el mismo X-Trace-ID
        EI->>B: GET /api/v1/... Bearer ...P34oJWFbbw
        B-->>P: 200 x3 (la tabla se llena)
    else refresh 401 (refreshToken vencido o dañado)
        B-->>AS: 401 "refreshToken inválido o vencido"
        AS-->>AI: error (finalize limpia refrescoEnCurso)
        Note over AI: catchError(manejarError) del reintento: renovado = true
        AI->>P: snackbar "Tu sesión expiró. Vuelve a iniciar sesión."
        AI->>AS: logout(router.url)
        AS-->>P: limpiar() y /login?returnUrl=%2Fcatalogo%2Fproductos
    end
```

**Flujo 2: navegar a una pantalla protegida.** El vendedor escribe `/ventas/reporte` en la barra del navegador, sin sesión:

```mermaid
sequenceDiagram
    autonumber
    actor U as Vendedor
    participant R as Router
    participant AG as authGuard
    participant RG as rolGuard
    participant AS as AuthService
    participant L as Login
    participant B as sales-backend 8080
    U->>R: abre /ventas/reporte
    R->>AG: canActivate de la ruta del layout
    AG->>AS: autenticado()
    AS-->>AG: false (no hay token)
    AG-->>R: UrlTree /login?returnUrl=%2Fventas%2Freporte
    R->>L: muestra el login (ninguna petición al backend)
    U->>L: vendedor / vende123
    L->>AS: login(credenciales)
    AS->>B: POST /api/v1/auth/login (sin Authorization)
    alt credenciales incorrectas
        B-->>L: 401 "Usuario o contraseña incorrectos"
        L-->>U: alerta roja, no navega
    else 200 TokenResponse
        B-->>AS: tokens
        AS->>AS: guardar(), usuario y roles se recalculan
        L->>R: navigateByUrl(destinoSeguro("/ventas/reporte"))
        R->>AG: canActivate otra vez
        AG-->>R: true
        R->>RG: canActivateChild con data.roles = SUPERVISOR, ADMIN
        RG->>AS: tieneRol("SUPERVISOR", "ADMIN")
        alt rol VENDEDOR
            RG-->>R: UrlTree /sin-permiso
            R-->>U: "No tienes permiso"
        else SUPERVISOR o ADMIN
            RG-->>R: true
            R-->>U: carga VentaReporte (lazy) y pide el reporte con Bearer
        end
    end
```

<!-- gen:enlaces -->
> [!TIP]
> **Explicación interactiva de la semana 11:** [ábrela en GitHub Pages](https://upeu271.github.io/271-LP2-corp-sales/interactivo/semana-11/)
> o, si clonaste el repositorio, con doble clic en [`docs/interactivo/semana-11/index.html`](../../interactivo/semana-11/index.html).
<!-- /gen:enlaces -->

## 🛠️ Práctica guiada

> [!IMPORTANT]
> Requisitos: lo mismo que la semana 10 (**Java 21**, **Node.js 22**, Chrome y Oracle **healthy** con `db/01..06`, incluidos `05_seguridad.sql` y `06_ventas_vendedor.sql`). Trabaja con dos terminales: `cd sales-backend && ./mvnw spring-boot:run` (<http://localhost:8080>) y `cd sales-frontend && npx ng serve` (<http://localhost:4200>). En los fragmentos se omiten los `import` que no aportan nada nuevo.

Usuarios de prueba (los crea `db/05_seguridad.sql` de la semana 10):

| Usuario | Contraseña | Roles (en el token) | Qué debe ver en la SPA |
|---|---|---|---|
| `vendedor` | `vende123` | VENDEDOR | Registrar y consultar ventas. Catálogo solo lectura. Sin Reporte ni Anular |
| `supervisor` | `super123` | SUPERVISOR, VENDEDOR | Además, anular ventas y ver el reporte |
| `admin` | `admin123` | ADMIN, SUPERVISOR, VENDEDOR | Todo, incluido crear, editar y eliminar en el catálogo |

Lo nuevo vive en `core/` (lo transversal) y en dos páginas:

```text
sales-frontend/src/app/
├── core/
│   ├── auth/{auth.model.ts, jwt.ts, auth-service.ts, si-tiene-rol.ts, testing/auth-falso.ts}
│   ├── guards/{auth-guard.ts, rol-guard.ts}
│   └── interceptors/auth-interceptor.ts          (junto a trace-id y error de semanas anteriores)
└── features/
    ├── login/{login.ts, login.html, login.css}
    └── sin-permiso/sin-permiso.ts
```

### Bloque A · Los modelos y la lectura del token

- [ ] **A1.** `core/auth/auth.model.ts`. Los tipos copian los DTO del backend (`TokenResponse`, `UsuarioResponse`), y las constantes de roles copian las reglas de `SecurityConfig`:

  ```ts
  /** Roles que emite el backend (tabla ROLES, claim realm_access.roles del accessToken). */
  export type Rol = 'ADMIN' | 'SUPERVISOR' | 'VENDEDOR';

  /** Combinaciones que se repiten en rutas, menú y botones (mismas reglas que SecurityConfig). */
  export const SOLO_ADMIN: readonly Rol[] = ['ADMIN'];
  export const SUPERVISOR_O_ADMIN: readonly Rol[] = ['SUPERVISOR', 'ADMIN'];

  /** Cuerpo de POST /api/v1/auth/login. `username` acepta también el correo. */
  export interface LoginRequest {
    username: string;
    password: string;
  }

  /** Usuario tal como lo devuelve el backend (UsuarioResponse). */
  export interface UsuarioResponse {
    id: number;
    username: string;
    email: string;
    nombre: string;
    activo: boolean;
    roles: Rol[];
  }

  /** Respuesta de /auth/login y /auth/refresh (TokenResponse). */
  export interface TokenResponse {
    accessToken: string;
    tokenType: 'Bearer';
    /** Vida del accessToken en segundos (900 = 15 min). */
    expiresIn: number;
    refreshToken: string;
    usuario: UsuarioResponse;
  }

  /** Lo que la SPA necesita saber del usuario con sesión (sale de los claims del accessToken). */
  export interface UsuarioSesion {
    username: string;
    nombre: string;
    email: string;
    roles: Rol[];
  }
  ```

- [ ] **A2.** `core/auth/jwt.ts`. Dos funciones puras, fáciles de probar. Fíjate en el paso por `TextDecoder`: `atob` devuelve un byte por carácter, y sin decodificarlos como UTF-8 un nombre con tilde o ñ saldría roto:

  ```ts
  /** Claims que nos interesan del accessToken/refreshToken que firma el backend (JwtService). */
  export interface JwtPayload {
    sub: string;
    exp: number;
    iat?: number;
    tipo?: 'access' | 'refresh';
    nombre?: string;
    email?: string;
    realm_access?: { roles: Rol[] };
  }

  /**
   * Lee el payload (la parte del medio) de un JWT. NO verifica la firma: eso solo lo puede hacer el
   * backend con su clave. En el navegador el payload sirve para MOSTRAR datos (nombre, roles) y para
   * saber cuándo vence el token; nunca para decidir permisos de verdad.
   */
  export function decodificarJwt(token: string): JwtPayload | null {
    const partes = token.split('.');
    if (partes.length !== 3) {
      return null;
    }
    try {
      // base64url -> base64 (y relleno '=') -> bytes -> texto UTF-8 (para tildes y ñ).
      const base64 = partes[1].replace(/-/g, '+').replace(/_/g, '/');
      const relleno = base64.padEnd(base64.length + ((4 - (base64.length % 4)) % 4), '=');
      const bytes = Uint8Array.from(atob(relleno), (c) => c.charCodeAt(0));
      const payload = JSON.parse(new TextDecoder().decode(bytes)) as JwtPayload;
      return typeof payload.exp === 'number' && typeof payload.sub === 'string' ? payload : null;
    } catch {
      return null;
    }
  }

  /**
   * ¿El token ya venció (o vence en menos de `margenSegundos`)? `exp` viene en SEGUNDOS desde 1970;
   * Date.now() en milisegundos. El margen evita mandar un token que vencerá mientras viaja.
   */
  export function tokenVencido(
    token: string | null,
    margenSegundos = 0,
    ahoraMs = Date.now(),
  ): boolean {
    const payload = token ? decodificarJwt(token) : null;
    return payload === null || payload.exp * 1000 - margenSegundos * 1000 <= ahoraMs;
  }
  ```

> [!TIP]
> **Punto de control A.** Con el backend arriba, obtén un token con `curl` (como en la semana 10) y pégalo en la consola de Chrome:
>
> ```js
> const t = 'eyJraWQiOi...';   // tu accessToken
> JSON.parse(atob(t.split('.')[1].replace(/-/g, '+').replace(/_/g, '/')))
> ```
>
> Debes ver `{sub: 'vendedor', tipo: 'access', realm_access: {roles: ['VENDEDOR']}, iss: 'sales-backend', exp: …, iat: …, nombre: 'Valeria Vendedora', email: 'vendedor@minimarket.pe'}`, con `exp - iat = 900`. Eso es lo que `decodificarJwt` le entrega al `AuthService`. (Si `atob` se queja del relleno, agrega `=` al final hasta que la longitud sea múltiplo de 4: es justo lo que hace `relleno` en `jwt.ts`.)

### Bloque B · `AuthService`: la sesión como signals

- [ ] **B1.** `core/auth/auth-service.ts`. Lee los comentarios: explican las decisiones de diseño.

  ```ts
  /**
   * Dónde se guardan los tokens para sobrevivir a una recarga (F5).
   *
   * sessionStorage (elegido) vs localStorage: los dos los puede leer cualquier JavaScript de la página,
   * así que ante un XSS ambos se pueden robar. La diferencia es CUÁNTO dura el daño:
   * - sessionStorage es por pestaña y se borra al cerrarla: el refreshToken no queda en el disco
   *   días después, y otra persona que use la PC no hereda la sesión. A cambio, cada pestaña nueva
   *   pide login otra vez.
   * - localStorage comparte la sesión entre pestañas y sobrevive al cierre del navegador (cómodo, pero el
   *   refreshToken de 8 h queda guardado mucho más tiempo).
   * Lo más seguro sería una cookie HttpOnly + Secure + SameSite para el refreshToken (JavaScript no la
   * puede leer), pero eso exige cambios en el backend (CSRF, cookie en /auth/refresh).
   */
  const ALMACEN: Storage = sessionStorage;
  const CLAVE_ACCESS = 'sales.accessToken';
  const CLAVE_REFRESH = 'sales.refreshToken';

  /** Margen para considerar vencido el accessToken antes de su exp real (renovación anticipada). */
  export const MARGEN_VENCIMIENTO_SEGUNDOS = 10;

  /**
   * Estado de la sesión con signals. El usuario y sus roles NO se guardan aparte: se calculan
   * (computed) a partir de los claims del accessToken, así siempre coinciden con el token vigente.
   */
  @Injectable({ providedIn: 'root' })
  export class AuthService {
    private readonly http = inject(HttpClient);
    private readonly api = inject(ApiService);
    private readonly router = inject(Router);

    private readonly token = signal<string | null>(null);
    private refreshToken: string | null = null;
    /** Renovación en curso: si llegan varios 401 a la vez, todos esperan ESTA misma petición. */
    private refrescoEnCurso: Observable<string> | null = null;

    readonly accessToken = this.token.asReadonly();

    readonly usuario = computed<UsuarioSesion | null>(() => {
      const token = this.token();
      const claims = token ? decodificarJwt(token) : null;
      if (!claims) {
        return null;
      }
      return {
        username: claims.sub,
        nombre: claims.nombre ?? claims.sub,
        email: claims.email ?? '',
        roles: claims.realm_access?.roles ?? [],
      };
    });

    readonly roles = computed<Rol[]>(() => this.usuario()?.roles ?? []);

    /** Hay sesión mientras tengamos tokens; si el access venció, el interceptor lo renueva. */
    readonly autenticado = computed(() => this.usuario() !== null);

    constructor() {
      this.restaurarSesion();
    }

    login(credenciales: LoginRequest): Observable<UsuarioSesion> {
      return this.http.post<TokenResponse>(this.api.url('/api/v1/auth/login'), credenciales).pipe(
        tap((respuesta) => this.guardar(respuesta)),
        map(() => this.usuario()!),
      );
    }

    /**
     * Pide un accessToken nuevo con el refreshToken. Si ya hay una renovación en vuelo, devuelve la
     * MISMA (shareReplay): 5 peticiones con 401 al mismo tiempo provocan un solo POST /auth/refresh.
     */
    refrescar(): Observable<string> {
      if (!this.refreshToken) {
        return throwError(() => new Error('No hay refreshToken: inicia sesión.'));
      }
      this.refrescoEnCurso ??= this.http
        .post<TokenResponse>(this.api.url('/api/v1/auth/refresh'), {
          refreshToken: this.refreshToken,
        })
        .pipe(
          tap((respuesta) => this.guardar(respuesta)),
          map((respuesta) => respuesta.accessToken),
          finalize(() => (this.refrescoEnCurso = null)),
          shareReplay(1),
        );
      return this.refrescoEnCurso;
    }

    /** ¿Se puede intentar renovar? (hay refreshToken y no ha vencido). */
    puedeRefrescar(): boolean {
      return !tokenVencido(this.refreshToken);
    }

    /** ¿El accessToken actual venció (o está por vencer)? Lee el claim exp. */
    accessTokenVencido(): boolean {
      return tokenVencido(this.token(), MARGEN_VENCIMIENTO_SEGUNDOS);
    }

    /** true si el usuario tiene AL MENOS UNO de los roles indicados. Lee un signal: sirve en computed(). */
    tieneRol(...roles: readonly Rol[]): boolean {
      const mios = this.roles();
      return roles.some((rol) => mios.includes(rol));
    }

    /**
     * Cierra la sesión EN ESTE NAVEGADOR y va a /login. Con JWT sin estado el backend no "olvida" el
     * token: sigue siendo válido hasta su exp. Por eso el accessToken dura poco (15 min).
     */
    logout(returnUrl?: string): void {
      this.limpiar();
      const queryParams =
        returnUrl && returnUrl !== '/' && !returnUrl.startsWith('/login') ? { returnUrl } : {};
      void this.router.navigate(['/login'], { queryParams });
    }

    private guardar(respuesta: TokenResponse): void {
      this.refreshToken = respuesta.refreshToken;
      this.token.set(respuesta.accessToken);
      ALMACEN.setItem(CLAVE_ACCESS, respuesta.accessToken);
      ALMACEN.setItem(CLAVE_REFRESH, respuesta.refreshToken);
    }

    private limpiar(): void {
      this.refreshToken = null;
      this.refrescoEnCurso = null;
      this.token.set(null);
      ALMACEN.removeItem(CLAVE_ACCESS);
      ALMACEN.removeItem(CLAVE_REFRESH);
    }

    /**
     * Al recargar la página: si el refreshToken sigue vigente, se recupera la sesión (aunque el access
     * ya haya vencido: la primera petición lo renovará). Si no, se borra todo.
     */
    private restaurarSesion(): void {
      const access = ALMACEN.getItem(CLAVE_ACCESS);
      const refresh = ALMACEN.getItem(CLAVE_REFRESH);
      if (access && refresh && !tokenVencido(refresh) && decodificarJwt(access)) {
        this.refreshToken = refresh;
        this.token.set(access);
      } else {
        this.limpiar();
      }
    }
  }
  ```

  Tres detalles que conviene notar:

  - **`asReadonly()`**: afuera nadie puede hacer `auth.accessToken.set(...)`. El único que escribe es el propio servicio (`guardar` y `limpiar`).
  - **El orden de `finalize` y `shareReplay(1)`**: `finalize` va **antes** de `shareReplay`, así que corre **una vez**, cuando la petición compartida termina (bien o mal), y deja `refrescoEnCurso = null` para la próxima renovación.
  - **El refreshToken no es un signal**: nada en la pantalla depende de él. Solo se usa para pedir tokens nuevos.

> [!NOTE]
> **Logout con JWT sin estado.** "Salir" borra los tokens **de este navegador**, nada más. El backend no tiene `/auth/logout` ni lista de revocados (eso fue el reto 🥇 de la semana 10), así que un accessToken copiado antes del logout **sigue sirviendo hasta su `exp`**. Por eso dura 15 minutos y no 8 horas.

> [!TIP]
> **Punto de control B.** `auth-service.spec.ts` de la rama trae 7 pruebas: arranca sin sesión; `login` hace `POST /auth/login`, guarda los tokens y expone usuario y roles (de los claims); restaura la sesión al recargar; con el access vencido pero el refresh vigente, restaura y marca el access como vencido; **no** restaura si el refreshToken venció; `refrescar` comparte **una** petición entre llamadas simultáneas; y `logout` borra la sesión y navega a `/login` con `returnUrl`.

### Bloque C · `authInterceptor`: Bearer, refresh y reintento

- [ ] **C1.** `core/interceptors/auth-interceptor.ts`:

  ```ts
  /** Rutas que NO llevan Authorization: el login no tiene token aún y el refresh manda el suyo en el cuerpo. */
  const SIN_TOKEN = ['/api/v1/auth/login', '/api/v1/auth/refresh'];

  export const MENSAJE_SIN_PERMISO = 'No tienes permiso para realizar esta operación.';
  export const MENSAJE_SESION_EXPIRADA = 'Tu sesión expiró. Vuelve a iniciar sesión.';

  function necesitaToken(req: HttpRequest<unknown>): boolean {
    // Solo a NUESTRO backend: el token no debe viajar a otros dominios (CDN, APIs de terceros).
    if (!req.url.startsWith(environment.apiBaseUrl)) {
      return false;
    }
    const ruta = req.url.slice(environment.apiBaseUrl.length).split('?')[0];
    return !SIN_TOKEN.includes(ruta);
  }

  /**
   * 1. Agrega `Authorization: Bearer <accessToken>`.
   * 2. Si el accessToken ya venció (claim exp), lo renueva ANTES de enviar (ahorra un 401).
   * 3. Si igual llega un 401, renueva UNA vez y reintenta; si la renovación falla, cierra la sesión y
   *    manda a /login?returnUrl=<pantalla actual>.
   * 4. 403 = con sesión pero sin el rol: avisa "No tienes permiso…" (la pantalla recibe el error igual).
   */
  export const authInterceptor: HttpInterceptorFn = (req, next) => {
    if (!necesitaToken(req)) {
      return next(req);
    }
    const auth = inject(AuthService);
    const router = inject(Router);
    const notificacion = inject(NotificacionService);
    let renovado = false;

    const enviar = (token: string | null) =>
      next(token ? req.clone({ setHeaders: { Authorization: `Bearer ${token}` } }) : req);

    const renovarYEnviar = (): Observable<HttpEvent<unknown>> => {
      renovado = true;
      return auth.refrescar().pipe(switchMap((nuevo) => enviar(nuevo)));
    };

    const primerIntento =
      auth.accessToken() && auth.accessTokenVencido() && auth.puedeRefrescar()
        ? renovarYEnviar()
        : enviar(auth.accessToken());

    // Una sola función para los errores del primer intento, del refresh y del reintento. (Ojo: catchError
    // NO atrapa los errores del observable que él mismo devuelve; por eso el reintento se encadena con
    // su propio catchError(manejarError).)
    const manejarError = (err: unknown): Observable<HttpEvent<unknown>> => {
      if (err instanceof HttpErrorResponse && err.status === 401) {
        if (!renovado && auth.puedeRefrescar()) {
          return renovarYEnviar().pipe(catchError(manejarError)); // un solo reintento
        }
        // Sin refreshToken, refreshToken rechazado o el reintento también dio 401: fin de la sesión.
        if (auth.autenticado()) {
          notificacion.error(MENSAJE_SESION_EXPIRADA);
        }
        auth.logout(router.url);
      } else if (err instanceof HttpErrorResponse && err.status === 403) {
        notificacion.error(MENSAJE_SIN_PERMISO);
      }
      return throwError(() => err);
    };

    return primerIntento.pipe(catchError(manejarError));
  };
  ```

  Recórrelo con estas situaciones:

  | Situación | Qué hace el código |
  |---|---|
  | Petición a otro dominio (un CDN, una API de terceros) | `necesitaToken` = `false` → `next(req)` sin tocar nada |
  | `POST /api/v1/auth/login` o `/auth/refresh` | Igual: sin Bearer. El login no tiene token y el refresh manda el suyo en el cuerpo |
  | Token vigente | `enviar(token)` con `req.clone({ setHeaders })`. Las peticiones son **inmutables**: siempre se clona |
  | Faltan menos de 10 s para `exp` | `primerIntento = renovarYEnviar()`: refresh **antes** de enviar |
  | 401 y todavía no se renovó | `renovarYEnviar().pipe(catchError(manejarError))`: **un** reintento |
  | 401 después de renovar (o el refresh dio 401) | `renovado === true` → aviso (solo si todavía había sesión), `logout(router.url)` y se re-lanza el error |
  | 403 | Aviso *"No tienes permiso…"*, **sin** logout (volver a iniciar sesión no arregla nada), y se re-lanza el error para que la pantalla muestre el mensaje del backend |

  `if (auth.autenticado())` evita repetir el aviso cuando varias peticiones fallan juntas: la primera hace logout y avisa; las demás ya ven `autenticado() === false` (sí repiten el `navigate` a `/login`, lo que es inofensivo).

- [ ] **C2.** Registra el interceptor **en medio** de los dos que ya tenías (`app.config.ts`):

  ```ts
  provideRouter(routes, withComponentInputBinding()),
  // Orden de ida (petición): traceId -> auth -> error -> backend; la respuesta vuelve al revés.
  // - traceId primero: el reintento tras un refresh sale con el MISMO X-Trace-ID (una operación).
  // - auth antes que error: auth envuelve a error, así que error ve CADA respuesta real del backend
  //   (también la del reintento) y sigue avisando solo 0/5xx; los 401/403 los decide auth.
  provideHttpClient(withInterceptors([traceIdInterceptor, authInterceptor, errorInterceptor])),
  ```

  `withComponentInputBinding()` ya estaba (para el `:id` de las rutas). Hoy, además, le entrega el `?returnUrl=` al login como `input()`.

> [!TIP]
> **Punto de control C.** Todavía no hay login, pero ya puedes probar el interceptor (la rama trae `auth-interceptor.spec.ts` con 8 pruebas). La más importante es la del refresh compartido: `expectOne` **falla si hubo más de un refresh**.
>
> ```ts
> it('tres 401 simultáneos provocan UN solo refresh y tres reintentos', async () => {
>   await iniciar();
>   http.get(`${PRODUCTOS}?a`).subscribe();
>   http.get(`${PRODUCTOS}?b`).subscribe();
>   http.get(`${PRODUCTOS}?c`).subscribe();
>   for (const q of ['a', 'b', 'c']) httpMock.expectOne(`${PRODUCTOS}?${q}`).flush({}, noAutorizado);
>   httpMock.expectOne(REFRESH).flush(tokens(NUEVO)); // expectOne: falla si hubo más de uno
>   for (const q of ['a', 'b', 'c']) {
>     expect(httpMock.expectOne(`${PRODUCTOS}?${q}`).request.headers.get('Authorization')).toBe(`Bearer ${NUEVO}`);
>   }
> });
> ```
>
> Las otras siete: agrega Bearer a la API; **no** lo agrega en login, refresh ni a otro dominio; 401 → refresh → reintento; refresh fallido → logout, aviso y `/login?returnUrl=/ventas/7`; **un solo** reintento; renovación anticipada por `exp` (sin 401 de por medio); y 403 → aviso **sin** logout.

### Bloque D · Guards y rutas con `data.roles`

- [ ] **D1.** `core/guards/auth-guard.ts`:

  ```ts
  /**
   * Solo deja entrar con sesión. Si no hay, devuelve un UrlTree a /login?returnUrl=<a dónde iba>:
   * tras iniciar sesión, la pantalla de login vuelve ahí.
   */
  export const authGuard: CanActivateFn = (_route, state) => {
    const auth = inject(AuthService);
    if (auth.autenticado()) {
      return true;
    }
    return inject(Router).createUrlTree(['/login'], { queryParams: { returnUrl: state.url } });
  };
  ```

- [ ] **D2.** `core/guards/rol-guard.ts`. Un mismo guard sirve como `canActivate` y como `canActivateChild` (los dos reciben la ruta como primer argumento):

  ```ts
  /**
   * Lee `data: { roles: [...] }` de la ruta. Sin `roles` = cualquier usuario con sesión.
   * Se registra como canActivateChild en la ruta del layout: así revisa TODAS las páginas hijas sin
   * repetir el guard en cada una. OJO: esto solo oculta pantallas; quien protege los datos es el backend
   * (un usuario puede llamar a la API con curl saltándose Angular).
   */
  export const rolGuard: CanActivateFn & CanActivateChildFn = (route: ActivatedRouteSnapshot) => {
    const roles = route.data['roles'] as readonly Rol[] | undefined;
    if (!roles?.length || inject(AuthService).tieneRol(...roles)) {
      return true;
    }
    return inject(Router).createUrlTree(['/sin-permiso']);
  };
  ```

- [ ] **D3.** `app.routes.ts`: `/login` queda **fuera** del layout (pública), y el layout lleva los dos guards. Agrega `data.roles` a las rutas restringidas y la ruta `sin-permiso` (antes de `ventas/:id`):

  ```ts
  export const routes: Routes = [
    {
      path: 'login',
      title: 'Iniciar sesión · Sistema de Ventas',
      loadComponent: () => import('./features/login/login').then((m) => m.Login),
    },
    {
      path: '',
      loadComponent: () => import('./layout/layout').then((m) => m.Layout),
      canActivate: [authGuard],
      canActivateChild: [rolGuard],
      children: [
        { path: '', pathMatch: 'full', redirectTo: 'inicio' },
        // ... inicio, catalogo/categorias, catalogo/productos y ventas sin cambios (sin data.roles)
        {
          path: 'catalogo/categorias/nueva',
          data: { roles: SOLO_ADMIN },
          title: 'Nueva categoría · Sistema de Ventas',
          loadComponent: () =>
            import('./features/catalogo/categoria/categoria-form').then((m) => m.CategoriaForm),
        },
        // ... lo mismo (data: { roles: SOLO_ADMIN }) en catalogo/categorias/:id/editar,
        //     catalogo/productos/nuevo y catalogo/productos/:id/editar
        {
          path: 'ventas/reporte',
          data: { roles: SUPERVISOR_O_ADMIN },
          title: 'Reporte de ventas · Sistema de Ventas',
          loadComponent: () => import('./features/ventas/venta-reporte').then((m) => m.VentaReporte),
        },
        {
          path: 'sin-permiso',
          title: 'Sin permiso · Sistema de Ventas',
          loadComponent: () => import('./features/sin-permiso/sin-permiso').then((m) => m.SinPermiso),
        },
        {
          path: 'ventas/:id',
          title: 'Detalle de venta · Sistema de Ventas',
          loadComponent: () => import('./features/ventas/venta-detalle').then((m) => m.VentaDetalle),
        },
      ],
    },
    { path: '**', redirectTo: '' },
  ];
  ```

  Compara con la tabla de `SecurityConfig` de la semana 10: crear y editar en el catálogo es **ADMIN**, y el reporte es **SUPERVISOR o ADMIN** en los dos lados. `/ventas/nueva` no lleva roles porque `POST /api/v1/ventas` admite a los tres.

> [!NOTE]
> **¿Por qué `canActivateChild` y no un `rolGuard('ADMIN')` en cada ruta?** Es la otra forma común (una *fábrica* de guards). Aquí los roles quedan como **datos** de la ruta y el guard se registra **una sola vez**: si mañana agregas una pantalla restringida, basta con ponerle `data: { roles }`. Con la fábrica, olvidarte del guard en una ruta nueva la deja abierta.

> [!TIP]
> **Punto de control D.** `guards.spec.ts` monta el mismo esquema de rutas con páginas vacías y prueba 5 casos: sin sesión → `/login?returnUrl=%2Fventas%2Freporte%3Fdesde%3D2026-12-01` (fíjate en que **conserva el query string**); con sesión y sin `data.roles` → pasa; VENDEDOR en `/ventas/reporte` → `/sin-permiso`; SUPERVISOR entra al reporte pero no a `/catalogo/productos/nuevo`; ADMIN entra a todo.

### Bloque E · La pantalla de login y `/sin-permiso`

- [ ] **E1.** `features/login/login.ts`:

  ```ts
  /** Solo se aceptan rutas internas ("/ventas"), nunca "https://otro-sitio" ni "//otro-sitio". */
  export function destinoSeguro(returnUrl: string | undefined): string {
    return returnUrl?.startsWith('/') && !returnUrl.startsWith('//') ? returnUrl : '/inicio';
  }

  @Component({
    selector: 'app-login',
    imports: [ReactiveFormsModule, MatCardModule, MatFormFieldModule, MatInputModule,
              MatButtonModule, MatIconModule, MatProgressBarModule],
    templateUrl: './login.html',
    styleUrl: './login.css',
  })
  export class Login {
    private readonly auth = inject(AuthService);
    private readonly router = inject(Router);

    /** ?returnUrl=/ventas/reporte (withComponentInputBinding lo pasa como input). */
    readonly returnUrl = input<string>();

    protected readonly form = inject(NonNullableFormBuilder).group({
      username: ['', Validators.required],
      password: ['', Validators.required],
    });
    protected readonly cargando = signal(false);
    protected readonly error = signal<string | null>(null);
    protected readonly verPassword = signal(false);

    ingresar(): void {
      if (this.form.invalid) {
        this.form.markAllAsTouched();
        return;
      }
      this.cargando.set(true);
      this.error.set(null);
      this.auth.login(this.form.getRawValue()).subscribe({
        next: () => {
          this.cargando.set(false);
          void this.router.navigateByUrl(destinoSeguro(this.returnUrl()));
        },
        error: (err: HttpErrorResponse) => {
          // 401 -> "Usuario o contraseña incorrectos" (mensaje del backend); 0 -> sin conexión.
          this.error.set(mensajeDeError(err, 'No se pudo iniciar sesión.'));
          this.cargando.set(false);
        },
      });
    }
  }
  ```

- [ ] **E2.** `features/login/login.html`. El formulario usa `autocomplete="username"` y `"current-password"` para que el gestor de contraseñas del navegador funcione, y el botón del ojo tiene un `aria-label` que cambia:

  ```html
  <main class="fondo">
    <mat-card appearance="outlined" class="tarjeta">
      <mat-card-header>
        <mat-icon mat-card-avatar class="logo">storefront</mat-icon>
        <mat-card-title>Sistema de Ventas</mat-card-title>
        <mat-card-subtitle>Inicia sesión para continuar</mat-card-subtitle>
      </mat-card-header>

      @if (cargando()) {
        <mat-progress-bar mode="indeterminate" />
      }

      <form [formGroup]="form" (ngSubmit)="ingresar()">
        <mat-card-content>
          @if (error(); as mensaje) {
            <p class="alerta-error" role="alert">{{ mensaje }}</p>
          }

          <mat-form-field appearance="outline">
            <mat-label>Usuario o correo</mat-label>
            <mat-icon matPrefix>person</mat-icon>
            <input matInput formControlName="username" autocomplete="username" />
            <mat-error>Ingresa tu usuario o correo</mat-error>
          </mat-form-field>

          <mat-form-field appearance="outline">
            <mat-label>Contraseña</mat-label>
            <mat-icon matPrefix>lock</mat-icon>
            <input
              matInput
              formControlName="password"
              [type]="verPassword() ? 'text' : 'password'"
              autocomplete="current-password"
            />
            <button
              matIconButton
              matSuffix
              type="button"
              [attr.aria-label]="verPassword() ? 'Ocultar contraseña' : 'Mostrar contraseña'"
              (click)="verPassword.set(!verPassword())"
            >
              <mat-icon>{{ verPassword() ? 'visibility_off' : 'visibility' }}</mat-icon>
            </button>
            <mat-error>Ingresa tu contraseña</mat-error>
          </mat-form-field>
        </mat-card-content>

        <mat-card-actions>
          <button matButton="filled" type="submit" class="ingresar" [disabled]="cargando()">
            {{ cargando() ? 'Ingresando…' : 'Ingresar' }}
          </button>
        </mat-card-actions>
      </form>
    </mat-card>
  </main>
  ```

  El CSS (`login.css`) centra la tarjeta (`display: grid; place-items: center`) con un ancho de `min(380px, 92vw)`. Cópialo de la rama.

- [ ] **E3.** `features/sin-permiso/sin-permiso.ts`, el destino del `rolGuard`:

  ```ts
  /** Destino del rolGuard cuando el usuario tiene sesión pero no el rol que pide la ruta. */
  @Component({
    selector: 'app-sin-permiso',
    imports: [RouterLink, MatButtonModule, MatIconModule],
    template: `
      <h1><mat-icon>lock</mat-icon> No tienes permiso</h1>
      <p>
        No tienes permiso para entrar a esa pantalla. Si crees que es un error, pide a un
        administrador que te asigne el rol correspondiente.
      </p>
      <a matButton="filled" routerLink="/inicio">Volver al inicio</a>
    `,
    styles: `h1 { display: flex; align-items: center; gap: 8px; }`,
  })
  export class SinPermiso {}
  ```

> [!TIP]
> **Punto de control E.** Con los dos servidores arriba:
>
> 1. Abre <http://localhost:4200/ventas/reporte>. La URL cambia a **`/login?returnUrl=%2Fventas%2Freporte`** y en Network **no hay ninguna petición** a `api/v1`: el `authGuard` cortó antes.
> 2. Pulsa **Ingresar** con los campos vacíos: *"Ingresa tu usuario o correo"* e *"Ingresa tu contraseña"*, sin petición al backend.
> 3. `vendedor` con una contraseña equivocada: `POST /api/v1/auth/login` **sin** `Authorization` → **401**, y la alerta muestra el mensaje del backend.
>
> ![Pantalla de login con la alerta roja "Usuario o contraseña incorrectos", el usuario "vendedor" escrito y la contraseña oculta](img/semana-11/02-login-401.png)
>
> 4. `vendedor` / `vende123`: como el `returnUrl` era `/ventas/reporte`, terminas en **`/sin-permiso`**. ¡Es correcto! El `returnUrl` también pasa por los guards. En **Application → Session storage → http://localhost:4200** verás `sales.accessToken` y `sales.refreshToken`.

### Bloque F · Menú, barra de usuario y botones por rol

- [ ] **F1.** `core/auth/si-tiene-rol.ts`, la directiva estructural:

  ```ts
  /**
   * Directiva ESTRUCTURAL: muestra el elemento solo si el usuario tiene alguno de los roles.
   *
   *   <button *siTieneRol="'ADMIN'">Eliminar</button>
   *   <a *siTieneRol="['SUPERVISOR', 'ADMIN']">Reporte</a>
   *
   * El `*` es azúcar: Angular envuelve el elemento en un <ng-template> y la directiva decide si crea
   * la vista (createEmbeddedView) o la quita (clear). Como lee el signal de roles dentro de un effect,
   * se actualiza sola al iniciar o cerrar sesión.
   */
  @Directive({ selector: '[siTieneRol]' })
  export class SiTieneRol {
    private readonly auth = inject(AuthService);
    private readonly plantilla = inject(TemplateRef<unknown>);
    private readonly contenedor = inject(ViewContainerRef);

    readonly siTieneRol = input.required<Rol | readonly Rol[]>();

    private visible = false;

    constructor() {
      effect(() => {
        const valor = this.siTieneRol();
        const roles: readonly Rol[] = typeof valor === 'string' ? [valor] : valor;
        const debeVerse = this.auth.tieneRol(...roles);
        if (debeVerse && !this.visible) {
          this.contenedor.createEmbeddedView(this.plantilla);
        } else if (!debeVerse && this.visible) {
          this.contenedor.clear();
        }
        this.visible = debeVerse;
      });
    }
  }
  ```

  El campo `visible` evita crear la vista dos veces si el `effect` se vuelve a ejecutar sin que cambie el resultado.

- [ ] **F2.** `layout/layout.ts`: el menú se filtra con un `computed`, y la barra muestra el nombre, los roles y el botón **Salir**:

  ```ts
  interface OpcionMenu {
    ruta: string;
    icono: string;
    texto: string;
    /** Si se indica, la opción solo se ve con alguno de estos roles (mismo criterio que la ruta). */
    roles?: readonly Rol[];
  }

  export class Layout {
    protected readonly auth = inject(AuthService);
    // ...
    private readonly opciones: OpcionMenu[] = [
      { ruta: '/inicio', icono: 'home', texto: 'Inicio' },
      { ruta: '/catalogo/categorias', icono: 'category', texto: 'Categorías' },
      { ruta: '/catalogo/productos', icono: 'inventory_2', texto: 'Productos' },
      { ruta: '/ventas', icono: 'point_of_sale', texto: 'Ventas' },
      { ruta: '/ventas/reporte', icono: 'bar_chart', texto: 'Reporte de ventas', roles: SUPERVISOR_O_ADMIN },
    ];

    /** Menú según el rol: computed lee auth.roles() y se recalcula solo al cambiar de usuario. */
    protected readonly opcionesVisibles = computed(() =>
      this.opciones.filter((opcion) => !opcion.roles || this.auth.tieneRol(...opcion.roles)),
    );

    /** "VENDEDOR" o "ADMIN · SUPERVISOR · VENDEDOR" bajo el nombre en la barra. */
    protected readonly rolesTexto = computed(() => this.auth.roles().join(' · '));

    protected salir(): void {
      this.auth.logout();
    }
    // rutaActiva ahora recorre opcionesVisibles() en lugar de opciones
  }
  ```

  En `layout.html`, después del título de la barra:

  ```html
  <span class="espaciador"></span>
  @if (auth.usuario(); as usuario) {
    <div class="usuario">
      <mat-icon>account_circle</mat-icon>
      <div class="usuario-texto">
        <span class="usuario-nombre">{{ usuario.nombre }}</span>
        <span class="usuario-roles">{{ rolesTexto() }}</span>
      </div>
    </div>
    <button matButton class="salir" (click)="salir()" matTooltip="Cerrar sesión">
      <mat-icon>logout</mat-icon>
      Salir
    </button>
  }
  ```

  Y el `@for` del menú recorre `opcionesVisibles()`. `Inicio` saluda con `Bienvenido, {{ auth.usuario()?.nombre }}` y su enlace **Reporte** lleva `*siTieneRol="supervisorOAdmin"`.

- [ ] **F3.** Los botones de cada pantalla (importa `SiTieneRol` en cada componente que la use):

  | Pantalla | Cambio | Quién lo ve |
  |---|---|---|
  | `categoria-list.html`, `producto-list.html` | `<a *siTieneRol="'ADMIN'" matButton="filled" routerLink="…">` en Nueva categoría / Nuevo producto | ADMIN |
  | `categoria-list.ts`, `producto-list.ts` | `columnas` pasa a ser un `computed`: la columna `acciones` (editar y eliminar) **solo existe** con `tieneRol('ADMIN')`. En el HTML: `columnas()` | ADMIN |
  | `venta-list.html` | `*siTieneRol="supervisorOAdmin"` en el botón **Reporte** y en el botón **Anular** de cada fila | SUPERVISOR, ADMIN |
  | `venta-detalle.ts/html` | `puedeAnular = computed(() => this.auth.tieneRol(...SUPERVISOR_O_ADMIN))` y `@if (venta.estado === 'REGISTRADA' && puedeAnular())` | SUPERVISOR, ADMIN |

  ```ts
  // producto-list.ts
  private readonly auth = inject(AuthService);
  /** La columna de acciones (editar/eliminar) solo existe para ADMIN, igual que en el backend. */
  protected readonly columnas = computed(() => {
    const base = ['id', 'nombre', 'categoria', 'precio', 'stock'];
    return this.auth.tieneRol('ADMIN') ? [...base, 'acciones'] : base;
  });
  ```

  ```html
  <!-- venta-list.html: dentro del @if (venta.estado === 'REGISTRADA') -->
  <button
    *siTieneRol="supervisorOAdmin"
    matIconButton
    matTooltip="Anular"
    aria-label="Anular"
    (click)="anular(venta)"
  >
    <mat-icon>block</mat-icon>
  </button>
  ```

  `supervisorOAdmin` es una propiedad del componente (`protected readonly supervisorOAdmin = SUPERVISOR_O_ADMIN;`), porque la plantilla no ve las constantes importadas.

> [!TIP]
> **Punto de control F.** Recorre la SPA con los tres usuarios (botón **Salir** entre uno y otro). Lo que se vio en la rama:
>
> | | vendedor | supervisor | admin |
> |---|---|---|---|
> | Barra | `Valeria Vendedora` / `VENDEDOR` | `Sergio Supervisor` / `SUPERVISOR · VENDEDOR` | `Ana Administradora` / `ADMIN · SUPERVISOR · VENDEDOR` |
> | Menú | Inicio, Categorías, Productos, Ventas | + Reporte de ventas | + Reporte de ventas |
> | `/ventas`: botones Anular / botón Reporte | 0 / no | 5 (las 5 REGISTRADAS) / sí | 5 / sí |
> | `/catalogo/productos`: "Nuevo producto" / botones eliminar | no / 0 | no / 0 | sí / 8 |
> | Escribe `/ventas/reporte` o `/catalogo/productos/nuevo` | `/sin-permiso` en ambos | reporte: entra; nuevo: `/sin-permiso` | entra a ambos |
>
> ![Lista de ventas como Valeria Vendedora: menú sin "Reporte de ventas", sin botón Reporte y solo el ícono del ojo en cada fila, sin el botón Anular](img/semana-11/04-vendedor-ventas.png)
>
> Además: **F5** en `/ventas` mantiene la sesión (`restaurarSesion` lee `sessionStorage`) y el `GET /api/v1/ventas` sale con el **mismo** token. **Salir** te lleva a `/login`, deja `sessionStorage` vacío y **no hace ninguna petición** al backend. Si después abres `/ventas`, terminas en `/login?returnUrl=%2Fventas`.

### Bloque G · Las pruebas: 12 en rojo y un `AuthService` falso

- [ ] **G1.** Corre las pruebas **antes** de escribir las nuevas:

  ```bash
  npx ng test --watch=false
  ```

  En la rama de referencia, al agregar la directiva y los `computed`, **12 pruebas que ya pasaban fallaron** (categoria-list 3, producto-list 2, venta-list 4, venta-detalle 1, layout 2) con:

  ```text
  TypeError: Cannot read properties of null (reading 'click')
  AssertionError: expected [ '/inicio', …(3) ] to deeply equal [ '/inicio', …(4) ]
  ```

  No es un error del código nuevo, sino de las pruebas: los componentes ahora inyectan el `AuthService` **real**, que en la prueba arranca **sin sesión** (`sessionStorage` vacío). Sin sesión no hay roles, así que el botón que la prueba quería pulsar **ya no existe** (`null.click()`) y al menú le falta "Reporte de ventas".

- [ ] **G2.** `core/auth/testing/auth-falso.ts`: un sustituto con solo el estado y `tieneRol`:

  ```ts
  export class AuthFalso {
    readonly usuario = signal<UsuarioSesion | null>(null);
    readonly roles = computed<Rol[]>(() => this.usuario()?.roles ?? []);
    readonly autenticado = computed(() => this.usuario() !== null);
    readonly accessToken = signal<string | null>(null);
    logoutLlamado = 0;

    tieneRol(...roles: readonly Rol[]): boolean {
      return roles.some((rol) => this.roles().includes(rol));
    }

    logout(): void {
      this.logoutLlamado++;
      this.usuario.set(null);
    }

    /** Inicia una "sesión" con esos roles (null = sin sesión). */
    comoUsuario(roles: Rol[] | null, nombre = 'Usuario de Prueba'): this {
      this.usuario.set(
        roles ? { username: 'prueba', nombre, email: 'prueba@minimarket.pe', roles } : null,
      );
      return this;
    }
  }

  export function proveerAuthFalso(
    roles: Rol[] | null = ['ADMIN', 'SUPERVISOR', 'VENDEDOR'],
  ): Provider {
    return { provide: AuthService, useValue: new AuthFalso().comoUsuario(roles) };
  }
  ```

  El mismo archivo trae `jwtDePrueba(claims, venceEnSegundos)`, que arma un JWT con firma falsa (`…firma-falsa`): le sirve al navegador, que no verifica firmas, y lo usan las pruebas del `AuthService` y del interceptor. Cópialo de la rama.

  > [!NOTE]
  > `AuthFalso` **no usa `vi.fn()`** a propósito: vive en un `.ts` normal (no `.spec.ts`) que `tsconfig.app.json` también compila, y ahí no existen los tipos de Vitest. Por eso cuenta los logout con un contador.

- [ ] **G3.** Agrega `proveerAuthFalso()` (los tres roles por defecto) a los `providers` de las 5 pruebas rotas, y una prueba nueva por pantalla que cambie de rol:

  ```ts
  it('como VENDEDOR no ve "Anular" ni el botón del reporte', async () => {
    (TestBed.inject(AuthService) as unknown as AuthFalso).comoUsuario(['VENDEDOR']);
    // ... crear el componente y comprobar que no hay botones Anular ni enlace al reporte
  });
  ```

  En `venta-list.spec.ts` hay otra que vale la pena: empieza como VENDEDOR, cambia a SUPERVISOR **sin recrear el componente** y comprueba que "Anular" **aparece**. Es la prueba de que la directiva reacciona al `signal`.

> [!TIP]
> **Punto de control G.**
>
> ```text
> Test Files  22 passed (22)
>      Tests  114 passed (114)
> ```
>
> Son las 78 de la semana 9 más 36 nuevas: `auth-service.spec` 7, `jwt.spec` 3, `guards.spec` 5, `auth-interceptor.spec` 8, `login.spec` 6, y siete más repartidas en `layout` (+2), `categoria-list` (+1), `producto-list` (+1), `venta-list` (+2) y `venta-detalle` (+1). `npx ng build` termina sin errores ni avisos (`main` de 503.73 kB, 123.63 kB transferidos).

### Bloque H · El token vence de verdad: míralo en Network

Con tokens de 15 minutos no vas a ver nada en clase. Arranca el backend con tokens de **1 minuto**:

```bash
cd sales-backend
./mvnw spring-boot:run -Dspring-boot.run.arguments="--sales.jwt.expiracion-minutos=1"
```

Abre DevTools → **Network**, filtra por `api/v1` y marca **Preserve log**.

- [ ] **H1. Renovación preventiva.** Inicia sesión como `vendedor`, entra a **Ventas**, espera **más de 50 s** (exp − 10 s) y pulsa **Productos**. La pantalla pide tres cosas a la vez. Esto es lo que pasó en la rama (aquí con una espera más larga):

  ```text
  23:22:41 login; access exp 23:23:39 (iat 23:22:39)
  23:22:39 POST /api/v1/auth/login  [sin Authorization]   <- 200
  23:22:40 GET /api/v1/ventas  [Authorization: Bearer …tIZIYUxFYA]   <- 200
  ### clic en "Productos" (3 peticiones a la vez con el access vencido)
  23:24:57 POST /api/v1/auth/refresh  [sin Authorization]     <- 200        (UNA sola renovación)
  23:24:57 GET /api/v1/categorias  [Authorization: Bearer …GfbW1TocFQ]
  23:24:57 GET /api/v1/productos/stock-bajo  [Authorization: Bearer …GfbW1TocFQ]
  23:24:57 GET /api/v1/productos?page=0&size=10&sort=id,asc  [Authorization: Bearer …GfbW1TocFQ]
  23:24:57   <- 200 / 200 / 200
    token cambió: true | nuevo exp 23:25:57
  ```

  ![Panel Network de Chrome filtrado por api/v1: login 200, ventas 200, refresh preflight 200, refresh 200, y categorias, stock-bajo y productos 200, todas iniciadas desde producto-list.ts:146](img/semana-11/13-network-refresh-anticipado.png)

  **No hubo 401**: el interceptor vio el `exp`, renovó **antes** de enviar y las tres peticiones esperaron el **mismo** refresh. El `refresh` aparece dos veces, pero el primero es de tipo **preflight** (ver [¿Te atascaste?](#-te-atascaste)).

- [ ] **H2. El camino del 401.** Para forzarlo, daña la firma del token: en **Application → Session storage**, edita `sales.accessToken` y cambia sus **últimos 4 caracteres** por `AAAA`. Recarga (**F5**) en `/ventas`:

  ```text
  23:25:00 GET /api/v1/ventas  [Authorization: Bearer …GfbW1TAAAA]   <- 401
  23:25:00 POST /api/v1/auth/refresh  [sin Authorization]            <- 200
  23:25:00 GET /api/v1/ventas  [Authorization: Bearer …P34oJWFbbw]   <- 200     (la tabla muestra 6 ventas)
  ```

  ![Panel Network: ventas 401 en rojo, refresh 200 y ventas 200, las tres iniciadas desde venta-list.ts:108](img/semana-11/14-network-401-refresh-reintento.png)

  El usuario no ve nada raro: la tabla se llena. Las tres filas tienen el mismo *Initiator* (`venta-list.ts:108`): para el componente fue **una** sola llamada.

- [ ] **H3. Refresh rechazado.** Daña también `sales.refreshToken` (y otra vez el access) y recarga:

  ```text
  23:25:04 GET /api/v1/ventas  [Authorization: Bearer …P34oJWAAAA]   <- 401
  23:25:04 POST /api/v1/auth/refresh  [sin Authorization]            <- 401
    url: /login?returnUrl=%2Fventas | sessionStorage: (vacío)
    snackbar: Tu sesión expiró. Vuelve a iniciar sesión.
  ```

  En el log del backend: `WARN ExceptionHandlerExceptionResolver - Resolved [BadCredentialsException: refreshToken inválido o vencido: ...]`. Inicia sesión otra vez y vuelves a `/ventas`.

> [!TIP]
> **Punto de control H.** En H1 cuentas **un** `refresh` de tipo `fetch` para tres peticiones; en H2, `401 → refresh → 200` con el mismo *Initiator*; en H3, `401 → refresh 401 → /login?returnUrl=%2Fventas` con `sessionStorage` vacío y el aviso *"Tu sesión expiró…"*.

### Bloque I · Ocultar no es proteger: el 403

- [ ] **I1.** Como `vendedor`, quita **temporalmente** `*siTieneRol="supervisorOAdmin"` del botón Anular en `venta-list.html`. Ahora el vendedor ve 5 botones. Anula la venta 6 y confirma:

  ```text
  PATCH /api/v1/ventas/6/anular  [Authorization: Bearer …xax7p-XHQA]
    <- 403 /api/v1/ventas/6/anular
  alerta (mensaje del backend):  El usuario 'vendedor' no tiene permiso para esta operación
  snackbar (authInterceptor):    No tienes permiso para realizar esta operación.
  ```

  ![Lista de ventas como vendedor con los botones Anular visibles a la fuerza: alerta roja "El usuario 'vendedor' no tiene permiso para esta operación" y el snackbar "No tienes permiso para realizar esta operación."](img/semana-11/12-vendedor-anular-403.png)

  La venta 6 sigue `REGISTRADA`: **el backend es quien protege**. La sesión tampoco se cerró, porque un 403 no se arregla volviendo a iniciar sesión.

- [ ] **I2.** Vuelve a poner `*siTieneRol` (o `git checkout -- src/app/features/ventas/venta-list.html`).

> [!CAUTION]
> El backend debe tener **siempre** sus propias reglas. Si solo ocultas en la SPA, cualquiera con DevTools o `curl` y un token válido de vendedor puede anular ventas. Los guards y la directiva son **experiencia de usuario**: evitan clics que terminarían en 403.

## 🆘 ¿Te atascaste?

<details>
<summary><b>Las pruebas "si el refresh falla…" y "reintenta UNA sola vez…" fallan: <code>expected true to be false</code> y <code>expected "navigate" to be called 1 times, but got 0 times</code></b></summary>

Es el primer error que apareció en la rama. La primera versión del interceptor era así:

```ts
return primerIntento.pipe(
  catchError((err) => {
    if (err.status === 401 && !renovado) return renovarYEnviar();   // ← el reintento
    // ... logout
  }),
);
```

`catchError` solo atrapa los errores **de su fuente** (`primerIntento`). El observable que él mismo devuelve (`renovarYEnviar()`) **no vuelve a pasar** por él, así que el 401 del refresh o del reintento llegaba directo al componente, sin logout ni aviso (la sesión seguía `autenticado()`). Solución: sacar la lógica a `manejarError` y encadenar el reintento con **su propio** `catchError(manejarError)`, como en el Bloque C.
</details>

<details>
<summary><b>Al agregar <code>*siTieneRol</code> fallan pruebas que antes pasaban: <code>TypeError: Cannot read properties of null (reading 'click')</code></b></summary>

Los componentes inyectan el `AuthService` real, que en la prueba arranca sin sesión, así que el botón no existe. En la rama fueron 12 (categoria-list 3, producto-list 2, venta-list 4, venta-detalle 1 y layout 2, este último con `expected [ '/inicio', …(3) ] to deeply equal [ '/inicio', …(4) ]`). Agrega `proveerAuthFalso()` a los `providers` (Bloque G). No "arregles" la prueba borrando la aserción: el botón **tiene** que existir para un ADMIN.
</details>

<details>
<summary><b>En Network aparece <code>refresh</code> dos veces. ¿Se rompió el refresh compartido?</b></summary>

No. Mira la columna **Type**: el primero es `preflight` y el segundo, `fetch`. Un `POST` con `Content-Type: application/json` hacia otro origen (4200 → 8080) exige un preflight CORS (`OPTIONS`). El del login no aparece porque ya estaba en la caché del navegador (`Access-Control-Max-Age: 3600`). Cuenta solo los de tipo `fetch`: es **uno**.
</details>

<details>
<summary><b>Arranqué con <code>expiracion-minutos=1</code> y no veo ningún 401</b></summary>

Es lo correcto. El cliente considera vencido el token a los **50 s** (exp − 10 s de margen) y renueva **antes** de enviar. El backend, en cambio, todavía lo acepta hasta **exp + 60 s** (tolerancia de relojes de la semana 10): en la rama, con el token viejo, recién a los 136 s del login se obtuvo `401 "Token inválido o vencido: ... Jwt expired at 2026-12-07T23:23:39Z"`. Para ver el camino del 401, daña la firma (Bloque H2).
</details>

<details>
<summary><b>Inicié sesión como vendedor y terminé en <code>/sin-permiso</code></b></summary>

Mira la URL del login: si dice `?returnUrl=%2Fventas%2Freporte`, el login te devolvió al reporte y el `rolGuard` te desvió. Le pasó a la rama al tomar la primera captura: el `ng serve` recién levantado tardó, el script abrió `/ventas/reporte` y el vendedor acabó en `/sin-permiso`. No es un error: el `returnUrl` **también pasa por los guards**.
</details>

<details>
<summary><b>Después de un 401 del login, el campo Contraseña queda en rojo</b></summary>

Pasa si haces `this.form.controls.password.reset()` en el `error`. Angular Material pinta el error cuando el formulario **ya fue enviado** (`ErrorStateMatcher` mira `form.submitted`, no solo `touched`), y la contraseña vacía es inválida. La rama quitó el `reset()`: la alerta *"Usuario o contraseña incorrectos"* basta.
</details>

<details>
<summary><b><code>/auth/refresh</code> sale con <code>Authorization: Bearer</code></b></summary>

Revisa que `SIN_TOKEN` tenga **exactamente** `'/api/v1/auth/refresh'` y que `environment.apiBaseUrl` sea `http://localhost:8080`, **sin** `/` al final. `necesitaToken` corta la URL por la longitud de `apiBaseUrl`; si sobra o falta una barra, la ruta no coincide y el interceptor le pone el Bearer. El backend de la semana 10 lo ignora (`BearerTokenResolver`), pero el frontend no debería mandarlo.
</details>

<details>
<summary><b>Abro la SPA en otra pestaña y me pide iniciar sesión otra vez</b></summary>

Es la consecuencia de usar `sessionStorage`: cada pestaña tiene el suyo. Es parte del trade-off (Teoría en corto). Si para tu caso es inaceptable, la alternativa no es `localStorage`, sino la cookie HttpOnly del reto 🥇.
</details>

<details>
<summary><b>Edité el token en <code>sessionStorage</code> y me puse <code>ADMIN</code>: ¡veo todos los botones!</b></summary>

Sí: `decodificarJwt` no verifica la firma, así que el menú y los botones creen lo que dice el payload. Pero la primera petición sale con ese token y el backend responde 401 por firma inválida. El interceptor renueva y, como el refreshToken es válido, recibes un token **real**… con tus roles reales, y los botones desaparecen. Es la demostración de que la SPA solo **muestra** y el backend **decide**.
</details>

## 🏆 Retos por niveles

### 🥉 Básico · Si ya iniciaste sesión, `/login` te lleva al inicio

Hoy un usuario con sesión puede abrir `/login` y ver el formulario otra vez. Crea un guard `invitadoGuard` para la ruta `login`: si ya hay sesión, redirige a `/inicio`. Agrega su prueba en `guards.spec.ts`.

<details>
<summary>Pista</summary>

Es el `authGuard` al revés. Las dos ramas devuelven algo distinto: `true` o un `UrlTree`.
</details>

<details>
<summary>Solución</summary>

`core/guards/invitado-guard.ts`:

```ts
/** /login solo para quien NO tiene sesión; con sesión, al inicio. */
export const invitadoGuard: CanActivateFn = () =>
  inject(AuthService).autenticado() ? inject(Router).createUrlTree(['/inicio']) : true;
```

En `app.routes.ts`: `{ path: 'login', canActivate: [invitadoGuard], ... }`. Prueba (en `guards.spec.ts`, cambia la ruta de prueba a `{ path: 'login', component: Pagina, canActivate: [invitadoGuard] }`):

```ts
it('con sesión, /login lleva a /inicio', async () => {
  auth.comoUsuario(['VENDEDOR']);
  await router.navigateByUrl('/login');
  expect(router.url).toBe('/inicio');
});
```

Ojo con `AuthService.logout()`: limpia el token **antes** de navegar a `/login`, así que el guard ya ve `autenticado() === false` y deja pasar.
</details>

### 🥈 Intermedio · Que el vendedor ni siquiera descargue el reporte

Con `canActivateChild`, el router ya eligió la ruta del reporte antes de rechazarla. Haz que, para quien no tiene el rol, la ruta **ni siquiera coincida**, con un guard `canMatch` que lea el mismo `data.roles`. Comprueba en Network (filtro **JS**) que, como vendedor, al escribir `/ventas/reporte` no se descarga el chunk de `venta-reporte`.

<details>
<summary>Pista</summary>

Un `CanMatchFn` recibe la `Route` (la configuración, no el snapshot), y su `data` está en `route.data`. También puede devolver un `UrlTree`.
</details>

<details>
<summary>Solución</summary>

`core/guards/rol-match.ts`:

```ts
/** Igual que rolGuard, pero antes de elegir la ruta: si no hay rol, la ruta "no existe" y su chunk no se baja. */
export const rolMatch: CanMatchFn = (route) => {
  const roles = route.data?.['roles'] as readonly Rol[] | undefined;
  if (!roles?.length || inject(AuthService).tieneRol(...roles)) {
    return true;
  }
  return inject(Router).createUrlTree(['/sin-permiso']);
};
```

En `app.routes.ts`, en cada ruta que tenga `data.roles`: `canMatch: [rolMatch]`. Puedes dejar también el `rolGuard` del layout como segunda red. Si devolvieras `false` en lugar del `UrlTree`, el router seguiría probando otras rutas y caería en `ventas/:id` (¡con `id = "reporte"`!) o en `**`: por eso conviene redirigir explícitamente. (Esta variante no está en la rama `semana-11`.)
</details>

### 🥇 Avanzado · El refreshToken en una cookie HttpOnly

Saca el refreshToken del alcance de JavaScript: que el backend lo entregue en una cookie `HttpOnly; Secure; SameSite=Strict` limitada a `/api/v1/auth/refresh`, y que la SPA solo guarde el accessToken (en memoria o en `sessionStorage`). Toca los dos proyectos.

<details>
<summary>Pista</summary>

Tres piezas: (1) el backend escribe la cabecera `Set-Cookie` en login y refresh y lee la cookie en refresh; (2) CORS debe permitir credenciales (`allowCredentials(true)`, con orígenes explícitos, nunca `*`); (3) la SPA manda `withCredentials: true` **solo** en el refresh (y en el login, para recibir la cookie).
</details>

<details>
<summary>Solución</summary>

Backend (`AuthController`), al emitir tokens:

```java
private ResponseEntity<TokenResponse> conCookie(TokenResponse tokens) {
    ResponseCookie cookie = ResponseCookie.from("sales_refresh", tokens.refreshToken())
            .httpOnly(true).secure(true).sameSite("Strict")
            .path("/api/v1/auth/refresh")
            .maxAge(Duration.ofHours(8))
            .build();
    TokenResponse sinRefresh = new TokenResponse(tokens.accessToken(), tokens.tokenType(),
            tokens.expiresIn(), null, tokens.usuario());   // el refresh ya no viaja en el JSON
    return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, cookie.toString()).body(sinRefresh);
}

@PostMapping("/refresh")
public ResponseEntity<TokenResponse> refresh(@CookieValue(name = "sales_refresh", required = false) String refresh) {
    if (refresh == null) throw new BadCredentialsException("Falta el refreshToken");
    return conCookie(authService.refresh(new RefreshRequest(refresh)));
}
```

En `CorsConfig`: `.allowCredentials(true)` con `allowedOrigins("http://localhost:4200")`.

Frontend: `login` y `refrescar` agregan `{ withCredentials: true }`; `guardar()` ya no escribe `sales.refreshToken`; `puedeRefrescar()` no puede leer la cookie, así que pasa a ser "hay sesión" y el backend decide con 200 o 401. `restaurarSesion()` tampoco puede comprobar el refresh: puede restaurar el access y dejar que la primera petición renueve.

Lo que se gana: un XSS ya no puede **llevarse** el refreshToken (sí puede usar la sesión mientras la página está abierta). Lo que cuesta: CORS con credenciales y pensar en CSRF. `SameSite=Strict` y el `path` limitado lo mitigan, y además la respuesta del refresh no la puede leer otro origen. `localhost:4200` y `localhost:8080` son el mismo *site*, por eso `Strict` funciona en desarrollo; Chrome acepta `Secure` en `http://localhost`. (Esta variante no está en la rama `semana-11` y no se probó de punta a punta: es un diseño a validar.)
</details>

## ✅ Autoevaluación

<details>
<summary><b>1. ¿Por qué el <code>AuthService</code> guarda solo el token en un <code>signal</code> y calcula usuario, roles y <code>autenticado</code> con <code>computed</code>?</b></summary>

Para que haya **una sola fuente de verdad**. Si guardaras el usuario aparte, un refresh que trae un token con otros roles, o un logout, podría dejarlo desincronizado. Con `computed`, cuando cambia el token (login, refresh, logout) cambian solos el usuario, los roles, el menú, la barra y los botones. `asReadonly()` impide que otro código escriba el token.
</details>

<details>
<summary><b>2. Tres peticiones descubren a la vez que el token venció. ¿Qué evita tres <code>POST /auth/refresh</code>, y qué pasaría sin eso?</b></summary>

`refrescar()` guarda la petición en curso en `refrescoEnCurso` y le aplica `shareReplay(1)`: la segunda y la tercera llamada reciben el **mismo** observable y esperan la misma respuesta. `finalize` lo limpia al terminar. Sin eso saldrían tres refresh: más carga, y con refreshToken de un solo uso (reto 🥇 de la semana 10), el segundo y el tercero fallarían y cerrarían la sesión sin motivo. La prueba `tres 401 simultáneos provocan UN solo refresh` lo verifica con `expectOne(REFRESH)`.
</details>

<details>
<summary><b>3. ¿Por qué el interceptor no pone el Bearer en <code>/auth/login</code>, <code>/auth/refresh</code> ni en peticiones a otros dominios?</b></summary>

A otros dominios, porque el accessToken es una **credencial**: un CDN o una API de terceros no tiene por qué recibirla, y si la registra en sus logs, cualquiera con acceso a ellos podría usarla. Al login, porque todavía no hay token (o hay uno viejo que no viene al caso). Al refresh, porque el refreshToken va en el cuerpo, y en la semana 10 un Bearer vencido en `/auth/refresh` provocaba 401 antes de llegar a `permitAll()`. `necesitaToken` compara con `environment.apiBaseUrl` y con la lista `SIN_TOKEN`.
</details>

<details>
<summary><b>4. Un VENDEDOR escribe <code>/ventas/reporte</code> en la barra. Otra persona abre <code>/login?returnUrl=https://sitio-falso.com</code>. ¿Qué pasa en cada caso y quién lo decide?</b></summary>

En el primero, `authGuard` deja pasar (hay sesión) y `rolGuard`, como `canActivateChild`, lee `data.roles = ['SUPERVISOR', 'ADMIN']`, ve que el vendedor no tiene ninguno y devuelve el `UrlTree` `/sin-permiso`. En el segundo, después del login, `destinoSeguro('https://sitio-falso.com')` devuelve `/inicio`, porque solo acepta rutas que empiezan con `/` y no con `//`. Así el login del sistema no sirve de trampolín para un phishing (open redirect).
</details>

<details>
<summary><b>5. Si ya ocultas "Anular" con <code>*siTieneRol</code> y bloqueas rutas con guards, ¿para qué sirven las reglas por rol del backend?</b></summary>

Son las **únicas** que protegen. Todo lo de la SPA corre en el navegador del usuario: puede quitar la directiva (como en el Bloque I), editar el payload o usar `curl`. En la rama, con el botón "abierto" a la fuerza, `PATCH /api/v1/ventas/6/anular` respondió `403 "El usuario 'vendedor' no tiene permiso para esta operación"` y la venta siguió `REGISTRADA`. Los guards y la directiva mejoran la **experiencia**: el usuario no ve opciones que terminarían en 403.
</details>

## 🏠 Actividad autónoma (1.5 h)

**Demuestra con evidencia que tu SPA maneja la sesión de punta a punta.**

Entrega en tu repositorio, en `sales-frontend/EVIDENCIAS-semana-11.md`:

- [ ] **Matriz de la SPA por rol:** una tabla `Pantalla o acción | vendedor | supervisor | admin` con lo que **viste** (opción de menú, botón visible u oculto, `/sin-permiso`) para al menos: menú Reporte, `/ventas/reporte` por URL, botón Anular en la lista y en el detalle, Nuevo producto, editar/eliminar en el catálogo y `/ventas/nueva`. Compárala con la matriz de permisos del backend que hiciste en la semana 10.
- [ ] **Network comentado:** tres capturas de la pestaña Network (filtro `api/v1`, con *Preserve log*): renovación preventiva con **un solo** refresh para varias peticiones, `401 → refresh → reintento`, y refresh rechazado que termina en `/login?returnUrl=…`. Explica cada fila, incluida la del preflight.
- [ ] **El orden de los interceptores:** intercambia `authInterceptor` y `errorInterceptor` en `app.config.ts`, repite H2 y describe qué cambia (pista: ¿quién ve la respuesta del reintento?). Vuelve al orden original.
- [ ] **Almacenamiento:** captura de **Application → Session storage** con las dos claves, y otra de una pestaña nueva sin ellas. En un párrafo, defiende `sessionStorage` frente a `localStorage` para una caja de minimarket que comparten dos turnos.
- [ ] **Pruebas:** `Tests 114 passed (114)` (o más, si hiciste retos) y la salida de `npx ng build`.
- [ ] **Para pensar** (un párrafo): un compañero propone "como el payload del token ya trae los roles, quitemos las reglas por rol del backend y dejemos que Angular decida". Responde con lo que viste en el Bloque I.

## 🏁 Cierre

**Ya sé hacer…**

- [ ] Explicar por qué la seguridad real vive en el backend y qué le toca a la SPA.
- [ ] Elegir dónde guardar los tokens y defender el trade-off entre `sessionStorage`, `localStorage` y una cookie HttpOnly.
- [ ] Modelar la sesión con un `signal` y derivar usuario, roles y `autenticado` con `computed` desde los claims del token.
- [ ] Escribir un interceptor funcional que agrega el Bearer solo donde corresponde, renueva antes de que venza, comparte un único refresh y reintenta una sola vez.
- [ ] Explicar por qué `catchError` no atrapa los errores del observable que él mismo devuelve.
- [ ] Ordenar los interceptores `[traceId, auth, error]` y justificar ese orden.
- [ ] Proteger rutas con `authGuard` y `rolGuard` leyendo `data.roles`, y redirigir con `UrlTree`.
- [ ] Volver al `returnUrl` sin abrir un open redirect.
- [ ] Mostrar u ocultar elementos por rol con una directiva estructural y con `@if` + `computed`.
- [ ] Probar componentes que dependen de la sesión con un `AuthService` falso.

**Guarda tu avance:**

```bash
git add sales-frontend
git commit -m "Semana 11: login, interceptor con refresh compartido, guards y botones por rol"
git push
```

Compara tu trabajo con la solución: `git fetch origin && git diff origin/semana-11 -- sales-frontend/src`.

**La próxima semana:** **evaluación de la Unidad 2**. Vas a integrar y sustentar la SPA segura completa: catálogo, ventas cabecera–detalle, reporte, login, roles y manejo de errores contra el backend con JWT. Llega con tu `EVIDENCIAS-semana-11.md` terminado y con las pruebas en verde.
