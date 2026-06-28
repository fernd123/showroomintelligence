package com.showroomintelligence.backend.survey.domain.port.in;

import com.showroomintelligence.backend.survey.domain.model.QuestionType;
import com.showroomintelligence.backend.survey.domain.model.SurveyQuestion;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Puerto de entrada de la encuesta: gestión de preguntas (backoffice) y
 * cálculo del vector inicial a partir de las respuestas (app del visitante).
 */
public interface SurveyUseCase {

    List<SurveyQuestion> listQuestions(boolean includeInactive);

    SurveyQuestion createQuestion(QuestionCommand command);

    SurveyQuestion updateQuestion(UUID id, QuestionCommand command);

    void deactivateQuestion(UUID id);

    /**
     * Calcula el vector inicial sumando los pesos de las opciones elegidas y
     * normalizándolo a 100. La clave de cada respuesta es el id de la opción.
     */
    Map<String, Integer> computeVector(List<UUID> selectedOptionIds);

    record OptionCommand(String label, String imageUrl, Map<String, Integer> styleWeights) {}

    record QuestionCommand(String text, QuestionType type, int order, List<OptionCommand> options) {}
}
