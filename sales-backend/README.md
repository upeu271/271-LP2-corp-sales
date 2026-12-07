# sales-backend

Backend REST del **Sistema de Ventas** del curso Lenguaje de Programación II:
Spring Boot 4.0.7, Java 21, Spring Data JPA (Hibernate), Oracle 23 Free y
Spring Modulith. Es un único proyecto Maven organizado por paquetes de módulo
(`catalogo`, y luego `ventas` y `seguridad`).

## Requisitos

- **Java 21.** No instales Maven: el proyecto trae Maven Wrapper (`mvnw` / `mvnw.cmd`).
- **Docker**, para el contenedor Oracle del ambiente DEV.

## Levantar el ambiente DEV

1. Base de datos (la primera vez descarga la imagen y ejecuta `db/01_catalogo.sql`):

   ```bash
   docker compose -f compose-dev.yml up -d
   docker ps        # espera a ver sales-oracle (healthy)
   ```

2. Aplicación (perfil `dev`, definido en `application-dev.yml`):

   ```bash
   ./mvnw spring-boot:run          # macOS / Linux
   .\mvnw.cmd spring-boot:run      # Windows
   ```

## Verificar

| Qué | URL |
|---|---|
| Salud (incluye la conexión a Oracle) | <http://localhost:8080/actuator/health> |
| Endpoint de verificación | <http://localhost:8080/api/v1/hello> |
| Categorías (solo lectura) | <http://localhost:8080/api/v1/categorias> |
| Productos (CRUD) | <http://localhost:8080/api/v1/productos> |
| Contrato OpenAPI | <http://localhost:8080/v3/api-docs> |
| Swagger UI | <http://localhost:8080/swagger-ui.html> |

## API de productos (semana 2)

| Método | Ruta | Respuesta |
|---|---|---|
| GET | `/api/v1/productos` | 200 con la lista |
| GET | `/api/v1/productos/{id}` | 200, o 404 si no existe |
| POST | `/api/v1/productos` | 201 con el producto creado, o 400 si los datos no son válidos |
| PUT | `/api/v1/productos/{id}` | 200, 400 o 404 |
| DELETE | `/api/v1/productos/{id}` | 204 sin cuerpo, o 404 |

Ejemplo:

```bash
curl -i -X POST http://localhost:8080/api/v1/productos \
  -H 'Content-Type: application/json' \
  -d '{"nombre":"Yogurt fresa 1 L","precio":7.20,"stock":30}'
```

Reglas de `ProductoRequest` (Bean Validation): `nombre` obligatorio y de hasta 120
caracteres; `precio` obligatorio y `>= 0`; `stock` obligatorio y `>= 0`.
La tabla `PRODUCTOS` repite las dos últimas reglas con restricciones `CHECK`.

Los errores los arma `GlobalExceptionHandler` con el mismo formato:

```json
{"timestamp":"...","status":400,"error":"Bad Request",
 "message":"Error de validación en los datos enviados","path":"/api/v1/productos",
 "errores":{"nombre":"El nombre es obligatorio","precio":"El precio no puede ser negativo"}}
```

Otras piezas de la semana:

- **MapStruct** (`ProductoMapper`) convierte entre entidad y DTO; la implementación
  se genera al compilar en `target/generated-sources/annotations`.
- **`CorrelationIdFilter`** asigna a cada petición un `X-Trace-ID` (o reutiliza el
  que envía el cliente), lo devuelve en la respuesta y lo imprime en cada línea de
  log (`logback-spring.xml`). Los logs también se escriben en `logs/sales.log`.

## Pruebas


```bash
./mvnw clean test
```

`ModularityTests` y las pruebas `*ControllerTest` no necesitan Oracle;
`SalesBackendApplicationTests` levanta el contexto completo y sí lo necesita.

## Reiniciar la base de datos

El script de `db/` solo corre cuando se crea el volumen. Para empezar de cero:

```bash
docker compose -f compose-dev.yml down -v
docker compose -f compose-dev.yml up -d
```
