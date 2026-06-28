package com.showroomintelligence.backend.auth.infrastructure.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/** Propiedades de JWT cargadas desde application.yml (prefijo security.jwt). */
@ConfigurationProperties(prefix = "security.jwt")
public record JwtProperties(String secret, Duration expiration) {
}
