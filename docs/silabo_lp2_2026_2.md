Universidad Peruana Unión

# Sílabo: Lenguaje de Programación II

> [!NOTE]
> Sílabo oficial vigente (2026-2) usado como referencia; el sílabo 2027-1 está en revisión y se publicará cuando se apruebe. El calendario 2027-1 del curso está en [docs/curso/README.md](curso/README.md).

## I. Información General de Asignatura

| N. | Campo | Información | N. | Campo | Información |
|---|---|---|---|---|---|
| 01 | Facultad/EGP | Facultad de Ingeniería y Arquitectura | 09 | Año de plan de estudio | 2024-1 |
| 02 | Programa de estudio | EP Ingeniería de Sistemas | 10 | Ciclo de estudio | 4 |
| 03 | Tipo de estudio | Especialidad | 11 | Código de asignatura | 2024-1 |
| 04 | Nombre de asignatura | Lenguaje de Programación II | 12 | Número de créditos | 3 |
| 05 | Duración | — | 13 | Nota mínima probatoria | 13 |
| 06 | Horas de la asignatura | H. Te. Pract 2 · H. Prc. Pres 2 | 14 | Año y semestre académico | 2026-2 |
| 07 | Docente | Reyna Barreto Benjamin David |  |  |  |
| 08 | Pre-requisito | Lenguaje de Programación I |  |  |  |

## II. Sumilla

La asignatura es de naturaleza teórico-práctica, pertenece al Área de Estudios Específicos y Especialidad y sub área de Ingeniería de Software, tiene el propósito de proporcionar a los estudiantes, Tiene como propósito entrenar al estudiante en el desarrollo de aplicaciones Web con frameworks backend y frontend. Los temas a tratar son: Frameworks backend, Frameworks frontend, interfaz de programación de aplicaciones y seguridad

## III. Competencia del perfil de egreso en relación a la asignatura

| Tipo | Competencia | Dimensión |
|---|---|---|
| General | Desarrolla y aplica habilidades de investigación científica y formativa, así como la capacidad de innovar de manera ética y basada en principios bíblico-cristianos, para contribuir al avance del conocimiento y la solución de problemas en la sociedad. | N° 1.1 · Innovación y solución de problemas |
| Específica | Gestiona y desarrolla software de manera eficiente y efectiva, basándose en estándares internacionales de calidad a fin de lograr el control y aseguramiento de la calidad según el contexto de la organización. | N° 1.1 · Programación |

## IV. Resultado de aprendizaje de la asignatura

| Resultado de aprendizaje | Producto Académico |
|---|---|
| Al finalizar el curso, el estudiante desarrolla una aplicación Full-Stack empresarial integrada, articulando backend REST, frontend SPA, seguridad, persistencia, optimización, monitoreo, pruebas, estabilización y sustentación técnica. | **Nombre:** Aplicación Full-Stack empresarial integrada, optimizada, monitoreada, estabilizada y preparada para producción, con evidencias y sustentación técnica.<br>**Descripción:** Backend REST + Frontend SPA + Seguridad + Persistencia + Optimización + Monitoreo + Pruebas + Estabilización. |

## V. Unidades de aprendizaje

## Unidad 1: Backend REST empresarial

| Resultado de aprendizaje | Producto |
|---|---|
| Desarrolla un backend REST empresarial ejecutable, conectado a la base de datos y organizado por capas, con ORM, recursos, DTO, documentación de API, CRUD, objetos relacionados, operaciones del dominio con cabecera–detalle, consultas, reportes, CORS, logs y pruebas de API. | **Nombre:** Backend REST empresarial con ORM, CRUD, objetos relacionados, operación cabecera–detalle, consultas, reportes, CORS, logs y pruebas. |

| Criterios de evaluación del producto | Descripción del producto |
|---|---|
| 1. Crea y configura el proyecto backend con ORM, conexión a la base de datos, recurso REST inicial, DTO y documentación OpenAPI.<br>2. Implementa un CRUD REST completo mediante entidades, repositorios, servicios y controladores; aplica transversalmente validaciones, excepciones, logs y pruebas.<br>3. Gestiona objetos relacionados mediante ORM, DTO y reglas de asociación.<br>4. Implementa una operación cabecera–detalle con registro atómico, cálculos, estados, consistencia, commit y rollback.<br>5. Implementa consultas, filtros, ordenamiento, agregaciones, reportes y configuración CORS para el futuro frontend, sin paginación. | Backend REST empresarial con ORM, CRUD validado, objetos relacionados, operación cabecera–detalle, consultas, reportes, CORS, logs y pruebas de API. |

### Sesiones de aprendizaje

| N. | Fecha | Contenido | HT | HP | Actividad práctica | Actividad autónoma |
|---|---|---|---|---|---|---|
| 1 | 10/08/2026 – 15/08/2026 | Arquitectura backend REST profesional: estructura, dependencias, configuración por ambientes, ORM, driver de base de datos, conexión, endpoint de verificación, recurso REST inicial, DTO, contrato y versionado básico de API y documentación OpenAPI. | 2 | 2 | Crear el proyecto backend, verificar su conexión mediante ORM y publicar el endpoint de salud y el contrato REST inicial. | Documentar la configuración reproducible del backend, sus perfiles de ejecución y contratos de API. |
| 2 | 16/08/2026 – 22/08/2026 | CRUD REST completo de una entidad principal: entidad ORM, repositorio, servicio, controlador, DTO, mapeo, validaciones, manejo global de excepciones, logs y pruebas de API. | 2 | 2 | Implementar y probar el CRUD REST completo de una entidad principal. | Verificar reglas de validación, respuestas de error, trazas de log y separación de responsabilidades. |
| 3 | 23/08/2026 – 29/08/2026 | Gestión de objetos relacionados mediante REST y ORM: asociaciones entre entidades, repositorios, servicios, DTO relacionados, navegación controlada, validación de referencias y prevención de ciclos de serialización. | 2 | 2 | Implementar y probar recursos REST que gestionen una entidad principal y su entidad de clasificación relacionada. | Verificar asociaciones válidas e inválidas, carga de datos, DTO y respuestas sin referencias circulares. |
| 4 | 30/08/2026 – 05/09/2026 | Procesamiento de operaciones del dominio con cabecera–detalle: DTO compuesto, colección de detalles, cálculos, estados, actualización de existencias, registro atómico, commit y rollback mediante transacciones ORM. | 2 | 2 | Implementar y probar un recurso REST cabecera–detalle que conserve las invariantes de la operación. | Probar detalles vacíos, cantidades inválidas, existencias insuficientes, cálculos, cambios de estado y rollback. |
| 5 | 06/09/2026 – 12/09/2026 | Consultas empresariales, reportes REST e integración con el futuro frontend: búsquedas, filtros combinados, ordenamiento, proyecciones, agregaciones, DTO de reporte, trazabilidad, logs y configuración CORS. Sin paginación. | 2 | 2 | Implementar consultas y reportes REST sobre la información generada por la operación cabecera–detalle y configurar CORS para el futuro frontend. | Probar filtros, ordenamiento, agregaciones, casos sin resultados, trazabilidad y acceso desde el origen autorizado. |
| 6 | 13/09/2026 – 19/09/2026 | Integración del backend REST: CRUD, objetos relacionados, operación cabecera–detalle, consultas, reportes, CORS, logs y pruebas. | 2 | 2 | **Evaluación de la Unidad I:**<br>1. Resolver la evaluación teórico-práctica de los temas de la Unidad I.<br>2. Presentar y sustentar el Backend REST empresarial. | Registrar observaciones para la integración con frontend. |

## Unidad 2: Frontend SPA empresarial seguro

| Resultado de aprendizaje | Producto |
|---|---|
| Construye una SPA empresarial conectada al backend REST, con layout y navegación, CRUD de tablas independientes y dependientes, formularios cabecera-detalle, consultas y reportes; integra seguridad mediante JWT en el backend y gestión de sesión, guards e interceptores en el frontend. | **Nombre:** Frontend SPA empresarial seguro, conectado al backend, con navegación modular, CRUD de tablas independientes y dependientes, formularios transaccionales, consultas, reportes y control de acceso. |

| Criterios de evaluación del producto | Descripción del producto |
|---|---|
| 1. Crea la SPA con proyecto frontend, layout, menú bar, sidebar, encabezado, módulos, componentes, rutas, navegación, servicios HTTP y CRUD de una tabla independiente.<br>2. Implementa CRUD de tablas dependientes mediante selección de datos relacionados, listas desplegables y validación de dependencias.<br>3. Implementa formularios transaccionales con cabecera–detalle, cálculos, validaciones, confirmación, consultas y reportes.<br>4. Protege el backend con usuarios, hash de contraseñas, autenticación JWT, roles, permisos y endpoints protegidos.<br>5. Implementa login, sesión, almacenamiento y expiración del token, guards, interceptores, menú por permisos, rutas protegidas y manejo de respuestas 401/403. | Frontend SPA empresarial seguro, conectado al backend, con navegación modular, CRUD de tablas independientes y dependientes, formularios transaccionales, consultas, reportes y control de acceso. |

### Sesiones de aprendizaje

| N. | Fecha | Contenido | HT | HP | Actividad práctica | Actividad autónoma |
|---|---|---|---|---|---|---|
| 7 | 20/09/2026 – 26/09/2026 | Creación y arquitectura de la SPA: proyecto frontend, layout, menú bar, sidebar, encabezado, módulos, componentes, rutas, navegación, servicios HTTP y CRUD de una tabla independiente. | 2 | 2 | Crear el proyecto frontend, construir su navegación principal y completar un CRUD conectado al backend. | Revisar la organización de módulos, rutas, menú y responsabilidades de componentes y servicios. |
| 8 | 27/09/2026 – 03/10/2026 | CRUD de tablas dependientes: selección de datos relacionados, listas desplegables, validación de dependencias y presentación de información relacionada. | 2 | 2 | Implementar un CRUD dependiente conectado al backend y resolver la selección de sus datos relacionados. | Probar altas, cambios y eliminaciones válidas e inválidas según las dependencias existentes. |
| 9 | 04/10/2026 – 10/10/2026 | Formularios transaccionales con cabecera–detalle: detalle dinámico, cálculos, validaciones, confirmación de la operación, consultas y reportes. | 2 | 2 | Implementar una operación cabecera-detalle y una vista de consulta o reporte que consuman el backend. | Probar cálculos, validaciones, confirmaciones, mensajes y consistencia de la experiencia de usuario. |
| 10 | 11/10/2026 – 17/10/2026 | Seguridad backend: usuarios, hash de contraseñas, autenticación JWT, roles, permisos y protección de endpoints. | 2 | 2 | Implementar autenticación JWT y autorización por roles o permisos sobre los endpoints de la aplicación. | Probar credenciales válidas e inválidas, emisión y expiración de tokens, y accesos permitidos y denegados. |
| 11 | 18/10/2026 – 24/10/2026 | Seguridad frontend: login, sesión, almacenamiento y expiración del token, guards, interceptores, menú por permisos, rutas protegidas y manejo de 401/403. | 2 | 2 | Integrar la SPA con el backend seguro y proteger la navegación y las acciones según los permisos del usuario. | Probar inicio y cierre de sesión, expiración de token, acceso directo a rutas y respuestas 401/403. |
| 12 | 25/10/2026 – 31/10/2026 | Integración de la SPA segura: autenticación, persistencia, consultas, navegación y control de acceso. | 2 | 2 | **Evaluación de la Unidad II:**<br>1. Resolver la evaluación teórico-práctica de los temas de la Unidad II.<br>2. Presentar y sustentar el Frontend SPA seguro integrado al backend. | Registrar mejoras para la integración final. |

## Unidad 3: Proyecto Integrador Full-Stack

| Resultado de aprendizaje | Producto |
|---|---|
| Optimiza, integra y estabiliza la aplicación Full-Stack empresarial mediante carga diferida, división de código, caché, logging, monitoreo, paginación de listados de alto volumen, auditoría y pruebas de extremo a extremo; finalmente sustenta el Proyecto Integrador. | **Nombre:** Aplicación Full-Stack empresarial integrada, optimizada, monitoreada, estabilizada y preparada para producción, con evidencias y sustentación técnica. |

| Criterios de evaluación del producto | Descripción del producto |
|---|---|
| 1. Aplica Lazy Loading, Code Splitting, caché del navegador y Redis cuando corresponda, logging, monitoreo básico y buenas prácticas de despliegue.<br>2. Implementa paginación en listados de alto volumen e integra funcionalmente los módulos de la aplicación.<br>3. Incorpora auditoría y ejecuta pruebas end-to-end, corrige errores y estabiliza el sistema.<br>4. Sustenta exclusivamente el Proyecto Integrador mediante una demostración funcional y defensa técnica. | Aplicación Full-Stack empresarial integrada, optimizada, monitoreada, estabilizada y preparada para producción, con evidencias y sustentación técnica. |

### Sesiones de aprendizaje

| N. | Fecha | Contenido | HT | HP | Actividad práctica | Actividad autónoma |
|---|---|---|---|---|---|---|
| 13 | 01/11/2026 – 07/11/2026 | Optimización y preparación para producción: Lazy Loading, Code Splitting, caché del navegador, caché con Redis, logging, monitoreo básico y buenas prácticas de despliegue. | 2 | 2 | Optimizar la aplicación y preparar su configuración básica de producción con evidencias antes y después. | Revisar carga diferida, tamaño de entrega, políticas de caché, Redis, logs, monitoreo y recomendaciones de despliegue. |
| 14 | 08/11/2026 – 14/11/2026 | Integración y estabilización: paginación de listados con alto volumen, integración funcional de módulos, auditoría, pruebas end-to-end, corrección de errores y estabilización. | 2 | 2 | Incorporar paginación donde el volumen la justifique, integrar los módulos y ejecutar pruebas end-to-end hasta estabilizar el flujo principal. | Documentar auditoría, incidencias y resultados de pruebas; preparar el guion de demostración, verificar el flujo principal, organizar las evidencias y preparar la defensa técnica. |
| 15 | 15/11/2026 – 21/11/2026 | Integración de la aplicación Full-Stack: backend REST, SPA, seguridad, persistencia, módulos funcionales, optimización, monitoreo y pruebas. | 2 | 2 | **Evaluación de la Unidad III:**<br>Presentar la demostración funcional y sustentar técnicamente el Proyecto Integrador Full-Stack. | Registrar las observaciones del docente y actualizar las evidencias y la entrega final del producto. |
| 16 | 22/11/2026 – 28/11/2026 | Integración del desarrollo Full-Stack: servicios REST, persistencia, SPA, seguridad, operaciones empresariales, optimización, monitoreo y pruebas. | 2 | 2 | **Continuación de la evaluación de la Unidad III:**<br>Realizar, según corresponda, la evaluación final individual o las presentaciones y sustentaciones pendientes mediante demostración, preguntas técnicas y revisión de evidencias. | Actualizar la entrega final y reflexionar sobre los logros y oportunidades de mejora. |

## VI. Estrategias metodológicas

| N. | Estrategias de enseñanza y de aprendizaje que se aplicarán en la asignatura |
|---|---|
| 1.1 | Aprendizaje Basado en Problemas: centra el aprendizaje en la resolución de problemas reales mediante desarrollo progresivo del producto. |
| 1.2 | Estudios de caso: permite analizar situaciones empresariales y traducirlas en funcionalidades backend, frontend y seguridad. |
| 1.3 | Proyectos: organiza el aprendizaje alrededor de una aplicación Full-Stack empresarial integrada. |

## VII. Recursos, medios y materiales

| N. | Recursos, medios y materiales |
|---|---|
| 1 | Guías de sesión y tutoriales |
| 2 | Laboratorios |
| 3 | Repositorio académico del curso |
| 4 | Framework backend y frontend definidos para el curso |
| 5 | Internet y recursos virtuales |

## VIII. Evaluación

| Fecha | Unidad | Producto | Evaluación de proceso y de resultado | Peso |
|---|---|---|---|---:|
| 18/09/2026 | Unidad 1: Backend REST empresarial | Backend REST empresarial con ORM, CRUD validado, objetos relacionados, operación cabecera–detalle, consultas, reportes, CORS, logs y pruebas. | Evaluación del producto | 20% |
| — | Unidad 1: Backend REST empresarial | | Evaluación de sesiones | 5% |
| 30/10/2026 | Unidad 2: Frontend SPA empresarial seguro | Frontend SPA empresarial seguro, conectado al backend, con navegación modular, CRUD de tablas independientes y dependientes, formularios transaccionales, consultas, reportes y control de acceso. | Evaluación del producto | 20% |
| — | Unidad 2: Frontend SPA empresarial seguro | | Evaluación de sesiones | 5% |
| 20/11/2026 | Unidad 3: Proyecto Integrador Full-Stack | Aplicación Full-Stack empresarial integrada, optimizada, monitoreada, estabilizada y preparada para producción, con evidencias y sustentación técnica. | Evaluación del producto | 30% |
| 27/11/2026 | Unidad 3: Proyecto Integrador Full-Stack | Evaluación final individual teórico-práctica. | Evaluación individual | 10% |
| 20/11/2026 | Competencia General | Innovación y solución de problemas. | Competencia General | 10% |

| Componente | Peso |
|---|---:|
| Evaluación del producto (U1 20% + U2 20% + U3 30%) | 70% |
| Evaluación de sesiones (U1 5% + U2 5%) | 10% |
| Evaluación final individual teórico-práctica (U3) | 10% |
| Competencia General | 10% |
| **Total** | **100%** |

En el calendario 2027-1, las fechas equivalentes son: Unidad 1 en la semana 6, Unidad 2 en la semana 12, producto de la Unidad 3 en la semana 15 y evaluación final individual en la semana 16 ([calendario](curso/README.md)).

## IX. Referencias

### Básica (Fuentes primarias)

1. Larsson, M. (2024). *Microservices with Spring Boot 3 and Spring Cloud* (3.ª ed.). Packt Publishing.
2. Prasad, K. (2024). *Beginning Spring Boot 3: Build Dynamic Cloud-Native Java Applications and Microservices* (2.ª ed.). Apress.
3. Tudose, C. (2023). *Java Persistence with Spring Data and Hibernate*. Manning.
4. Turnquist, D. & Mark, J. (2022). *Learning Spring Boot 3.0: Simplify the development of production-grade applications using Java and Spring* (3.ª ed.). Packt Publishing.
5. Hinkula, J. (2023). *Full Stack Development with Spring Boot 3 and React: Build modern web applications using the power of Java, React, and TypeScript*. Packt Publishing.
6. Bampakos, A. & Deeleman, P. (2023). *Learning Angular* (4.ª ed.). Packt Publishing Ltd.
7. Leonard, A. (2020). *Spring Boot Persistence Best Practices: Optimize Java Persistence Performance in Spring Boot Applications*. Apress.
8. Richardson, L., & Amundsen, M. *RESTful Web APIs*.
9. Newman, S. *Building Microservices*.
10. Fowler, M. *Patterns of Enterprise Application Architecture*.
11. Documentación oficial del framework backend utilizado en el curso.
12. Documentación oficial del framework frontend utilizado en el curso.
13. OWASP Foundation. *OWASP Top 10*.
14. Álvarez Caules, C. (2024). *Arquitectura Java sólida y patrones*. Arquitectura Java. [PDF](https://www.arquitecturajava.com/wp-content/uploads/LibroArquitecturaJavaSolidayPatronesV2.pdf).
15. Reina Valera. (1960). *La Santa Biblia*. Sociedades Bíblicas Unidas.

### Complementaria (Fuentes secundarias)

1. Selvaraj, S. (2024). *Building Real-Time Marvels with Laravel: Create Dynamic and Interactive Web Applications*. Apress.
2. Griffin, J. (2022). *Learn to implement Domain-Driven Laravel*. Apress.
3. Correa, D. & Vallejo, P. (2023). *Practical Laravel*. Practical Books.
4. Butti, R. (2022). *High Performance with Laravel Octane*. Packt Publishing.
5. Sham, B., Guest, C., Badhwar, S. & Chandra, B. (2023). *Web development with Django*. Packt Publishing.

### Enlaces de internet

1. <https://bsoftgroup.com/educate/>
2. <https://codearti.com/>
3. <https://docs.spring.io/spring-framework/reference/index.html>
4. <https://angular.dev/overview>
5. <https://devdocs.io/react/>
6. <https://www.typescriptlang.org/docs/>
