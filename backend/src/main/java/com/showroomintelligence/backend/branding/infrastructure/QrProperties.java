package com.showroomintelligence.backend.branding.infrastructure;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Propiedades de los deep-links que se codifican en los QR.
 * @param baseUrl base del enlace, p. ej. https://app.showroomintelligence.com
 */
@ConfigurationProperties(prefix = "app.qr")
public record QrProperties(String baseUrl) {
    public QrProperties {
        if (baseUrl == null || baseUrl.isBlank()) {
            baseUrl = "https://app.showroomintelligence.com";
        }
    }
}
