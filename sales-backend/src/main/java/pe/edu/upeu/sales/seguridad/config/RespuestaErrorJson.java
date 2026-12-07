package pe.edu.upeu.sales.seguridad.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Los 401/403 de Spring Security se producen en un FILTRO, antes de llegar a un controller, así que
 * GlobalExceptionHandler (@RestControllerAdvice) no los ve. Aquí se escribe el mismo cuerpo JSON
 * {timestamp, status, error, message, path} para que el frontend trate todos los errores igual.
 */
final class RespuestaErrorJson {

    private RespuestaErrorJson() {
    }

    static void escribir(ObjectMapper objectMapper, HttpServletRequest request, HttpServletResponse response,
                         HttpStatus status, String mensaje) throws IOException {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("timestamp", Instant.now().toString());
        body.put("status", status.value());
        body.put("error", status.getReasonPhrase());
        body.put("message", mensaje);
        body.put("path", request.getRequestURI());
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        objectMapper.writeValue(response.getOutputStream(), body);
    }
}
