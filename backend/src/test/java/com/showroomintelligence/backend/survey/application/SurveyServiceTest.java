package com.showroomintelligence.backend.survey.application;

import com.showroomintelligence.backend.survey.domain.model.QuestionType;
import com.showroomintelligence.backend.survey.domain.model.SurveyOption;
import com.showroomintelligence.backend.survey.domain.model.SurveyQuestion;
import com.showroomintelligence.backend.survey.domain.port.out.SurveyQuestionRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

/**
 * Pruebas del cálculo del vector inicial a partir de las respuestas de la encuesta.
 */
@ExtendWith(MockitoExtension.class)
class SurveyServiceTest {

    @Mock SurveyQuestionRepository questions;
    @InjectMocks SurveyService service;

    private final UUID optMinimal = UUID.randomUUID();
    private final UUID optNatural = UUID.randomUUID();

    private SurveyQuestion question() {
        return new SurveyQuestion(UUID.randomUUID(), "¿Qué atmósfera prefieres?", QuestionType.VISUAL, 0,
                List.of(
                        new SurveyOption(optMinimal, "Minimalismo", null, Map.of("minimalista", 3, "clasico", 1)),
                        new SurveyOption(optNatural, "Texturas", null, Map.of("natural", 3, "mediterraneo", 2))),
                true);
    }

    @Test
    @DisplayName("computeVector suma pesos y normaliza a 100")
    void computeVectorNormalizes() {
        when(questions.findAll(false)).thenReturn(List.of(question()));

        // Elige minimalismo (3 minimalista + 1 clasico = 4 puntos)
        Map<String, Integer> vector = service.computeVector(List.of(optMinimal));

        assertThat(vector.values().stream().mapToInt(Integer::intValue).sum()).isEqualTo(100);
        assertThat(vector.get("minimalista")).isEqualTo(75); // 3/4
        assertThat(vector.get("clasico")).isEqualTo(25);     // 1/4
    }

    @Test
    @DisplayName("varias respuestas combinan sus pesos")
    void combinesAnswers() {
        when(questions.findAll(false)).thenReturn(List.of(question()));

        Map<String, Integer> vector = service.computeVector(List.of(optMinimal, optNatural));

        // total = 4 + 5 = 9; suma normalizada = 100
        assertThat(vector.values().stream().mapToInt(Integer::intValue).sum()).isEqualTo(100);
        assertThat(vector).containsKeys("minimalista", "clasico", "natural", "mediterraneo");
    }

    @Test
    @DisplayName("sin respuestas devuelve vector vacío")
    void emptyWhenNoAnswers() {
        when(questions.findAll(false)).thenReturn(List.of(question()));
        assertThat(service.computeVector(List.of())).isEmpty();
    }
}
