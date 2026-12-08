# Registro de cambios · Sistema de Ventas (LP2)

Cada semana del curso es una rama `semana-NN` que parte de la anterior. Este archivo resume qué se agregó
en cada una (formato inspirado en [Keep a Changelog](https://keepachangelog.com/es-ES/1.1.0/)).
Backend: `sales-backend/` (Spring Boot 4, Java 21, Oracle). Frontend: `sales-frontend/` (Angular 22).

## Semana 14 · Integración, pruebas y estabilización

### Agregado
- Pruebas de integración HTTP de punta a punta (`@SpringBootTest(webEnvironment = RANDOM_PORT)` +
  `RestTestClient`, contra Oracle): `FlujoVentaIT` (ADMIN crea producto → VENDEDOR vende → 409 por stock →
  SUPERVISOR ve el reporte y anula → stock repuesto) y `ErroresHttpIT` (401/403/404/405/409/415 con formato uniforme).
- Separación de pruebas: `*Test` (unitarias, Surefire, `./mvnw test`, sin Oracle) y `*IT` (integración,
  Failsafe, `./mvnw verify`, `@Tag("integracion")`).
- Cobertura con JaCoCo (`target/site/jacoco/index.html`) y umbral en `verify`: 80 % de líneas y 55 % de ramas.
- Pruebas E2E con Playwright usando el Chrome instalado (`npm run e2e`): sesión por rol, venta, 409 de stock,
  acceso denegado, página no encontrada, cierre de sesión y revisión de accesibilidad con axe-core.
- CI en GitHub Actions (`.github/workflows/ci.yml`, solo en pull requests y a mano): backend con Oracle como
  service container y `./mvnw verify`; frontend con Prettier, tipos de las E2E, Vitest y build.
- `deploy/smoke.sh`: prueba de humo de la pila desplegada (contenedores, salud, login, listados y una venta
  que se anula).
- Página "Página no encontrada" y guard `idValidoGuard` para ids no numéricos.

### Corregido
- `415 Unsupported Media Type` y errores inesperados (`500`) ahora usan el formato `{timestamp, status, error,
  message, path}`; el 500 ya no expone detalles internos y trae el código de traza.
- `/ventas/abc` llamaba a `GET /api/v1/ventas/NaN` y mostraba un mensaje técnico.
- Con el backend caído, nginx devolvía su página HTML 502/504 y la SPA decía "Error interno del servidor":
  ahora responde 503 con el JSON de errores y la SPA muestra "El servidor no está disponible…".
- Accesibilidad: regiones (`header`, `nav`, `main`), un `h1` por pantalla, enlace "Saltar al contenido",
  foco al contenido al cambiar de página, `aria-current` en el menú, nombres accesibles en barras de progreso
  y en las columnas de acciones.

## Semana 13 · Optimización y despliegue

- Caché con Redis (`@Cacheable`/`@CacheEvict`) para categorías y el reporte de ventas, JSON tipado, TTL por
  caché y `CacheErrorHandler` (si Redis cae, la API sigue).
- Perfil `prod` (variables de entorno, Hikari, logs JSON ECS, actuator mínimo) e imágenes Docker multi-etapa
  (backend en JRE no root; frontend en nginx con proxy inverso de `/api`).
- Pila de producción `deploy/compose.yml` (Oracle, Redis, backend, frontend) con healthchecks; solo publica 8088.
- Bundle inicial del frontend de 512 kB a 353 kB (snackbar bajo demanda).

## Semana 12 · Evaluación de la Unidad 2

- Punto de partida de la evaluación (`EVALUACION-U2.md`).

## Semana 11 · Seguridad en el frontend

- Pantalla de login, `AuthService` con signals, tokens en `sessionStorage`.
- Interceptor que agrega el Bearer y renueva el token con el refreshToken ante un 401.
- Guards por sesión y por rol, menú y botones según el rol (`*siTieneRol`), página "Sin permiso".

## Semana 10 · Seguridad con JWT

- Usuarios y roles en Oracle (ADMIN, SUPERVISOR, VENDEDOR) con contraseñas BCrypt.
- JWT propio firmado con RS256 (`/auth/login`, `/auth/refresh`, `/auth/me`, JWKS) y validación como resource server.
- Reglas por rol en `SecurityConfig`; 401/403 con el mismo formato JSON; cada venta guarda su vendedor.

## Semana 9 · Formulario cabecera–detalle

- Anulación de ventas que repone el stock en una transacción (`PATCH /ventas/{id}/anular`, 409 si ya estaba anulada).
- Formulario de venta con `FormArray` y autocomplete, lista con filtros, detalle y reporte con top de productos.

## Semana 8 · CRUD con tablas dependientes

- CRUD de productos en la SPA con paginación en el servidor y `mat-select` de categoría.
- 409 claro al eliminar productos con ventas; el stock decimal se rechaza con 400.

## Semana 7 · Arquitectura de la SPA

- Proyecto Angular con Material, layout, rutas diferidas e interceptores (traza y errores).
- CRUD de categorías con `mat-table`, formulario reactivo y diálogo de confirmación.

## Semana 6 · Evaluación de la Unidad 1

- Punto de partida de la evaluación (`EVALUACION-U1.md`).

## Semana 5 · Consultas, reportes y CORS

- Paginación, orden y búsqueda de productos; productos con stock bajo.
- Filtros de ventas y reportes agregados con proyecciones JPQL; 400 claros ante parámetros inválidos.
- CORS para el frontend en `/api/**`.

## Semana 4 · Operación cabecera–detalle

- Módulo de ventas (Spring Modulith) con cabecera y detalle; descuento de stock transaccional y rollback
  ante stock insuficiente (409).

## Semana 3 · Objetos relacionados

- Relación producto → categoría (obligatoria), CRUD completo de categorías y datos de ejemplo.

## Semana 2 · CRUD de productos

- MapStruct + Lombok, DTO con Bean Validation, manejo global de errores (400/404) y CRUD REST de productos.
- Identificador de traza por petición (`X-Trace-ID`) en los logs.

## Semana 1 · Arquitectura base

- Proyecto Spring Boot 4 con Maven Wrapper, Oracle Free en Docker (`compose-dev.yml`) y JPA.
- Endpoint de verificación, contrato OpenAPI v1 (Swagger UI) y recursos iniciales de categorías y productos.
- Estructura modular verificada con Spring Modulith.
