package com.showroomintelligence.backend.report.infrastructure;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Propiedades del informe de IA.
 *
 * @param enabled si false, se usa siempre la narrativa de plantilla (sin LLM)
 * @param baseUrl URL del servidor Ollama (API local)
 * @param model   modelo a usar (p. ej. llama3.1:8b, qwen2.5:7b)
 */
@ConfigurationProperties(prefix = "app.ai")
public record AiProperties(boolean enabled, String baseUrl, String model) {
    public AiProperties {
        if (baseUrl == null || baseUrl.isBlank()) {
            baseUrl = "http://localhost:11434";
        }
        if (model == null || model.isBlank()) {
            model = "llama3.1:8b";
        }
    }
}
