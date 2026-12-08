# Matriz de Competencias

Trazabilidad `Competencia → Nivel → Sesión → Criterio de rúbrica → Peso → Umbral → Última medición`. No reemplaza las rúbricas de [U1](u1-producto.md), [U2](u2-producto.md) y [U3](u3-producto.md), ni las de las guías de evaluación.

## 1. Competencias evaluadas

| Competencia | Fuente | Naturaleza |
|---|---|---|
| **CE023 · Programación**, Nivel 2. *Gestiona y desarrolla software de manera eficiente y efectiva, basándose en estándares internacionales de calidad a fin de lograr el control y aseguramiento de la calidad según el contexto de la organización.* | Malla curricular 2024 (línea Ingeniería de Software); texto literal del [sílabo](../silabo_lp2_2026_2.md), sección III, competencia específica, dimensión Programación | Técnica del curso. Se evidencia con los criterios técnicos de los productos de unidad (70 %), las sesiones (10 %) y la evaluación final individual (10 %). |
| **Competencia General · Innovación y solución de problemas.** *Desarrolla y aplica habilidades de investigación científica y formativa, así como la capacidad de innovar de manera ética y basada en principios bíblico-cristianos, para contribuir al avance del conocimiento y la solución de problemas en la sociedad.* | Sílabo, secciones III y VIII | Transversal (10 %). |

## 2. Matriz por competencia, dimensión y evidencia

| Competencia / dimensión | Criterios del sílabo | Semanas | Evidencias |
|---|---|---|---|
| CE023 · Programación: backend REST | U1, criterios 1 a 5 | S1–S5, evaluación en S6 | Rama `semana-05`, caso práctico `clientes` de la [guía S6](../curso/sesiones/semana-06-evaluacion-unidad-1.md), `./mvnw clean verify`, contrato OpenAPI, `EVIDENCIAS-semana-0N.md`. |
| CE023 · Programación: SPA y seguridad | U2, criterios 1 a 5 | S7–S11, evaluación en S12 | Rama `semana-11`, caso práctico de gestión de usuarios de la [guía S12](../curso/sesiones/semana-12-evaluacion-unidad-2.md), pruebas del backend y de la SPA, capturas de Network. |
| CE023 · Programación: integración, optimización y estabilización | U3, criterios 1 a 4 | S13–S14, evaluación en S15 | Rama `semana-14`, caso práctico de caché del catálogo de la [guía S15](../curso/sesiones/semana-15-evaluacion-unidad-3.md), mediciones, `./smoke.sh`, E2E, CI y `CHANGELOG.md`. |
| CE023 · Programación: dominio individual del sistema | Evaluación final individual teórico-práctica | S16 | Cambio en vivo sorteado y preguntas técnicas de la [guía S16](../curso/sesiones/semana-16-evaluacion-final.md). |
| Competencia General · Innovación y solución de problemas | Sustentación de U1 y U2; criterio 4 de U3 | S6, S12, S15 (pendientes en S16) | Sustentaciones con aporte individual, decisiones técnicas justificadas y medidas, y honestidad sobre lo que no se logró (subaspectos de la sustentación de cada producto). |

## 3. Matriz consolidada

**Tabla 1. CE023 · Programación, Nivel 2**

| Unidad | Sesión | Criterio de rúbrica | Peso | Umbral de logro | Última medición |
|---|---|---|---:|---|---|
| U1 | S6 | 1. Crea y configura el proyecto backend con ORM, conexión a la base de datos, recurso REST inicial, DTO y documentación OpenAPI. | 16 | ≥70% en nivel B o superior | Pendiente |
| U1 | S6 | 2. Implementa un CRUD REST completo mediante entidades, repositorios, servicios y controladores; aplica transversalmente validaciones, excepciones, logs y pruebas. | 16 | ≥70% en nivel B o superior | Pendiente |
| U1 | S6 | 3. Gestiona objetos relacionados mediante ORM, DTO y reglas de asociación. | 16 | ≥70% en nivel B o superior | Pendiente |
| U1 | S6 | 4. Implementa una operación cabecera–detalle con registro atómico, cálculos, estados, consistencia, commit y rollback. | 16 | ≥70% en nivel B o superior | Pendiente |
| U1 | S6 | 5. Implementa consultas, filtros, ordenamiento, agregaciones, reportes y configuración CORS para el futuro frontend, sin paginación. | 16 | ≥70% en nivel B o superior | Pendiente |
| U2 | S12 | 1. Crea la SPA con proyecto frontend, layout, menú bar, sidebar, encabezado, módulos, componentes, rutas, navegación, servicios HTTP y CRUD de una tabla independiente. | 16 | ≥70% en nivel B o superior | Pendiente |
| U2 | S12 | 2. Implementa CRUD de tablas dependientes mediante selección de datos relacionados, listas desplegables y validación de dependencias. | 16 | ≥70% en nivel B o superior | Pendiente |
| U2 | S12 | 3. Implementa formularios transaccionales con cabecera–detalle, cálculos, validaciones, confirmación, consultas y reportes. | 16 | ≥70% en nivel B o superior | Pendiente |
| U2 | S12 | 4. Protege el backend con usuarios, hash de contraseñas, autenticación JWT, roles, permisos y endpoints protegidos. | 16 | ≥70% en nivel B o superior | Pendiente |
| U2 | S12 | 5. Implementa login, sesión, almacenamiento y expiración del token, guards, interceptores, menú por permisos, rutas protegidas y manejo de respuestas 401/403. | 16 | ≥70% en nivel B o superior | Pendiente |
| U3 | S15 | 1. Aplica Lazy Loading, Code Splitting, caché del navegador y Redis cuando corresponda, logging, monitoreo básico y buenas prácticas de despliegue. | 25 | ≥70% en nivel B o superior | Pendiente |
| U3 | S15 | 2. Implementa paginación en listados de alto volumen e integra funcionalmente los módulos de la aplicación. | 25 | ≥70% en nivel B o superior | Pendiente |
| U3 | S15 | 3. Incorpora auditoría y ejecuta pruebas end-to-end, corrige errores y estabiliza el sistema. | 25 | ≥70% en nivel B o superior | Pendiente |
| U3 | S15 | 4. Sustenta exclusivamente el Proyecto Integrador mediante una demostración funcional y defensa técnica. | 25 | ≥70% en nivel B o superior | Pendiente |
| U3 | S16 | Evaluación final individual teórico-práctica (criterios técnicos 1 a 6 de la [guía S16](../curso/sesiones/semana-16-evaluacion-final.md#-rúbrica)) | 95 | ≥70% en nivel B o superior | Pendiente |

**Tabla 2. Competencia General · Innovación y solución de problemas**

| Unidad | Sesión | Criterio de rúbrica | Peso | Umbral de logro | Última medición |
|---|---|---|---:|---|---|
| U1 | S6 | 6. Sustentación | 20 | ≥70% en nivel B o superior | Pendiente |
| U2 | S12 | 6. Sustentación | 20 | ≥70% en nivel B o superior | Pendiente |
| U3 | S15 | 4. Sustentación del Proyecto Integrador (defensa técnica y aporte individual) | 25 | ≥70% en nivel B o superior | Pendiente |
| U3 | S16 | 7. Comunicación, actitud e integridad (guía S16) | 5 | ≥70% en nivel B o superior | Pendiente |

La columna **Peso** es el peso del criterio dentro de su rúbrica (sobre 100), no en la nota del curso. Los pesos en la nota del curso son los del sílabo: U1 20 % + 5 % de sesiones, U2 20 % + 5 % de sesiones, U3 30 %, evaluación final individual 10 % y Competencia General 10 %. La Competencia General se registra en la semana 15 (fecha del sílabo 2026-2: 20/11/2026) a partir de estas evidencias.

## 4. Umbral de logro

Umbral inicial uniforme: **≥70 % de los estudiantes con nivel B (15/20) o superior** en cada criterio. Un criterio bajo el umbral se registra con su acción de mejora para el semestre siguiente.

| Semestre medido | Criterio bajo umbral | Resultado | Acción tomada | Semestre de aplicación |
|---|---|---|---|---|
| — | — | — | — | — |
