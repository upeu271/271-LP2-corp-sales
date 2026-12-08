<h1 align="center">Lenguaje de Programación II · Sistema de Ventas</h1>

<h3 align="center">Construye, semana a semana, una aplicación Full-Stack empresarial<br />con Spring Boot, Oracle, Angular y seguridad JWT</h3>

<p align="center">UPeU · EP Ingeniería de Sistemas · Ciclo 4 · Semestre 2027-1</p>

<p align="center">
  <img src="https://img.shields.io/badge/Spring_Boot-4.0-6DB33F?style=flat-square&logo=springboot&logoColor=white" alt="Spring Boot 4.0" />
  <img src="https://img.shields.io/badge/Java-21-ED8B00?style=flat-square&logo=openjdk&logoColor=white" alt="Java 21" />
  <img src="https://img.shields.io/badge/Oracle-23_Free-F80000?style=flat-square&logo=oracle&logoColor=white" alt="Oracle 23 Free" />
  <img src="https://img.shields.io/badge/Angular-22-DD0031?style=flat-square&logo=angular&logoColor=white" alt="Angular 22" />
  <img src="https://img.shields.io/badge/Seguridad-JWT-000000?style=flat-square&logo=jsonwebtokens&logoColor=white" alt="Seguridad JWT" />
  <img src="https://img.shields.io/badge/Docker-Compose-2496ED?style=flat-square&logo=docker&logoColor=white" alt="Docker Compose" />
</p>

<p align="center">
  <a href="https://upeu271.github.io/271-LP2-corp-sales/"><img src="https://img.shields.io/badge/%E2%96%B6%20Abrir%20simulaci%C3%B3n%20interactiva-0B63C5?style=for-the-badge" alt="▶ Abrir simulación interactiva" /></a>
</p>

<p align="center">
  <a href="#arquitectura">Arquitectura</a> &nbsp;·&nbsp;
  <a href="#cómo-empezar">Cómo empezar</a> &nbsp;·&nbsp;
  <a href="#las-16-semanas">16 semanas</a> &nbsp;·&nbsp;
  <a href="#evaluación">Evaluación</a> &nbsp;·&nbsp;
  <a href="docs/curso/README.md">Índice del curso</a> &nbsp;·&nbsp;
  <a href="docs/curso/meditaciones.md">Meditaciones</a>
</p>

---

## Qué vas a construir

Un **Sistema de Ventas** real, no ejercicios sueltos. Cada sesión suma un incremento al mismo producto. Al final del curso, el sistema tiene:

- **Backend REST** (`sales-backend`): catálogo de categorías y productos, ventas con cabecera–detalle que descuentan stock de forma atómica, consultas y reportes.
- **SPA** (`sales-frontend`, desde la semana 7): navegación, CRUD, formularios transaccionales y reportes.
- **Seguridad**: usuarios, contraseñas con *hash*, JWT, roles, *guards* e interceptores.
- **Producción**: carga diferida, caché con Redis, logs, monitoreo, paginación, auditoría y pruebas de extremo a extremo.

El código se portó y adaptó desde **bomerp**, el proyecto de referencia del ciclo 4, con el dominio comercial `Categoria–Producto–Venta–DetalleVenta`.

> [!NOTE]
> **Resultado de aprendizaje de la asignatura.** Desarrollas una aplicación Full-Stack empresarial integrada (backend REST, frontend SPA, seguridad, persistencia, optimización, monitoreo, pruebas y estabilización) y la sustentas técnicamente con evidencias.

## Arquitectura

<p align="center">
  <img src="docs/assets/arquitectura.svg" width="100%" alt="Animación: una petición viaja de la SPA a la API REST, al servicio, al repositorio y a Oracle, y vuelve como DTO; en la segunda pasada lleva un token JWT que valida el filtro de seguridad." />
</p>

<details>
<summary><b>El mismo flujo en Mermaid (alternativa accesible)</b></summary>
<br />

```mermaid
sequenceDiagram
    autonumber
    participant SPA as SPA Angular
    participant SEC as Filtro JWT
    participant API as Controller REST
    participant SRV as Service (@Transactional)
    participant REP as Repository (JPA)
    participant BD as Oracle
    Note over SPA,BD: Pasada 1 · sin seguridad (semanas 1 a 9)
    SPA->>API: GET /api/v1/categorias
    API->>SRV: listar()
    SRV->>REP: findAll()
    REP->>BD: SELECT ... FROM categorias
    BD-->>REP: filas
    REP-->>SRV: List<Categoria> (entidades)
    SRV-->>API: List<CategoriaResponse> (DTO)
    API-->>SPA: 200 OK + JSON
    Note over SPA,BD: Pasada 2 · con JWT (desde la semana 10)
    SPA->>SEC: GET /api/v1/categorias + Authorization: Bearer token
    SEC->>SEC: valida firma, expiración y roles
    SEC->>API: petición autenticada
    API->>SRV: listar()
    SRV->>REP: findAll()
    REP->>BD: SELECT
    BD-->>REP: filas
    REP-->>SRV: entidades
    SRV-->>API: DTO
    API-->>SPA: 200 OK + JSON
```

</details>

**Diagramas completos** del sistema final (módulos, modelo de datos, clases del backend y del frontend, y secuencias de login, venta, anulación, renovación del token y caché): [`docs/curso/diagramas.md`](docs/curso/diagramas.md).

> [!TIP]
> En la [**simulación interactiva**](https://upeu271.github.io/271-LP2-corp-sales/) recorres cada escenario (listar, crear, venta con stock insuficiente, sin token, token expirado, caché) capa por capa, con el JSON, el código HTTP y el fragmento de código que se ejecuta. También puedes ver cómo crece la arquitectura semana a semana.

## Cómo empezar

**Requisitos:** Java 21, Docker, Git y un IDE (IntelliJ IDEA o VS Code). Desde la semana 7 también necesitas Node.js. **No instales Maven**: el proyecto trae Maven Wrapper.

- [ ] **1. Clona el repositorio**

  ```bash
  git clone https://github.com/upeu271/271-LP2-corp-sales.git
  cd 271-LP2-corp-sales
  ```

- [ ] **2. Cámbiate a la rama de la semana** (cada rama tiene el código resuelto al final de esa sesión)

  ```bash
  git switch semana-01
  ```

- [ ] **3. Levanta la base de datos** (espera a ver `sales-oracle` como `healthy` en `docker ps`)

  ```bash
  cd sales-backend
  docker compose -f compose-dev.yml up -d
  ```

- [ ] **4. Arranca el backend y verifica**

  ```bash
  ./mvnw spring-boot:run          # Windows: .\mvnw.cmd spring-boot:run
  curl http://localhost:8080/actuator/health
  ```

  Swagger UI queda en <http://localhost:8080/swagger-ui.html>.

- [ ] **5. Corre las pruebas**

  ```bash
  ./mvnw clean test
  ```

> [!IMPORTANT]
> `main` contiene el material del curso. El código de cada semana vive en su rama `semana-NN`. Para ver qué cambió entre dos semanas: `git diff semana-01 semana-02`.

## Las 16 semanas

Cada sesión dura **4 horas académicas** (2 de teoría y 2 de práctica), más 1.5 horas de trabajo autónomo, y empieza con una **meditación** de 3 a 5 minutos.

<!-- gen:semanas -->
| Sem | Fecha (lunes) | Tema | Rama | Guía | Interactiva | Meditación |
|:---:|---|---|---|---|---|---|
| 1 | 15-03-2027 | Arquitectura backend REST profesional | [`semana-01`](https://github.com/upeu271/271-LP2-corp-sales/tree/semana-01) | [Guía](docs/curso/sesiones/semana-01-arquitectura-backend-rest.md) | [▶ Abrir](https://upeu271.github.io/271-LP2-corp-sales/interactivo/semana-01/) | [Edificar sobre la roca](docs/curso/meditaciones/semana-01.md) |
| 2 | 22-03-2027 | CRUD REST completo de Producto | [`semana-02`](https://github.com/upeu271/271-LP2-corp-sales/tree/semana-02) | [Guía](docs/curso/sesiones/semana-02-crud-rest-producto.md) | [▶ Abrir](https://upeu271.github.io/271-LP2-corp-sales/interactivo/semana-02/) | [La pesa cabal](docs/curso/meditaciones/semana-02.md) |
| 3 | 29-03-2027 | Objetos relacionados: Categoría–Producto | [`semana-03`](https://github.com/upeu271/271-LP2-corp-sales/tree/semana-03) | [Guía](docs/curso/sesiones/semana-03-objetos-relacionados.md) | [▶ Abrir](https://upeu271.github.io/271-LP2-corp-sales/interactivo/semana-03/) | [Muchos miembros, un solo cuerpo](docs/curso/meditaciones/semana-03.md) |
| 4 | 05-04-2027 | Operación cabecera–detalle: Venta y DetalleVenta | [`semana-04`](https://github.com/upeu271/271-LP2-corp-sales/tree/semana-04) | [Guía](docs/curso/sesiones/semana-04-venta-cabecera-detalle.md) | [▶ Abrir](https://upeu271.github.io/271-LP2-corp-sales/interactivo/semana-04/) | [Calcular antes de edificar](docs/curso/meditaciones/semana-04.md) |
| 5 | 12-04-2027 | Consultas, reportes REST y CORS | [`semana-05`](https://github.com/upeu271/271-LP2-corp-sales/tree/semana-05) | [Guía](docs/curso/sesiones/semana-05-consultas-reportes-cors.md) | [▶ Abrir](https://upeu271.github.io/271-LP2-corp-sales/interactivo/semana-05/) | [Conocer el estado del rebaño](docs/curso/meditaciones/semana-05.md) |
| 6 | 19-04-2027 | **Evaluación U1: integración del backend REST** | [`semana-06`](https://github.com/upeu271/271-LP2-corp-sales/tree/semana-06) | [Guía](docs/curso/sesiones/semana-06-evaluacion-unidad-1.md) | [▶ Abrir](https://upeu271.github.io/271-LP2-corp-sales/interactivo/semana-06/) | [Un obrero aprobado](docs/curso/meditaciones/semana-06.md) |
| 7 | 26-04-2027 | Creación y arquitectura de la SPA | [`semana-07`](https://github.com/upeu271/271-LP2-corp-sales/tree/semana-07) | [Guía](docs/curso/sesiones/semana-07-arquitectura-spa.md) | [▶ Abrir](https://upeu271.github.io/271-LP2-corp-sales/interactivo/semana-07/) | [Decentemente y con orden](docs/curso/meditaciones/semana-07.md) |
| 8 | 03-05-2027 | CRUD de tablas dependientes | [`semana-08`](https://github.com/upeu271/271-LP2-corp-sales/tree/semana-08) | [Guía](docs/curso/sesiones/semana-08-crud-tablas-dependientes.md) | [▶ Abrir](https://upeu271.github.io/271-LP2-corp-sales/interactivo/semana-08/) | [Permanecer en la vid](docs/curso/meditaciones/semana-08.md) |
| 9 | 10-05-2027 | Formularios transaccionales cabecera–detalle | [`semana-09`](https://github.com/upeu271/271-LP2-corp-sales/tree/semana-09) | [Guía](docs/curso/sesiones/semana-09-formulario-cabecera-detalle.md) | [▶ Abrir](https://upeu271.github.io/271-LP2-corp-sales/interactivo/semana-09/) | [Fiel en lo muy poco](docs/curso/meditaciones/semana-09.md) |
| 10 | 17-05-2027 | Seguridad backend: JWT y roles | [`semana-10`](https://github.com/upeu271/271-LP2-corp-sales/tree/semana-10) | [Guía](docs/curso/sesiones/semana-10-seguridad-backend-jwt.md) | [▶ Abrir](https://upeu271.github.io/271-LP2-corp-sales/interactivo/semana-10/) | [Conocidos por nombre](docs/curso/meditaciones/semana-10.md) |
| 11 | 24-05-2027 | Seguridad frontend: login, guards e interceptores | [`semana-11`](https://github.com/upeu271/271-LP2-corp-sales/tree/semana-11) | [Guía](docs/curso/sesiones/semana-11-seguridad-frontend.md) | [▶ Abrir](https://upeu271.github.io/271-LP2-corp-sales/interactivo/semana-11/) | [Guardar el corazón](docs/curso/meditaciones/semana-11.md) |
| 12 | 31-05-2027 | **Evaluación U2: integración de la SPA segura** | [`semana-12`](https://github.com/upeu271/271-LP2-corp-sales/tree/semana-12) | [Guía](docs/curso/sesiones/semana-12-evaluacion-unidad-2.md) | [▶ Abrir](https://upeu271.github.io/271-LP2-corp-sales/interactivo/semana-12/) | [Buenos administradores](docs/curso/meditaciones/semana-12.md) |
| 13 | 07-06-2027 | Optimización y preparación para producción | [`semana-13`](https://github.com/upeu271/271-LP2-corp-sales/tree/semana-13) | [Guía](docs/curso/sesiones/semana-13-optimizacion-produccion.md) | [▶ Abrir](https://upeu271.github.io/271-LP2-corp-sales/interactivo/semana-13/) | [Aprovechar bien el tiempo](docs/curso/meditaciones/semana-13.md) |
| 14 | 14-06-2027 | Integración y estabilización | [`semana-14`](https://github.com/upeu271/271-LP2-corp-sales/tree/semana-14) | [Guía](docs/curso/sesiones/semana-14-integracion-estabilizacion.md) | [▶ Abrir](https://upeu271.github.io/271-LP2-corp-sales/interactivo/semana-14/) | [Examinadlo todo](docs/curso/meditaciones/semana-14.md) |
| 15 | 21-06-2027 | **Evaluación U3: demostración del Proyecto Integrador** | [`semana-15`](https://github.com/upeu271/271-LP2-corp-sales/tree/semana-15) | [Guía](docs/curso/sesiones/semana-15-evaluacion-unidad-3.md) | [▶ Abrir](https://upeu271.github.io/271-LP2-corp-sales/interactivo/semana-15/) | [Solícito en su trabajo](docs/curso/meditaciones/semana-15.md) |
| 16 | 28-06-2027 | **Evaluación final individual y sustentaciones** | [`semana-16`](https://github.com/upeu271/271-LP2-corp-sales/tree/semana-16) | [Guía](docs/curso/sesiones/semana-16-evaluacion-final.md) | [▶ Abrir](https://upeu271.github.io/271-LP2-corp-sales/interactivo/semana-16/) | [La buena obra continúa](docs/curso/meditaciones/semana-16.md) |
<!-- /gen:semanas -->

<sub>Tabla generada desde <a href="docs/curso/calendario.json"><code>docs/curso/calendario.json</code></a> con <code>node docs/curso/generar.mjs</code>.</sub>

## Evaluación

| Componente | Unidad 1 · Backend REST | Unidad 2 · SPA segura | Unidad 3 · Proyecto Integrador | Total |
|---|:---:|:---:|:---:|:---:|
| Producto de la unidad | 20 % | 20 % | 30 % | 70 % |
| Evaluación de sesiones | 5 % | 5 % | | 10 % |
| Evaluación final individual teórico-práctica (semana 16) | | | 10 % | 10 % |
| Competencia general (innovación y solución de problemas) | | | | 10 % |
| **Total** | **25 %** | **25 %** | **40 %** | **100 %** |

- Evaluaciones de unidad: **semana 6** (backend), **semana 12** (SPA segura), **semana 15** (Proyecto Integrador) y **semana 16** (evaluación final individual y sustentaciones pendientes).
- Nota mínima aprobatoria: **13**. Pesos según el [sílabo](docs/silabo_lp2_2026_2.md) (sección VIII); rúbricas por criterio en el [Proyecto Sello](docs/proyecto-sello/index.md).
- Cada producto se presenta en equipo, pero cada estudiante evidencia y sustenta su aporte individual.

<details>
<summary><b>Estructura del repositorio</b></summary>
<br />

```text
.
├── README.md                    ← estás aquí
├── docs/                        ← se publica en GitHub Pages (Jekyll)
│   ├── index.html               ← simulación interactiva de la arquitectura
│   ├── assets/arquitectura.svg  ← diagrama animado de este README
│   ├── curso/
│   │   ├── README.md            ← índice del curso
│   │   ├── calendario.json      ← fechas, duración y URL (fuente única)
│   │   ├── generar.mjs          ← regenera índices, tablas y bloques
│   │   ├── sesiones/            ← guías semana-NN-*.md
│   │   ├── meditaciones/        ← una meditación por semana
│   │   └── meditaciones.md      ← índice de meditaciones
│   ├── interactivo/             ← explicaciones interactivas por semana
│   ├── proyecto-sello/          ← guía y productos del proyecto
│   ├── _config.yml, _layouts/   ← plantilla del sitio
│   └── Gemfile
└── .github/workflows/pages.yml  ← compila y publica el sitio
```

El código (`sales-backend/`, y luego `sales-frontend/`) está en las ramas `semana-NN`.

</details>

---

<p align="center"><sub>¿Vas a crear el repositorio de tu grupo? Sigue la <a href="PLANTILLA.md">guía de la plantilla</a>.</sub></p>
