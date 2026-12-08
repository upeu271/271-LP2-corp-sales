# Lenguaje de Programación II - Producto de Unidad 2

**Plantilla-ejemplo del producto.** La estructura es exigible; el contenido se adapta al dominio del equipo. El ejemplo es el Sistema de Ventas del curso.

## Producto

**Frontend SPA empresarial seguro, conectado al backend, con navegación modular, CRUD de tablas independientes y dependientes, formularios transaccionales, consultas, reportes y control de acceso.**

`sales-frontend`: una SPA en Angular 22 con Angular Material (componentes standalone, signals, rutas *lazy*), organizada en `core/`, `shared/`, `layout/` y `features/`, que consume el `sales-backend` de la Unidad 1. El backend suma el módulo `seguridad` con usuarios, roles y JWT; la SPA suma login, sesión, guards, interceptores y menú por rol. Se evalúa en la [semana 12](../curso/sesiones/semana-12-evaluacion-unidad-2.md) sobre la rama `semana-11`.

## 1. Componentes del producto

**Tabla 1. Componentes mínimos**

| Componente | Rol | Sesión |
|---|---|---|
| Proyecto `sales-frontend` con layout (barra y menú lateral), rutas *lazy*, `ApiService` con `environment.apiBaseUrl`, `traceIdInterceptor` y `errorInterceptor` | Arquitectura de la SPA, navegación y servicios HTTP | S7 · `semana-07` |
| CRUD de categorías con `mat-table`, formulario reactivo y diálogo de confirmación que muestra el 409 | CRUD de una tabla independiente | S7 · `semana-07` |
| CRUD de productos con `mat-select` de categoría, paginación, orden y búsqueda en el servidor, 400 por campo, 404 y 409 | CRUD de una tabla dependiente con listas desplegables y validación de dependencias | S8 · `semana-08` |
| `VentaForm` con `FormArray` de líneas, autocomplete de productos, cálculos con `computed`, validaciones y confirmación; lista, detalle y anulación de ventas; reporte con tarjetas y top 5 | Formulario transaccional cabecera–detalle, consultas y reportes | S9 · `semana-09` |
| Módulo `seguridad` del backend: `USUARIOS`, `ROLES`, BCrypt, `/api/v1/auth/login` y `/refresh`, JWT RS256, `SecurityConfig` *stateless* con reglas por rol, 401/403 en JSON | Backend protegido con usuarios, roles y permisos | S10 · `semana-10` |
| `AuthService` con signals, tokens en `sessionStorage`, `authInterceptor` con *refresh*, `authGuard`, `rolGuard`, `*siTieneRol`, login y `/sin-permiso` | Sesión, rutas protegidas, menú por permisos y manejo de 401/403 | S11 · `semana-11` |
| Pruebas con Vitest en la SPA y pruebas de seguridad (`TokensDePrueba`) en el backend | Pruebas del frontend y de los accesos permitidos y denegados | S7–S11 |

**Figura 1. Producto de la unidad completo**

```mermaid
flowchart TB
    U(["Usuario<br/>ADMIN · SUPERVISOR · VENDEDOR"]) --> LOGIN["Login y AuthService<br/>tokens en sessionStorage"]
    LOGIN --> GUARD["authGuard · rolGuard<br/>menú y botones por rol"]
    GUARD --> LAYOUT["Layout: barra, menú lateral y rutas lazy"]
    LAYOUT --> CAT["Categorías<br/>CRUD independiente"]
    LAYOUT --> PROD["Productos<br/>CRUD dependiente (mat-select de categoría)"]
    LAYOUT --> VEN["Ventas<br/>formulario cabecera–detalle, lista, detalle, anular"]
    LAYOUT --> REP["Reporte<br/>tarjetas y top 5"]
    CAT --> API["ApiService"]
    PROD --> API
    VEN --> API
    REP --> API
    API --> INT["Interceptores<br/>traceId → auth (Bearer, refresh) → error (401/403)"]
    INT -->|"HTTP + JWT"| SEC["Backend: SecurityConfig<br/>JWT RS256 y reglas por rol"]
    SEC --> BE["sales-backend<br/>catalogo · ventas · seguridad"]
    BE --> DB[("Oracle 23 Free")]
```

## 2. Rúbrica de evaluación

**Tabla 2. Rúbrica de evaluación**

| Criterio | Peso | CE / Nivel | A (20 pts) | B (15 pts) | C (10 pts) | D (5 pts) | Calificación obtenida |
|---|---:|---|---|---|---|---|---:|
| 1. Crea la SPA con proyecto frontend, layout, menú bar, sidebar, encabezado, módulos, componentes, rutas, navegación, servicios HTTP y CRUD de una tabla independiente. | 16 | CE023-N2 (parcial) | SPA con layout completo, rutas *lazy* y estructura `core`/`shared`/`features`; servicios HTTP a través de `ApiService`; CRUD de categorías conectado con confirmación y errores del backend visibles. | Estructura y CRUD correctos, con un detalle menor de navegación o de manejo de errores. | CRUD incompleto o URL del backend escritas a mano en los componentes. | La SPA no se conecta al backend. | |
| 2. Implementa CRUD de tablas dependientes mediante selección de datos relacionados, listas desplegables y validación de dependencias. | 16 | CE023-N2 (parcial) | CRUD de productos con la categoría en `mat-select` (envía solo el id); paginación, orden y búsqueda en el servidor; 400 por campo, 404 y 409 de dependencia mostrados tal cual. | CRUD dependiente correcto, con un caso de error o un filtro sin resolver. | Pagina u ordena en el navegador, o no valida la dependencia. | Solo lista productos. | |
| 3. Implementa formularios transaccionales con cabecera–detalle, cálculos, validaciones, confirmación, consultas y reportes. | 16 | CE023-N2 (parcial) | `VentaForm` con líneas dinámicas, cálculos reactivos, validaciones (al menos una línea, cantidad entera, producto no repetido), confirmación y 409 de stock sin perder datos; lista con filtros, detalle, anulación y reporte. | Formulario y reporte funcionan, con una validación o un filtro faltante. | Formulario sin validaciones de detalle o que pierde lo ingresado ante un error. | No implementa el formulario cabecera–detalle. | |
| 4. Protege el backend con usuarios, hash de contraseñas, autenticación JWT, roles, permisos y endpoints protegidos. | 16 | CE023-N2 (parcial) | Contraseñas con BCrypt; login y *refresh* con JWT firmado; `SecurityConfig` *stateless* con reglas por rol; 401 y 403 en JSON uniforme; pruebas de accesos permitidos y denegados en verde. | Seguridad correcta, con una regla por rol o una prueba faltante. | JWT emitido, pero endpoints sensibles sin regla de rol o 401/403 sin formato. | Endpoints sin protección. | |
| 5. Implementa login, sesión, almacenamiento y expiración del token, guards, interceptores, menú por permisos, rutas protegidas y manejo de respuestas 401/403. | 16 | CE023-N2 (parcial) | Login con `returnUrl` seguro; token en `sessionStorage`; `authInterceptor` renueva una sola vez y reintenta; `authGuard` y `rolGuard` en las rutas; menú y botones por rol; 401 y 403 resueltos en un solo lugar. | Funciona, con un detalle menor (por ejemplo, una ruta sin `data.roles`). | Solo se oculta el menú, sin guard por ruta, o el 401 se maneja en cada pantalla. | Sin login funcional. | |
| 6. Sustentación | 20 | CG | Demuestra y explica su aporte individual en vivo, con lenguaje técnico preciso, y responde con argumentos, con el código y la pestaña Network abiertos. | Sustenta con solvencia, con detalles menores de claridad, orden o precisión. | Sustenta con dificultad; duda en partes centrales de su propio código. | No sustenta ni demuestra su aporte individual. | |

Nota final = suma de (`Peso` / 100 × `Puntos de la calificación obtenida`) = ____ / 20.

`CE023-N2 (parcial)` = porción de SPA y seguridad del Nivel 2 de la competencia Programación (complementa la porción de backend de la Unidad 1). `CG` = Competencia General (innovación y solución de problemas).

Esta rúbrica califica el **producto acumulado** (rama `semana-11` más el trabajo del equipo) por los criterios del sílabo. En la semana 12, la calificación del 20 % se registra con la rúbrica de la [guía de la semana 12](../curso/sesiones/semana-12-evaluacion-unidad-2.md#-rúbrica), que aplica estos mismos criterios al caso práctico de la evaluación; allí está la correspondencia criterio por criterio.

**Tabla 3. Subaspectos de la sustentación**

| Subaspecto | Qué observa |
|---|---|
| 1. Aporte individual | Cada integrante demuestra lo que construyó. |
| 2. Comunicación y orden | Claridad, estructura, tiempo y lenguaje técnico. |
| 3. Presentación personal y actitud | Puntualidad, vestimenta adecuada, actitud profesional, honestidad y coherencia con los valores institucionales. |
| 4. Repositorio y estándares | Topics académicos, organización y commits ([guía](index.md)). |
| 5. Sitio del curso / documentación publicada (Jekyll en GitHub Pages) o equivalente | Documentación publicada, navegable y alineada. |
| 6. Pitch o demo ejecutiva | Introducción breve del producto y su avance. |

## 3. Trazabilidad

| Criterio del sílabo (Unidad 2) | Semanas | Ramas | Guías |
|---|---|---|---|
| 1. SPA, layout, navegación, servicios HTTP y CRUD de una tabla independiente | S7 | `semana-07` | [Semana 7](../curso/sesiones/semana-07-arquitectura-spa.md) |
| 2. CRUD de tablas dependientes con listas desplegables y validación de dependencias | S8 | `semana-08` | [Semana 8](../curso/sesiones/semana-08-crud-tablas-dependientes.md) |
| 3. Formularios transaccionales cabecera–detalle, cálculos, validaciones, confirmación, consultas y reportes | S9 | `semana-09` | [Semana 9](../curso/sesiones/semana-09-formulario-cabecera-detalle.md) |
| 4. Backend protegido con usuarios, hash, JWT, roles, permisos y endpoints protegidos | S10 | `semana-10` | [Semana 10](../curso/sesiones/semana-10-seguridad-backend-jwt.md) |
| 5. Login, sesión, token, guards, interceptores, menú por permisos, rutas protegidas y 401/403 | S11 | `semana-11` | [Semana 11](../curso/sesiones/semana-11-seguridad-frontend.md) |
| 6. Sustentación (sílabo, sesión 12, actividad 2) | S12 | `semana-12` | [Semana 12](../curso/sesiones/semana-12-evaluacion-unidad-2.md) |

Los criterios 1 a 5 son literales del [sílabo](../silabo_lp2_2026_2.md) (Unidad 2, criterios de evaluación del producto); el criterio 6 corresponde a "Presentar y sustentar el Frontend SPA seguro integrado al backend" de la sesión 12. Con la malla curricular, los criterios 1 a 5 aportan a **CE023 · Programación** y el criterio 6 a la **Competencia General** ([matriz de competencias](matriz-competencias.md)).
