package com.showroomintelligence.backend.survey.application;

import com.showroomintelligence.backend.shared.domain.NotFoundException;
import com.showroomintelligence.backend.survey.domain.model.SurveyOption;
import com.showroomintelligence.backend.survey.domain.model.SurveyQuestion;
import com.showroomintelligence.backend.survey.domain.port.in.SurveyUseCase;
import com.showroomintelligence.backend.survey.domain.port.out.SurveyQuestionRepository;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Caso de uso de la encuesta. Gestiona las preguntas y calcula el vector inicial
 * del visitante: suma los pesos de estilo de las opciones elegidas y lo normaliza
 * a 100 (porcentajes), que es lo que consume {@code Visit.start(initialVector)}.
 */
@Service
public class SurveyService implements SurveyUseCase {

    private final SurveyQuestionRepository questions;

    public SurveyService(SurveyQuestionRepository questions) {
        this.questions = questions;
    }

    @Override
    public List<SurveyQuestion> listQuestions(boolean includeInactive) {
        return questions.findAll(includeInactive);
    }

    @Override
    public SurveyQuestion createQuestion(QuestionCommand cmd) {
        SurveyQuestion question = new SurveyQuestion(UUID.randomUUID(), cmd.text(), cmd.type(),
                cmd.order(), toOptions(cmd.options()), true);
        return questions.save(question);
    }

    @Override
    public SurveyQuestion updateQuestion(UUID id, QuestionCommand cmd) {
        SurveyQuestion current = questions.findById(id)
                .orElseThrow(() -> new NotFoundException("Pregunta no encontrada: " + id));
        SurveyQuestion updated = new SurveyQuestion(current.id(),
                cmd.text() != null ? cmd.text() : current.text(),
                cmd.type() != null ? cmd.type() : current.type(),
                cmd.order() >= 0 ? cmd.order() : current.order(),
                cmd.options() != null ? toOptions(cmd.options()) : current.options(),
                current.active());
        return questions.save(updated);
    }

    @Override
    public void deactivateQuestion(UUID id) {
        SurveyQuestion current = questions.findById(id)
                .orElseThrow(() -> new NotFoundException("Pregunta no encontrada: " + id));
        questions.save(current.deactivate());
    }

    @Override
    public Map<String, Integer> computeVector(List<UUID> selectedOptionIds) {
        // Índice opción -> pesos, a partir de todas las preguntas activas.
        Map<UUID, Map<String, Integer>> optionWeights = new LinkedHashMap<>();
        for (SurveyQuestion q : questions.findAll(false)) {
            for (SurveyOption o : q.options()) {
                optionWeights.put(o.id(), o.styleWeights());
            }
        }

        // Suma de pesos por eje.
        Map<String, Integer> raw = new LinkedHashMap<>();
        if (selectedOptionIds != null) {
            for (UUID optionId : selectedOptionIds) {
                Map<String, Integer> weights = optionWeights.get(optionId);
                if (weights != null) {
                    weights.forEach((style, w) -> raw.merge(style, w, Integer::sum));
                }
            }
        }

        return normalizeTo100(raw);
    }

    /** Normaliza el vector para que sus componentes sumen 100 (reparto proporcional). */
    private Map<String, Integer> normalizeTo100(Map<String, Integer> raw) {
        int total = raw.values().stream().mapToInt(Integer::intValue).sum();
        if (total <= 0) {
            return Map.of();
        }
        Map<String, Integer> normalized = new LinkedHashMap<>();
        int accumulated = 0;
        String lastKey = null;
        for (Map.Entry<String, Integer> e : raw.entrySet()) {
            int value = Math.round(100f * e.getValue() / total);
            normalized.put(e.getKey(), value);
            accumulated += value;
            lastKey = e.getKey();
        }
        // Ajuste de redondeo para que sume exactamente 100.
        if (lastKey != null && accumulated != 100) {
            normalized.merge(lastKey, 100 - accumulated, Integer::sum);
        }
        return normalized;
    }

    private List<SurveyOption> toOptions(List<OptionCommand> options) {
        if (options == null) {
            return List.of();
        }
        return options.stream()
                .map(o -> new SurveyOption(UUID.randomUUID(), o.label(), o.imageUrl(), o.styleWeights()))
                .toList();
    }
}
