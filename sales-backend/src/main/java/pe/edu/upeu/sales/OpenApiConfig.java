package pe.edu.upeu.sales;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Semana 10: esquema "bearerAuth" (HTTP Bearer, JWT). Swagger UI muestra el botón "Authorize":
 * se pega el accessToken del login y lo envía como "Authorization: Bearer ..." en cada prueba.
 * Se aplica a todas las operaciones; las públicas (login, refresh, jwks) lo anulan con @SecurityRequirements.
 */
@Configuration
public class OpenApiConfig {

    private static final String ESQUEMA_JWT = "bearerAuth";

    @Bean
    OpenAPI salesOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Sistema de Ventas API")
                        .version("v1")
                        .description("Contrato REST del backend del sistema de ventas (LP2). "
                                + "Inicia sesión en POST /api/v1/auth/login y pega el accessToken en Authorize."))
                .components(new Components().addSecuritySchemes(ESQUEMA_JWT, new SecurityScheme()
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList(ESQUEMA_JWT));
    }
}
