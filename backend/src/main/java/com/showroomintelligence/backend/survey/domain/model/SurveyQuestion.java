package com.showroomintelligence.backend.survey.domain.model;

import java.util.List;
import java.util.UUID;

/**
 * Pregunta de la encuesta de personalidad (modelo de dominio puro).
 */
public record SurveyQuestion(
        UUID id,
        String text,
        QuestionType type,
        int order,
        List<SurveyOption> options,
        boolean active
) {
    public SurveyQuestion {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("text obligatorio");
        }
        if (type == null) {
            throw new IllegalArgumentException("type obligatorio");
        }
        options = options == null ? List.of() : List.copyOf(options);
    }

    public SurveyQuestion deactivate() {
        return new SurveyQuestion(id, text, type, order, options, false);
    }
}
