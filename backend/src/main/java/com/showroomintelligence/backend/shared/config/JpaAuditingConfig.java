package com.showroomintelligence.backend.shared.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

/**
 * Activa la auditoría de JPA y resuelve el "auditor" (usuario responsable de la
 * escritura) a partir del SecurityContext. El filtro JWT coloca el email del
 * usuario como nombre de la autenticación; para procesos del sistema (seed,
 * tareas async sin contexto) se registra "system".
 */
@Configuration
@EnableJpaAuditing(auditorAwareRef = "auditorAware")
public class JpaAuditingConfig {

    @Bean
    public AuditorAware<String> auditorAware() {
        return () -> {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
                return Optional.of("system");
            }
            return Optional.ofNullable(auth.getName()).or(() -> Optional.of("system"));
        };
    }
}
