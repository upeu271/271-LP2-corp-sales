# Lenguaje de Programación II - Producto de Unidad 3

**Plantilla-ejemplo del producto.** La estructura es exigible; el contenido se adapta al dominio del equipo. El ejemplo es el Sistema de Ventas del curso.

## Producto

**Aplicación Full-Stack empresarial integrada, optimizada, monitoreada, estabilizada y preparada para producción, con evidencias y sustentación técnica.**

El Sistema de Ventas completo (`sales-backend` + `sales-frontend`) llevado a producción: caché con Redis, perfil `prod` con logs JSON y Actuator mínimo, imágenes Docker, nginx como única puerta (SPA, caché del navegador y proxy de `/api`) y `deploy/compose.yml` que levanta Oracle, Redis, backend y frontend con un solo comando. Se estabiliza con pruebas unitarias, de integración por HTTP real, E2E con Playwright, cobertura con umbral, prueba de humo y CI. Se demuestra y sustenta en la [semana 15](../curso/sesiones/semana-15-evaluacion-unidad-3.md) sobre la rama `semana-14`; las sustentaciones pendientes pasan a la [semana 16](../curso/sesiones/semana-16-evaluacion-final.md).

## 1. Componentes del producto

**Tabla 1. Componentes mínimos**

| Componente | Rol | Sesión |
|---|---|---|
| Rutas *lazy* (`loadComponent`) y bundle inicial reducido de 503 a 344 kB cargando el snackbar con `import()` | Lazy Loading y Code Splitting | S7 (rutas *lazy*) y S13 · `semana-13` |
| nginx que sirve la SPA con caché del navegador para los archivos con hash y proxy inverso de `/api` | Caché del navegador y un solo origen | S13 · `semana-13` |
| Caché con Redis por módulo (`@Cacheable`/`@CacheEvict`, TTL propio, JSON del tipo exacto, `CacheErrorHandler`) con mediciones antes y después | Caché del servidor cuando corresponde | S13 · `semana-13` |
| Perfil `prod`: variables de entorno, logs JSON de una línea, Actuator con sondas `liveness`/`readiness`, métricas `cache.gets` | Logging y monitoreo básico | S13 · `semana-13` |
| Dockerfile multi-etapa del backend y del frontend, `deploy/compose.yml` con *healthchecks*, secretos del JWT fuera de la imagen y un solo puerto publicado | Buenas prácticas de despliegue | S13 · `semana-13` |
| Listados de productos (y de usuarios en la evaluación U2) paginados, ordenados y filtrados en el servidor con `PaginaResponse` | Paginación de listados de alto volumen | S5 (backend), S8 (SPA) |
| `FlujoVentaIT`: el negocio completo con los tres roles (ADMIN crea, VENDEDOR vende, SUPERVISOR reporta y anula) | Integración funcional de los módulos | S14 · `semana-14` |
| Venta con su vendedor tomado del token (`VENTAS.VENDEDOR`) y `X-Trace-ID` en cada log y respuesta de error | Auditoría: quién hizo qué y trazabilidad de cada petición | S10 y S2, verificada en S14 |
| `*Test` y `*IT` separados, `ErroresHttpIT`, JaCoCo con umbral 80 % / 55 %, E2E con Playwright y axe-core, `deploy/smoke.sh`, CI en GitHub Actions, `CHANGELOG.md` y seis bugs corregidos | Pruebas end-to-end, corrección de errores y estabilización | S14 · `semana-14` |

**Figura 1. Producto de la unidad completo**

```mermaid
flowchart TB
    U(["Navegador"]) -->|"http://localhost:8088"| NG["nginx (frontend)<br/>SPA con rutas lazy · caché del navegador · proxy /api"]
    NG -->|"/api (red interna)"| BE["sales-backend · perfil prod<br/>JWT · módulos catalogo, ventas, seguridad"]
    BE -->|"@Cacheable / @CacheEvict"| RD[("Redis")]
    BE -->|"JPA · @Transactional"| DB[("Oracle 23 Free")]
    BE --> LOG["Logs JSON con X-Trace-ID<br/>Actuator: health, liveness, readiness"]
    subgraph DEPLOY["deploy/compose.yml · un solo comando"]
        NG
        BE
        RD
        DB
    end
    subgraph CALIDAD["Estabilización"]
        T["Unitarias *Test e integración *IT<br/>JaCoCo 80 % / 55 %"]
        E["E2E con Playwright y axe-core"]
        S["deploy/smoke.sh"]
        CI["CI en GitHub Actions"]
    end
    T -.-> BE
    E -.-> NG
    S -.-> DEPLOY
    CI -.-> T
```

## 2. Rúbrica de evaluación

**Tabla 2. Rúbrica de evaluación**

| Criterio | Peso | CE / Nivel | A (20 pts) | B (15 pts) | C (10 pts) | D (5 pts) | Calificación obtenida |
|---|---:|---|---|---|---|---|---:|
| 1. Aplica Lazy Loading, Code Splitting, caché del navegador y Redis cuando corresponda, logging, monitoreo básico y buenas prácticas de despliegue. | 25 | CE023-N2 | Rutas *lazy* y bundle inicial medido; caché del navegador en nginx; cachés de Redis con invalidación correcta y mediciones antes y después; logs JSON y Actuator mínimo; pila de producción en un comando, sin secretos en la imagen y con un solo puerto publicado. | Optimización y despliegue correctos, con una medición, una invalidación secundaria o una variable de entorno faltante. | Caché sin medir o con datos viejos visibles, o Actuator y backend expuestos al público. | La pila de producción no arranca o no hay optimización verificable. | |
| 2. Implementa paginación en listados de alto volumen e integra funcionalmente los módulos de la aplicación. | 25 | CE023-N2 | Listados paginados, ordenados y filtrados en el servidor; el flujo completo (login → venta → 409 → reporte → anulación con stock repuesto) funciona de punta a punta con los tres roles y lo cubre una prueba de integración. | Paginación e integración correctas, con un paso del flujo sin prueba automática. | Paginación en el navegador sobre todos los registros, o un módulo que no se integra al flujo. | Pantallas sueltas sin flujo integrado. | |
| 3. Incorpora auditoría y ejecuta pruebas end-to-end, corrige errores y estabiliza el sistema. | 25 | CE023-N2 | Cada venta registra quién la hizo y cada petición se rastrea por `X-Trace-ID`; suites unitarias, de integración y E2E en verde, cobertura sobre el umbral, prueba de humo y CI en verde; errores corregidos documentados en el `CHANGELOG`. | Pruebas y CI en verde, con una evidencia de auditoría o de corrección sin documentar. | Pruebas que pasan con o sin el cambio, umbral rebajado o errores conocidos sin corregir. | Sin pruebas E2E o con suites en rojo. | |
| 4. Sustenta exclusivamente el Proyecto Integrador mediante una demostración funcional y defensa técnica. | 25 | CE023-N2 · CG | Demo sobre la pila de producción y defensa técnica con el código abierto; explica y diagnostica en vivo con lenguaje técnico preciso y demuestra su aporte individual. | Demo y defensa con pequeñas imprecisiones, o la demo es en desarrollo. | Explica parcialmente; duda en partes centrales de su propio código. | No demuestra el sistema ni puede explicar lo que entregó. | |

Nota final = suma de (`Peso` / 100 × `Puntos de la calificación obtenida`) = ____ / 20.

`CE023-N2` = Nivel 2 de la competencia Programación, completo al cierre del curso. En la Unidad 3 el sílabo define la sustentación como el criterio 4 del producto, por eso no se agrega un quinto criterio: el criterio 4 evalúa a la vez la defensa técnica (CE023) y la sustentación con aporte individual (CG), con los subaspectos de la Tabla 3.

Esta rúbrica califica el **producto final** (rama `semana-14` más el trabajo del equipo) por los criterios del sílabo. En la semana 15, la calificación del 30 % se registra con la rúbrica de la [guía de la semana 15](../curso/sesiones/semana-15-evaluacion-unidad-3.md#-rúbrica), que aplica estos mismos criterios al caso práctico de la evaluación; allí está la correspondencia criterio por criterio.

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

| Criterio del sílabo (Unidad 3) | Semanas | Ramas | Guías |
|---|---|---|---|
| 1. Lazy Loading, Code Splitting, caché del navegador y Redis, logging, monitoreo y despliegue | S13 (rutas *lazy* desde S7) | `semana-13` | [Semana 13](../curso/sesiones/semana-13-optimizacion-produccion.md) |
| 2. Paginación de listados de alto volumen e integración funcional de módulos | S14 (paginación desde S5 y S8) | `semana-14` | [Semana 14](../curso/sesiones/semana-14-integracion-estabilizacion.md), [Semana 5](../curso/sesiones/semana-05-consultas-reportes-cors.md), [Semana 8](../curso/sesiones/semana-08-crud-tablas-dependientes.md) |
| 3. Auditoría, pruebas end-to-end, corrección de errores y estabilización | S14 (vendedor de la venta desde S10) | `semana-14` | [Semana 14](../curso/sesiones/semana-14-integracion-estabilizacion.md), [Semana 10](../curso/sesiones/semana-10-seguridad-backend-jwt.md) |
| 4. Sustentación del Proyecto Integrador con demostración funcional y defensa técnica | S15 (pendientes en S16) | `semana-15` | [Semana 15](../curso/sesiones/semana-15-evaluacion-unidad-3.md), [Semana 16](../curso/sesiones/semana-16-evaluacion-final.md) |

Los cuatro criterios son literales del [sílabo](../silabo_lp2_2026_2.md) (Unidad 3, criterios de evaluación del producto). Con la malla curricular, los criterios 1 a 4 aportan a **CE023 · Programación** y el criterio 4 también a la **Competencia General** ([matriz de competencias](matriz-competencias.md)). La evaluación final individual teórico-práctica (10 %, semana 16) es un componente aparte del producto y se califica con la rúbrica de su [guía](../curso/sesiones/semana-16-evaluacion-final.md#-rúbrica).
