package com.showroomintelligence.backend.survey.domain.model;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Opción de respuesta de una pregunta. Cada opción aporta pesos a los ejes de
 * estilo: al elegirla, esos pesos suman al vector de personalidad del visitante.
 *
 * @param styleWeights mapa eje-de-estilo -> peso (p. ej. {"minimalista":3,"clasico":1})
 */
public record SurveyOption(
        UUID id,
        String label,
        String imageUrl,
        Map<String, Integer> styleWeights
) {
    public SurveyOption {
        if (label == null || label.isBlank()) {
            throw new IllegalArgumentException("label de opción obligatorio");
        }
        styleWeights = styleWeights == null ? Map.of() : Map.copyOf(styleWeights);
    }
}
