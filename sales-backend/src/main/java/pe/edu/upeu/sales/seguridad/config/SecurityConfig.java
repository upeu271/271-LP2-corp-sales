package pe.edu.upeu.sales.seguridad.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.web.BearerTokenResolver;
import org.springframework.security.oauth2.server.resource.web.DefaultBearerTokenResolver;
import org.springframework.security.web.SecurityFilterChain;
import tools.jackson.databind.ObjectMapper;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Reglas de acceso de la API (semana 10).
 *
 * - Stateless: no hay sesión HTTP ni cookie; cada petición trae su JWT en "Authorization: Bearer ...".
 * - CSRF desactivado: CSRF ataca a quien se autentica con cookies que el navegador envía solo; con un
 *   token en una cabecera que el frontend pone a mano, ese ataque no aplica.
 * - CORS: cors(withDefaults()) reutiliza la configuración de CorsConfig (WebMvcConfigurer) y responde
 *   el preflight OPTIONS ANTES de exigir el token (el navegador nunca manda Authorization en el preflight).
 *
 * Las reglas se evalúan en orden: la primera que coincide gana; por eso lo específico va primero.
 */
@Configuration
@Import(JwtKeyConfig.class)
public class SecurityConfig {

    private static final String[] CATALOGO = {"/api/v1/productos/**", "/api/v1/categorias/**"};

    /** Rutas donde se IGNORA la cabecera Authorization (ver bearerTokenResolver). */
    private static final Set<String> SIN_BEARER = Set.of("/api/v1/auth/login", "/api/v1/auth/refresh");

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Del claim realm_access.roles = ["SUPERVISOR","VENDEDOR"] a las authorities ROLE_SUPERVISOR y
     * ROLE_VENDEDOR, que es lo que comparan hasRole("SUPERVISOR") / hasAnyRole(...).
     * (Mismo formato de claim que Keycloak, para que el día de mañana se pueda cambiar de emisor.)
     */
    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(jwt -> {
            Map<String, Object> realmAccess = jwt.getClaimAsMap("realm_access");
            Object roles = realmAccess == null ? null : realmAccess.get("roles");
            if (!(roles instanceof Collection<?> lista)) {
                return List.<GrantedAuthority>of();
            }
            return lista.stream()
                    .map(rol -> (GrantedAuthority) new SimpleGrantedAuthority("ROLE_" + rol))
                    .toList();
        });
        return converter;   // el "name" de la autenticación sigue siendo el claim "sub" (username)
    }

    /**
     * permitAll() NO basta para login y refresh: si la petición trae "Authorization: Bearer <vencido>",
     * el filtro del resource server intenta validarlo ANTES de mirar las reglas y responde 401
     * (justo cuando el frontend quiere renovar un token vencido). Aquí esas dos rutas no leen el Bearer.
     */
    @Bean
    public BearerTokenResolver bearerTokenResolver() {
        DefaultBearerTokenResolver porDefecto = new DefaultBearerTokenResolver();
        return request -> SIN_BEARER.contains(request.getRequestURI()) ? null : porDefecto.resolve(request);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   JwtAuthenticationConverter jwtAuthenticationConverter,
                                                   BearerTokenResolver bearerTokenResolver,
                                                   ObjectMapper objectMapper) throws Exception {
        var entryPoint = new JsonAuthenticationEntryPoint(objectMapper);     // 401
        var accessDenied = new JsonAccessDeniedHandler(objectMapper);        // 403

        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(Customizer.withDefaults())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // Públicos
                        .requestMatchers(HttpMethod.POST, "/api/v1/auth/login", "/api/v1/auth/refresh").permitAll()
                        .requestMatchers(HttpMethod.GET, "/.well-known/jwks.json").permitAll()
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                        .requestMatchers("/actuator/health", "/actuator/health/**").permitAll()
                        .requestMatchers("/error").permitAll()   // para que un 404/500 no se convierta en 401
                        // Administración
                        .requestMatchers("/actuator/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/v1/auth/registro").hasRole("ADMIN")
                        // Catálogo: leer cualquiera con sesión; escribir solo ADMIN
                        .requestMatchers(HttpMethod.GET, CATALOGO).authenticated()
                        .requestMatchers(CATALOGO).hasRole("ADMIN")
                        // Ventas
                        .requestMatchers(HttpMethod.GET, "/api/v1/ventas/reporte", "/api/v1/ventas/top-productos")
                                .hasAnyRole("SUPERVISOR", "ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/api/v1/ventas/*/anular").hasAnyRole("SUPERVISOR", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/v1/ventas").hasAnyRole("VENDEDOR", "SUPERVISOR", "ADMIN")
                        // Todo lo demás (GET /ventas, /auth/me, /hello...): basta con un token válido
                        .anyRequest().authenticated())
                .oauth2ResourceServer(oauth2 -> oauth2
                        .bearerTokenResolver(bearerTokenResolver)
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter))
                        .authenticationEntryPoint(entryPoint)
                        .accessDeniedHandler(accessDenied))
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(entryPoint)
                        .accessDeniedHandler(accessDenied));
        return http.build();
    }
}
