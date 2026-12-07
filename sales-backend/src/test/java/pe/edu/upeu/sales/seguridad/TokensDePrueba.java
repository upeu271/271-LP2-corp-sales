package pe.edu.upeu.sales.seguridad;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;

/**
 * Usuarios simulados para MockMvc: jwt() coloca directamente una autenticación JWT en la petición,
 * SIN firmar ni decodificar un token real (las pruebas de la capa web no dependen de las claves).
 * Se indican las authorities ya convertidas (ROLE_*) porque jwt() no usa nuestro JwtAuthenticationConverter.
 *
 * Uso: mockMvc.perform(get("/api/v1/productos").with(vendedor()))
 */
public final class TokensDePrueba {

    private TokensDePrueba() {
    }

    public static JwtRequestPostProcessor admin() {
        return usuario("admin", "ADMIN", "SUPERVISOR", "VENDEDOR");
    }

    public static JwtRequestPostProcessor supervisor() {
        return usuario("supervisor", "SUPERVISOR", "VENDEDOR");
    }

    public static JwtRequestPostProcessor vendedor() {
        return usuario("vendedor", "VENDEDOR");
    }

    public static JwtRequestPostProcessor usuario(String username, String... roles) {
        GrantedAuthority[] authorities = Arrays.stream(roles)
                .map(rol -> new SimpleGrantedAuthority("ROLE_" + rol)).toArray(GrantedAuthority[]::new);
        return jwt()
                .jwt(token -> token.subject(username)
                        .claim("realm_access", Map.of("roles", List.of(roles))))
                .authorities(authorities);
    }
}
