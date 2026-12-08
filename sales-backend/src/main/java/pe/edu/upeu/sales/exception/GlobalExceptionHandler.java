package pe.edu.upeu.sales.exception;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.core.PropertyReferenceException;
import org.slf4j.MDC;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Traduce las excepciones de todos los controllers a un cuerpo JSON uniforme:
 * {timestamp, status, error, message, path} y, en errores de validación, "errores" por campo.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNotFound(ResourceNotFoundException ex,
                                                              HttpServletRequest request) {
        return construir(HttpStatus.NOT_FOUND, ex.getMessage(), request);
    }

    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<Map<String, Object>> handleConflict(ConflictException ex,
                                                              HttpServletRequest request) {
        return construir(HttpStatus.CONFLICT, ex.getMessage(), request);
    }

    /**
     * Red de seguridad: si una restricción de Oracle (UNIQUE, FK, CHECK) rechaza la operación
     * sin que el service lo haya previsto, se responde 409 sin exponer el ORA-xxxxx al cliente.
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, Object>> handleDataIntegrity(DataIntegrityViolationException ex,
                                                                   HttpServletRequest request) {
        log.warn("Restricción de base de datos violada: {}", ex.getMostSpecificCause().getMessage());
        return construir(HttpStatus.CONFLICT,
                "La operación entra en conflicto con los datos existentes", request);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex,
                                                                HttpServletRequest request) {
        Map<String, String> errores = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(error -> errores.putIfAbsent(error.getField(), error.getDefaultMessage()));

        ResponseEntity<Map<String, Object>> respuesta =
                construir(HttpStatus.BAD_REQUEST, "Error de validación en los datos enviados", request);
        respuesta.getBody().put("errores", errores);
        return respuesta;
    }

    /**
     * Un parámetro de la URL no se pudo convertir al tipo esperado: ?id=abc, ?desde=2026-13-45,
     * ?estado=PAGADA. Para fechas y enums se agrega una pista del formato o de los valores válidos.
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, Object>> handleTypeMismatch(MethodArgumentTypeMismatchException ex,
                                                                  HttpServletRequest request) {
        String mensaje = "El parámetro '" + ex.getName() + "' tiene un valor inválido: " + ex.getValue();
        Class<?> tipo = ex.getRequiredType();
        if (tipo == LocalDate.class) {
            mensaje += " (formato esperado: yyyy-MM-dd)";
        } else if (tipo != null && tipo.isEnum()) {
            mensaje += " (valores permitidos: " + Arrays.toString(tipo.getEnumConstants()) + ")";
        }
        return construir(HttpStatus.BAD_REQUEST, mensaje, request);
    }

    /** Falta un @RequestParam obligatorio (p. ej. /ventas/reporte sin ?desde=). */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<Map<String, Object>> handleMissingParam(MissingServletRequestParameterException ex,
                                                                  HttpServletRequest request) {
        return construir(HttpStatus.BAD_REQUEST,
                "Falta el parámetro obligatorio '" + ex.getParameterName() + "'", request);
    }

    /**
     * Restricciones de Bean Validation puestas directamente sobre parámetros del controller
     * (@PositiveOrZero int umbral, @Min/@Max int limite). Mismo formato que los errores del cuerpo.
     */
    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<Map<String, Object>> handleMethodValidation(HandlerMethodValidationException ex,
                                                                      HttpServletRequest request) {
        Map<String, String> errores = new LinkedHashMap<>();
        ex.getParameterValidationResults().forEach(resultado -> resultado.getResolvableErrors()
                .forEach(error -> errores.putIfAbsent(resultado.getMethodParameter().getParameterName(),
                        error.getDefaultMessage())));

        ResponseEntity<Map<String, Object>> respuesta =
                construir(HttpStatus.BAD_REQUEST, "Error de validación en los parámetros", request);
        respuesta.getBody().put("errores", errores);
        return respuesta;
    }

    /** Regla de negocio sobre los parámetros (p. ej. rango de fechas al revés). */
    @ExceptionHandler(SolicitudInvalidaException.class)
    public ResponseEntity<Map<String, Object>> handleSolicitudInvalida(SolicitudInvalidaException ex,
                                                                       HttpServletRequest request) {
        return construir(HttpStatus.BAD_REQUEST, ex.getMessage(), request);
    }

    /** ?sort=campoQueNoExiste: Spring Data no encuentra el atributo en la entidad. */
    @ExceptionHandler(PropertyReferenceException.class)
    public ResponseEntity<Map<String, Object>> handlePropertyReference(PropertyReferenceException ex,
                                                                       HttpServletRequest request) {
        return construir(HttpStatus.BAD_REQUEST,
                "No se puede ordenar ni filtrar por '" + ex.getPropertyName() + "'", request);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> handleNotReadable(HttpMessageNotReadableException ex,
                                                                 HttpServletRequest request) {
        return construir(HttpStatus.BAD_REQUEST, "El cuerpo de la petición no es un JSON válido", request);
    }

    /**
     * Método HTTP equivocado (p. ej. POST /ventas/1/anular, que es PATCH). Sin este handler responde
     * el /error de Spring Boot y, con DevTools en dev, incluye el stack trace completo en "trace".
     * Se agrega la cabecera Allow con los métodos que sí acepta la ruta.
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<Map<String, Object>> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex,
                                                                        HttpServletRequest request) {
        Set<HttpMethod> permitidos = ex.getSupportedHttpMethods() == null ? Set.of() : ex.getSupportedHttpMethods();
        String lista = permitidos.stream().map(HttpMethod::name).collect(Collectors.joining(", "));
        Map<String, Object> body = construir(HttpStatus.METHOD_NOT_ALLOWED,
                "El método " + ex.getMethod() + " no está permitido en esta ruta; usa " + lista, request).getBody();
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED)
                .allow(permitidos.toArray(HttpMethod[]::new))
                .body(body);
    }

    /**
     * Ruta inexistente (p. ej. /api/v1/noexiste). Igual que el 405 de la semana 9: sin este handler
     * responde el /error de Spring Boot con el stack trace completo (DevTools).
     */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNoResource(NoResourceFoundException ex,
                                                                HttpServletRequest request) {
        return construir(HttpStatus.NOT_FOUND, "No existe la ruta " + request.getMethod() + " "
                + request.getRequestURI(), request);
    }

    /**
     * Login o refresh fallidos (semana 10): BadCredentialsException y demás AuthenticationException
     * lanzadas DENTRO de un controller. Los 401 por token ausente o inválido no pasan por aquí: los
     * responde el filtro de Spring Security (JsonAuthenticationEntryPoint) con este mismo formato.
     */
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<Map<String, Object>> handleAuthentication(AuthenticationException ex,
                                                                    HttpServletRequest request) {
        return construir(HttpStatus.UNAUTHORIZED, ex.getMessage(), request);
    }

    /**
     * Semana 14: Content-Type equivocado (p. ej. un formulario o texto plano en lugar de JSON). Sin este
     * handler respondía el /error de Spring Boot: {"status":415,"error":"Unsupported Media Type"} SIN "message",
     * y el frontend mostraba su mensaje genérico.
     */
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<Map<String, Object>> handleMediaType(HttpMediaTypeNotSupportedException ex,
                                                               HttpServletRequest request) {
        MediaType tipo = ex.getContentType();
        String recibido = tipo == null ? "(ninguno)" : tipo.getType() + "/" + tipo.getSubtype();   // sin ";charset=..."
        return construir(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "El tipo de contenido " + recibido
                + " no está soportado; envía " + MediaType.APPLICATION_JSON_VALUE, request);
    }

    /**
     * 403 lanzado DENTRO del controller o del service (p. ej. una regla de negocio "solo tus ventas").
     * Sin este handler, el de Exception de abajo lo convertiría en un 500.
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, Object>> handleAccessDenied(AccessDeniedException ex,
                                                                  HttpServletRequest request) {
        return construir(HttpStatus.FORBIDDEN, "No tienes permiso para esta operación", request);
    }

    /**
     * Semana 14: la ÚLTIMA red. Cualquier otra excepción:
     * - Si es una excepción de Spring MVC que ya sabe su código (implementa ErrorResponse: 406, 413...),
     *   se respeta ese código con el mismo formato.
     * - Si no, es un error NUESTRO (un bug): se registra con el stack trace y al cliente solo le llega un
     *   500 genérico con el traceId para buscarlo en el log. Antes respondía el /error de Spring Boot, que
     *   en desarrollo (DevTools) incluye el stack trace completo en la respuesta.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleInesperado(Exception ex, HttpServletRequest request) {
        if (ex instanceof ErrorResponse conocido) {
            HttpStatusCode codigo = conocido.getStatusCode();
            String detalle = conocido.getBody().getDetail();
            HttpStatus status = HttpStatus.resolve(codigo.value());
            return construir(status == null ? HttpStatus.INTERNAL_SERVER_ERROR : status,
                    detalle == null ? "No se pudo procesar la petición" : detalle, request);
        }
        String traza = MDC.get("traceId");
        log.error("Error inesperado en {} {}", request.getMethod(), request.getRequestURI(), ex);
        return construir(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno del servidor"
                + (traza == null ? "" : ". Código de traza: " + traza), request);
    }

    private ResponseEntity<Map<String, Object>> construir(HttpStatus status, String mensaje,
                                                          HttpServletRequest request) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", Instant.now().toString());
        body.put("status", status.value());
        body.put("error", status.getReasonPhrase());
        body.put("message", mensaje);
        body.put("path", request.getRequestURI());
        return ResponseEntity.status(status).body(body);
    }
}
