# Guía del Proyecto Sello de Lenguaje de Programación II

## 1. Propósito

El Proyecto Sello integra las sesiones de **Lenguaje de Programación II (LP2)** alrededor de un solo producto construido de manera progresiva: el **Sistema de Ventas**, una aplicación Full-Stack empresarial con backend REST en Spring Boot y Oracle, SPA en Angular, seguridad JWT, caché con Redis y despliegue con Docker.

```text
Backend REST (U1) -> SPA segura (U2) -> Optimización, estabilización y sustentación (U3)
```

Cada semana agrega un incremento al mismo sistema. El código resuelto de cada sesión vive en su rama `semana-NN` y las guías están en el [calendario del curso](../curso/README.md).

### Competencia o capacidad del proyecto

Resultado de aprendizaje de la asignatura ([sílabo](../silabo_lp2_2026_2.md), sección IV):

> Al finalizar el curso, el estudiante desarrolla una aplicación Full-Stack empresarial integrada, articulando backend REST, frontend SPA, seguridad, persistencia, optimización, monitoreo, pruebas, estabilización y sustentación técnica.

### Competencias relacionadas

| Código | Competencia | Relación con el proyecto |
|---|---|---|
| CE023 | **Específica · Programación.** Gestiona y desarrolla software de manera eficiente y efectiva, basándose en estándares internacionales de calidad a fin de lograr el control y aseguramiento de la calidad según el contexto de la organización. | El Sistema de Ventas evidencia la programación de un backend REST por capas, una SPA segura y su integración, optimización y pruebas (criterios técnicos de las tres rúbricas). |
| CG | **General · Innovación y solución de problemas.** Desarrolla y aplica habilidades de investigación científica y formativa, así como la capacidad de innovar de manera ética y basada en principios bíblico-cristianos, para contribuir al avance del conocimiento y la solución de problemas en la sociedad. | Se evidencia al resolver los casos prácticos de cada evaluación, medir y justificar decisiones técnicas y sustentar con honestidad el aporte individual (criterio de sustentación de cada rúbrica). Vale **10 %** de la nota. |

El texto de cada competencia es literal del sílabo (sección III). El código `CE023` es el de la competencia Programación en la malla curricular 2024 de Ingeniería de Software; `CG` identifica la Competencia General del sílabo.

## 2. El Proyecto

El producto es un **Sistema de Ventas** para un negocio comercial, con el dominio `Categoria–Producto–Venta–DetalleVenta` más `Usuario` y `Rol` desde la Unidad 2. Al cierre del curso tiene:

- **Backend REST** (`sales-backend`): Spring Boot 4, Java 21, JPA sobre Oracle 23 Free, módulos verificados con Spring Modulith, DTO con MapStruct, OpenAPI, manejo global de errores, `X-Trace-ID` en los logs y pruebas.
- **SPA** (`sales-frontend`): Angular 22 con Material, rutas *lazy*, CRUD de categorías y productos, formulario de venta cabecera–detalle, reportes.
- **Seguridad**: usuarios con contraseña BCrypt, JWT RS256 (accessToken y refreshToken), roles `ADMIN`, `SUPERVISOR` y `VENDEDOR`, guards e interceptores.
- **Producción**: caché con Redis, perfil `prod`, logs JSON, Actuator, imágenes Docker, nginx, `deploy/compose.yml`, pruebas de integración, E2E con Playwright, prueba de humo y CI.

El código del curso se portó y adaptó desde **bomerp**, el proyecto de referencia del ciclo 4.

No se considera Proyecto Sello:

- Ejercicios sueltos que no se integran al Sistema de Ventas, o un dominio que cambia de una unidad a otra.
- Un backend y una SPA que no se comunican, o un sistema que solo funciona en la máquina de un integrante y no se levanta siguiendo su README.
- Código copiado de las ramas `semana-NN` sin el cambio propio que exige cada evaluación.
- Un producto que el estudiante no pueda defender técnicamente.

## 3. Evolución del Proyecto

| Unidad | Temas principales | Evolución del proyecto |
|---|---|---|
| Unidad 1 · Backend REST empresarial (semanas 1–6) | Arquitectura backend REST, ORM, DTO, OpenAPI, CRUD, validaciones, excepciones, logs, objetos relacionados, cabecera–detalle transaccional, consultas, reportes y CORS. | **Backend REST empresarial con ORM, CRUD, objetos relacionados, operación cabecera–detalle, consultas, reportes, CORS, logs y pruebas** ([producto U1](u1-producto.md)). |
| Unidad 2 · Frontend SPA empresarial seguro (semanas 7–12) | Arquitectura SPA, CRUD de tablas independientes y dependientes, formularios cabecera–detalle, seguridad backend con JWT y roles, seguridad frontend con guards e interceptores. | **Frontend SPA empresarial seguro, conectado al backend, con navegación modular, CRUD de tablas independientes y dependientes, formularios transaccionales, consultas, reportes y control de acceso** ([producto U2](u2-producto.md)). |
| Unidad 3 · Proyecto Integrador Full-Stack (semanas 13–16) | Carga diferida, división de código, caché del navegador y Redis, logging, monitoreo, despliegue, paginación, auditoría, pruebas E2E y estabilización. | **Aplicación Full-Stack empresarial integrada, optimizada, monitoreada, estabilizada y preparada para producción, con evidencias y sustentación técnica** ([producto U3](u3-producto.md)). |

### Alineamiento por sesiones

| Sesiones | Contenido central | Avance del proyecto |
|---|---|---|
| S1–S5 | Arquitectura backend REST, CRUD de `Producto`, relación `Categoria–Producto`, venta cabecera–detalle con *rollback*, consultas, reportes y CORS. | `sales-backend` con catálogo y ventas, ramas `semana-01` a `semana-05`. |
| S6 | Evaluación U1: integración del backend REST. | Caso práctico (módulo `clientes`) sobre la rama `semana-05` y sustentación del backend. |
| S7–S11 | SPA con Angular, CRUD de categorías y productos, formulario de venta, reporte, JWT y roles en el backend, login, guards e interceptores en la SPA. | `sales-frontend` conectado y protegido, ramas `semana-07` a `semana-11`. |
| S12 | Evaluación U2: integración de la SPA segura. | Caso práctico (gestión de usuarios) sobre la rama `semana-11` y sustentación de la SPA segura. |
| S13–S14 | Caché con Redis, perfil `prod`, Docker, nginx, carga diferida, pruebas de integración y E2E, cobertura, prueba de humo y CI. | Pila de producción en un comando y sistema estabilizado, ramas `semana-13` y `semana-14`. |
| S15 | Evaluación U3: demostración del Proyecto Integrador. | Caso práctico (caché del catálogo) sobre la rama `semana-14`, demo y defensa técnica del producto final. |
| S16 | Evaluación final individual y sustentaciones pendientes. | Cambio en vivo individual sobre el sistema completo y sustentación con aporte individual verificable. |

## 4. Cronograma

| Hito | Momento | Producto esperado |
|---|---|---|
| S2 · 22-03-2027 | [Brief técnico](brief.md) | Equipo, repositorio con topics y alcance declarado. |
| S6 · 19-04-2027 | Producto U1 | Backend REST empresarial con ORM, CRUD, objetos relacionados, operación cabecera–detalle, consultas, reportes, CORS, logs y pruebas. |
| S12 · 31-05-2027 | Producto U2 | Frontend SPA empresarial seguro, conectado al backend, con navegación modular, CRUD de tablas independientes y dependientes, formularios transaccionales, consultas, reportes y control de acceso. |
| S15 · 21-06-2027 | Producto final | Aplicación Full-Stack empresarial integrada, optimizada, monitoreada, estabilizada y preparada para producción, con evidencias y sustentación técnica. |
| S16 · 28-06-2027 | Cierre individual | Evaluación final individual teórico-práctica, sustentaciones pendientes y versión final. |

Las fechas salen de [`calendario.json`](../curso/calendario.json) (lunes de cada semana, semestre 2027-1).

## 5. Repositorio académico y topics

```text
campus-<campus>
semestre-2027-1
linea-software
tipo-ps
lp2
seccion-g<numero>
grupo-<numero>-<nombre-proyecto>
```

- `semestre-2027-1`, `linea-software`, `tipo-ps` (proyecto sello) y `lp2` son fijos para este curso.
- `campus-<campus>` y `seccion-g<numero>` los completa cada grupo: este repositorio es el material corporativo para los tres campus (Lima, Juliaca y Tarapoto), así que el campus y la sección dependen de dónde lleva el curso cada grupo (por ejemplo, `campus-juliaca` y `seccion-g1`).
- `grupo-<numero>-<nombre-proyecto>` lo asigna el docente de la sección.

Estándar oficial: [topics para repositorios académicos](https://upeuoficial.github.io/planb/anexos/estandar-topics-repositorios/).

## 6. Producto y evaluación por unidad

**Tabla 1. Producto y evaluación por unidad**

| Unidad | Producto | Evaluación | Peso en la nota |
|---|---|---|---:|
| Unidad 1 | [`u1-producto.md`](u1-producto.md) | Semana 6 ([guía](../curso/sesiones/semana-06-evaluacion-unidad-1.md)) | 20 % + 5 % de sesiones |
| Unidad 2 | [`u2-producto.md`](u2-producto.md) | Semana 12 ([guía](../curso/sesiones/semana-12-evaluacion-unidad-2.md)) | 20 % + 5 % de sesiones |
| Unidad 3 (Producto Final) | [`u3-producto.md`](u3-producto.md) | Semana 15 ([guía](../curso/sesiones/semana-15-evaluacion-unidad-3.md)) | 30 % |
| Evaluación final individual | — | Semana 16 ([guía](../curso/sesiones/semana-16-evaluacion-final.md)) | 10 % |
| Competencia General | [Matriz de competencias](matriz-competencias.md) | Semana 15, con evidencias de las sustentaciones de las semanas 6, 12 y 15 | 10 % |

Pesos según el [sílabo](../silabo_lp2_2026_2.md), sección VIII. Nota mínima aprobatoria: **13**.

## 7. Resultado Esperado

Al cierre del curso, cada estudiante demuestra que puede llevar el Sistema de Ventas desde un backend REST por capas hasta una aplicación Full-Stack segura, optimizada, probada y desplegable con un solo comando, y que puede explicar y modificar en vivo cualquier parte de lo que entregó.

```text
Backend REST -> SPA segura -> Producción y calidad -> Sustentación técnica individual
```

El valor del Proyecto Sello está en que los tres productos de unidad son el **mismo sistema** que evoluciona: lo que se construye en la semana 1 sigue funcionando y probado en la semana 16.
