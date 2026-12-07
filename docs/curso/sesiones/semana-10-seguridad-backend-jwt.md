# Semana 10 · Seguridad backend: JWT y roles

<!-- gen:encabezado -->
| Unidad | Semana | Fecha | Rama de inicio | Rama de llegada | Tiempo total |
|---|:---:|---|---|---|---|
| 2. Frontend SPA empresarial seguro | 10 de 16 | 17-05-2027 | [`semana-09`](https://github.com/upeu271/271-LP2-corp-sales/tree/semana-09) | [`semana-10`](https://github.com/upeu271/271-LP2-corp-sales/tree/semana-10) | 4 h (2 h teoría + 2 h práctica) + 1.5 h autónomas |
<!-- /gen:encabezado -->

<!-- gen:meditacion -->
## 🙏 Meditación (3–5 min) · Conocidos por nombre

> **Juan 10:14 (RVR1960).** «Yo soy el buen pastor; y conozco mis ovejas, y las mías me conocen,»

En Juan 10, Jesús se presenta como el pastor que conoce a cada oveja por nombre, y cuyas ovejas reconocen su voz. La relación se basa en una identidad conocida y en la confianza.

Esta semana implementas autenticación y autorización: usuarios, contraseñas guardadas como *hash*, tokens JWT y roles. El sistema necesita saber *quién* eres antes de permitirte algo, y luego decidir *qué* puedes hacer según tu rol. Una contraseña nunca se guarda en texto plano, porque la identidad de una persona merece cuidado y respeto.

Hay algo consolador en esta imagen bíblica: tu identidad no es un token que expira. Para Dios no eres un número de usuario, sino alguien conocido y valorado. Esa seguridad interior te permite trabajar con confianza, sin necesidad de aparentar, y tratar los datos de otros con el mismo respeto con que quieres que traten los tuyos.

**Para dialogar:** ¿Por qué proteger la identidad y los datos de las personas es también una cuestión ética y no solo técnica?

**Para esta semana:** Revisa tu base de datos y confirma que ninguna contraseña está guardada de forma legible.

<sub>Esta meditación forma parte de las [16 meditaciones del curso](../meditaciones.md).</sub>
<!-- /gen:meditacion -->

## 🎯 Meta de hoy

Hasta la semana 9, cualquiera que conociera la URL podía registrar ventas, anularlas o cambiar precios con un `curl`. El backend no sabía **quién** llamaba ni si **le correspondía** hacerlo. Esta semana le pones cerradura y llaves.

Al terminar vas a tener:

- Un módulo **`seguridad`** con **usuarios y roles** en Oracle (`USUARIOS`, `ROLES`, `USUARIOS_ROLES`). Las contraseñas se guardan como **hash BCrypt**, nunca en texto plano.
- **`POST /api/v1/auth/login`**: recibe usuario (o correo) y contraseña y entrega un **accessToken** JWT de **15 minutos** y un **refreshToken** de **8 horas**, ambos firmados con **RS256**.
- **`POST /api/v1/auth/refresh`**, **`GET /api/v1/auth/me`**, **`POST /api/v1/auth/registro`** (solo ADMIN) y **`GET /.well-known/jwks.json`** (la clave pública).
- Un **`SecurityConfig` sin sesiones** (*stateless*) con **reglas por rol**: el VENDEDOR vende, el SUPERVISOR además anula y ve reportes, y el ADMIN además administra el catálogo y los usuarios.
- Respuestas **401** y **403** con la cabecera estándar **`WWW-Authenticate`** y el mismo cuerpo JSON que el resto de la API.
- Cada venta guarda **quién la registró** (`VENTAS.VENDEDOR`), y ese dato sale del token, no del JSON.
- Las **107 pruebas** en verde, después de ver fallar **las 57 pruebas web** en cuanto agregas Spring Security.

Partes de la rama `semana-09` y llegas a la rama `semana-10`. Todo el trabajo es en `sales-backend/`. El frontend no cambia, y **va a dejar de funcionar**: todas sus pantallas recibirán 401. Es lo esperado hasta la semana 11 (Bloque K).

## 🔥 Reto de arranque

Una compañera inicia sesión como `vendedor` y decodifica la parte del medio de su token (es solo base64url):

```json
{"sub":"vendedor","tipo":"access","realm_access":{"roles":["VENDEDOR"]},"iss":"sales-backend","exp":1796685280,"iat":1796684380,"nombre":"Valeria Vendedora","email":"vendedor@minimarket.pe"}
```

Cambia `"VENDEDOR"` por `"ADMIN"`, vuelve a codificarlo, lo pega entre las otras dos partes del token y llama a `POST /api/v1/productos`. Además, guarda el token en un archivo "para usarlo mañana".

Piensa en parejas durante 3 minutos:

1. ¿El backend la deja crear el producto? ¿Qué parte del token la delata?
2. Si cualquiera puede **leer** el payload sin ninguna clave, ¿qué datos **nunca** deberían ir ahí?
3. ¿Le servirá el token mañana? ¿Y dentro de 15 minutos y 30 segundos?

> [!NOTE]
> Las tres preguntas se responden con respuestas reales del backend de la rama `semana-10`. La 1 está en el Bloque G (`Signed JWT rejected: Invalid signature`). La 3 tiene una sorpresa: un token vencido **sigue funcionando** hasta 60 segundos después de su `exp`.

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

**Autenticación y autorización son dos preguntas distintas.** La *autenticación* responde **¿quién eres?** y la *autorización* responde **¿puedes hacer esto?** Cada una tiene su código HTTP, y confundirlos es el error más común de la semana:

| | 401 Unauthorized | 403 Forbidden |
|---|---|---|
| Pregunta que falla | ¿Quién eres? | ¿Puedes hacer esto? |
| Cuándo | Sin token, firma alterada, token vencido, otro emisor, refreshToken usado como accessToken | El token es válido, pero el rol no alcanza |
| Cabecera real | `WWW-Authenticate: Bearer error="invalid_token", error_description="..."` | `WWW-Authenticate: Bearer error="insufficient_scope", ...` |
| `message` real | `Token inválido o vencido: ...` o `Debes iniciar sesión: ...` | `El usuario 'vendedor' no tiene permiso para esta operación` |
| Qué hace el cliente | Inicia sesión o renueva el token | Le avisa al usuario; volver a iniciar sesión no arregla nada |

> [!TIP]
> El nombre "401 Unauthorized" es histórico y confunde: en realidad significa **no autenticado**. El "no autorizado" de verdad es el 403.

**Sin sesión en el servidor (*stateless*).** Con sesiones clásicas, el servidor guarda en memoria quién inició sesión y le entrega al navegador una cookie con un identificador. Aquí no: el backend **no guarda nada** entre peticiones. Cada petición trae un **token** en la cabecera `Authorization: Bearer <token>`, y el backend lo verifica cada vez. Ventajas: puedes tener 1 o 10 instancias del backend sin compartir sesiones, y el frontend (otra aplicación, en otro puerto) solo tiene que enviar una cabecera. Además, como el token no viaja en una cookie que el navegador envía solo, el ataque **CSRF** no aplica y se desactiva.

**Un JWT son tres partes separadas por puntos: `header.payload.signature`.** Las dos primeras son JSON codificado en **base64url**. Eso es una **codificación**, no un cifrado: cualquiera puede leerlas. Este es el accessToken real de `vendedor` decodificado:

```text
header : {"kid":"Zj4Uk8N7loH6zBC6U5ohKSHddXtUkQaj3Wk3s0bTOWU","alg":"RS256"}
payload: {"sub":"vendedor","tipo":"access","realm_access":{"roles":["VENDEDOR"]},"iss":"sales-backend",
          "exp":1796685280,"iat":1796684380,"nombre":"Valeria Vendedora","email":"vendedor@minimarket.pe"}
firma  : RS256( base64url(header) + "." + base64url(payload), clave PRIVADA del backend )
```

| Claim | Valor real | Para qué sirve |
|---|---|---|
| `iss` (*issuer*) | `sales-backend` | Quién emitió el token. El decoder rechaza otro emisor. |
| `sub` (*subject*) | `vendedor` | El usuario. Es `authentication.getName()` en los controllers. |
| `iat` / `exp` | `1796684380` / `1796685280` | Emitido y vence (segundos desde 1970). `exp - iat = 900 s`, o sea, 15 min. |
| `realm_access.roles` | `["VENDEDOR"]` | Los roles, con el mismo formato que usa Keycloak. Spring los convierte en `ROLE_VENDEDOR`. |
| `tipo` | `access` | Claim **propio**: distingue el accessToken del refreshToken. |
| `email`, `nombre` | `vendedor@minimarket.pe`, `Valeria Vendedora` | Datos para mostrar en la SPA sin pedir `/auth/me`. |
| `jti` (solo el refresh) | `26e420a4-e3fb-...` | Identificador único del refreshToken. |
| `kid` (header) | `Zj4Uk8N7...` | Qué clave firmó el token. Es el *thumbprint* de la clave pública, así que es estable. |

Por eso la firma es lo único que importa: si alguien cambia un solo carácter del payload, la firma ya no coincide y el backend responde **401 `Invalid signature`**. Y por eso **no hay contraseñas ni datos sensibles en el payload**: el token protege la **integridad** (nadie lo cambia), no la **confidencialidad** (todos lo leen).

**¿Por qué RS256 y no HS256?** HS256 firma y verifica con el **mismo secreto**: quien puede verificar también puede fabricar tokens. RS256 usa un **par de claves**: la **privada** firma (solo la tiene `sales-backend`) y la **pública** verifica (la puede tener cualquiera). El backend publica la pública en **`/.well-known/jwks.json`** (formato *JWK Set*, el mismo de Keycloak, Auth0 y Google). Así otro servicio podría verificar nuestros tokens sin poder fabricarlos. Fíjate en que el JWKS real **no trae el campo `"d"`**, que es la parte privada:

```json
{"keys":[{"kty":"RSA","e":"AQAB","kid":"Zj4Uk8N7loH6zBC6U5ohKSHddXtUkQaj3Wk3s0bTOWU","n":"tfkXagaQYpK1Nbz-o1LsL72WPUoiRVEQmqZNVAuPC2L2Y73Jk00oKbLFPsIDuQJd…"}]}
```

**Dos tokens, dos vidas.** Si roban un token, sirve hasta que vence. Por eso el accessToken dura poco. Para no pedir la contraseña cada 15 minutos existe el refreshToken:

| | accessToken | refreshToken |
|---|---|---|
| Vida | 15 min (`sales.jwt.expiracion-minutos`) | 8 h, una jornada (`sales.jwt.refresh-expiracion-minutos: 480`) |
| Se envía a | Cada petición, en `Authorization: Bearer` | Solo a `POST /api/v1/auth/refresh`, en el cuerpo |
| `tipo` | `access` | `refresh` |
| ¿Lleva roles? | Sí, para no consultar Oracle en cada petición | No: al renovar se **releen** de la base de datos |
| Si lo usas donde no va | El refresh lo rechaza: `The tipo claim is not valid` | La API lo rechaza: `The tipo claim is not valid` |

Como el refresh relee los roles, si a alguien le quitan un rol o lo desactivan, se nota a más tardar en la siguiente renovación (15 minutos). Ese es el precio de no tener sesión: **un accessToken emitido no se puede "apagar"** antes de que venza.

**Las contraseñas se guardan como hash BCrypt.** `PASSWORD` guarda algo como `$2a$10$4qKpXQlctjQT0y7A5kr0C.eGyywxPidEIp2MuQaNjMcMQa5TPxHni`: `2a` es la versión, `10` el costo (2¹⁰ rondas, lento a propósito) y luego vienen la sal aleatoria y el hash. BCrypt no se "descifra": en el login se vuelve a calcular el hash con la misma sal y se compara (`passwordEncoder.matches`). Dos detalles de seguridad del código:

- El login responde **el mismo mensaje** (`Usuario o contraseña incorrectos`) si el usuario no existe, si la contraseña está mal o si el usuario está desactivado. Si dijera "el usuario no existe", un atacante podría averiguar qué usuarios hay.
- BCrypt solo usa los primeros **72 bytes** de la contraseña. Por eso el registro valida `@Size(min = 8, max = 72)`.

**La cadena de filtros de Spring Security.** La seguridad no está en los controllers: es una cadena de **filtros** que corre **antes** del `DispatcherServlet`. Por eso un 401 o un 403 nunca llega al `GlobalExceptionHandler`, y hay que escribir su JSON aparte (`JsonAuthenticationEntryPoint` y `JsonAccessDeniedHandler`):

```mermaid
flowchart LR
    C["Cliente<br/>curl · Swagger · SPA"] --> T["CorrelationIdFilter<br/>X-Trace-ID<br/>(HIGHEST_PRECEDENCE)"]
    T --> CO["CorsFilter<br/>preflight OPTIONS<br/>sin token"]
    CO --> B["BearerTokenAuthenticationFilter<br/>BearerTokenResolver<br/>JwtDecoder (firma, exp, iss, tipo)<br/>JwtAuthenticationConverter"]
    B -->|"token inválido"| E401["JsonAuthenticationEntryPoint<br/>401 invalid_token"]
    B --> A["AuthorizationFilter<br/>reglas de SecurityConfig<br/>(la primera que coincide)"]
    A -->|"sin token en ruta protegida"| E401b["JsonAuthenticationEntryPoint<br/>401 Debes iniciar sesión"]
    A -->|"rol insuficiente"| E403["JsonAccessDeniedHandler<br/>403 insufficient_scope"]
    A --> D["DispatcherServlet<br/>VentaController · AuthController"]
```

**Las reglas por rol** (`SecurityConfig`). Se evalúan **en orden** y gana **la primera que coincide**, así que lo específico va antes que lo general:

| Ruta | Acceso |
|---|---|
| `POST /api/v1/auth/login`, `POST /api/v1/auth/refresh`, `GET /.well-known/jwks.json`, Swagger, `/actuator/health/**`, `/error` | público |
| `/actuator/**` (el resto), `POST /api/v1/auth/registro` | ADMIN |
| `GET /api/v1/productos/**`, `GET /api/v1/categorias/**` | cualquiera con token |
| `POST`/`PUT`/`DELETE` de productos y categorías | ADMIN |
| `GET /api/v1/ventas/reporte`, `GET /api/v1/ventas/top-productos` | SUPERVISOR, ADMIN |
| `PATCH /api/v1/ventas/*/anular` | SUPERVISOR, ADMIN |
| `POST /api/v1/ventas` | VENDEDOR, SUPERVISOR, ADMIN |
| Todo lo demás (`GET /ventas`, `GET /ventas/{id}`, `/auth/me`, `/hello`) | cualquiera con token |

Los usuarios semilla tienen roles **acumulados**: `admin` tiene ADMIN, SUPERVISOR y VENDEDOR; `supervisor` tiene SUPERVISOR y VENDEDOR; `vendedor` tiene solo VENDEDOR.

**Lo que construyes hoy:**

```mermaid
classDiagram
    direction LR
    class Usuario {
        <<Entity>>
        -id: Long
        -username: String
        -email: String
        -password: String
        -nombre: String
        -activo: boolean
        -roles: Set~Rol~
    }
    class Rol {
        <<Entity>>
        -id: Long
        -nombre: String
    }
    class Venta {
        <<Entity>>
        -vendedor: String
    }
    class UsuarioRepository {
        <<JpaRepository>>
        +findByUsername(username) Optional~Usuario~
        +findByUsernameOrEmail(username, email) Optional~Usuario~
        +existsByUsernameIgnoreCase(username) boolean
        +existsByEmailIgnoreCase(email) boolean
    }
    class RolRepository {
        <<JpaRepository>>
        +findByNombreIn(nombres) List~Rol~
    }
    class UsuarioDetailsService {
        <<UserDetailsService>>
        +loadUserByUsername(usernameOEmail) UserDetails
    }
    class AutenticacionConfig {
        <<Configuration>>
        +authenticationManager(UserDetailsService, PasswordEncoder) AuthenticationManager
    }
    class AuthController {
        <<RestController>>
        +login(LoginRequest) TokenResponse
        +refresh(RefreshRequest) TokenResponse
        +me(Authentication) UsuarioResponse
        +registrar(RegistroRequest) UsuarioResponse
    }
    class JwksController {
        <<RestController>>
        +jwks() Map
    }
    class AuthService {
        <<interface>>
        +login(LoginRequest) TokenResponse
        +refresh(RefreshRequest) TokenResponse
        +obtener(username) UsuarioResponse
        +registrar(RegistroRequest) UsuarioResponse
    }
    class AuthServiceImpl {
        <<Service>>
        -emitirTokens(Usuario) TokenResponse
    }
    class JwtService {
        <<Service>>
        +generarAccessToken(Usuario) String
        +generarRefreshToken(Usuario) String
        +validarRefreshToken(refreshToken) Jwt
        +getExpiracionSegundos() long
    }
    class JwtKeyConfig {
        <<Configuration>>
        +rsaKey(JwtProperties) RSAKey
        +jwtEncoder(RSAKey) JwtEncoder
        +jwtDecoder(RSAKey, JwtProperties) JwtDecoder
    }
    class JwtProperties {
        <<record>>
        issuer: String
        expiracionMinutos: long
        refreshExpiracionMinutos: long
        clavePrivada: Resource
        clavePublica: Resource
    }
    class SecurityConfig {
        <<Configuration>>
        +passwordEncoder() PasswordEncoder
        +jwtAuthenticationConverter() JwtAuthenticationConverter
        +bearerTokenResolver() BearerTokenResolver
        +securityFilterChain(HttpSecurity) SecurityFilterChain
    }
    class JsonAuthenticationEntryPoint {
        +commence(request, response, ex) void
    }
    class JsonAccessDeniedHandler {
        +handle(request, response, ex) void
    }
    class LoginRequest {
        <<record>>
        username: String
        password: String
    }
    class RefreshRequest {
        <<record>>
        refreshToken: String
    }
    class RegistroRequest {
        <<record>>
        username: String
        email: String
        nombre: String
        password: String
        roles: Set~String~
    }
    class TokenResponse {
        <<record>>
        accessToken: String
        tokenType: String
        expiresIn: long
        refreshToken: String
        usuario: UsuarioResponse
    }
    class UsuarioResponse {
        <<record>>
        id: Long
        username: String
        email: String
        nombre: String
        activo: boolean
        roles: List~String~
    }

    Usuario "*" --> "*" Rol : roles (USUARIOS_ROLES)
    Venta "*" ..> "1" Usuario : vendedor = username, sin FK
    AuthController --> AuthService
    AuthServiceImpl ..|> AuthService
    AuthServiceImpl --> JwtService
    AuthServiceImpl --> UsuarioRepository
    AuthServiceImpl --> RolRepository
    AuthServiceImpl ..> AutenticacionConfig : AuthenticationManager
    AutenticacionConfig ..> UsuarioDetailsService
    UsuarioDetailsService --> UsuarioRepository
    UsuarioRepository ..> Usuario
    RolRepository ..> Rol
    JwtService ..> JwtKeyConfig : JwtEncoder y RSAKey
    JwksController ..> JwtKeyConfig : RSAKey pública
    JwtKeyConfig ..> JwtProperties
    SecurityConfig ..> JwtKeyConfig : Import
    SecurityConfig ..> JsonAuthenticationEntryPoint : 401
    SecurityConfig ..> JsonAccessDeniedHandler : 403
    AuthController ..> LoginRequest
    AuthController ..> RefreshRequest
    AuthController ..> RegistroRequest
    AuthController ..> TokenResponse
    TokenResponse "1" *-- "1" UsuarioResponse : usuario
```

> [!NOTE]
> `Venta` y `Usuario` viven en módulos distintos (`ventas` y `seguridad`). La venta guarda el **username** como texto, igual que `NOMBRE_PRODUCTO` en el detalle, y sin FK: la relación es lógica (línea punteada). `ventas` **no depende** del módulo `seguridad`: solo usa `Authentication.getName()` de Spring Security, y `ModularityTests` lo confirma.

**Flujo 1: login, token y petición protegida.** Fíjate en **dónde** se corta cada error: el 401 de un token malo ocurre en el filtro, antes de las reglas; el 403 ocurre en las reglas, antes del controller. En ninguno de los dos casos se ejecuta tu código de ventas:

```mermaid
sequenceDiagram
    autonumber
    actor C as Cliente (curl o SPA)
    participant BT as BearerTokenAuthenticationFilter
    participant AZ as AuthorizationFilter
    participant AC as AuthController
    participant AS as AuthServiceImpl
    participant AM as AuthenticationManager
    participant JS as JwtService
    participant VC as VentaController
    participant DB as Oracle
    C->>BT: POST /api/v1/auth/login {"username":"vendedor","password":"vende123"}
    Note over BT: BearerTokenResolver devuelve null en login y refresh
    BT->>AZ: petición anónima
    AZ->>AC: permitAll
    AC->>AS: login(request)
    AS->>AM: authenticate(username, password)
    AM->>DB: UsuarioDetailsService.loadUserByUsername (USUARIOS JOIN USUARIOS_ROLES JOIN ROLES)
    DB-->>AM: hash BCrypt, roles, activo
    alt contraseña mala, usuario inexistente o desactivado
        AM-->>AS: BadCredentialsException
        AS-->>C: 401 {"message":"Usuario o contraseña incorrectos"}
    else BCrypt.matches da true
        AS->>JS: generarAccessToken y generarRefreshToken
        JS-->>AS: dos JWT firmados con la clave privada (RS256)
        AS-->>C: 200 {accessToken, tokenType "Bearer", expiresIn 900, refreshToken, usuario}
    end
    C->>BT: POST /api/v1/ventas con Authorization: Bearer accessToken
    alt sin cabecera Authorization
        BT->>AZ: petición anónima
        AZ-->>C: 401 WWW-Authenticate Bearer resource_metadata=... y "Debes iniciar sesión..."
    else firma alterada, vencido (exp + 60 s) o es un refreshToken
        BT-->>C: 401 Bearer error="invalid_token" y "Jwt expired at 2026-12-07T23:01:54Z"
    else token válido
        Note over BT: JwtDecoder verifica firma con la clave pública, exp, iss y tipo=access. El converter da ROLE_VENDEDOR
        BT->>AZ: JwtAuthenticationToken con name = sub = vendedor
        alt rol insuficiente (por ejemplo, PATCH /ventas/1/anular como VENDEDOR)
            AZ-->>C: 403 Bearer error="insufficient_scope" y "El usuario 'vendedor' no tiene permiso..."
        else POST /api/v1/ventas admite VENDEDOR, SUPERVISOR y ADMIN
            AZ->>VC: crear(request, authentication)
            VC->>DB: ventaService.crear(request, "vendedor") e INSERT en VENTAS con VENDEDOR = 'vendedor'
            VC-->>C: 201 {"id":7, ..., "vendedor":"vendedor", ...}
        end
    end
```

**Flujo 2: renovar el token.** El refreshToken viaja en el **cuerpo**, y la ruta **ignora** cualquier `Authorization` que venga (aunque traiga un accessToken vencido):

```mermaid
sequenceDiagram
    autonumber
    actor C as Cliente
    participant BT as BearerTokenAuthenticationFilter
    participant AC as AuthController
    participant AS as AuthServiceImpl
    participant JS as JwtService
    participant DB as Oracle
    Note over C: el accessToken venció (15 min), el refreshToken sigue vigente (8 h)
    C->>BT: POST /api/v1/auth/refresh {"refreshToken":"eyJ..."} y quizá un Bearer vencido
    Note over BT: SIN_BEARER contiene /api/v1/auth/refresh, así que el Bearer se ignora
    BT->>AC: permitAll
    AC->>AS: refresh(request)
    AS->>JS: validarRefreshToken(refreshToken)
    alt firma mala, vencido o es un accessToken
        JS-->>AS: JwtException "The tipo claim is not valid"
        AS-->>C: 401 {"message":"refreshToken inválido o vencido: ..."}
    else tipo=refresh y vigente
        AS->>DB: findByUsername(sub) con sus roles
        alt usuario desactivado o eliminado
            AS-->>C: 401 {"message":"El usuario ya no existe o está desactivado"}
        else usuario activo
            AS->>JS: tokens nuevos con los roles releídos de Oracle
            AS-->>C: 200 {accessToken, expiresIn 900, refreshToken, usuario}
        end
    end
```

> [!CAUTION]
> **Las claves de desarrollo no son secretas.** La rama trae `src/main/resources/keys/dev-private.pem` y `dev-public.pem` para que los tokens sobrevivan a los reinicios de DevTools. **Cualquiera que clone el repositorio puede firmar tokens válidos con esa clave**, incluso uno con `"roles":["ADMIN"]`. Sirven solo en tu laptop. En producción (semana 13) se genera **otro** par fuera del repositorio y se pasa por variables de entorno. Nunca subas a Git una clave privada de verdad.

<!-- gen:enlaces -->
> [!TIP]
> **Explicación interactiva de la semana 10:** [ábrela en GitHub Pages](https://upeu271.github.io/271-LP2-corp-sales/interactivo/semana-10/)
> o, si clonaste el repositorio, con doble clic en [`docs/interactivo/semana-10/index.html`](../../interactivo/semana-10/index.html).
<!-- /gen:enlaces -->

## 🛠️ Práctica guiada

> [!IMPORTANT]
> Requisitos: lo mismo que la semana 9 (**Java 21**, Oracle **healthy** con los datos de `db/01..04`) y, para leer las respuestas cómodamente, **`jq`** (opcional). La app corre en <http://localhost:8080>. Todos los archivos Java nuevos van en `sales-backend/src/main/java/pe/edu/upeu/sales/seguridad/`; en los fragmentos se omiten los `import`.

Estructura del módulo nuevo:

```text
pe/edu/upeu/sales/seguridad/
├── package-info.java                      (@ApplicationModule, solo depende de "exception")
├── auth/
│   ├── controller/{AuthController, JwksController}
│   ├── dto/{LoginRequest, RefreshRequest, RegistroRequest, TokenResponse, UsuarioResponse}
│   └── service/{AuthService, AuthServiceImpl, JwtService}
├── config/{SecurityConfig, AutenticacionConfig, JwtKeyConfig, JwtProperties,
│           JsonAuthenticationEntryPoint, JsonAccessDeniedHandler, RespuestaErrorJson}
└── usuario/
    ├── entity/{Usuario, Rol}
    ├── repository/{UsuarioRepository, RolRepository}
    └── service/UsuarioDetailsService
```

### Bloque A · Las dependencias… y las 57 pruebas en rojo

- [ ] **A1.** Agrega al `pom.xml`, dentro de `<dependencies>`:

  ```xml
  <!-- Semana 10: seguridad. El backend emite sus propios JWT (firmados con RS256 por
       NimbusJwtEncoder) y los valida como "resource server" en cada petición. -->
  <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-starter-security</artifactId>
  </dependency>
  <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-starter-security-oauth2-resource-server</artifactId>
  </dependency>

  <!-- jwt() para simular un usuario autenticado en MockMvc -->
  <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-starter-security-test</artifactId>
      <scope>test</scope>
  </dependency>
  ```

  `spring-boot-starter-security-oauth2-resource-server` es el nombre del starter en Spring Boot 4. Trae `spring-security-oauth2-jose`, con Nimbus, la biblioteca que firma y verifica los JWT.

- [ ] **A2.** Antes de escribir una sola clase, corre las pruebas que **no** necesitan Oracle:

  ```bash
  ./mvnw test -Dtest='*ControllerTest,CorsConfigTest'
  ```

> [!WARNING]
> **Van a fallar todas.** En la rama de referencia fallaron **las 57** pruebas `@WebMvcTest`, con dos síntomas:
>
> ```text
> Status expected:<200> but was:<401>      ← todos los GET
> Status expected:<204> but was:<403>      ← DELETE /api/v1/productos/1, ¡sin token y con 403!
> ```
>
> Solo con agregar el starter, Spring Boot activa una **seguridad por defecto**: todo exige autenticación y **CSRF está activo**. El 403 de los `POST`/`PUT`/`DELETE` no es un problema de rol: falta el token CSRF. Y aunque escribas tu `SecurityConfig`, `@WebMvcTest` **no carga las clases `@Configuration`**, así que las pruebas seguirán usando la configuración por defecto. Déjalas en rojo por ahora: las arreglas en el Bloque J.

> [!TIP]
> **Punto de control A.** `./mvnw -q compile` termina sin errores. Las pruebas fallan con 401/403, y ya sabes por qué.

### Bloque B · Usuarios, roles y el vendedor de cada venta en Oracle

- [ ] **B1.** Crea `sales-backend/db/05_seguridad.sql`. Copia el archivo completo de la [rama `semana-10`](https://github.com/upeu271/271-LP2-corp-sales/blob/semana-10/sales-backend/db/05_seguridad.sql). Este es su núcleo:

  ```sql
  ALTER SESSION SET CONTAINER = FREEPDB1;

  CREATE TABLE SALES_APP.ROLES (
      ID     NUMBER(19) GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
      NOMBRE VARCHAR2(30 CHAR) NOT NULL,
      CONSTRAINT UK_ROLES_NOMBRE UNIQUE (NOMBRE)
  );

  CREATE TABLE SALES_APP.USUARIOS (
      ID       NUMBER(19) GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
      USERNAME VARCHAR2(50 CHAR)  NOT NULL,
      EMAIL    VARCHAR2(150 CHAR) NOT NULL,
      PASSWORD VARCHAR2(100 CHAR) NOT NULL,
      NOMBRE   VARCHAR2(120 CHAR) NOT NULL,
      -- Oracle 23 tiene tipo BOOLEAN nativo (TRUE/FALSE); Hibernate lo mapea a boolean.
      ACTIVO   BOOLEAN DEFAULT TRUE NOT NULL,
      CONSTRAINT UK_USUARIOS_USERNAME UNIQUE (USERNAME),
      CONSTRAINT UK_USUARIOS_EMAIL    UNIQUE (EMAIL)
  );

  -- Tabla intermedia (@ManyToMany + @JoinTable): la clave primaria es el par (usuario, rol).
  CREATE TABLE SALES_APP.USUARIOS_ROLES (
      ID_USUARIO NUMBER(19) NOT NULL,
      ID_ROL     NUMBER(19) NOT NULL,
      CONSTRAINT PK_USUARIOS_ROLES PRIMARY KEY (ID_USUARIO, ID_ROL),
      CONSTRAINT FK_USUARIOS_ROLES_USUARIO FOREIGN KEY (ID_USUARIO) REFERENCES SALES_APP.USUARIOS (ID),
      CONSTRAINT FK_USUARIOS_ROLES_ROL     FOREIGN KEY (ID_ROL)     REFERENCES SALES_APP.ROLES (ID)
  );

  INSERT INTO SALES_APP.ROLES (ID, NOMBRE) VALUES (1, 'ADMIN');
  INSERT INTO SALES_APP.ROLES (ID, NOMBRE) VALUES (2, 'SUPERVISOR');
  INSERT INTO SALES_APP.ROLES (ID, NOMBRE) VALUES (3, 'VENDEDOR');

  -- Usuarios semilla (SOLO desarrollo): admin / admin123, supervisor / super123, vendedor / vende123
  INSERT INTO SALES_APP.USUARIOS (ID, USERNAME, EMAIL, PASSWORD, NOMBRE) VALUES
      (3, 'vendedor', 'vendedor@minimarket.pe',
       '$2a$10$4qKpXQlctjQT0y7A5kr0C.eGyywxPidEIp2MuQaNjMcMQa5TPxHni', 'Valeria Vendedora');
  -- ... admin (1) y supervisor (2), y los 6 pares de USUARIOS_ROLES
  ```

  | username | contraseña | correo | roles |
  |---|---|---|---|
  | `admin` | `admin123` | admin@minimarket.pe | ADMIN, SUPERVISOR, VENDEDOR |
  | `supervisor` | `super123` | supervisor@minimarket.pe | SUPERVISOR, VENDEDOR |
  | `vendedor` | `vende123` | vendedor@minimarket.pe | VENDEDOR |

- [ ] **B2.** Crea `sales-backend/db/06_ventas_vendedor.sql`. Agregar una columna `NOT NULL` a una tabla **que ya tiene filas** se hace en tres pasos:

  ```sql
  ALTER SESSION SET CONTAINER = FREEPDB1;

  -- 1) La columna se agrega como opcional porque ya hay ventas registradas...
  ALTER TABLE SALES_APP.VENTAS ADD VENDEDOR VARCHAR2(50 CHAR);

  -- 2) ...se completan las ventas de ejemplo de la semana 5...
  UPDATE SALES_APP.VENTAS SET VENDEDOR = 'vendedor'   WHERE ID IN (1, 2, 4, 6);
  UPDATE SALES_APP.VENTAS SET VENDEDOR = 'supervisor' WHERE ID IN (3, 5);
  UPDATE SALES_APP.VENTAS SET VENDEDOR = 'vendedor'   WHERE VENDEDOR IS NULL;

  -- 3) ...y recién entonces se vuelve obligatoria.
  ALTER TABLE SALES_APP.VENTAS MODIFY VENDEDOR NOT NULL;

  CREATE INDEX SALES_APP.IX_VENTAS_VENDEDOR ON SALES_APP.VENTAS (VENDEDOR);

  COMMIT;
  ```

- [ ] **B3.** Tu volumen de Oracle ya existe, así que los scripts nuevos **no** se ejecutan solos. Aplícalos a mano:

  ```bash
  cd sales-backend
  docker exec -i sales-oracle sqlplus -s / as sysdba < db/05_seguridad.sql
  docker exec -i sales-oracle sqlplus -s / as sysdba < db/06_ventas_vendedor.sql
  ```

```mermaid
erDiagram
    USUARIOS ||--o{ USUARIOS_ROLES : tiene
    ROLES ||--o{ USUARIOS_ROLES : "asignado a"
    USUARIOS {
        NUMBER ID PK
        VARCHAR2 USERNAME UK
        VARCHAR2 EMAIL UK
        VARCHAR2 PASSWORD "hash BCrypt"
        VARCHAR2 NOMBRE
        BOOLEAN ACTIVO
    }
    ROLES {
        NUMBER ID PK
        VARCHAR2 NOMBRE UK
    }
    USUARIOS_ROLES {
        NUMBER ID_USUARIO PK, FK
        NUMBER ID_ROL PK, FK
    }
    VENTAS {
        NUMBER ID PK
        VARCHAR2 VENDEDOR "username, sin FK"
    }
```

> [!TIP]
> **Punto de control B.** Conéctate como `SALES_APP` y ejecuta `SELECT USERNAME, SUBSTR(PASSWORD, 1, 7) FROM USUARIOS;`. Deben salir 3 filas que empiezan con `$2a$10$`. `SELECT ID, VENDEDOR FROM VENTAS;` muestra las 6 ventas con `vendedor` o `supervisor`.

### Bloque C · `Usuario`, `Rol` y el puente con Spring Security

- [ ] **C1.** `seguridad/package-info.java` declara el módulo nuevo y sus dependencias permitidas:

  ```java
  /**
   * Módulo de seguridad (semana 10): usuarios, roles, inicio de sesión y emisión/validación de JWT.
   * Los demás módulos NO dependen de este: solo leen el usuario autenticado a través de Spring Security.
   */
  @org.springframework.modulith.ApplicationModule(
          displayName = "Seguridad",
          allowedDependencies = {"exception"})
  package pe.edu.upeu.sales.seguridad;
  ```

- [ ] **C2.** `usuario/entity/Rol.java` (`ROLES`: `ID`, `NOMBRE` de 30) y `usuario/entity/Usuario.java`. La relación muchos a muchos tiene **un solo dueño** (`Usuario`, el que lleva `@JoinTable`):

  ```java
  @Entity
  @Table(name = "USUARIOS")
  @Getter
  @Setter
  @NoArgsConstructor
  public class Usuario {
      @Id
      @GeneratedValue(strategy = GenerationType.IDENTITY)
      @Column(name = "ID")
      private Long id;

      /** Nombre de inicio de sesión; es el "sub" (subject) del JWT. */
      @Column(name = "USERNAME", nullable = false, unique = true, length = 50)
      private String username;

      @Column(name = "EMAIL", nullable = false, unique = true, length = 150)
      private String email;

      /** Hash BCrypt ("$2a$10$..."), nunca la contraseña en texto plano. */
      @Column(name = "PASSWORD", nullable = false, length = 100)
      private String password;

      @Column(name = "NOMBRE", nullable = false, length = 120)
      private String nombre;

      /** Un usuario desactivado no puede iniciar sesión ni renovar su token. */
      @Column(name = "ACTIVO", nullable = false)
      private boolean activo = true;

      @ManyToMany
      @JoinTable(name = "USUARIOS_ROLES",
              joinColumns = @JoinColumn(name = "ID_USUARIO"),
              inverseJoinColumns = @JoinColumn(name = "ID_ROL"))
      private Set<Rol> roles = new HashSet<>();
  }
  ```

- [ ] **C3.** Repositorios. `@ManyToMany` es `LAZY`, así que los métodos que se usan fuera de la transacción piden los roles **en el mismo SELECT** con `@EntityGraph`:

  ```java
  public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

      @EntityGraph(attributePaths = "roles")
      Optional<Usuario> findByUsername(String username);

      /** Para el login: se acepta el username o el correo. */
      @EntityGraph(attributePaths = "roles")
      Optional<Usuario> findByUsernameOrEmail(String username, String email);

      boolean existsByUsernameIgnoreCase(String username);

      boolean existsByEmailIgnoreCase(String email);
  }
  ```

  ```java
  public interface RolRepository extends JpaRepository<Rol, Long> {
      List<Rol> findByNombreIn(Collection<String> nombres);
  }
  ```

- [ ] **C4.** `usuario/service/UsuarioDetailsService.java`: el **puente** entre tu tabla y Spring Security. Solo se usa en el login; en las demás peticiones manda el JWT, no la base de datos.

  ```java
  @Service
  @RequiredArgsConstructor
  public class UsuarioDetailsService implements UserDetailsService {
      private final UsuarioRepository usuarioRepository;

      @Override
      @Transactional(readOnly = true)
      public UserDetails loadUserByUsername(String usernameOEmail) {
          var usuario = usuarioRepository.findByUsernameOrEmail(usernameOEmail, usernameOEmail)
                  .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + usernameOEmail));

          return User.withUsername(usuario.getUsername())          // siempre el username, aunque entre con el correo
                  .password(usuario.getPassword())
                  .roles(usuario.getRoles().stream().map(Rol::getNombre).toArray(String[]::new))   // ROLE_*
                  .disabled(!usuario.isActivo())
                  .build();
      }
  }
  ```

- [ ] **C5.** `config/AutenticacionConfig.java`: el `AuthenticationManager` del login. Está **separado** de `SecurityConfig` para que las pruebas web puedan importar las reglas sin necesitar la base de datos.

  ```java
  @Configuration
  public class AutenticacionConfig {

      @Bean
      public AuthenticationManager authenticationManager(UserDetailsService usuarioDetailsService,
                                                         PasswordEncoder passwordEncoder) {
          DaoAuthenticationProvider provider = new DaoAuthenticationProvider(usuarioDetailsService);
          provider.setPasswordEncoder(passwordEncoder);
          return new ProviderManager(provider);
      }
  }
  ```

> [!NOTE]
> `DaoAuthenticationProvider` revisa si el usuario está **desactivado antes** de comparar la contraseña, y convierte `UsernameNotFoundException` en `BadCredentialsException`. Por eso, en el log, `noexiste` también aparece como `causa=BadCredentialsException`.

### Bloque D · Claves RSA, propiedades y `JwtService`

- [ ] **D1.** `config/JwtProperties.java`:

  ```java
  @ConfigurationProperties(prefix = "sales.jwt")
  public record JwtProperties(
          @DefaultValue("sales-backend") String issuer,
          @DefaultValue("15") long expiracionMinutos,
          @DefaultValue("480") long refreshExpiracionMinutos,
          Resource clavePrivada,
          Resource clavePublica) {
  }
  ```

- [ ] **D2.** En `application.yml`, bajo el `sales:` que ya existe (semana 5):

  ```yaml
    jwt:
      # Quién emite el token (claim "iss"); el backend rechaza tokens de otro emisor.
      issuer: sales-backend
      # Vida del accessToken (corta: si lo roban, sirve poco tiempo) y del refreshToken (más larga).
      expiracion-minutos: 15
      refresh-expiracion-minutos: 480
  ```

  Y en `application-dev.yml`:

  ```yaml
  sales:
    jwt:
      # SOLO DESARROLLO: par RSA guardado en el repositorio para que los tokens sobrevivan a los reinicios
      # de DevTools. Cualquiera que clone el repo puede firmar tokens con esta clave.
      clave-privada: classpath:keys/dev-private.pem
      clave-publica: classpath:keys/dev-public.pem
  ```

- [ ] **D3.** Las claves. Copia `src/main/resources/keys/dev-private.pem` y `dev-public.pem` de la [rama `semana-10`](https://github.com/upeu271/271-LP2-corp-sales/tree/semana-10/sales-backend/src/main/resources/keys), o genera tu propio par con OpenSSL:

  ```bash
  mkdir -p src/main/resources/keys
  openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:2048 -out src/main/resources/keys/dev-private.pem
  openssl pkey -in src/main/resources/keys/dev-private.pem -pubout -out src/main/resources/keys/dev-public.pem
  ```

> [!CAUTION]
> Si generas tu propio par, tu `kid` será distinto de `Zj4Uk8N7...` y los tokens de tus compañeros no servirán en tu backend (ni los tuyos en el de ellos). Eso es justamente lo que demuestra la firma. Y recuerda: **esta clave privada queda en Git**. En producción se usa otra, fuera del repositorio: `SALES_JWT_CLAVEPRIVADA=file:/ruta/private.pem` (semana 13).

- [ ] **D4.** `config/JwtKeyConfig.java`: el par de claves, el **encoder** (firma) y el **decoder** (verifica cada petición):

  ```java
  @Slf4j
  @Configuration
  @EnableConfigurationProperties(JwtProperties.class)
  public class JwtKeyConfig {

      /** Claim propio que distingue el token de acceso del de renovación. */
      public static final String CLAIM_TIPO = "tipo";
      public static final String TIPO_ACCESS = "access";
      public static final String TIPO_REFRESH = "refresh";

      @Bean
      public RSAKey rsaKey(JwtProperties props) throws Exception {
          RSAPublicKey publica;
          RSAPrivateKey privada;
          if (props.clavePrivada() != null && props.clavePublica() != null) {
              privada = leer(props.clavePrivada(), true);     // RsaKeyConverters.pkcs8()
              publica = leer(props.clavePublica(), false);    // RsaKeyConverters.x509()
              log.warn("JWT: claves leídas de {} y {}. Si son las de desarrollo del repositorio, NO las uses en producción.",
                      props.clavePrivada().getDescription(), props.clavePublica().getDescription());
          } else {
              // ... genera un par de 2048 bits en memoria (WARN: los tokens mueren al reiniciar)
          }
          return new RSAKey.Builder(publica)
                  .privateKey(privada)
                  .keyIDFromThumbprint()   // "kid" estable: el mismo par siempre da el mismo id
                  .build();
      }

      /** Firma (login y refresh). */
      @Bean
      public JwtEncoder jwtEncoder(RSAKey rsaKey) {
          return new NimbusJwtEncoder(new ImmutableJWKSet<>(new JWKSet(rsaKey)));
      }

      /** Verifica el token de CADA petición protegida: firma, exp/nbf (±60 s), iss y tipo=access. */
      @Bean
      public JwtDecoder jwtDecoder(RSAKey rsaKey, JwtProperties props) throws Exception {
          NimbusJwtDecoder decoder = NimbusJwtDecoder.withPublicKey(rsaKey.toRSAPublicKey()).build();
          decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
                  JwtValidators.createDefaultWithIssuer(props.issuer()),
                  new JwtClaimValidator<String>(CLAIM_TIPO, TIPO_ACCESS::equals)));   // un refreshToken no sirve aquí
          return decoder;
      }
      // leer(...): ver la rama
  }
  ```

  El decoder usa la clave **pública en memoria** (`withPublicKey`). El backend también publica esa clave en el JWKS, pero no necesita descargársela a sí mismo por HTTP.

- [ ] **D5.** `auth/service/JwtService.java`: arma los claims y firma.

  ```java
  @Service
  public class JwtService {
      private final JwtEncoder jwtEncoder;
      private final RSAKey rsaKey;
      private final JwtProperties props;
      private final NimbusJwtDecoder refreshDecoder;

      public JwtService(JwtEncoder jwtEncoder, RSAKey rsaKey, JwtProperties props) throws JOSEException {
          this.jwtEncoder = jwtEncoder;
          this.rsaKey = rsaKey;
          this.props = props;
          // Decoder propio para refreshTokens: misma firma y emisor, pero exige tipo=refresh.
          this.refreshDecoder = NimbusJwtDecoder.withPublicKey(rsaKey.toRSAPublicKey()).build();
          this.refreshDecoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
                  JwtValidators.createDefaultWithIssuer(props.issuer()),
                  new JwtClaimValidator<String>(CLAIM_TIPO, TIPO_REFRESH::equals)));
      }

      public String generarAccessToken(Usuario usuario) {
          List<String> roles = usuario.getRoles().stream().map(Rol::getNombre).sorted().toList();
          JwtClaimsSet claims = base(usuario, Duration.ofMinutes(props.expiracionMinutos()), TIPO_ACCESS)
                  .claim("email", usuario.getEmail())
                  .claim("nombre", usuario.getNombre())
                  .claim("realm_access", Map.of("roles", roles))
                  .build();
          return firmar(claims);
      }

      public String generarRefreshToken(Usuario usuario) {
          JwtClaimsSet claims = base(usuario, Duration.ofMinutes(props.refreshExpiracionMinutos()), TIPO_REFRESH)
                  .id(UUID.randomUUID().toString())   // "jti"
                  .build();
          return firmar(claims);
      }

      public Jwt validarRefreshToken(String refreshToken) {
          return refreshDecoder.decode(refreshToken);   // JwtException si no sirve
      }

      public long getExpiracionSegundos() {
          return Duration.ofMinutes(props.expiracionMinutos()).toSeconds();
      }

      private JwtClaimsSet.Builder base(Usuario usuario, Duration vida, String tipo) {
          Instant ahora = Instant.now();
          return JwtClaimsSet.builder()
                  .issuer(props.issuer())              // iss
                  .subject(usuario.getUsername())      // sub
                  .issuedAt(ahora)                     // iat
                  .expiresAt(ahora.plus(vida))         // exp
                  .claim(CLAIM_TIPO, tipo);
      }

      private String firmar(JwtClaimsSet claims) {
          JwsHeader header = JwsHeader.with(SignatureAlgorithm.RS256).keyId(rsaKey.getKeyID()).build();
          return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
      }
  }
  ```

> [!TIP]
> **Punto de control D.** `./mvnw -q compile` sin errores. Todavía no arranques: sin `SecurityConfig` rige la configuración por defecto, que no sabe nada de tus tokens.

### Bloque E · DTO, `AuthService` y `AuthController`

- [ ] **E1.** DTO en `auth/dto/` (todos `record`):

  ```java
  /** "username" acepta el nombre de usuario o el correo. */
  public record LoginRequest(
          @NotBlank(message = "El usuario es obligatorio") String username,
          @NotBlank(message = "La contraseña es obligatoria") String password) {
  }

  public record RefreshRequest(@NotBlank(message = "El refreshToken es obligatorio") String refreshToken) {
  }

  public record TokenResponse(String accessToken, String tokenType, long expiresIn, String refreshToken,
                              UsuarioResponse usuario) {
  }

  /** Datos públicos del usuario (nunca el hash de la contraseña). */
  public record UsuarioResponse(Long id, String username, String email, String nombre, boolean activo,
                                List<String> roles) {
  }
  ```

  `RegistroRequest` valida `username` con `@Pattern("[a-z0-9._-]{3,50}")`, `email` con `@Email`, `password` con `@Size(min = 8, max = 72)` y `roles` con `@NotEmpty`. Cópialo de la rama.

- [ ] **E2.** `AuthServiceImpl.login`: **cualquier** fallo de autenticación se convierte en el mismo mensaje.

  ```java
  static final String CREDENCIALES_INVALIDAS = "Usuario o contraseña incorrectos";

  @Override
  @Transactional(readOnly = true)
  public TokenResponse login(LoginRequest request) {
      Authentication autenticado;
      try {
          // DaoAuthenticationProvider: busca al usuario y compara la contraseña con el hash BCrypt
          autenticado = authenticationManager.authenticate(
                  UsernamePasswordAuthenticationToken.unauthenticated(request.username(), request.password()));
      } catch (AuthenticationException ex) {
          log.warn("Login fallido usuario={} causa={}", request.username(), ex.getClass().getSimpleName());
          throw new BadCredentialsException(CREDENCIALES_INVALIDAS, ex);
      }
      Usuario usuario = usuarioRepository.findByUsername(autenticado.getName()).orElseThrow();
      log.info("Login correcto usuario={}", usuario.getUsername());
      return emitirTokens(usuario);
  }

  @Override
  @Transactional(readOnly = true)
  public TokenResponse refresh(RefreshRequest request) {
      Jwt refresh;
      try {
          refresh = jwtService.validarRefreshToken(request.refreshToken());
      } catch (JwtException ex) {
          throw new BadCredentialsException("refreshToken inválido o vencido: " + ex.getMessage(), ex);
      }
      Usuario usuario = usuarioRepository.findByUsername(refresh.getSubject())
              .filter(Usuario::isActivo)
              .orElseThrow(() -> new BadCredentialsException("El usuario ya no existe o está desactivado"));
      return emitirTokens(usuario);   // roles leídos de nuevo de la base de datos
  }

  private TokenResponse emitirTokens(Usuario usuario) {
      return new TokenResponse(jwtService.generarAccessToken(usuario), "Bearer",
              jwtService.getExpiracionSegundos(), jwtService.generarRefreshToken(usuario), toResponse(usuario));
  }
  ```

  `registrar` responde 409 si el username o el correo ya existen y 400 si algún rol no existe, y guarda `passwordEncoder.encode(request.password())`. `obtener(username)` sirve para `/auth/me`. Cópialos de la rama.

- [ ] **E3.** `AuthController` (`/api/v1/auth`) y `JwksController`:

  ```java
  @Tag(name = "Autenticación", description = "Inicio de sesión con JWT, renovación del token y usuarios")
  @RestController
  @RequestMapping("/api/v1/auth")
  @RequiredArgsConstructor
  public class AuthController {
      private final AuthService authService;

      @SecurityRequirements   // público: sin candado en Swagger
      @PostMapping("/login")
      public TokenResponse login(@Valid @RequestBody LoginRequest request) {
          return authService.login(request);
      }

      @SecurityRequirements
      @PostMapping("/refresh")
      public TokenResponse refresh(@Valid @RequestBody RefreshRequest request) {
          return authService.refresh(request);
      }

      /** authentication.getName() es el claim "sub" del token (el username). */
      @GetMapping("/me")
      public UsuarioResponse me(Authentication authentication) {
          return authService.obtener(authentication.getName());
      }

      @PostMapping("/registro")
      @ResponseStatus(HttpStatus.CREATED)
      public UsuarioResponse registrar(@Valid @RequestBody RegistroRequest request) {
          return authService.registrar(request);
      }
  }
  ```

  ```java
  @Tag(name = "Autenticación")
  @RestController
  @RequiredArgsConstructor
  public class JwksController {
      private final RSAKey rsaKey;

      @SecurityRequirements
      @GetMapping("/.well-known/jwks.json")
      public Map<String, Object> jwks() {
          return new JWKSet(rsaKey.toPublicJWK()).toJSONObject();   // toPublicJWK() descarta la parte privada
      }
  }
  ```

- [ ] **E4.** En `GlobalExceptionHandler`, el 401 de un login o refresh fallido (estas excepciones sí se lanzan **dentro** de un controller):

  ```java
  @ExceptionHandler(AuthenticationException.class)
  public ResponseEntity<Map<String, Object>> handleAuthentication(AuthenticationException ex,
                                                                  HttpServletRequest request) {
      return construir(HttpStatus.UNAUTHORIZED, ex.getMessage(), request);
  }
  ```

### Bloque F · `SecurityConfig`: stateless, reglas por rol y respuestas 401/403

- [ ] **F1.** `config/RespuestaErrorJson.java` escribe `{timestamp, status, error, message, path}` directamente en la respuesta, porque los 401/403 nacen en un **filtro** y `@RestControllerAdvice` no los ve. Cópialo de la rama.

- [ ] **F2.** Los dos manejadores **delegan primero** en los de Spring, que ponen la cabecera estándar `WWW-Authenticate` (RFC 6750), y después escriben el cuerpo:

  ```java
  @RequiredArgsConstructor
  public class JsonAuthenticationEntryPoint implements AuthenticationEntryPoint {
      private final BearerTokenAuthenticationEntryPoint cabecera = new BearerTokenAuthenticationEntryPoint();
      private final ObjectMapper objectMapper;

      @Override
      public void commence(HttpServletRequest request, HttpServletResponse response,
                           AuthenticationException ex) throws IOException {
          cabecera.commence(request, response, ex);   // 401 + WWW-Authenticate
          String mensaje = ex instanceof OAuth2AuthenticationException oauth
                  ? "Token inválido o vencido: " + oauth.getError().getDescription()
                  : "Debes iniciar sesión: envía el token en la cabecera Authorization: Bearer <token>";
          RespuestaErrorJson.escribir(objectMapper, request, response, HttpStatus.UNAUTHORIZED, mensaje);
      }
  }
  ```

  `JsonAccessDeniedHandler` hace lo mismo con `BearerTokenAccessDeniedHandler` y el mensaje `"El usuario '" + usuario + "' no tiene permiso para esta operación"`, donde `usuario` es el `getName()` de la autenticación.

- [ ] **F3.** `config/SecurityConfig.java`:

  ```java
  @Configuration
  @Import(JwtKeyConfig.class)
  public class SecurityConfig {

      private static final String[] CATALOGO = {"/api/v1/productos/**", "/api/v1/categorias/**"};

      /** Rutas donde se IGNORA la cabecera Authorization (ver bearerTokenResolver). */
      private static final Set<String> SIN_BEARER = Set.of("/api/v1/auth/login", "/api/v1/auth/refresh");

      @Bean
      public PasswordEncoder passwordEncoder() {
          return new BCryptPasswordEncoder();
      }

      /** Del claim realm_access.roles = ["SUPERVISOR","VENDEDOR"] a ROLE_SUPERVISOR y ROLE_VENDEDOR. */
      @Bean
      public JwtAuthenticationConverter jwtAuthenticationConverter() {
          JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
          converter.setJwtGrantedAuthoritiesConverter(jwt -> {
              Map<String, Object> realmAccess = jwt.getClaimAsMap("realm_access");
              Object roles = realmAccess == null ? null : realmAccess.get("roles");
              if (!(roles instanceof Collection<?> lista)) {
                  return List.<GrantedAuthority>of();
              }
              return lista.stream()
                      .map(rol -> (GrantedAuthority) new SimpleGrantedAuthority("ROLE_" + rol))
                      .toList();
          });
          return converter;   // el "name" de la autenticación sigue siendo el claim "sub"
      }

      @Bean
      public BearerTokenResolver bearerTokenResolver() {
          DefaultBearerTokenResolver porDefecto = new DefaultBearerTokenResolver();
          return request -> SIN_BEARER.contains(request.getRequestURI()) ? null : porDefecto.resolve(request);
      }

      @Bean
      public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                     JwtAuthenticationConverter jwtAuthenticationConverter,
                                                     BearerTokenResolver bearerTokenResolver,
                                                     ObjectMapper objectMapper) throws Exception {
          var entryPoint = new JsonAuthenticationEntryPoint(objectMapper);     // 401
          var accessDenied = new JsonAccessDeniedHandler(objectMapper);        // 403

          http
                  .csrf(AbstractHttpConfigurer::disable)
                  .cors(Customizer.withDefaults())   // reutiliza CorsConfig (semana 5)
                  .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                  .authorizeHttpRequests(auth -> auth
                          // Públicos
                          .requestMatchers(HttpMethod.POST, "/api/v1/auth/login", "/api/v1/auth/refresh").permitAll()
                          .requestMatchers(HttpMethod.GET, "/.well-known/jwks.json").permitAll()
                          .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                          .requestMatchers("/actuator/health", "/actuator/health/**").permitAll()
                          .requestMatchers("/error").permitAll()
                          // Administración
                          .requestMatchers("/actuator/**").hasRole("ADMIN")
                          .requestMatchers(HttpMethod.POST, "/api/v1/auth/registro").hasRole("ADMIN")
                          // Catálogo: leer cualquiera con sesión; escribir solo ADMIN
                          .requestMatchers(HttpMethod.GET, CATALOGO).authenticated()
                          .requestMatchers(CATALOGO).hasRole("ADMIN")
                          // Ventas
                          .requestMatchers(HttpMethod.GET, "/api/v1/ventas/reporte", "/api/v1/ventas/top-productos")
                                  .hasAnyRole("SUPERVISOR", "ADMIN")
                          .requestMatchers(HttpMethod.PATCH, "/api/v1/ventas/*/anular").hasAnyRole("SUPERVISOR", "ADMIN")
                          .requestMatchers(HttpMethod.POST, "/api/v1/ventas").hasAnyRole("VENDEDOR", "SUPERVISOR", "ADMIN")
                          // Todo lo demás (GET /ventas, /auth/me, /hello...): basta con un token válido
                          .anyRequest().authenticated())
                  .oauth2ResourceServer(oauth2 -> oauth2
                          .bearerTokenResolver(bearerTokenResolver)
                          .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter))
                          .authenticationEntryPoint(entryPoint)
                          .accessDeniedHandler(accessDenied))
                  .exceptionHandling(ex -> ex
                          .authenticationEntryPoint(entryPoint)
                          .accessDeniedHandler(accessDenied));
          return http.build();
      }
  }
  ```

> [!IMPORTANT]
> **¿Por qué un `BearerTokenResolver` si login y refresh ya son `permitAll()`?** Porque `permitAll()` **no basta**. El `BearerTokenAuthenticationFilter` valida **cualquier** `Authorization: Bearer` que llegue **antes** de mirar las reglas de autorización. Sin el resolver, un refresh que trae además el accessToken vencido (justo lo que hará un interceptor ingenuo en la semana 11) respondía **401 `Jwt expired at ...`**, y lo mismo pasaba con `/auth/login`. El resolver devuelve `null` en esas dos rutas: para el filtro, no hay token que validar.

- [ ] **F4.** Arranca la aplicación:

  ```bash
  ./mvnw spring-boot:run
  ```

  En el log aparece la advertencia de las claves:

  ```text
  WARN  p.e.u.s.s.config.JwtKeyConfig - JWT: claves leídas de class path resource [keys/dev-private.pem] y class path resource [keys/dev-public.pem]. Si son las de desarrollo del repositorio, NO las uses en producción.
  ```

> [!TIP]
> **Punto de control F.** Inicia sesión:
>
> ```bash
> curl -s -w '\nHTTP %{http_code}\n' -X POST http://localhost:8080/api/v1/auth/login \
>   -H 'Content-Type: application/json' -d '{"username":"vendedor","password":"vende123"}'
> ```
>
> ```text
> {"accessToken":"eyJraWQiOiJaajRVazhON2x…","tokenType":"Bearer","expiresIn":900,"refreshToken":"eyJraWQiOiJaajRVazhON2x…","usuario":{"id":3,"username":"vendedor","email":"vendedor@minimarket.pe","nombre":"Valeria Vendedora","activo":true,"roles":["VENDEDOR"]}}
> HTTP 200
> ```
>
> Y sin token:
>
> ```bash
> curl -s -i 'http://localhost:8080/api/v1/productos?size=2'
> ```
>
> ```text
> HTTP/1.1 401
> WWW-Authenticate: Bearer resource_metadata="http://localhost:8080/.well-known/oauth-protected-resource"
> X-Content-Type-Options: nosniff
> X-XSS-Protection: 0
> Cache-Control: no-cache, no-store, max-age=0, must-revalidate
> Pragma: no-cache
> Expires: 0
> X-Frame-Options: DENY
> Content-Type: application/json;charset=UTF-8
>
> {"timestamp":"2026-12-07T22:59:16.213578Z","status":401,"error":"Unauthorized","message":"Debes iniciar sesión: envía el token en la cabecera Authorization: Bearer <token>","path":"/api/v1/productos"}
> ```
>
> Fíjate en que todavía **no** sale `X-Trace-ID`. Lo arreglas en el Bloque H.

### Bloque G · El token en acción: 200, 401 y 403 con `curl`

- [ ] **G1.** Guarda los tokens en variables (necesitas `jq`; si no lo tienes, copia el valor a mano):

  ```bash
  login() { curl -s -X POST http://localhost:8080/api/v1/auth/login -H 'Content-Type: application/json' \
    -d "{\"username\":\"$1\",\"password\":\"$2\"}"; }
  TOKEN_V=$(login vendedor vende123 | jq -r .accessToken)
  REFRESH_V=$(login vendedor vende123 | jq -r .refreshToken)
  TOKEN_S=$(login supervisor super123 | jq -r .accessToken)
  TOKEN_A=$(login admin admin123 | jq -r .accessToken)
  ```

- [ ] **G2.** Lee el token **sin ninguna clave** (prueba de que base64url no es cifrado):

  ```bash
  node -e 'const [h,p]=process.argv[1].split(".");console.log(Buffer.from(h,"base64url").toString());console.log(Buffer.from(p,"base64url").toString())' "$TOKEN_V"
  ```

  ```text
  {"kid":"Zj4Uk8N7loH6zBC6U5ohKSHddXtUkQaj3Wk3s0bTOWU","alg":"RS256"}
  {"sub":"vendedor","tipo":"access","realm_access":{"roles":["VENDEDOR"]},"iss":"sales-backend","exp":1796685280,"iat":1796684380,"nombre":"Valeria Vendedora","email":"vendedor@minimarket.pe"}
  ```

  También puedes pegarlo en el decodificador de la explicación interactiva.

- [ ] **G3.** Con token, **200**:

  ```bash
  curl -s 'http://localhost:8080/api/v1/productos?size=2' -H "Authorization: Bearer $TOKEN_V"
  curl -s http://localhost:8080/api/v1/auth/me -H "Authorization: Bearer $TOKEN_V"
  ```

  ```text
  {"content":[{"id":1,"nombre":"Agua mineral 625 ml","precio":1.5,"stock":120,"categoria":{"id":1,"nombre":"Bebidas"}},{"id":2,"nombre":"Gaseosa 1.5 L",...}],"page":0,"size":2,"totalElements":8,"totalPages":4,"first":true,"last":false}
  {"id":3,"username":"vendedor","email":"vendedor@minimarket.pe","nombre":"Valeria Vendedora","activo":true,"roles":["VENDEDOR"]}
  ```

- [ ] **G4.** Rol insuficiente, **403**. El token es válido y el backend sabe **quién** eres:

  ```bash
  curl -s -i -X PATCH http://localhost:8080/api/v1/ventas/1/anular -H "Authorization: Bearer $TOKEN_V"
  ```

  ```text
  HTTP/1.1 403
  WWW-Authenticate: Bearer error="insufficient_scope", error_description="The request requires higher privileges than provided by the access token.", error_uri="https://tools.ietf.org/html/rfc6750#section-3.1"
  Content-Type: application/json;charset=UTF-8

  {"timestamp":"2026-12-07T22:59:41.670369Z","status":403,"error":"Forbidden","message":"El usuario 'vendedor' no tiene permiso para esta operación","path":"/api/v1/ventas/1/anular"}
  ```

  Prueba también: `GET /api/v1/ventas/reporte?desde=2026-12-01&hasta=2026-12-07` con `$TOKEN_V` (403) y con `$TOKEN_S` (200, `"cantidadVentas":2,"totalVendido":87.1`); `POST /api/v1/productos` con `$TOKEN_S` (403 para `'supervisor'`); `GET /actuator/metrics` con `$TOKEN_V` (403).

- [ ] **G5.** El token manipulado del reto de arranque. Arma `TOKEN_FALSO` con el header original, el payload cambiado a `"roles":["ADMIN"]` (en base64url) y la firma original:

  ```bash
  P=$(node -e 'const p=JSON.parse(Buffer.from(process.argv[1].split(".")[1],"base64url"));p.realm_access.roles=["ADMIN"];console.log(Buffer.from(JSON.stringify(p)).toString("base64url"))' "$TOKEN_V")
  TOKEN_FALSO="$(cut -d. -f1 <<< "$TOKEN_V").$P.$(cut -d. -f3 <<< "$TOKEN_V")"
  curl -s -i -X POST http://localhost:8080/api/v1/productos -H "Authorization: Bearer $TOKEN_FALSO" \
    -H 'Content-Type: application/json' -d '{"nombre":"Yogurt","precio":7.2,"stock":30,"categoriaId":1}'
  ```

  ```text
  HTTP/1.1 401
  WWW-Authenticate: Bearer error="invalid_token", error_description="An error occurred while attempting to decode the Jwt: Signed JWT rejected: Invalid signature", error_uri="https://tools.ietf.org/html/rfc6750#section-3.1", resource_metadata="http://localhost:8080/.well-known/oauth-protected-resource"

  {"timestamp":"2026-12-07T22:59:41.644803Z","status":401,"error":"Unauthorized","message":"Token inválido o vencido: An error occurred while attempting to decode the Jwt: Signed JWT rejected: Invalid signature","path":"/api/v1/productos"}
  ```

  Es **401**, no 403: el backend ni siquiera llega a mirar el rol, porque no sabe quién eres. Con `Authorization: Bearer abc.def.ghi` el `error_description` es `Malformed token`. Con `Bearer $REFRESH_V` es `The tipo claim is not valid`: un refreshToken robado no sirve para llamar a la API.

- [ ] **G6.** El token vencido. Detén la app y arráncala con tokens de 1 minuto:

  ```bash
  ./mvnw spring-boot:run -Dspring-boot.run.arguments="--sales.jwt.expiracion-minutos=1"
  ```

  Inicia sesión (`expiresIn` ahora es `60`) y prueba `GET /api/v1/productos` con ese token a los 72 segundos y a los 127 segundos. Lo que pasó en la rama de referencia:

  ```text
  login 23:00:54 UTC -> expiresIn 60 -> exp 23:01:54
  23:02:12 (+72 s, ya vencido)  GET /productos -> HTTP 200    ← ¡todavía funciona!
  23:03:07 (+127 s)             GET /productos -> HTTP 401
  WWW-Authenticate: Bearer error="invalid_token", error_description="An error occurred while attempting to decode the Jwt: Jwt expired at 2026-12-07T23:01:54Z", ...
  {"status":401,"error":"Unauthorized","message":"Token inválido o vencido: An error occurred while attempting to decode the Jwt: Jwt expired at 2026-12-07T23:01:54Z","path":"/api/v1/productos"}
  ```

> [!NOTE]
> El `JwtTimestampValidator` por defecto tolera **60 segundos** de diferencia entre relojes (`clockSkew`), porque el reloj del servidor que firma y el del que verifica nunca son idénticos. Un token vence de verdad en `exp + 60 s`. Para ver el 401, espera más de un minuto después del `exp`.

- [ ] **G7.** Renueva con el refreshToken (en el **cuerpo**):

  ```bash
  curl -s -w '\nHTTP %{http_code}\n' -X POST http://localhost:8080/api/v1/auth/refresh \
    -H 'Content-Type: application/json' -d "{\"refreshToken\":\"$REFRESH_V\"}"
  ```

  ```text
  {"accessToken":"eyJraWQiOiJaajRVazhON2x…","tokenType":"Bearer","expiresIn":900,"refreshToken":"eyJraWQiOiJaajRVazhON2x…","usuario":{"id":3,"username":"vendedor",...,"roles":["VENDEDOR"]}}
  HTTP 200
  ```

  Con un accessToken en lugar del refresh: `401 "refreshToken inválido o vencido: An error occurred while attempting to decode the Jwt: The tipo claim is not valid"`. Con `"basura"`: `401 "... Malformed token"`. Y si agregas `-H "Authorization: Bearer <accessToken vencido>"` al refresh, **igual da 200**, gracias al `BearerTokenResolver`.

- [ ] **G8.** Registra un usuario (solo ADMIN):

  ```bash
  curl -s -w '\nHTTP %{http_code}\n' -X POST http://localhost:8080/api/v1/auth/registro \
    -H "Authorization: Bearer $TOKEN_A" -H 'Content-Type: application/json' \
    -d '{"username":"cajero2","email":"cajero2@minimarket.pe","nombre":"Carlos Cajero","password":"cajero123","roles":["VENDEDOR"]}'
  ```

  | Caso | Respuesta real |
  |---|---|
  | Con `$TOKEN_S` | `403 "El usuario 'supervisor' no tiene permiso para esta operación"` |
  | Con `$TOKEN_A` | `201 {"id":4,"username":"cajero2",...,"roles":["VENDEDOR"]}` |
  | Otra vez `cajero2` | `409 "Ya existe el usuario 'cajero2'"` |
  | `"roles":["CAJERO"]` | `400 "Rol desconocido: CAJERO (valores permitidos: ADMIN, SUPERVISOR, VENDEDOR)"` |

  Después, `cajero2` puede iniciar sesión con su username **o** con `cajero2@minimarket.pe`.

> [!TIP]
> **Punto de control G.** Puedes explicar, para cada `curl`, por qué la respuesta es 200, 401 o 403, y qué cabecera `WWW-Authenticate` la acompaña. El log muestra `Login correcto usuario=vendedor` y, para un login fallido, `Login fallido usuario=vendedor causa=BadCredentialsException`.

### Bloque H · Trazabilidad: `X-Trace-ID` en los 401 y un 404 sin stack trace

- [ ] **H1.** En el Punto de control F el 401 salía **sin `X-Trace-ID`**, y su línea de log, sin traceId. `CorrelationIdFilter` (semana 2) es un `@Component` con el orden por defecto (el último), y la cadena de Spring Security (orden `-100`) corta la petición **antes** de llegar a él. Ponlo primero:

  ```java
  @Component
  @Order(Ordered.HIGHEST_PRECEDENCE)   // antes que Spring Security: los 401/403 también llevan X-Trace-ID
  public class CorrelationIdFilter extends OncePerRequestFilter {
  ```

  Ahora: `curl -s -i http://localhost:8080/api/v1/productos` → `HTTP/1.1 401` con `X-Trace-ID: 1cfc44e8-fe78-4ff2-be05-cc5eb02cc119`.

- [ ] **H2.** Con token, una ruta que no existe devolvía **un 404 con el stack trace completo** (`"trace":"org.springframework.web.servlet.resource.NoResourceFoundException: No static resource api/v1/noexiste ..."`, unas 60 líneas). Es el mismo problema que el 405 de la semana 9. Agrega a `GlobalExceptionHandler`:

  ```java
  @ExceptionHandler(NoResourceFoundException.class)
  public ResponseEntity<Map<String, Object>> handleNoResource(NoResourceFoundException ex,
                                                              HttpServletRequest request) {
      return construir(HttpStatus.NOT_FOUND, "No existe la ruta " + request.getMethod() + " "
              + request.getRequestURI(), request);
  }
  ```

> [!TIP]
> **Punto de control H.** `curl -s http://localhost:8080/api/v1/noexiste -H "Authorization: Bearer $TOKEN_V"` → `{"timestamp":"...","status":404,"error":"Not Found","message":"No existe la ruta GET /api/v1/noexiste","path":"/api/v1/noexiste"}`.

### Bloque I · Cada venta sabe quién la registró

- [ ] **I1.** En `Venta`, el campo nuevo:

  ```java
  /**
   * Username de quien registró la venta. Sale del token (claim "sub"), NUNCA del cuerpo
   * de la petición: si viniera en el JSON, cualquiera podría registrar ventas a nombre de otro.
   */
  @Column(name = "VENDEDOR", nullable = false, length = 50)
  private String vendedor;
  ```

- [ ] **I2.** `VentaResponse` agrega `String vendedor` después de `total`. El mapper lo copia.
- [ ] **I3.** `VentaService.crear(VentaRequest request, String vendedor)`, y en `VentaServiceImpl`, `venta.setVendedor(vendedor)` y el log `Venta registrada id={} vendedor={} lineas={} total={}`.
- [ ] **I4.** En `VentaController`, Spring inyecta la autenticación construida a partir del JWT:

  ```java
  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public VentaResponse crear(@Valid @RequestBody VentaRequest request, Authentication authentication) {
      // getName() = claim "sub" (username)
      return ventaService.crear(request, authentication.getName());
  }
  ```

> [!TIP]
> **Punto de control I.**
>
> ```bash
> curl -s -w '\nHTTP %{http_code}\n' -X POST http://localhost:8080/api/v1/ventas -H "Authorization: Bearer $TOKEN_V" \
>   -H 'Content-Type: application/json' -d '{"detalles":[{"productoId":1,"cantidad":2},{"productoId":2,"cantidad":1}]}'
> ```
>
> ```text
> {"id":7,"fecha":"2026-12-07T17:59:41.73819","estado":"REGISTRADA","total":9.9,"vendedor":"vendedor","detalles":[{"productoId":1,"nombreProducto":"Agua mineral 625 ml","cantidad":2,"precioUnitario":1.5,"subtotal":3.0},{"productoId":2,"nombreProducto":"Gaseosa 1.5 L","cantidad":1,"precioUnitario":6.9,"subtotal":6.9}]}
> HTTP 201
> ```
>
> En el log: `Venta registrada id=7 vendedor=vendedor lineas=2 total=9.9`. `GET /api/v1/ventas/1` ahora incluye `"vendedor":"vendedor"`. El número de tu venta puede ser mayor que 7 si ya registraste otras (la `CACHE` de la identidad de Oracle, semana 9).

- [ ] **I5.** Swagger: en `OpenApiConfig` agrega el esquema `bearerAuth` para que aparezca el botón **Authorize**:

  ```java
  return new OpenAPI()
          .info(new Info().title("Sistema de Ventas API").version("v1")
                  .description("Contrato REST del backend del sistema de ventas (LP2). "
                          + "Inicia sesión en POST /api/v1/auth/login y pega el accessToken en Authorize."))
          .components(new Components().addSecuritySchemes("bearerAuth", new SecurityScheme()
                  .type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")))
          .addSecurityItem(new SecurityRequirement().addList("bearerAuth"));
  ```

  Abre <http://localhost:8080/swagger-ui.html>, ejecuta el login, copia el `accessToken` y pégalo en **Authorize** (sin escribir `Bearer`). Login, refresh y JWKS no muestran candado gracias a `@SecurityRequirements` vacío. El parámetro `Authentication` de `crear` **no** aparece en el contrato: Spring lo resuelve, no el cliente.

### Bloque J · Las pruebas vuelven a verde

- [ ] **J1.** Crea `src/test/java/pe/edu/upeu/sales/seguridad/TokensDePrueba.java`. `jwt()` (de `spring-security-test`) coloca directamente una autenticación JWT en la petición, **sin firmar ni decodificar** un token real:

  ```java
  public final class TokensDePrueba {

      private TokensDePrueba() {
      }

      public static JwtRequestPostProcessor admin() {
          return usuario("admin", "ADMIN", "SUPERVISOR", "VENDEDOR");
      }

      public static JwtRequestPostProcessor supervisor() {
          return usuario("supervisor", "SUPERVISOR", "VENDEDOR");
      }

      public static JwtRequestPostProcessor vendedor() {
          return usuario("vendedor", "VENDEDOR");
      }

      public static JwtRequestPostProcessor usuario(String username, String... roles) {
          GrantedAuthority[] authorities = Arrays.stream(roles)
                  .map(rol -> new SimpleGrantedAuthority("ROLE_" + rol)).toArray(GrantedAuthority[]::new);
          return jwt()
                  .jwt(token -> token.subject(username)
                          .claim("realm_access", Map.of("roles", List.of(roles))))
                  .authorities(authorities);
      }
  }
  ```

> [!NOTE]
> `jwt()` **no usa** tu `JwtAuthenticationConverter`: por eso las authorities `ROLE_*` se pasan explícitas. Y van como **arreglo** (`GrantedAuthority[]`) porque `authorities(List<SimpleGrantedAuthority>)` no compila (ver ¿Te atascaste?).

- [ ] **J2.** En **cada** prueba `@WebMvcTest` (`HelloControllerTest`, `CorsConfigTest`, `CategoriaControllerTest`, `ProductoControllerTest`, `VentaControllerTest`, `VentaConsultaControllerTest`):

  ```java
  @Import(SecurityConfig.class)   // @WebMvcTest no carga las @Configuration: sin esto rige la seguridad por defecto
  @WebMvcTest(VentaController.class)
  class VentaControllerTest {
  ```

  y agrega `.with(vendedor())`, `.with(supervisor())` o `.with(admin())` a cada `perform`, según lo que pida la regla. Por ejemplo, `patch("/api/v1/ventas/1/anular").with(supervisor())` y `delete("/api/v1/productos/1").with(admin())`. `SecurityConfig` importa `JwtKeyConfig`, así que con un solo `@Import` basta.

- [ ] **J3.** Agrega las pruebas de seguridad. Por ejemplo, en `VentaControllerTest`:

  ```java
  @Test
  void crear_registraLaVentaANombreDelUsuarioDelToken() throws Exception {
      when(ventaService.crear(any(VentaRequest.class), any())).thenReturn(venta);

      mockMvc.perform(post("/api/v1/ventas").contentType(MediaType.APPLICATION_JSON)
                      .content(json(new VentaRequest(List.of(new DetalleVentaRequest(1L, 2))))).with(vendedor()))
              .andExpect(status().isCreated())
              .andExpect(jsonPath("$.vendedor").value("vendedor"));

      verify(ventaService).crear(any(VentaRequest.class), eq("vendedor"));   // el "sub", no el cuerpo
  }

  @Test
  void crear_sinToken_devuelve401() throws Exception {
      mockMvc.perform(post("/api/v1/ventas").contentType(MediaType.APPLICATION_JSON)
                      .content(json(new VentaRequest(List.of(new DetalleVentaRequest(1L, 2))))))
              .andExpect(status().isUnauthorized())
              .andExpect(header().string("WWW-Authenticate", startsWith("Bearer")));

      verifyNoInteractions(ventaService);
  }

  @Test
  void anular_comoVendedor_devuelve403() throws Exception {
      mockMvc.perform(patch("/api/v1/ventas/1/anular").with(vendedor()))
              .andExpect(status().isForbidden())
              .andExpect(jsonPath("$.message").value("El usuario 'vendedor' no tiene permiso para esta operación"));

      verifyNoInteractions(ventaService);
  }
  ```

  En `CorsConfigTest`, una prueba importante: el 401 **lleva** `Access-Control-Allow-Origin`. Si no lo llevara, el navegador lo reportaría como error de CORS y la SPA no podría leer el mensaje:

  ```java
  @Test
  void peticionSinToken_devuelve401ConCabecerasCors() throws Exception {
      mockMvc.perform(get("/api/v1/productos").header(HttpHeaders.ORIGIN, "http://localhost:4200"))
              .andExpect(status().isUnauthorized())
              .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "http://localhost:4200"));
  }
  ```

- [ ] **J4.** Copia de la rama las pruebas nuevas del módulo: `AuthControllerTest` (13, con `@WebMvcTest({AuthController.class, JwksController.class})`, incluida `refresh_conUnBearerVencidoOInvalido_igualFunciona`), `JwtServiceTest` (5, sin Spring: firma y valida tokens reales, incluido uno con `exp` en el pasado) y `AuthIntegracionTest` (4, con Oracle: login → token real → endpoint protegido).
- [ ] **J5.** Actualiza las pruebas de servicio a la firma nueva, `crear(request, "vendedor")`, y en `VentaRepositoryReporteTest` agrega `setVendedor("vendedor")` a las ventas de prueba.
- [ ] **J6.** Corre todo, con Oracle encendido:

  ```bash
  ./mvnw verify
  ```

> [!TIP]
> **Punto de control J.** `Tests run: 107, Failures: 0, Errors: 0, Skipped: 0` y `BUILD SUCCESS` (75 de la semana 9 + 32 nuevas). `ModularityTests` pasa con el módulo nuevo `seguridad`: solo depende de `exception`, y `ventas` no depende de él.

### Bloque K · El frontend de la semana 9 se queda afuera (y está bien)

- [ ] **K1.** Con el backend de esta semana corriendo, abre la SPA de la semana 9 (`cd sales-frontend && npx ng serve`, <http://localhost:4200>) y recorre Productos, Categorías, Ventas y Reporte.

  > ![Pantalla Productos de la SPA con la alerta roja "Debes iniciar sesión: envía el token en la cabecera Authorization: Bearer <token>" y la tabla vacía "0 de 0"](img/semana-10/01-spa-productos-401.png)

  > ![Pantalla Reporte de ventas de la SPA con la misma alerta de "Debes iniciar sesión" y sin datos](img/semana-10/03-spa-reporte-401.png)

  En la pestaña Network, **todas** las peticiones (`GET /api/v1/categorias`, `/productos/stock-bajo`, `/productos?page=0&size=10&sort=id,asc`, `/ventas`, `/ventas/reporte`, `/ventas/top-productos`) responden **401**. En la consola solo aparece `Failed to load resource: the server responded with a status of 401 ()` por cada una, sin ninguna excepción de Angular.

> [!NOTE]
> **Es lo esperado.** La SPA todavía no tiene pantalla de login ni envía el token. La semana 11 agrega el login, un interceptor que pone `Authorization: Bearer` y renueva con el refreshToken, y guards por rol. Fíjate en que el mensaje **se ve**: el 401 lleva `Access-Control-Allow-Origin` (la prueba de `CorsConfigTest`) y la SPA muestra su `message` como en cualquier otro error. Y el preflight `OPTIONS` pasa **sin token** (`HTTP/1.1 200` con `Access-Control-Allow-Headers: authorization`), porque el navegador nunca manda `Authorization` en el preflight.

## 🆘 ¿Te atascaste?

<details>
<summary><b>Agregué Spring Security y fallan todas las pruebas web: <code>expected:&lt;200&gt; but was:&lt;401&gt;</code> y <code>expected:&lt;204&gt; but was:&lt;403&gt;</code></b></summary>

Es lo que pasó en la rama de referencia con **las 57** pruebas `@WebMvcTest`. `@WebMvcTest` no carga tus clases `@Configuration`, así que rige la seguridad por defecto de Spring Boot: todo autenticado y **CSRF activo**. Por eso un `DELETE` sin token da **403** (falta el token CSRF; no es un problema de rol). El preflight de `CorsConfigTest` también daba 401, porque la cadena por defecto no tiene CORS. Solución: `@Import(SecurityConfig.class)` en cada prueba web y `.with(vendedor())`/`.with(admin())` de `TokensDePrueba` (Bloque J).
</details>

<details>
<summary><b><code>no suitable method found for authorities(java.util.List&lt;SimpleGrantedAuthority&gt;)</code></b></summary>

`jwt().authorities(...)` acepta `Collection<GrantedAuthority>` o un arreglo (varargs). Una `List<SimpleGrantedAuthority>` **no es** una `Collection<GrantedAuthority>`: los genéricos de Java son invariantes, aunque `SimpleGrantedAuthority` implemente `GrantedAuthority`. Pasa un `GrantedAuthority[]` (`.toArray(GrantedAuthority[]::new)`), como en `TokensDePrueba`.
</details>

<details>
<summary><b>La prueba esperaba <code>WWW-Authenticate: Bearer</code> y llegó <code>Bearer resource_metadata="http://localhost/.well-known/oauth-protected-resource"</code></b></summary>

Spring Security 7 agrega `resource_metadata` (RFC 9728) y publica `/.well-known/oauth-protected-resource` sin que configures nada (`{"resource":"http://localhost:8080","bearer_methods_supported":["header"],...}`). Compara con `startsWith("Bearer")` (Hamcrest), no con igualdad exacta.
</details>

<details>
<summary><b><code>/auth/refresh</code> (¡y hasta <code>/auth/login</code>!) responden <code>401 "Jwt expired at ..."</code> aunque son <code>permitAll()</code></b></summary>

La petición trae `Authorization: Bearer <accessToken vencido>`. El `BearerTokenAuthenticationFilter` valida cualquier Bearer presente **antes** de mirar las reglas de autorización, así que `permitAll()` nunca llega a evaluarse. En la rama de referencia, antes del arreglo: `401 {"message":"Token inválido o vencido: ... Jwt expired at 2026-12-07T23:01:54Z","path":"/api/v1/auth/refresh"}`. Solución: el `BearerTokenResolver` que devuelve `null` en login y refresh (Bloque F). Después: `200`. Para la semana 11: aun así, el interceptor **no debería** mandar el Bearer a `/auth/*`.
</details>

<details>
<summary><b>Los 401/403 salen sin <code>X-Trace-ID</code> y sus logs sin traceId</b></summary>

`CorrelationIdFilter` corre **después** de la cadena de Spring Security (orden `-100`), que corta la petición antes de llegar a él. Con token sí salía la cabecera; sin token, no. Solución: `@Order(Ordered.HIGHEST_PRECEDENCE)` (Bloque H).
</details>

<details>
<summary><b>Una ruta inexistente responde 404 con un <code>"trace"</code> de 60 líneas</b></summary>

Nadie atrapaba `NoResourceFoundException` y respondía el `/error` de Spring Boot, que con DevTools incluye el stack trace. Agrega el handler del Bloque H: `404 "No existe la ruta GET /api/v1/noexiste"`. (`/error` está en `permitAll` como precaución, para que un error interno no se convierta en 401.)
</details>

<details>
<summary><b>Mi token "vencido" sigue funcionando</b></summary>

No es un error: `JwtTimestampValidator` tolera **60 s** de diferencia de relojes. Con `expiracion-minutos=1`, a los 72 s del login `GET /productos` daba **200**; a los 127 s, `401 Jwt expired at 2026-12-07T23:01:54Z`. Para probar el vencimiento, espera `exp + 60 s`, o en una prueba crea un token con `exp` en el pasado (como `JwtServiceTest.tokenVencido_esRechazado`, que usa una hora atrás).
</details>

<details>
<summary><b><code>IllegalArgumentException: Unable to convert claim 'iss' of type 'class java.lang.String' to URL.</code></b></summary>

`jwt.getIssuer()` devuelve un `URL`, y `"sales-backend"` no es una URL. En las pruebas léelo con `jwt.getClaimAsString("iss")`. La validación `JwtValidators.createDefaultWithIssuer("sales-backend")` sí funciona, porque compara texto.
</details>

<details>
<summary><b><code>ORA-01400: no se puede realizar una inserción NULL en ("SALES_APP"."VENTAS"."VENDEDOR")</code></b></summary>

Aplicaste `06_ventas_vendedor.sql` y la columna ya es `NOT NULL`. Pasó en `VentaRepositoryReporteTest`, que arma ventas a mano: agrégales `setVendedor("vendedor")`. Si te pasa en `POST /ventas`, revisa que el controller pase `authentication.getName()` y que `VentaServiceImpl` haga `venta.setVendedor(vendedor)`.
</details>

<details>
<summary><b>Quiero generar un hash BCrypt fuera de Spring y sale <code>NoClassDefFoundError: org/apache/commons/logging/LogFactory</code></b></summary>

`java -cp spring-security-crypto-7.0.6.jar Gen.java` no basta: `BCryptPasswordEncoder` también necesita `commons-logging-1.3.6.jar` en el classpath (ambos están en `~/.m2/repository`). Lo más simple es no hacerlo a mano: inicia sesión como `admin` y usa `POST /api/v1/auth/registro`, que guarda el hash por ti.
</details>

<details>
<summary><b>El login responde 401 "Usuario o contraseña incorrectos" con la contraseña correcta</b></summary>

Revisa en este orden: (1) que corriste `05_seguridad.sql` en tu volumen (`SELECT USERNAME FROM SALES_APP.USUARIOS`); (2) que `ACTIVO` es `TRUE`, porque un usuario desactivado recibe el mismo mensaje a propósito; (3) que el hash empieza con `$2a$10$` y no lo editaste a mano. El log dice `Login fallido usuario=... causa=...` con la excepción original (`BadCredentialsException`, `DisabledException`).
</details>

<details>
<summary><b>En producción configuré <code>SALES_JWT_CLAVE_PRIVADA</code> y la app sigue usando la clave de desarrollo (o genera una en memoria)</b></summary>

Para `@ConfigurationProperties`, el nombre canónico de `sales.jwt.clave-privada` es `clavePrivada`, y la variable de entorno es **`SALES_JWT_CLAVEPRIVADA`** (sin guion entre CLAVE y PRIVADA). Lo mismo para `SALES_JWT_CLAVEPUBLICA`. (Esto no se probó en ejecución en la rama; lo verás en la semana 13.)
</details>

## 🏆 Retos por niveles

### 🥉 Básico · El supervisor corrige precios

El supervisor debe poder **editar** un producto (`PUT /api/v1/productos/{id}`), pero no crearlo ni eliminarlo. Cambia la regla y agrega dos pruebas en `ProductoControllerTest`: `PUT` como supervisor → 200 y `DELETE` como supervisor → 403.

<details>
<summary>Pista</summary>

Las reglas se evalúan en orden y gana la primera que coincide. Si pones tu regla **después** de `.requestMatchers(CATALOGO).hasRole("ADMIN")`, nunca se evalúa.
</details>

<details>
<summary>Solución</summary>

En `SecurityConfig`, **antes** de la regla general del catálogo:

```java
.requestMatchers(HttpMethod.GET, CATALOGO).authenticated()
.requestMatchers(HttpMethod.PUT, "/api/v1/productos/*").hasAnyRole("SUPERVISOR", "ADMIN")
.requestMatchers(CATALOGO).hasRole("ADMIN")
```

```java
@Test
void actualizar_comoSupervisor_devuelve200() throws Exception {
    when(productoService.actualizar(eq(1L), any())).thenReturn(respuesta);   // usa los datos de tu prueba de PUT
    mockMvc.perform(put("/api/v1/productos/1").contentType(MediaType.APPLICATION_JSON)
                    .content(json).with(supervisor()))
            .andExpect(status().isOk());
}

@Test
void eliminar_comoSupervisor_devuelve403() throws Exception {
    mockMvc.perform(delete("/api/v1/productos/1").with(supervisor()))
            .andExpect(status().isForbidden());
    verifyNoInteractions(productoService);
}
```

Adapta `actualizar`, `respuesta` y `json` a los nombres de tu `ProductoControllerTest` de la semana 2. Con `curl`: `PUT` con `$TOKEN_S` → 200; `DELETE` con `$TOKEN_S` → 403 `El usuario 'supervisor' no tiene permiso para esta operación`.
</details>

### 🥈 Intermedio · Desactivar un usuario (y entender qué significa *stateless*)

Agrega `PATCH /api/v1/auth/usuarios/{id}/desactivar` (solo ADMIN) que pone `ACTIVO = FALSE`. Después demuestra, con `curl`, tres cosas: el usuario ya no puede iniciar sesión, su refreshToken ya no sirve, y **su accessToken sigue funcionando** hasta que vence.

<details>
<summary>Pista</summary>

El login ya revisa `disabled(!activo)` y el refresh ya filtra con `.filter(Usuario::isActivo)`. Solo te falta el endpoint, y una regla para que no caiga en `anyRequest().authenticated()`.
</details>

<details>
<summary>Solución</summary>

`AuthService` y `AuthServiceImpl`:

```java
@Override
@Transactional
public UsuarioResponse desactivar(Long id) {
    Usuario usuario = usuarioRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: " + id));
    usuario.setActivo(false);   // dirty checking: UPDATE al hacer commit
    log.info("Usuario desactivado username={}", usuario.getUsername());
    return toResponse(usuario);
}
```

`AuthController`:

```java
@PatchMapping("/usuarios/{id}/desactivar")
public UsuarioResponse desactivar(@PathVariable Long id) {
    return authService.desactivar(id);
}
```

`SecurityConfig`, junto a la regla de registro:

```java
.requestMatchers(HttpMethod.PATCH, "/api/v1/auth/usuarios/*/desactivar").hasRole("ADMIN")
```

Prueba: haz login como `cajero2` (guarda su access y su refresh), desactívalo con `$TOKEN_A` y luego:

- Login de `cajero2` → `401 "Usuario o contraseña incorrectos"` (el mismo mensaje de siempre).
- Refresh con su refreshToken → `401 "El usuario ya no existe o está desactivado"`.
- `GET /api/v1/productos` con su accessToken → **200** hasta 15 min (+60 s) después de emitido.

Ese último punto es el precio de no tener sesión: el backend no consulta Oracle en cada petición, así que no se entera de la desactivación hasta la siguiente renovación. Por eso el accessToken dura poco.
</details>

### 🥇 Avanzado · Cerrar sesión de verdad: refreshToken de un solo uso

Hoy un refreshToken robado sirve 8 horas, todas las veces que se quiera. Implementa: (1) **rotación**, de modo que cada refreshToken se pueda usar **una sola vez** (el refresh entrega uno nuevo y el anterior queda revocado), y (2) `POST /api/v1/auth/logout`, que revoca el refreshToken recibido.

<details>
<summary>Pista</summary>

El refreshToken ya tiene un identificador único: el claim `jti`. Basta con recordar qué `jti` se revocaron hasta su `exp`. Para empezar puede ser en memoria; para varias instancias del backend, una tabla.
</details>

<details>
<summary>Solución</summary>

Un registro de revocados en el módulo `seguridad` (versión en memoria, suficiente para una instancia):

```java
@Component
public class RefreshRevocados {
    private final Map<String, Instant> revocados = new ConcurrentHashMap<>();   // jti -> exp

    /** true si estaba vigente y se acaba de revocar; false si ya estaba revocado (reutilización). */
    public boolean revocar(String jti, Instant exp) {
        revocados.values().removeIf(vence -> vence.isBefore(Instant.now()));   // limpieza simple
        return revocados.putIfAbsent(jti, exp) == null;
    }
}
```

En `AuthServiceImpl.refresh`, después de validar la firma y antes de emitir los tokens nuevos:

```java
if (!refreshRevocados.revocar(refresh.getId(), refresh.getExpiresAt())) {
    log.warn("refreshToken reutilizado jti={} usuario={}", refresh.getId(), refresh.getSubject());
    throw new BadCredentialsException("refreshToken ya utilizado o revocado");
}
```

Y `logout`:

```java
@SecurityRequirements
@PostMapping("/logout")
@ResponseStatus(HttpStatus.NO_CONTENT)
public void logout(@Valid @RequestBody RefreshRequest request) {
    authService.logout(request);   // valida el refresh y llama a refreshRevocados.revocar(jti, exp)
}
```

Agrega `/api/v1/auth/logout` a `SIN_BEARER` y a la regla `permitAll` de login y refresh. Prueba: el mismo refreshToken dos veces → `200` y luego `401 "refreshToken ya utilizado o revocado"`; después de `logout` → `401`. Limitación: en memoria se pierde al reiniciar y no se comparte entre instancias. La versión seria es una tabla `REFRESH_REVOCADOS(JTI, EXPIRA)` con un borrado periódico de los vencidos.
</details>

## ✅ Autoevaluación

<details>
<summary><b>1. Un VENDEDOR llama a <code>PATCH /ventas/1/anular</code> y recibe 403. Otra persona llama sin token y recibe 401. ¿Por qué códigos distintos?</b></summary>

El 401 responde "no sé quién eres": no hay token, o el que llegó no sirve (firma, vencimiento, emisor, tipo). El 403 responde "sé quién eres, pero no puedes": el token es válido (`sub=vendedor`), pero la regla `PATCH /api/v1/ventas/*/anular` exige SUPERVISOR o ADMIN. Ante un 401 el cliente debe iniciar sesión o renovar; ante un 403, volver a iniciar sesión no arregla nada. Las cabeceras lo dicen: `error="invalid_token"` frente a `error="insufficient_scope"`.
</details>

<details>
<summary><b>2. Si cualquiera puede decodificar el payload, ¿qué impide que alguien cambie su rol a ADMIN?</b></summary>

La firma RS256. Se calcula sobre `header.payload` con la clave **privada**, que solo tiene el backend. Al cambiar el payload, la firma original ya no coincide y el `JwtDecoder` responde `401 "Signed JWT rejected: Invalid signature"`. Para fabricar una firma válida haría falta la clave privada. Por eso la clave de desarrollo del repositorio **no sirve en producción**: cualquiera que la tenga puede firmar un token de ADMIN.
</details>

<details>
<summary><b>3. ¿Por qué RS256 y JWKS en lugar de HS256 con un secreto?</b></summary>

Con HS256 el mismo secreto firma y verifica: todo servicio que verifica también podría fabricar tokens. Con RS256 la privada firma (solo `sales-backend`) y la pública verifica, y se puede publicar sin riesgo en `/.well-known/jwks.json` (sin el campo `d`). El `kid` del header indica con qué clave se firmó, lo que permite rotar claves. Además, el formato (`realm_access.roles`, JWKS) es el de Keycloak, así que mañana se podría cambiar de emisor sin tocar las reglas.
</details>

<details>
<summary><b>4. ¿Para qué sirven dos tokens? ¿Qué pasa si uso el refreshToken como accessToken?</b></summary>

El accessToken va en cada petición y dura 15 min: si lo roban, sirve poco tiempo. El refreshToken dura 8 h, viaja solo a `/auth/refresh` y no lleva roles: al renovar se releen de Oracle, así que un rol quitado o un usuario desactivado se nota a más tardar en 15 min. El claim `tipo` impide mezclarlos: el refreshToken en la API da `401 "The tipo claim is not valid"`, y un accessToken en el refresh, también.
</details>

<details>
<summary><b>5. ¿De dónde sale <code>"vendedor":"vendedor"</code> en la venta y por qué no viene en el JSON del <code>POST</code>?</b></summary>

Del claim `sub` del token: `VentaController.crear` recibe `Authentication` y pasa `authentication.getName()` al servicio, que lo guarda en `VENTAS.VENDEDOR`. Si viniera en el cuerpo, cualquiera podría registrar ventas a nombre de otro, igual que con el precio en la semana 9: **el cliente no es confiable**. La prueba `crear_registraLaVentaANombreDelUsuarioDelToken` lo verifica con `verify(ventaService).crear(any(), eq("vendedor"))`.
</details>

## 🏠 Actividad autónoma (1.5 h)

**Demuestra con evidencia que la API distingue quién eres de lo que puedes hacer.**

Entrega en tu repositorio, en `sales-backend/EVIDENCIAS-semana-10.md`:

- [ ] **Matriz de permisos probada:** una tabla `Endpoint | sin token | vendedor | supervisor | admin` con el código HTTP **que obtuviste con `curl`** para al menos: `GET /productos`, `POST /productos`, `POST /ventas`, `PATCH /ventas/1/anular`, `GET /ventas/reporte`, `POST /auth/registro`, `GET /actuator/metrics`, `GET /actuator/health`. Compárala con la tabla de `SecurityConfig` y explica cualquier diferencia.
- [ ] **Anatomía del token:** el header y el payload decodificados de tu accessToken y de tu refreshToken. Explica cada claim, y calcula `exp - iat` de ambos.
- [ ] **Cuatro 401 distintos:** sin token, token manipulado, `abc.def.ghi` y refreshToken como accessToken. Para cada uno, la línea `WWW-Authenticate` completa y el `message`.
- [ ] **El vencimiento y los 60 s:** con `--sales.jwt.expiracion-minutos=1`, la hora del login, el `exp` decodificado, la hora de un 200 **después** del `exp` y la hora del primer 401. Explica la diferencia.
- [ ] **Trazabilidad:** un 401 con su `X-Trace-ID` y la línea del log con el mismo traceId.
- [ ] **Pruebas:** `Tests run: 107, Failures: 0` y una captura de Swagger con el candado **Authorize** usado.
- [ ] **Para pensar** (un párrafo): un compañero sube la clave privada real de producción al repositorio "por un rato" y la borra en el siguiente commit. ¿Basta con borrarla? ¿Qué tendría que hacer el equipo? (Pista: `git log` y los tokens ya emitidos.)

## 🏁 Cierre

**Ya sé hacer…**

- [ ] Distinguir autenticación de autorización y responder 401 o 403 con la cabecera `WWW-Authenticate` correcta.
- [ ] Explicar las tres partes de un JWT, decodificar su payload y decir qué claims lleva y por qué.
- [ ] Firmar tokens con RS256, verificarlos con la clave pública y publicarla en un JWKS.
- [ ] Guardar contraseñas como hash BCrypt y autenticar con `AuthenticationManager` y un `UserDetailsService` propio.
- [ ] Emitir un accessToken corto y un refreshToken largo, y evitar que se usen uno por otro.
- [ ] Configurar un `SecurityFilterChain` stateless con reglas por rol en el orden correcto.
- [ ] Explicar por qué `permitAll()` no basta para `/auth/refresh` y resolverlo con un `BearerTokenResolver`.
- [ ] Tomar el usuario del token (`Authentication.getName()`) y no del cuerpo de la petición.
- [ ] Probar la seguridad con `@Import(SecurityConfig.class)` y `jwt()` en `@WebMvcTest`.

**Guarda tu avance:**

```bash
git add sales-backend
git commit -m "Semana 10: seguridad con JWT RS256, usuarios, roles y refreshToken"
git push
```

Compara tu trabajo con la solución: `git fetch origin && git diff origin/semana-10 -- sales-backend/src sales-backend/db`.

**La próxima semana:** **seguridad en el frontend**. La SPA que hoy recibe 401 en todas sus pantallas tendrá una pantalla de login, guardará los tokens, los enviará con un **interceptor HTTP** (sin mandarlos a `/auth/*`), renovará el accessToken con el refreshToken cuando venza y usará **guards** para mostrar u ocultar opciones según el rol, por ejemplo, el botón **Anular venta** solo para SUPERVISOR y ADMIN.
