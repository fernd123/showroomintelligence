package com.showroomintelligence.backend.shared.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuración de OpenAPI. El contrato es la fuente de verdad del API;
 * Swagger UI queda en /swagger-ui.html y el esquema JSON en /v3/api-docs.
 */
@Configuration
public class OpenApiConfig {

    private static final String BEARER = "bearerAuth";

    @Bean
    public OpenAPI showroomOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Showroom Intelligence API")
                        .description("API del backend. Autenticación por JWT (Bearer) en todos los endpoints salvo el login.")
                        .version("0.1.0")
                        .license(new License().name("Propietario")))
                .addSecurityItem(new SecurityRequirement().addList(BEARER))
                .components(new Components().addSecuritySchemes(BEARER,
                        new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }
}
