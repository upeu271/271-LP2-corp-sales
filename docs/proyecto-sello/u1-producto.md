# Lenguaje de Programación II - Producto de Unidad 1

**Plantilla-ejemplo del producto.** La estructura es exigible; el contenido se adapta al dominio del equipo. El ejemplo es el Sistema de Ventas del curso.

## Producto

**Backend REST empresarial con ORM, CRUD, objetos relacionados, operación cabecera–detalle, consultas, reportes, CORS, logs y pruebas.**

`sales-backend`: una aplicación Spring Boot 4 (Java 21) conectada a Oracle mediante JPA, organizada por capas (controlador, servicio, repositorio, entidad) y en módulos de Spring Modulith (`catalogo`, `ventas`, `exception`, `filter`). Expone el catálogo de categorías y productos y el registro atómico de ventas con su detalle, con consultas, reportes, CORS para la futura SPA, logs con `X-Trace-ID` y pruebas automáticas. Se evalúa en la [semana 6](../curso/sesiones/semana-06-evaluacion-unidad-1.md) sobre la rama `semana-05`.

## 1. Componentes del producto

**Tabla 1. Componentes mínimos**

| Componente | Rol | Sesión |
|---|---|---|
| Proyecto `sales-backend` con perfiles por ambiente, Oracle en `compose-dev.yml`, JPA con `ddl-auto: validate` y `/actuator/health` | Base ejecutable y reproducible conectada a la base de datos | S1 · `semana-01` |
| Recursos `/api/v1/categorias` y `/api/v1/productos` con DTO y contrato OpenAPI (Swagger UI) | Recurso REST inicial, contrato y versionado de la API | S1 · `semana-01` |
| CRUD de `Producto` con MapStruct, Bean Validation, `GlobalExceptionHandler` y formato de error uniforme | CRUD REST completo con validaciones y excepciones | S2 · `semana-02` |
| Filtro `X-Trace-ID` en las peticiones y en los logs | Trazabilidad de cada petición | S2 · `semana-02` |
| Relación `@ManyToOne` `Producto → Categoria`, CRUD de categorías, 404 por referencia inválida, 409 por integridad, consulta sin N+1 | Objetos relacionados y reglas de asociación | S3 · `semana-03` |
| Módulo `ventas`: `POST /api/v1/ventas` con `Venta 1—* DetalleVenta`, cálculo de subtotales y total, descuento de stock, estado y *rollback* (`VentaRollbackTest`) | Operación cabecera–detalle atómica | S4 · `semana-04` |
| Búsqueda y filtros de productos, stock bajo con JPQL, ventas por fecha y estado, reporte y top de productos con agregaciones en Oracle, 400 claros | Consultas, filtros, ordenamiento, agregaciones y reportes | S5 · `semana-05` |
| Configuración CORS para `http://localhost:4200` | Integración con la futura SPA | S5 · `semana-05` |
| Pruebas `@WebMvcTest`, de servicio y `ModularityTests` con `./mvnw clean verify` | Pruebas de API y de fronteras entre módulos | S1–S5 |

**Figura 1. Producto de la unidad completo**

```mermaid
flowchart TB
    CLI["Cliente HTTP<br/>curl · Swagger UI · futura SPA"] -->|"JSON + X-Trace-ID"| CORS["CorsConfig + filtro X-Trace-ID"]
    CORS --> CC["catalogo<br/>CategoriaController · ProductoController"]
    CORS --> VC["ventas<br/>VentaController (registro, consultas, reporte)"]
    CC --> CS["CategoriaService · ProductoService<br/>validaciones y reglas"]
    VC --> VS["VentaService<br/>@Transactional: commit o rollback"]
    VS -->|"API pública del catálogo"| CS
    CS --> CR["Repositorios JPA<br/>Categoria · Producto"]
    VS --> VR["VentaRepository<br/>Venta 1—* DetalleVenta"]
    CR --> DB[("Oracle 23 Free")]
    VR --> DB
    GEH["GlobalExceptionHandler<br/>400 · 404 · 409 uniformes"] -.-> CC
    GEH -.-> VC
    OAS["OpenAPI / Swagger UI"] -.-> CC
    OAS -.-> VC
```

## 2. Rúbrica de evaluación

**Tabla 2. Rúbrica de evaluación**

| Criterio | Peso | CE / Nivel | A (20 pts) | B (15 pts) | C (10 pts) | D (5 pts) | Calificación obtenida |
|---|---:|---|---|---|---|---|---:|
| 1. Crea y configura el proyecto backend con ORM, conexión a la base de datos, recurso REST inicial, DTO y documentación OpenAPI. | 16 | CE023-N2 (parcial) | `sales-backend` arranca con un solo comando, conectado a Oracle con `validate`; `/actuator/health` en `UP`; recursos versionados que devuelven DTO; contrato OpenAPI completo y verificable en Swagger UI. | Arranca y se conecta; recursos con DTO, pero la documentación OpenAPI está incompleta. | Arranca, pero la conexión depende de pasos manuales no documentados o los recursos devuelven entidades. | No presenta un backend ejecutable conectado a la base. | |
| 2. Implementa un CRUD REST completo mediante entidades, repositorios, servicios y controladores; aplica transversalmente validaciones, excepciones, logs y pruebas. | 16 | CE023-N2 (parcial) | CRUD de `Producto` por capas con los códigos 200, 201, 204, 400 y 404; errores con formato uniforme y sin trazas de Java; `X-Trace-ID` en los logs; pruebas en verde. | CRUD completo por capas, con alguna validación, código de error o prueba faltante. | CRUD parcial, con lógica en el controlador o errores 500 sin manejar. | Solo lectura o sin separación por capas. | |
| 3. Gestiona objetos relacionados mediante ORM, DTO y reglas de asociación. | 16 | CE023-N2 (parcial) | `Producto` pertenece a `Categoria`; DTO con la categoría anidada y sin ciclos; 404 por categoría inexistente y 409 al eliminar una categoría con productos o repetir un nombre; listado sin N+1. | Asociación correcta, con una regla de integridad o el N+1 sin resolver. | Asociación presente, pero sin validar referencias o con respuestas circulares. | No implementa objetos relacionados. | |
| 4. Implementa una operación cabecera–detalle con registro atómico, cálculos, estados, consistencia, commit y rollback. | 16 | CE023-N2 (parcial) | `POST /api/v1/ventas` calcula subtotales y total, descuenta stock y asigna estado en una transacción; el 409 por stock insuficiente deja el stock intacto y se demuestra con prueba automática y en Oracle. | Operación completa; el *rollback* funciona, pero no se demuestra con prueba automática. | Registra la venta, pero sin atomicidad comprobada o con cálculos inconsistentes. | No implementa la operación cabecera–detalle. | |
| 5. Implementa consultas, filtros, ordenamiento, agregaciones, reportes y configuración CORS para el futuro frontend, sin paginación. | 16 | CE023-N2 (parcial) | Filtros combinables, ordenamiento validado, reporte y ranking calculados en Oracle con proyecciones a `record`; 400 claros ante parámetros inválidos; CORS permite el origen de la SPA y rechaza otros. | Consultas y reporte correctos, con un detalle menor (orden, validación o CORS). | Agregaciones calculadas en Java sobre todas las filas, o CORS abierto a cualquier origen. | Sin consultas filtradas ni reportes, o sin CORS. | |
| 6. Sustentación | 20 | CG | Demuestra y explica su aporte individual en vivo, con lenguaje técnico preciso, y responde con argumentos y con su código abierto. | Sustenta con solvencia, con detalles menores de claridad, orden o precisión. | Sustenta con dificultad; duda en partes centrales de su propio código. | No sustenta ni demuestra su aporte individual. | |

Nota final = suma de (`Peso` / 100 × `Puntos de la calificación obtenida`) = ____ / 20.

`CE023-N2 (parcial)` = porción de backend REST del Nivel 2 de la competencia Programación; la porción de SPA y seguridad se evidencia en la Unidad 2. `CG` = Competencia General (innovación y solución de problemas).

Esta rúbrica califica el **producto acumulado** (rama `semana-05` más el trabajo del equipo) por los criterios del sílabo. En la semana 6, la calificación del 20 % se registra con la rúbrica de la [guía de la semana 6](../curso/sesiones/semana-06-evaluacion-unidad-1.md#-rúbrica), que aplica estos mismos criterios al caso práctico de la evaluación; allí está la correspondencia criterio por criterio.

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

| Criterio del sílabo (Unidad 1) | Semanas | Ramas | Guías |
|---|---|---|---|
| 1. Proyecto backend, ORM, conexión, recurso REST inicial, DTO y OpenAPI | S1 | `semana-01` | [Semana 1](../curso/sesiones/semana-01-arquitectura-backend-rest.md) |
| 2. CRUD REST completo con validaciones, excepciones, logs y pruebas | S2 (y transversal S1–S5) | `semana-02` | [Semana 2](../curso/sesiones/semana-02-crud-rest-producto.md) |
| 3. Objetos relacionados con ORM, DTO y reglas de asociación | S3 | `semana-03` | [Semana 3](../curso/sesiones/semana-03-objetos-relacionados.md) |
| 4. Operación cabecera–detalle atómica con commit y rollback | S4 | `semana-04` | [Semana 4](../curso/sesiones/semana-04-venta-cabecera-detalle.md) |
| 5. Consultas, filtros, ordenamiento, agregaciones, reportes y CORS | S5 | `semana-05` | [Semana 5](../curso/sesiones/semana-05-consultas-reportes-cors.md) |
| 6. Sustentación (sílabo, sesión 6, actividad 2) | S6 | `semana-06` | [Semana 6](../curso/sesiones/semana-06-evaluacion-unidad-1.md) |

Los criterios 1 a 5 son literales del [sílabo](../silabo_lp2_2026_2.md) (Unidad 1, criterios de evaluación del producto); el criterio 6 corresponde a "Presentar y sustentar el Backend REST empresarial" de la sesión 6. Con la malla curricular, los criterios 1 a 5 aportan a **CE023 · Programación** y el criterio 6 a la **Competencia General** ([matriz de competencias](matriz-competencias.md)).
