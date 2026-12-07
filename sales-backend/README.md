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
| Recursos iniciales | <http://localhost:8080/api/v1/categorias>, <http://localhost:8080/api/v1/productos> |
| Contrato OpenAPI | <http://localhost:8080/v3/api-docs> |
| Swagger UI | <http://localhost:8080/swagger-ui.html> |

Pruebas:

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
