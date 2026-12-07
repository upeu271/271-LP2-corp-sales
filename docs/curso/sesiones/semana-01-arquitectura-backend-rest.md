# Semana 1 · Arquitectura backend REST profesional

<!-- gen:encabezado -->
| Unidad | Semana | Fecha | Rama de inicio | Rama de llegada | Tiempo total |
|---|:---:|---|---|---|---|
| 1. Backend REST empresarial | 1 de 16 | 15-03-2027 | ninguna (creas el proyecto desde cero) | [`semana-01`](https://github.com/upeu271/271-LP2-corp-sales/tree/semana-01) | 4 h (2 h teoría + 2 h práctica) + 1.5 h autónomas |
<!-- /gen:encabezado -->

<!-- gen:meditacion -->
## 🙏 Meditación (3–5 min) · Edificar sobre la roca

> **Mateo 7:24 (RVR1960).** «Cualquiera, pues, que me oye estas palabras, y las hace, le compararé a un hombre prudente, que edificó su casa sobre la roca.»

Jesús termina el Sermón del Monte con una imagen de construcción. Dos casas pueden verse iguales desde afuera; la diferencia está en lo que no se ve: el fundamento. Hoy empiezas un backend que crecerá durante dieciséis semanas, y lo que decidas ahora —capas con una sola responsabilidad, DTO en lugar de entidades, un contrato versionado— es el fundamento que sostendrá todo lo demás. Nadie aplaude un buen cimiento, pero cuando llegan las lluvias (más usuarios, nuevos requisitos, un error en producción) es lo único que importa.

Fíjate en que el hombre prudente no es el que solo escucha, sino el que *oye y hace*. En programación pasa lo mismo: saber qué es una buena arquitectura no basta; hay que practicarla cuando nadie revisa el código. La educación que busca UPeU es integral: forma tu carácter mientras forma tu oficio, y ambos se construyen con decisiones pequeñas y constantes.

**Para dialogar:** ¿Qué "fundamentos invisibles" (hábitos, valores, conocimientos) quieres poner este ciclo, en tu código y en tu vida?

**Para esta semana:** Antes de escribir una clase, pregúntate en qué capa va y por qué. Si no puedes explicarlo, todavía no la escribas.

<sub>Esta meditación forma parte de las [16 meditaciones del curso](../meditaciones.md).</sub>
<!-- /gen:meditacion -->

## 🎯 Meta de hoy

Al terminar vas a tener **`sales-backend` corriendo**: un proyecto Spring Boot conectado a Oracle mediante JPA, con endpoint de salud, dos recursos REST versionados (`/api/v1/categorias` y `/api/v1/productos`) que devuelven **DTO**, y su contrato **OpenAPI** publicado en Swagger.

Es la base de todo el **Producto de la Unidad 1** (backend REST del Sistema de Ventas). Todo lo que hagas hasta la semana 16 se construye encima de esta estructura.

## 🔥 Reto de arranque

Tu compañero te pasa esta respuesta de un backend en producción y te dice: *"pedí una ruta que no existe y me devolvió esto"*.

```json
{
  "timestamp": "2026-12-07T20:08:16.177Z",
  "status": 404,
  "error": "Not Found",
  "trace": "org.springframework.web.servlet.resource.NoResourceFoundException: No static resource api/v1/clientes ...\n\tat org.springframework.web.servlet.resource.ResourceHttpRequestHandler.handleRequest(...)\n\tat ...",
  "path": "/api/v1/clientes"
}
```

Piensa en parejas durante 3 minutos:

1. ¿Qué información le está regalando este backend a un atacante?
2. ¿Qué parte de la respuesta sí es útil para el cliente?
3. ¿Qué le falta a la ruta para saber si es un contrato estable?

> [!NOTE]
> Hoy vas a construir exactamente este backend y vas a ver esa traza con tus propios ojos. Arreglarla con un manejador global de excepciones es parte de la semana 2. Lo que sí resuelves hoy es la pregunta 3: **versionar** el contrato (`/api/v1`).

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

**Un backend REST profesional se organiza en capas con una sola responsabilidad cada una.** El *controlador* traduce HTTP a llamadas Java y no tiene lógica de negocio. El *servicio* contiene las reglas y define el límite de la transacción. El *repositorio* es la única puerta hacia la base de datos. La *entidad* es el espejo de una tabla. Ninguna capa se salta a otra.

**La entidad nunca sale por la API.** Lo que viaja al cliente es un **DTO** (*Data Transfer Object*): un objeto pensado para el contrato y no para la tabla. Si mañana agregas una columna interna (costo, usuario que modificó), con DTO no se filtra a la respuesta. Además, evitas que la serialización JSON dispare consultas perezosas por accidente. En `sales-backend` los DTO iniciales son `record` de Java.

**El ORM (JPA con Hibernate) conecta objetos y tablas mediante un driver JDBC** (`ojdbc11` para Oracle). Con `ddl-auto: validate`, Hibernate **no crea tablas**: verifica al arrancar que las entidades coincidan con el esquema real. Si no coinciden, la aplicación no arranca, y es mejor enterarse ahí que en producción.

**La configuración depende del ambiente.** `application.yml` tiene lo común y activa el perfil `dev`. `application-dev.yml` tiene la conexión de tu laptop. En la semana 13 aparecerá `application-prod.yml`.

**El contrato se versiona y se documenta.** Todas las rutas empiezan con `/api/v1`. Así, si algún día cambias el formato, publicas `/api/v2` sin romper a los clientes actuales. SpringDoc genera el contrato OpenAPI (`/v3/api-docs`) y Swagger UI a partir de tu código.

**Los módulos se protegen solos.** Spring Modulith trata cada paquete directo bajo `pe.edu.upeu.sales` (por ahora solo `catalogo`) como un módulo, y `ModularityTests` falla si un módulo usa las clases internas de otro.

```mermaid
flowchart LR
    C["Cliente<br/>curl · Swagger · SPA"] -->|"GET /api/v1/categorias"| CT["CategoriaController<br/>HTTP ↔ Java"]
    CT --> SV["CategoriaService<br/>reglas + @Transactional"]
    SV --> RP["CategoriaRepository<br/>JpaRepository"]
    RP -->|"Hibernate + ojdbc11"| DB[("Oracle<br/>SALES_APP.CATEGORIAS")]
    DB -.->|"filas"| RP
    RP -.->|"List&lt;Categoria&gt; (entidad)"| SV
    SV -.->|"List&lt;CategoriaResponse&gt; (DTO)"| CT
    CT -.->|"200 OK + JSON"| C
```

**Las clases de hoy.** Cada recurso (`categoria`, `producto`) repite la misma forma: controlador → servicio (interfaz +
implementación) → repositorio → entidad, y hacia afuera solo sale el DTO (`record`).

```mermaid
classDiagram
  direction LR
  class CategoriaController {
    +listar() ResponseEntity~List~CategoriaResponse~~
  }
  class CategoriaService {
    <<interface>>
    +listar() List~CategoriaResponse~
  }
  class CategoriaServiceImpl {
    -CategoriaRepository categoriaRepository
    +listar() List~CategoriaResponse~
    -toResponse(Categoria c) CategoriaResponse
  }
  class CategoriaRepository {
    <<interface>>
    JpaRepository~Categoria, Long~
  }
  class Categoria {
    <<Entity>>
    -Long id
    -String nombre
    -String descripcion
  }
  class CategoriaResponse {
    <<record>>
    Long id
    String nombre
    String descripcion
  }
  class Producto {
    <<Entity>>
    -Long id
    -String nombre
    -BigDecimal precio
    -Integer stock
  }
  class ProductoResponse {
    <<record>>
    Long id
    String nombre
    BigDecimal precio
    Integer stock
  }
  class ProductoController
  class ProductoService {
    <<interface>>
  }
  class HelloController {
    +holaMundo() String
  }
  CategoriaController --> CategoriaService
  CategoriaServiceImpl ..|> CategoriaService
  CategoriaServiceImpl --> CategoriaRepository
  CategoriaRepository ..> Categoria : administra
  CategoriaServiceImpl ..> CategoriaResponse : crea
  ProductoController --> ProductoService
  ProductoService ..> ProductoResponse
  ProductoService ..> Producto
```

**La secuencia de una petición**, incluido lo que pasa si Oracle no está disponible:

```mermaid
sequenceDiagram
  autonumber
  actor C as Cliente (curl / Swagger)
  participant CT as CategoriaController
  participant SV as CategoriaServiceImpl
  participant RP as CategoriaRepository
  participant DB as Oracle (SALES_APP)
  C->>CT: GET /api/v1/categorias
  CT->>SV: listar()
  Note over SV: @Transactional(readOnly = true)
  SV->>RP: findAll()
  alt Oracle disponible
    RP->>DB: select c1_0.id, c1_0.descripcion, c1_0.nombre from categorias c1_0
    DB-->>RP: 3 filas
    RP-->>SV: List~Categoria~
    SV->>SV: toResponse() por cada entidad
    SV-->>CT: List~CategoriaResponse~
    CT-->>C: 200 OK + JSON
  else Oracle caído
    RP--xSV: CannotCreateTransactionException
    CT-->>C: 500 (tras ~30 s de espera del pool Hikari)
  end
```

<!-- gen:enlaces -->
> [!TIP]
> **Explicación interactiva de la semana 1:** [ábrela en GitHub Pages](https://upeu271.github.io/271-LP2-corp-sales/interactivo/semana-01/)
> o, si clonaste el repositorio, con doble clic en [`docs/interactivo/semana-01/index.html`](../../interactivo/semana-01/index.html).
<!-- /gen:enlaces -->

## 🛠️ Práctica guiada

> [!IMPORTANT]
> Requisitos: **Java 21** (`java -version` debe decir 21), **Docker** encendido y un IDE (IntelliJ IDEA o VS Code). **No instales Maven**: el proyecto trae Maven Wrapper.

### Bloque A · Crear el proyecto

- [ ] **A1.** Entra a [start.spring.io](https://start.spring.io) y configura:

  | Campo | Valor |
  |---|---|
  | Project / Language | Maven / Java |
  | Spring Boot | 4.0.x |
  | Group / Artifact | `pe.edu.upeu` / `sales-backend` |
  | Package name | `pe.edu.upeu.sales` |
  | Java | 21 |
  | Dependencias | Spring Web, Spring Data JPA, Validation, Spring Boot Actuator, Oracle Driver, Spring Modulith, Lombok, Spring Boot DevTools |

- [ ] **A2.** Descarga, descomprime en la raíz de tu repositorio y abre la carpeta `sales-backend` en tu IDE.
- [ ] **A3.** Agrega a mano SpringDoc al `pom.xml`, dentro de `<dependencies>`:

  ```xml
  <dependency>
      <groupId>org.springdoc</groupId>
      <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
      <version>3.0.2</version>
  </dependency>
  ```

- [ ] **A4.** Si Initializr agregó `spring-modulith-starter-jpa`, cámbialo por `spring-modulith-starter-core`. Ver [¿Te atascaste?](#-te-atascaste) para saber por qué.

> [!TIP]
> **Punto de control A.** `./mvnw -q compile` (en Windows: `.\mvnw.cmd -q compile`) termina sin errores. La primera vez tarda porque descarga dependencias.

### Bloque B · Base de datos y ambiente DEV

- [ ] **B1.** Crea `sales-backend/compose-dev.yml`:

  ```yaml
  name: sales-backend-dev

  services:
    oracle:
      image: gvenzl/oracle-free:23-slim
      container_name: sales-oracle
      restart: unless-stopped
      ports:
        - "1521:1521"
      environment:
        ORACLE_PASSWORD: 123456
        APP_USER: SALES_APP
        APP_USER_PASSWORD: 123456
      volumes:
        - oracle-data:/opt/oracle/oradata
        # Se ejecuta solo la primera vez que se crea el volumen.
        - ./db:/container-entrypoint-initdb.d:ro
      healthcheck:
        test: ["CMD", "healthcheck.sh"]
        interval: 10s
        timeout: 5s
        retries: 10
        start_period: 60s

  volumes:
    oracle-data:
  ```

- [ ] **B2.** Crea `sales-backend/db/01_catalogo.sql`. Copia el archivo completo de la [rama `semana-01`](https://github.com/upeu271/271-LP2-corp-sales/blob/semana-01/sales-backend/db/01_catalogo.sql). Este es su núcleo:

  ```sql
  ALTER SESSION SET CONTAINER = FREEPDB1;

  CREATE TABLE SALES_APP.CATEGORIAS (
      ID          NUMBER(19) GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
      NOMBRE      VARCHAR2(80 CHAR)  NOT NULL,
      DESCRIPCION VARCHAR2(200 CHAR),
      CONSTRAINT UK_CATEGORIAS_NOMBRE UNIQUE (NOMBRE)
  );
  ```

- [ ] **B3.** Levanta Oracle y espera a que quede sano:

  ```bash
  cd sales-backend
  docker compose -f compose-dev.yml up -d
  docker ps
  ```

> [!TIP]
> **Punto de control B.** `docker ps` muestra `sales-oracle` con estado **`(healthy)`**, no solo `Up`. Con `docker logs sales-oracle` deberías ver:
>
> ```text
> CONTAINER: running /container-entrypoint-initdb.d/01_catalogo.sql ...
> CONTAINER: DONE: running /container-entrypoint-initdb.d/01_catalogo.sql
> DATABASE IS READY TO USE!
> ```

- [ ] **B4.** Deja `src/main/resources/application.yml` solo con lo común:

  ```yaml
  spring:
    application:
      name: sales-backend
    profiles:
      active: dev
  ```

- [ ] **B5.** Crea `src/main/resources/application-dev.yml`:

  ```yaml
  server:
    port: 8080

  spring:
    datasource:
      url: jdbc:oracle:thin:@localhost:1521/FREEPDB1
      username: SALES_APP
      password: 123456
      driver-class-name: oracle.jdbc.OracleDriver
    jpa:
      open-in-view: false
      hibernate:
        ddl-auto: validate
      properties:
        hibernate:
          format_sql: true
      show-sql: true

  springdoc:
    swagger-ui:
      path: /swagger-ui.html

  logging:
    level:
      pe.edu.upeu.sales: DEBUG

  management:
    endpoints:
      web:
        exposure:
          include: health,info,metrics
    endpoint:
      health:
        show-details: always
  ```

> [!NOTE]
> En DEV las credenciales van en texto plano porque son valores de tu laptop, no secretos. En la semana 13 pasarán a variables de entorno.

### Bloque C · Endpoint de verificación y contrato

- [ ] **C1.** Crea `pe/edu/upeu/sales/HelloController.java`:

  ```java
  @RestController
  public class HelloController {

      @GetMapping("/api/v1/hello")
      public String holaMundo() {
          return "Hola Sistema de Ventas";
      }
  }
  ```

- [ ] **C2.** Crea `pe/edu/upeu/sales/OpenApiConfig.java`:

  ```java
  @Configuration
  public class OpenApiConfig {

      @Bean
      OpenAPI salesOpenApi() {
          return new OpenAPI().info(new Info()
                  .title("Sistema de Ventas API")
                  .version("v1")
                  .description("Contrato REST del backend del sistema de ventas (LP2)"));
      }
  }
  ```

- [ ] **C3.** Arranca la aplicación (y déjala corriendo en esa terminal):

  ```bash
  ./mvnw spring-boot:run          # Windows: .\mvnw.cmd spring-boot:run
  ```

> [!TIP]
> **Punto de control C.** En otra terminal:
>
> ```bash
> curl -i http://localhost:8080/api/v1/hello
> ```
>
> ```text
> HTTP/1.1 200
> ...
> Hola Sistema de Ventas
> ```
>
> Y `curl http://localhost:8080/actuator/health` responde `"status":"UP"` con el componente `"db":{"details":{"database":"Oracle", ...},"status":"UP"}`. **Esa es tu prueba de que el ORM llegó a Oracle.**

### Bloque D · Primer módulo: `catalogo`

Estructura que vas a crear (un paquete por recurso y, dentro, uno por capa):

```text
pe/edu/upeu/sales/catalogo/
├── categoria/{controller,dto,entity,repository,service}
└── producto/{controller,dto,entity,repository,service}
```

- [ ] **D1. Entidad.** `catalogo/categoria/entity/Categoria.java`:

  ```java
  @Entity
  @Table(name = "CATEGORIAS")
  @Getter
  @Setter
  @NoArgsConstructor
  public class Categoria {
      @Id
      @GeneratedValue(strategy = GenerationType.IDENTITY)
      @Column(name = "ID")
      private Long id;

      @Column(name = "NOMBRE", nullable = false, unique = true, length = 80)
      private String nombre;

      @Column(name = "DESCRIPCION", length = 200)
      private String descripcion;
  }
  ```

- [ ] **D2. DTO.** `catalogo/categoria/dto/CategoriaResponse.java`:

  ```java
  public record CategoriaResponse(Long id, String nombre, String descripcion) {
  }
  ```

- [ ] **D3. Repositorio.** `catalogo/categoria/repository/CategoriaRepository.java`:

  ```java
  public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
  }
  ```

- [ ] **D4. Servicio** (interfaz + implementación). El mapeo de entidad a DTO vive aquí:

  ```java
  public interface CategoriaService {
      List<CategoriaResponse> listar();
  }
  ```

  ```java
  @Service
  @RequiredArgsConstructor
  public class CategoriaServiceImpl implements CategoriaService {
      private final CategoriaRepository categoriaRepository;

      @Override
      @Transactional(readOnly = true)
      public List<CategoriaResponse> listar() {
          return categoriaRepository.findAll().stream().map(this::toResponse).toList();
      }

      private CategoriaResponse toResponse(Categoria categoria) {
          return new CategoriaResponse(categoria.getId(), categoria.getNombre(), categoria.getDescripcion());
      }
  }
  ```

- [ ] **D5. Controlador.** `catalogo/categoria/controller/CategoriaController.java`:

  ```java
  @Tag(name = "Categorías")
  @RestController
  @RequestMapping("/api/v1/categorias")
  @RequiredArgsConstructor
  public class CategoriaController {
      private final CategoriaService categoriaService;

      @Operation(summary = "Lista las categorías registradas")
      @GetMapping
      public ResponseEntity<List<CategoriaResponse>> listar() {
          return ResponseEntity.ok(categoriaService.listar());
      }
  }
  ```

- [ ] **D6.** Repite D1–D5 para **Producto**: tabla `PRODUCTOS`, campos `nombre` (120), `precio` (`BigDecimal`, `precision = 10, scale = 2`) y `stock` (`Integer`); DTO `ProductoResponse(Long id, String nombre, BigDecimal precio, Integer stock)`; ruta `/api/v1/productos`.

> [!TIP]
> **Punto de control D.** DevTools reinicia la app sola al guardar. Si no, detenla con `Ctrl+C` y vuelve a arrancarla.
>
> ```bash
> curl http://localhost:8080/api/v1/categorias
> ```
>
> ```json
> [{"id":1,"nombre":"Bebidas","descripcion":"Gaseosas, jugos y agua"},{"id":2,"nombre":"Abarrotes","descripcion":"Arroz, azúcar, aceite y menestras"},{"id":3,"nombre":"Limpieza","descripcion":"Detergentes y artículos de aseo"}]
> ```
>
> `curl http://localhost:8080/api/v1/productos` devuelve 5 productos, empezando por `{"id":1,"nombre":"Agua mineral 625 ml","precio":1.5,"stock":120}`. Fíjate en que `ID_CATEGORIA` existe en la tabla pero **no** aparece: la entidad todavía no lo mapea. Eso llega en la semana 3.

### Bloque E · Contrato publicado y pruebas

- [ ] **E1.** Abre <http://localhost:8080/swagger-ui.html>. Te redirige (`302`) a `/swagger-ui/index.html` y verás los grupos **Categorías** y **Productos**. Ejecuta cada `GET` con *Try it out*.
- [ ] **E2.** Descarga el contrato: `curl http://localhost:8080/v3/api-docs -o openapi-v1.json`. Debe empezar con `{"openapi":"3.1.0","info":{"title":"Sistema de Ventas API", ... "version":"v1"}`.
- [ ] **E3.** Crea `src/test/java/pe/edu/upeu/sales/ModularityTests.java`:

  ```java
  class ModularityTests {

      ApplicationModules modules = ApplicationModules.of(SalesBackendApplication.class);

      @Test
      void verifiesModularStructure() {
          modules.verify();
      }

      @Test
      void writesModuleDocumentation() {
          new Documenter(modules).writeDocumentation();
      }
  }
  ```

- [ ] **E4.** Agrega una prueba de la capa web que **no necesita Oracle**, `HelloControllerTest`:

  ```java
  @WebMvcTest(HelloController.class)
  class HelloControllerTest {

      @Autowired
      private MockMvc mockMvc;

      @Test
      void hello_respondeOkConSaludo() throws Exception {
          mockMvc.perform(get("/api/v1/hello"))
                  .andExpect(status().isOk())
                  .andExpect(content().string("Hola Sistema de Ventas"));
      }
  }
  ```

> [!NOTE]
> En Spring Boot 4, `@WebMvcTest` se importa de `org.springframework.boot.webmvc.test.autoconfigure`. La rama trae además `CategoriaControllerTest` y `ProductoControllerTest`, que simulan el servicio con `@MockitoBean`.

- [ ] **E5.** Corre todo:

  ```bash
  ./mvnw clean test
  ```

> [!TIP]
> **Punto de control E.** `BUILD SUCCESS`. En la rama `semana-01` son 6 pruebas en 5 clases: `ModularityTests` (2), `HelloControllerTest`, `CategoriaControllerTest`, `ProductoControllerTest` y `SalesBackendApplicationTests`. Esta última levanta el contexto completo y **sí necesita Oracle** encendido.

## 🆘 ¿Te atascaste?

<details>
<summary><b><code>Unsupported class file major version</code> o <code>release version 21 not supported</code></b></summary>

Estás compilando con un JDK anterior. `./mvnw` usa el JDK de `JAVA_HOME`. Verifica con `java -version` y apunta `JAVA_HOME` a un JDK 21. En macOS: `export JAVA_HOME=$(/usr/libexec/java_home -v 21)`.
</details>

<details>
<summary><b><code>Schema validation: missing table [categorias]</code> al arrancar</b></summary>

`ddl-auto: validate` encontró una entidad sin tabla. Lo más común es que el script de `db/` no se ejecutó porque el volumen ya existía de antes, ya que **solo corre la primera vez**. Recrea el volumen (borra los datos de DEV):

```bash
docker compose -f compose-dev.yml down -v
docker compose -f compose-dev.yml up -d
```
</details>

<details>
<summary><b>La aplicación no arranca y menciona la tabla <code>EVENT_PUBLICATION</code></b></summary>

Tienes `spring-modulith-starter-jpa`, que guarda eventos entre módulos en una tabla que no existe. Este curso no usa eventos todavía: cámbialo por `spring-modulith-starter-core` (paso A4).
</details>

<details>
<summary><b><code>ORA-12541: No se puede conectar. No hay ningún listener en host localhost port 1521</code></b></summary>

Oracle no está escuchando en `localhost:1521`. Revisa `docker ps`: el contenedor debe estar **healthy**. La primera vez tarda 1 o 2 minutos. Si el puerto 1521 está ocupado por otra instancia de Oracle, detenla o cambia el puerto en ambos archivos (`compose-dev.yml` y `application-dev.yml`).
</details>

<details>
<summary><b><code>ORA-01017: invalid username/password</code></b></summary>

El usuario `SALES_APP` se crea solo al crear el volumen. Si cambiaste `APP_USER_PASSWORD` después, el volumen viejo conserva la clave anterior. Recrea el volumen con `down -v`.
</details>

<details>
<summary><b><code>ModularityTests</code> falla con <i>Module 'x' depends on non-exposed type</i></b></summary>

Una clase de un módulo usa una clase interna (`entity`, `repository`) de otro módulo. Hoy solo existe `catalogo`, así que revisa que no hayas creado paquetes extra directamente bajo `pe.edu.upeu.sales`.
</details>

## 🏆 Retos por niveles

### 🥉 Básico · Endpoint de información

Haz que `GET /actuator/info` devuelva el nombre y la versión de la API.

<details>
<summary>Pista</summary>

Actuator lee propiedades que empiezan con `info.` si activas `management.info.env.enabled`.
</details>

<details>
<summary>Solución</summary>

En `application-dev.yml`:

```yaml
management:
  info:
    env:
      enabled: true

info:
  app:
    nombre: Sistema de Ventas API
    version: v1
```

`curl http://localhost:8080/actuator/info` → `{"app":{"nombre":"Sistema de Ventas API","version":"v1"}}`.
</details>

### 🥈 Intermedio · Un segundo ambiente

Crea un perfil `demo` que arranque en el puerto **8081** con el log de `pe.edu.upeu.sales` en `INFO`, sin tocar el perfil `dev`.

<details>
<summary>Pista</summary>

Los perfiles se combinan: `application-dev.yml` + `application-demo.yml`, y el último activado gana.
</details>

<details>
<summary>Solución</summary>

`src/main/resources/application-demo.yml`:

```yaml
server:
  port: 8081
logging:
  level:
    pe.edu.upeu.sales: INFO
```

Arranca con `./mvnw spring-boot:run -Dspring-boot.run.profiles=dev,demo`. En el log verás `The following 2 profiles are active: "dev", "demo"` y Tomcat en el puerto 8081.
</details>

### 🥇 Avanzado · Contrato agrupado por versión

Haz que Swagger muestre un desplegable con el grupo **v1**, que incluya solo las rutas `/api/v1/**`. Esto prepara el terreno para una futura `v2`.

<details>
<summary>Pista</summary>

SpringDoc expone `GroupedOpenApi`, que se construye con `.group(...)` y `.pathsToMatch(...)`.
</details>

<details>
<summary>Solución</summary>

En `OpenApiConfig`:

```java
@Bean
GroupedOpenApi apiV1() {
    return GroupedOpenApi.builder()
            .group("v1")
            .pathsToMatch("/api/v1/**")
            .build();
}
```

El contrato del grupo queda en `/v3/api-docs/v1`.
</details>

## ✅ Autoevaluación

<details>
<summary><b>1. ¿Por qué el controlador devuelve <code>CategoriaResponse</code> y no <code>Categoria</code>?</b></summary>

Porque la entidad representa la tabla y el DTO representa el contrato. Devolver el DTO evita filtrar columnas internas y desacopla la API de cambios en la base. Además, impide que Jackson recorra relaciones perezosas (consultas extra o ciclos infinitos, que verás en la semana 3).
</details>

<details>
<summary><b>2. ¿Qué hace <code>ddl-auto: validate</code> y por qué no usamos <code>update</code>?</b></summary>

`validate` compara entidades y tablas al arrancar y falla si no coinciden, sin modificar nada. `update` altera el esquema por su cuenta, lo que en un equipo (y con BD2 diseñando el modelo) produce esquemas distintos en cada laptop y cambios no versionados. El esquema se versiona como script (`db/`).
</details>

<details>
<summary><b>3. ¿Dónde va <code>@Transactional(readOnly = true)</code> y qué aporta?</b></summary>

En el **servicio**, que es el que define el límite de la operación. `readOnly` le indica a Hibernate que no rastree cambios (menos trabajo) y documenta la intención. El controlador no debe abrir transacciones.
</details>

<details>
<summary><b>4. Tienes <code>/api/v1/productos</code> y necesitas cambiar <code>precio</code> por un objeto <code>{monto, moneda}</code>. ¿Qué haces?</b></summary>

Es un cambio que rompe el contrato. Publicas `/api/v2/productos` con el nuevo DTO y mantienes `v1` mientras los clientes migran. El versionado en la ruta existe justamente para eso.
</details>

<details>
<summary><b>5. <code>/actuator/health</code> dice <code>UP</code> pero <code>db</code> no aparece. ¿Qué concluyes?</b></summary>

Que no estás viendo los detalles: falta `management.endpoint.health.show-details: always`, o se está usando otro perfil. Sin el componente `db` no tienes evidencia de que el ORM se conectó. Esa evidencia es la que pide la práctica.
</details>

## 🏠 Actividad autónoma (1.5 h)

**Documenta la configuración reproducible, los perfiles de ejecución y el contrato de la API.**

Entrega en tu repositorio, en `sales-backend/EVIDENCIAS-semana-01.md`:

- [ ] **Reproducibilidad:** los comandos exactos, desde cero, para levantar Oracle, la app y las pruebas, con la salida de `java -version` y `docker ps`. Pídele a un compañero que los siga en su máquina y anota qué tuvo que corregir.
- [ ] **Perfiles:** una tabla con cada archivo `application*.yml`, qué propiedades define y cuándo se activa (`dev` y, si hiciste el reto, `demo`).
- [ ] **Contrato:** el archivo `openapi-v1.json` exportado (paso E2) y una tabla `Método | Ruta | Respuesta | Ejemplo` de los 4 endpoints (`hello`, `categorias`, `productos`, `actuator/health`).
- [ ] **Captura** de Swagger UI con los grupos Categorías y Productos.

## 🏁 Cierre

**Ya sé hacer…**

- [ ] Crear un backend Spring Boot 4 con Maven Wrapper y Java 21.
- [ ] Conectarlo a Oracle mediante JPA y comprobarlo con `/actuator/health`.
- [ ] Separar la configuración común (`application.yml`) de la del ambiente (`application-dev.yml`).
- [ ] Construir un recurso REST por capas que devuelve DTO y no entidades.
- [ ] Versionar y documentar el contrato con OpenAPI.
- [ ] Verificar los límites de módulos con Spring Modulith.

**Guarda tu avance:**

```bash
git add sales-backend
git commit -m "Semana 1: backend base conectado a Oracle con categorías y productos"
git push
```

Compara tu trabajo con la solución: `git fetch origin && git diff origin/semana-01 -- sales-backend/src`.

**La próxima semana:** CRUD REST completo de `Producto`, con crear, editar y eliminar, validaciones y **manejo global de excepciones**. Ahí vas a eliminar esa traza del reto de arranque.
