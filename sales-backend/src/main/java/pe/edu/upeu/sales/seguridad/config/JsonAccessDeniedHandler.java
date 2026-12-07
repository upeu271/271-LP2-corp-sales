package pe.edu.upeu.sales.seguridad.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.web.access.BearerTokenAccessDeniedHandler;
import org.springframework.security.web.access.AccessDeniedHandler;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;

/**
 * 403: el token es válido (sabemos QUIÉN es) pero su rol no alcanza para esta operación.
 * Igual que el 401: cabecera WWW-Authenticate estándar + cuerpo JSON uniforme.
 */
@RequiredArgsConstructor
public class JsonAccessDeniedHandler implements AccessDeniedHandler {
    private final BearerTokenAccessDeniedHandler cabecera = new BearerTokenAccessDeniedHandler();
    private final ObjectMapper objectMapper;

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
                       AccessDeniedException ex) throws IOException {
        cabecera.handle(request, response, ex);
        Authentication autenticado = SecurityContextHolder.getContext().getAuthentication();
        String usuario = autenticado == null ? "?" : autenticado.getName();   // el "sub" del token
        RespuestaErrorJson.escribir(objectMapper, request, response, HttpStatus.FORBIDDEN,
                "El usuario '" + usuario + "' no tiene permiso para esta operación");
    }
}
