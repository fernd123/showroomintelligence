package com.showroomintelligence.backend.shared.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * CORS: permite que el frontend (Angular backoffice / app Ionic) consuma el API.
 * Los orígenes permitidos se configuran con app.cors.allowed-origins.
 */
@Configuration
@ConfigurationProperties(prefix = "app.cors")
public class CorsConfig {

    /** Patrones de origen permitidos (sobrescribibles por configuración). Permite cualquier puerto de localhost en desarrollo. */
    private List<String> allowedOrigins = List.of("http://localhost:*", "http://127.0.0.1:*", "capacitor://localhost", "ionic://localhost");

    public void setAllowedOrigins(List<String> allowedOrigins) {
        this.allowedOrigins = allowedOrigins;
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOriginPatterns(allowedOrigins);
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
