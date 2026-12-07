package pe.edu.upeu.sales;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI salesOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Sistema de Ventas API")
                .version("v1")
                .description("Contrato REST del backend del sistema de ventas (LP2)"));
    }
}
