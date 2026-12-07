# sales-backend

Backend REST del **Sistema de Ventas** del curso Lenguaje de Programación II:
Spring Boot 4.0.7, Java 21, Spring Data JPA (Hibernate), Oracle 23 Free y
Spring Modulith. Es un único proyecto Maven organizado por paquetes de módulo
(`catalogo`, y luego `ventas` y `seguridad`).

## Requisitos

- **Java 21.** No instales Maven: el proyecto trae Maven Wrapper (`mvnw` / `mvnw.cmd`).
- **Docker**, para el contenedor Oracle del ambiente DEV.

## Levantar el ambiente DEV

1. Base de datos (la primera vez descarga la imagen y ejecuta los scripts de `db/` en orden:
   `01_catalogo.sql`, `02_producto_categoria.sql`):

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
| Categorías (CRUD) | <http://localhost:8080/api/v1/categorias> |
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

Ejemplo (desde la semana 3 el producto exige `categoriaId`):

```bash
curl -i -X POST http://localhost:8080/api/v1/productos \
  -H 'Content-Type: application/json' \
  -d '{"nombre":"Yogurt fresa 1 L","precio":7.20,"stock":30,"categoriaId":4}'
```

Reglas de `ProductoRequest` (Bean Validation): `nombre` obligatorio y de hasta 120
caracteres; `precio` obligatorio y `>= 0`; `stock` obligatorio y `>= 0`;
`categoriaId` obligatorio (semana 3).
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

## Objetos relacionados: categorías y productos (semana 3)

Cada producto pertenece a una categoría (`@ManyToOne(fetch = LAZY)` sobre la columna
`ID_CATEGORIA`, que `db/02_producto_categoria.sql` vuelve `NOT NULL`).

| Método | Ruta | Respuesta |
|---|---|---|
| GET | `/api/v1/categorias` | 200 con la lista |
| GET | `/api/v1/categorias/{id}` | 200, o 404 |
| GET | `/api/v1/categorias/{id}/productos` | 200 con los productos de la categoría, o 404 |
| POST | `/api/v1/categorias` | 201, 400 (datos inválidos) o 409 (nombre repetido) |
| PUT | `/api/v1/categorias/{id}` | 200, 400, 404 o 409 |
| DELETE | `/api/v1/categorias/{id}` | 204, 404, o **409 si tiene productos** |
| GET | `/api/v1/productos?categoriaId=1` | 200 filtrado, o 404 si la categoría no existe |

El producto ahora responde con su categoría anidada (`CategoriaResumen`):

```json
{"id":9,"nombre":"Yogurt fresa 1 L","precio":7.20,"stock":30,"categoria":{"id":4,"nombre":"Lácteos"}}
```

Crear o actualizar un producto con un `categoriaId` que no existe responde 404
(`"Categoría no encontrada: 99"`). Eliminar una categoría con productos responde 409
(`ConflictException`); como red de seguridad, `GlobalExceptionHandler` también
convierte cualquier `DataIntegrityViolationException` de Oracle en 409.

Para evitar el problema N+1, `ProductoRepository` carga la categoría en el mismo
`SELECT` con `@EntityGraph(attributePaths = "categoria")` (míralo en la consola:
`show-sql` está activo en el perfil `dev`).

## Ventas: operación cabecera–detalle (semana 4)

Nuevo módulo Spring Modulith `ventas` (`pe.edu.upeu.sales.ventas`). Tablas en `db/03_ventas.sql`:
`VENTAS` (cabecera: fecha, estado `REGISTRADA`/`ANULADA`, total) y `DETALLE_VENTAS`
(una fila por producto: cantidad, precio unitario, subtotal; FK a `VENTAS` y a `PRODUCTOS`,
`CHECK (CANTIDAD > 0)`).

| Método | Ruta | Respuesta |
|---|---|---|
| GET | `/api/v1/ventas` | 200 con las ventas y sus detalles |
| GET | `/api/v1/ventas/{id}` | 200, o 404 |
| POST | `/api/v1/ventas` | 201, 400 (sin detalles, cantidad <= 0...), 404 (producto inexistente) o **409 (stock insuficiente)** |

```bash
curl -i -X POST http://localhost:8080/api/v1/ventas -H 'Content-Type: application/json' \
  -d '{"detalles":[{"productoId":1,"cantidad":2},{"productoId":2,"cantidad":3}]}'
```

El cliente solo envía `productoId` y `cantidad`; el precio lo toma el servidor del catálogo.
`VentaServiceImpl.crear` es `@Transactional`: si una línea falla (por ejemplo
`"Stock insuficiente para Detergente 2 kg: disponible 25, solicitado 100"`), se hace
**rollback** de todo: no se crea la venta y no cambia el stock de ninguna línea anterior.

`ventas` solo usa la API pública del catálogo (`ProductoService` y `ProductoResponse`, expuestos con
`@NamedInterface` en sus `package-info.java`); `ventas/package-info.java` lo declara con
`allowedDependencies` y `ModularityTests` lo verifica.

Si ya tenías el volumen de Oracle creado, aplica el script nuevo reiniciando la base de datos
(ver abajo) o ejecútalo a mano:

```bash
docker exec -i sales-oracle sqlplus -s / as sysdba < db/03_ventas.sql
```

## Pruebas


```bash
./mvnw clean test
```

`ModularityTests`, las pruebas `*ControllerTest` y `VentaServiceImplTest` no necesitan Oracle;
`SalesBackendApplicationTests` y `VentaRollbackTest` (rollback real de una venta sin stock) levantan
el contexto completo y sí lo necesitan.

## Reiniciar la base de datos

Los scripts de `db/` solo corren cuando se crea el volumen. Para empezar de cero:

```bash
docker compose -f compose-dev.yml down -v
docker compose -f compose-dev.yml up -d
```
