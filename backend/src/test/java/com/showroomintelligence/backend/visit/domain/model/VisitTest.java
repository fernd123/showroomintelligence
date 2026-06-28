package com.showroomintelligence.backend.visit.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Pruebas unitarias del agregado de visita: cálculo de Lead Score, lead caliente,
 * Interest Score por colección y reglas de ciclo de vida. Dominio puro, sin mocks.
 */
class VisitTest {

    private Visit newVisit() {
        return Visit.start(UUID.randomUUID(), "Marta Ferrer", "marta@estudiomf.com",
                null, "Arquitecto", "Estudio MF", null, Map.of("minimalista", 70, "natural", 30));
    }

    @Test
    @DisplayName("Lead Score suma los pesos de las interacciones")
    void leadScoreSumsWeights() {
        Visit visit = newVisit();
        UUID petra = UUID.randomUUID();
        visit.addInteraction(petra, InteractionType.LOVE);   // 50
        visit.addInteraction(petra, InteractionType.SHARE);  // 40

        assertThat(visit.leadScore()).isEqualTo(90);
        assertThat(visit.isHotLead()).isFalse();
    }

    @Test
    @DisplayName("supera el umbral -> lead caliente")
    void hotLeadThreshold() {
        Visit visit = newVisit();
        visit.addInteraction(UUID.randomUUID(), InteractionType.LOVE);  // 50
        visit.addInteraction(UUID.randomUUID(), InteractionType.SAVE);  // 25
        visit.addInteraction(UUID.randomUUID(), InteractionType.PHOTO); // 20
        visit.addInteraction(UUID.randomUUID(), InteractionType.VIEW);  // 5  -> 100

        assertThat(visit.leadScore()).isEqualTo(100);
        assertThat(visit.isHotLead()).isTrue();
    }

    @Test
    @DisplayName("Interest Score agrupa pesos por colección")
    void interestScoreByCollection() {
        Visit visit = newVisit();
        UUID petra = UUID.randomUUID();
        UUID roble = UUID.randomUUID();
        visit.addInteraction(petra, InteractionType.LOVE);   // 50
        visit.addInteraction(petra, InteractionType.VIEW);   // 5  -> 55
        visit.addInteraction(roble, InteractionType.SAVE);   // 25

        Map<UUID, Integer> scores = visit.interestScoreByCollection();
        assertThat(scores).containsEntry(petra, 55).containsEntry(roble, 25);
    }

    @Test
    @DisplayName("no se puede interactuar tras finalizar")
    void noInteractionAfterFinish() {
        Visit visit = newVisit();
        visit.finish();

        assertThat(visit.status()).isEqualTo(VisitStatus.FINISHED);
        assertThatThrownBy(() -> visit.addInteraction(UUID.randomUUID(), InteractionType.LIKE))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    @DisplayName("no se puede finalizar dos veces")
    void noDoubleFinish() {
        Visit visit = newVisit();
        visit.finish();
        assertThatThrownBy(visit::finish).isInstanceOf(IllegalStateException.class);
    }
}
