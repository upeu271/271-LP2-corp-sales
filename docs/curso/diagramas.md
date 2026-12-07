# Diagramas del Sistema de Ventas

Esta página reúne los diagramas del sistema **completo**, tal como queda al final del curso. Cada guía semanal tiene,
además, sus propios diagramas de clases y de secuencia con lo que se construye esa semana.

> [!NOTE]
> Los nombres de clases, métodos, tablas y rutas son los reales del código de las ramas `semana-NN`.
> Los diagramas están escritos en [Mermaid](https://mermaid.js.org/): GitHub y el sitio del curso los dibujan solos.

## Índice

1. [Vista de módulos](#1-vista-de-módulos)
2. [Modelo de datos (Oracle)](#2-modelo-de-datos-oracle)
3. [Diagrama de clases · backend](#3-diagrama-de-clases--backend)
4. [Diagrama de clases · frontend](#4-diagrama-de-clases--frontend)
5. [Secuencia · iniciar sesión](#5-secuencia--iniciar-sesión)
6. [Secuencia · registrar una venta](#6-secuencia--registrar-una-venta)
7. [Secuencia · anular una venta](#7-secuencia--anular-una-venta)
8. [Secuencia · token vencido y renovación](#8-secuencia--token-vencido-y-renovación)
9. [Secuencia · caché de categorías](#9-secuencia--caché-de-categorías)
10. [Despliegue](#10-despliegue)
11. [En qué semana nace cada pieza](#11-en-qué-semana-nace-cada-pieza)

## 1. Vista de módulos

El backend es un monolito modular (Spring Modulith). `ventas` solo usa la **API pública** de `catalogo`
(`ProductoService` y sus DTO, expuestos con `@NamedInterface`), nunca sus entidades ni repositorios.

```mermaid
flowchart LR
  subgraph SPA["sales-frontend (Angular)"]
    direction TB
    CORE["core: auth, guards, interceptores, ApiService"]
    FCAT["features/catalogo"]
    FVEN["features/ventas"]
    FLOG["features/login"]
  end
  subgraph API["sales-backend (Spring Boot)"]
    direction TB
    SEG["seguridad: AuthController, JwtService, SecurityConfig"]
    CAT["catalogo: categorias y productos"]
    VEN["ventas: ventas, detalles, reportes"]
    EXC["exception: GlobalExceptionHandler"]
  end
  DB[("Oracle · esquema SALES_APP")]
  REDIS[("Redis · caché")]

  FLOG -->|"POST /api/v1/auth/login"| SEG
  FCAT -->|"/api/v1/categorias, /api/v1/productos"| CAT
  FVEN -->|"/api/v1/ventas"| VEN
  CORE -.->|"Authorization: Bearer JWT"| SEG
  VEN -->|"ProductoService (API pública)"| CAT
  CAT --> DB
  VEN --> DB
  SEG --> DB
  CAT -.->|"@Cacheable (semana 13)"| REDIS
```

## 2. Modelo de datos (Oracle)

Las tablas se crean con los scripts `sales-backend/db/01…06_*.sql`; Hibernate solo las valida (`ddl-auto: validate`).
`DETALLE_VENTAS` guarda el `ID_PRODUCTO` y una copia del nombre y del precio al momento de la venta;
`VENTAS.VENDEDOR` guarda el `username` del token (no hay FK hacia `USUARIOS`).

```mermaid
erDiagram
  CATEGORIAS ||--o{ PRODUCTOS : "clasifica"
  PRODUCTOS ||--o{ DETALLE_VENTAS : "se vende en"
  VENTAS ||--|{ DETALLE_VENTAS : "contiene"
  USUARIOS ||--o{ USUARIOS_ROLES : "tiene"
  ROLES ||--o{ USUARIOS_ROLES : "asignado a"

  CATEGORIAS {
    NUMBER ID PK
    VARCHAR2 NOMBRE UK
    VARCHAR2 DESCRIPCION
  }
  PRODUCTOS {
    NUMBER ID PK
    VARCHAR2 NOMBRE
    NUMBER PRECIO "CHECK >= 0"
    NUMBER STOCK "CHECK >= 0"
    NUMBER ID_CATEGORIA FK "NOT NULL"
  }
  VENTAS {
    NUMBER ID PK
    TIMESTAMP FECHA
    VARCHAR2 ESTADO "REGISTRADA | ANULADA"
    NUMBER TOTAL
    VARCHAR2 VENDEDOR "username del JWT"
  }
  DETALLE_VENTAS {
    NUMBER ID PK
    NUMBER ID_VENTA FK
    NUMBER ID_PRODUCTO FK
    VARCHAR2 NOMBRE_PRODUCTO
    NUMBER CANTIDAD "CHECK > 0"
    NUMBER PRECIO_UNITARIO
    NUMBER SUBTOTAL
  }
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
    VARCHAR2 NOMBRE "ADMIN | SUPERVISOR | VENDEDOR"
  }
  USUARIOS_ROLES {
    NUMBER ID_USUARIO FK
    NUMBER ID_ROL FK
  }
```

## 3. Diagrama de clases · backend

Entidades, servicios y controladores de los tres módulos. Los DTO de entrada/salida (`*Request`, `*Response`) y los
mappers de MapStruct se omiten para que el diagrama sea legible; aparecen en las guías de cada semana.

```mermaid
classDiagram
  direction LR

  namespace catalogo {
    class Categoria {
      -Long id
      -String nombre
      -String descripcion
    }
    class Producto {
      -Long id
      -String nombre
      -BigDecimal precio
      -Integer stock
    }
    class CategoriaService {
      <<interface>>
      +listar() List~CategoriaResponse~
      +obtener(Long id) CategoriaResponse
      +crear(CategoriaRequest r) CategoriaResponse
      +actualizar(Long id, CategoriaRequest r) CategoriaResponse
      +eliminar(Long id) void
    }
    class ProductoService {
      <<interface>>
      +buscar(String q, Long categoriaId, Pageable p) PaginaResponse~ProductoResponse~
      +obtener(Long id) ProductoResponse
      +crear(ProductoRequest r) ProductoResponse
      +actualizar(Long id, ProductoRequest r) ProductoResponse
      +eliminar(Long id) void
      +listarStockBajo(int umbral) List~ProductoResponse~
      +descontarStock(Long id, Integer cantidad) void
      +reponerStock(Long id, Integer cantidad) void
    }
    class CategoriaController
    class ProductoController
    class CategoriaRepository {
      <<interface>>
    }
    class ProductoRepository {
      <<interface>>
    }
  }

  namespace ventas {
    class Venta {
      -Long id
      -LocalDateTime fecha
      -EstadoVenta estado
      -BigDecimal total
      -String vendedor
      +agregarDetalle(DetalleVenta d) void
    }
    class DetalleVenta {
      -Long id
      -Long productoId
      -String nombreProducto
      -Integer cantidad
      -BigDecimal precioUnitario
      -BigDecimal subtotal
    }
    class EstadoVenta {
      <<enumeration>>
      REGISTRADA
      ANULADA
    }
    class VentaService {
      <<interface>>
      +buscar(EstadoVenta e, LocalDate desde, LocalDate hasta) List~VentaResponse~
      +obtener(Long id) VentaResponse
      +crear(VentaRequest r, String vendedor) VentaResponse
      +anular(Long id) VentaResponse
      +reporte(LocalDate desde, LocalDate hasta) VentaReporte
      +topProductos(LocalDate desde, LocalDate hasta, int limite) List~ProductoVendido~
    }
    class VentaController
    class VentaRepository {
      <<interface>>
    }
  }

  namespace seguridad {
    class Usuario {
      -Long id
      -String username
      -String email
      -String password
      -String nombre
      -boolean activo
    }
    class Rol {
      -Long id
      -String nombre
    }
    class AuthService {
      <<interface>>
      +login(LoginRequest r) TokenResponse
      +refresh(RefreshRequest r) TokenResponse
      +obtener(String username) UsuarioResponse
      +registrar(RegistroRequest r) UsuarioResponse
    }
    class JwtService
    class AuthController
    class SecurityConfig
  }

  Categoria "1" <-- "*" Producto : categoria
  Venta "1" *-- "1..*" DetalleVenta : detalles
  Venta --> EstadoVenta
  Usuario "*" --> "*" Rol : roles

  CategoriaController --> CategoriaService
  ProductoController --> ProductoService
  VentaController --> VentaService
  AuthController --> AuthService
  CategoriaService ..> CategoriaRepository
  ProductoService ..> ProductoRepository
  VentaService ..> VentaRepository
  VentaService ..> ProductoService : API pública de catalogo
  AuthService ..> JwtService
  DetalleVenta ..> Producto : productoId (sin FK de objeto)
  Venta ..> Usuario : vendedor = username
```

## 4. Diagrama de clases · frontend

La SPA está organizada en `core` (infraestructura transversal), `shared` (piezas reutilizables), `layout` y `features`.

```mermaid
classDiagram
  direction LR
  class AuthService {
    +usuario Signal
    +roles Signal
    +autenticado Signal
    +login(credenciales) Observable
    +refrescar() Observable
    +logout(returnUrl) void
    +tieneRol(roles) boolean
  }
  class authInterceptor {
    <<HttpInterceptorFn>>
    Bearer solo hacia apiBaseUrl
    401 → refrescar() → reintento
  }
  class traceIdInterceptor {
    <<HttpInterceptorFn>>
    X-Trace-ID
  }
  class errorInterceptor {
    <<HttpInterceptorFn>>
    status 0 y 5xx → aviso
  }
  class authGuard {
    <<CanActivateFn>>
  }
  class rolGuard {
    <<CanActivateChildFn>>
    data.roles
  }
  class SiTieneRol {
    <<Directive>>
  }
  class ApiService {
    +url(ruta) string
  }
  class CategoriaService
  class ProductoService {
    +buscar(filtro) Observable~Pagina~
  }
  class VentaService {
    +crear(request) Observable~Venta~
    +anular(id) Observable~Venta~
    +reporte(desde, hasta) Observable~VentaReporte~
  }
  class Login
  class Layout
  class CategoriaList
  class CategoriaForm
  class ProductoList
  class ProductoForm
  class VentaForm {
    FormArray de lineas
    total computed
  }
  class VentaList
  class VentaDetalle
  class VentaReporteComponent

  authInterceptor ..> AuthService
  authGuard ..> AuthService
  rolGuard ..> AuthService
  SiTieneRol ..> AuthService
  Login ..> AuthService
  Layout ..> AuthService
  CategoriaService ..> ApiService
  ProductoService ..> ApiService
  VentaService ..> ApiService
  CategoriaList ..> CategoriaService
  CategoriaForm ..> CategoriaService
  ProductoList ..> ProductoService
  ProductoForm ..> ProductoService
  ProductoForm ..> CategoriaService
  VentaForm ..> VentaService
  VentaForm ..> ProductoService : autocomplete
  VentaList ..> VentaService
  VentaDetalle ..> VentaService
  VentaReporteComponent ..> VentaService
```

## 5. Secuencia · iniciar sesión

```mermaid
sequenceDiagram
  autonumber
  actor U as Usuario
  participant L as Login (SPA)
  participant AS as AuthService (SPA)
  participant AC as AuthController
  participant AUS as AuthServiceImpl
  participant DB as Oracle
  participant JS as JwtService

  U->>L: usuario y contraseña
  L->>AS: login(credenciales)
  AS->>AC: POST /api/v1/auth/login
  AC->>AUS: login(LoginRequest)
  AUS->>DB: buscar usuario + roles
  alt credenciales incorrectas o usuario inactivo
    AUS-->>AC: BadCredentialsException
    AC-->>AS: 401 "Usuario o contraseña incorrectos"
    AS-->>L: error → mensaje en el formulario
  else credenciales correctas (BCrypt)
    AUS->>JS: generar accessToken (15 min) y refreshToken (8 h)
    JS-->>AUS: JWT firmados con RS256
    AUS-->>AC: TokenResponse
    AC-->>AS: 200 {accessToken, refreshToken, usuario}
    AS->>AS: guardar en sessionStorage y actualizar signals
    AS-->>L: ok
    L->>U: navegar a returnUrl (validado) o /inicio
  end
```

## 6. Secuencia · registrar una venta

```mermaid
sequenceDiagram
  autonumber
  actor V as Vendedor
  participant F as VentaForm (SPA)
  participant I as authInterceptor
  participant SEC as Filtro JWT
  participant VC as VentaController
  participant VS as VentaServiceImpl
  participant PS as ProductoService (catalogo)
  participant DB as Oracle

  V->>F: líneas (producto, cantidad)
  F->>F: subtotales y total con computed
  F->>I: POST /api/v1/ventas
  I->>SEC: + Authorization: Bearer
  SEC->>SEC: firma, exp y rol VENDEDOR/SUPERVISOR/ADMIN
  SEC->>VC: petición autenticada (sub = vendedor)
  VC->>VS: crear(request, vendedor)
  Note over VS,DB: @Transactional: todo o nada
  loop por cada línea
    VS->>PS: obtener(productoId) → precio actual
    VS->>PS: descontarStock(productoId, cantidad)
  end
  alt stock suficiente en todas las líneas
    VS->>DB: INSERT venta + detalles, UPDATE stock (COMMIT)
    VS-->>VC: VentaResponse
    VC-->>F: 201 Created
    F->>V: navegar al detalle de la venta
  else alguna línea sin stock
    PS-->>VS: StockInsuficienteException
    VS-->>DB: ROLLBACK (el stock no cambia)
    VC-->>F: 409 "Stock insuficiente para … disponible N, solicitado M"
    F->>V: mensaje, sin perder lo ingresado
  end
```

## 7. Secuencia · anular una venta

```mermaid
sequenceDiagram
  autonumber
  actor S as Supervisor
  participant VL as VentaList (SPA)
  participant D as ConfirmDialog
  participant VC as VentaController
  participant VS as VentaServiceImpl
  participant PS as ProductoService
  participant DB as Oracle

  S->>VL: Anular venta N
  VL->>D: ¿Confirmas?
  D-->>VL: sí
  VL->>VC: PATCH /api/v1/ventas/N/anular
  Note over VC: requiere SUPERVISOR o ADMIN (si no, 403)
  VC->>VS: anular(N)
  alt la venta no existe
    VS-->>VC: ResourceNotFoundException → 404
  else ya estaba ANULADA
    VS-->>VC: VentaYaAnuladaException → 409
  else REGISTRADA
    loop por cada detalle
      VS->>PS: reponerStock(productoId, cantidad)
    end
    VS->>DB: estado = ANULADA (COMMIT)
    VC-->>VL: 200 venta ANULADA
    VL->>VL: refrescar la lista
  end
```

## 8. Secuencia · token vencido y renovación

```mermaid
sequenceDiagram
  autonumber
  participant C as Componente
  participant I as authInterceptor
  participant AS as AuthService
  participant API as Backend
  C->>I: 3 peticiones a la vez
  I->>API: GET con accessToken vencido
  API-->>I: 401 WWW-Authenticate: Bearer error="invalid_token"
  I->>AS: refrescar() (una sola petición compartida)
  AS->>API: POST /api/v1/auth/refresh {refreshToken}
  alt refreshToken válido
    API-->>AS: 200 tokens nuevos
    AS-->>I: accessToken nuevo
    I->>API: reintento de las 3 peticiones
    API-->>C: 200
  else refreshToken vencido o usuario inactivo
    API-->>AS: 401
    AS->>AS: logout()
    I-->>C: error
    Note over C: navega a /login?returnUrl=… con "Tu sesión expiró"
  end
```

## 9. Secuencia · caché de categorías

```mermaid
sequenceDiagram
  autonumber
  participant CC as CategoriaController
  participant P as Proxy @Cacheable
  participant CS as CategoriaServiceImpl
  participant R as Redis
  participant DB as Oracle
  CC->>P: listar()
  P->>R: GET categorias
  alt fallo (clave ausente)
    R-->>P: (vacío)
    P->>CS: listar()
    CS->>DB: SELECT … FROM categorias
    DB-->>CS: filas
    CS-->>P: List~CategoriaResponse~
    P->>R: SET categorias (con TTL)
  else acierto
    R-->>P: List~CategoriaResponse~
    Note over CS,DB: ni el servicio ni Oracle se ejecutan
  end
  P-->>CC: lista
  Note over P,R: crear, actualizar o eliminar una categoría → @CacheEvict
```

## 10. Despliegue

Así queda la pila de producción que se arma en la semana 13 con Docker Compose.

```mermaid
flowchart LR
  B["Navegador"] -->|"HTTP"| N["frontend · nginx<br/>SPA compilada"]
  N -->|"/api → proxy"| A["backend · Spring Boot<br/>perfil prod"]
  A -->|"JDBC"| O[("oracle<br/>Oracle Free 23")]
  A -->|"caché"| RD[("redis")]
```

## 11. En qué semana nace cada pieza

| Pieza | Semana | Rama |
|---|:---:|---|
| Proyecto, capas, `Categoria`, `Producto` (solo lectura) | 1 | `semana-01` |
| CRUD de productos, validación, `GlobalExceptionHandler`, MapStruct | 2 | `semana-02` |
| `Producto` → `Categoria`, CRUD de categorías, 409, N+1 | 3 | `semana-03` |
| Módulo `ventas`: `Venta` / `DetalleVenta`, transacción y rollback | 4 | `semana-04` |
| Paginación, reportes JPQL, CORS | 5 | `semana-05` |
| SPA Angular: core, layout, categorías | 7 | `semana-07` |
| Productos en la SPA (tabla dependiente) | 8 | `semana-08` |
| Formulario de venta cabecera–detalle, anular, reporte | 9 | `semana-09` |
| Seguridad JWT propia en el backend: `Usuario`, `Rol`, roles | 10 | `semana-10` |
| Login, interceptor con refresh y guards en la SPA | 11 | `semana-11` |
| Caché Redis, perfil prod, Docker | 13 | `semana-13` |
| Pruebas de integración y estabilización | 14 | `semana-14` |
