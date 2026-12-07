package pe.edu.upeu.sales;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * CORS: el navegador solo deja que una página de OTRO origen (p. ej. Angular en http://localhost:4200)
 * lea las respuestas de esta API si el servidor lo autoriza con cabeceras Access-Control-*.
 * Antes de un POST/PUT/PATCH/DELETE con JSON, el navegador envía un "preflight" (OPTIONS) para preguntar.
 *
 * Los orígenes permitidos se leen de sales.cors.allowed-origins (lista separada por comas), así cada
 * ambiente define los suyos sin recompilar (variable de entorno SALES_CORS_ALLOWED_ORIGINS).
 */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    /** Spring convierte "a,b,c" en un arreglo; si la propiedad no existe se usa el frontend local. */
    @Value("${sales.cors.allowed-origins:http://localhost:4200}")
    private String[] allowedOrigins;

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins(allowedOrigins)
                .allowedMethods("GET", "POST", "PUT", "PATCH", "DELETE")
                .allowedHeaders("*")
                .exposedHeaders("X-Trace-ID")   // para que el frontend pueda leer el id de correlación
                .maxAge(3600);                  // el navegador recuerda el preflight 1 hora
    }
}
