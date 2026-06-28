package com.showroomintelligence.backend.auth.infrastructure.security;

import com.showroomintelligence.backend.auth.infrastructure.out.security.JwtTokenProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Configuración de seguridad: stateless, JWT en cada request (filtro propio),
 * y rutas públicas solo para login, OpenAPI/Swagger y consola H2.
 */
@Configuration
@EnableMethodSecurity   // habilita @PreAuthorize por rol en los casos de uso/controladores
public class SecurityConfig {

    private static final String[] PUBLIC = {
            "/api/v1/auth/**",
            "/api/v1/branding",
            "/api/v1/visitor/**",
            // App del visitante (sin login). Las mutaciones de gestión siguen
            // protegidas por @PreAuthorize de rol a nivel de método.
            "/api/v1/visits/**",
            "/api/v1/survey/**",
            "/api/v1/collections/**",
            "/api/v1/visitor-types",
            "/api/v1/showrooms/*/map/**",
            "/api/v1/showrooms/*/report-template",
            "/api/v1/showrooms/*/report-template/preview-pdf",
            "/api/v1/showrooms/*",
            "/api/v1/modules",
            "/api/v1/qr/**",
            "/v3/api-docs/**",
            "/swagger-ui/**",
            "/swagger-ui.html",
            "/h2-console/**"
    };

    private final JwtTokenProvider tokenProvider;
    private final JsonAuthenticationEntryPoint authenticationEntryPoint;

    public SecurityConfig(JwtTokenProvider tokenProvider, JsonAuthenticationEntryPoint authenticationEntryPoint) {
        this.tokenProvider = tokenProvider;
        this.authenticationEntryPoint = authenticationEntryPoint;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(Customizer.withDefaults())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(PUBLIC).permitAll()
                        .anyRequest().authenticated())
                .exceptionHandling(e -> e.authenticationEntryPoint(authenticationEntryPoint))
                .headers(h -> h.frameOptions(frame -> frame.disable())) // consola H2
                .addFilterBefore(new JwtAuthenticationFilter(tokenProvider),
                        UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
