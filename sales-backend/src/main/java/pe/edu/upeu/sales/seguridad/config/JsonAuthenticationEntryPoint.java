package pe.edu.upeu.sales.seguridad.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.server.resource.web.BearerTokenAuthenticationEntryPoint;
import org.springframework.security.web.AuthenticationEntryPoint;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;

/**
 * 401: no hay token, o el token no sirve (firma alterada, vencido, otro emisor, es un refreshToken...).
 * Primero delega en BearerTokenAuthenticationEntryPoint, que pone la cabecera estándar (RFC 6750)
 *   WWW-Authenticate: Bearer error="invalid_token", error_description="...", error_uri="..."
 * y después escribe el cuerpo JSON (el entry point de Spring deja el cuerpo vacío).
 */
@RequiredArgsConstructor
public class JsonAuthenticationEntryPoint implements AuthenticationEntryPoint {
    private final BearerTokenAuthenticationEntryPoint cabecera = new BearerTokenAuthenticationEntryPoint();
    private final ObjectMapper objectMapper;

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException ex) throws IOException {
        cabecera.commence(request, response, ex);
        String mensaje = ex instanceof OAuth2AuthenticationException oauth
                ? "Token inválido o vencido: " + oauth.getError().getDescription()
                : "Debes iniciar sesión: envía el token en la cabecera Authorization: Bearer <token>";
        RespuestaErrorJson.escribir(objectMapper, request, response, HttpStatus.UNAUTHORIZED, mensaje);
    }
}
