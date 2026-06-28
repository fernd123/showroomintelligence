package com.showroomintelligence.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * Punto de entrada de la aplicación.
 *
 * <p>Arquitectura hexagonal: cada contexto (auth, showroom, ...) se organiza en
 * domain (modelo + puertos), application (casos de uso) e infrastructure (adaptadores).
 */
@SpringBootApplication
@ConfigurationPropertiesScan
@EnableAsync
public class ShowroomIntelligenceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ShowroomIntelligenceApplication.class, args);
    }
}
