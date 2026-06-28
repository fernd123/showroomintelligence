package com.showroomintelligence.backend.recommendation.application;

import com.showroomintelligence.backend.collection.domain.model.Collection;
import com.showroomintelligence.backend.collection.domain.model.StyleWeight;
import com.showroomintelligence.backend.collection.domain.port.out.CollectionRepository;
import com.showroomintelligence.backend.recommendation.domain.port.in.RecommendationUseCase.Recommendation;
import com.showroomintelligence.backend.visit.domain.model.InteractionType;
import com.showroomintelligence.backend.visit.domain.model.Visit;
import com.showroomintelligence.backend.visit.domain.port.out.VisitRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

/**
 * Pruebas del motor de recomendación: afinidad con el perfil y exclusión de lo visto.
 */
@ExtendWith(MockitoExtension.class)
class RecommendationServiceTest {

    @Mock VisitRepository visits;
    @Mock CollectionRepository collections;
    @InjectMocks RecommendationService service;

    private final UUID showroomId = UUID.randomUUID();

    private Collection coll(String name, String style, int weight) {
        return new Collection(UUID.randomUUID(), name, null, "Marvella", null, null, null, null, null,
                List.of(new StyleWeight(style, weight)), null, true, null, true);
    }

    @Test
    @DisplayName("recomienda primero lo más afín al vector del visitante")
    void recommendsByAffinity() {
        Visit visit = Visit.start(showroomId, "Marta", null, null, "Arquitecto", null, null,
                Map.of("natural", 80, "minimalista", 20));
        when(visits.findById(visit.id())).thenReturn(Optional.of(visit));
        Collection natural = coll("Texturas", "natural", 3);
        Collection minimal = coll("Mármol", "minimalista", 3);
        when(collections.findAvailableInShowroom(showroomId)).thenReturn(List.of(minimal, natural));

        List<Recommendation> recs = service.forVisit(visit.id(), 5);

        assertThat(recs).hasSize(2);
        assertThat(recs.get(0).name()).isEqualTo("Texturas");   // natural pesa más en el perfil
        assertThat(recs.get(0).matchPct()).isEqualTo(100);
        assertThat(recs.get(0).reason()).isEqualTo("natural");
    }

    @Test
    @DisplayName("no recomienda colecciones ya vistas")
    void excludesSeen() {
        Visit visit = Visit.start(showroomId, "Marta", null, null, "Arquitecto", null, null, Map.of("natural", 50));
        Collection natural = coll("Texturas", "natural", 3);
        visit.addInteraction(natural.id(), InteractionType.LOVE);
        when(visits.findById(visit.id())).thenReturn(Optional.of(visit));
        when(collections.findAvailableInShowroom(showroomId)).thenReturn(List.of(natural));

        List<Recommendation> recs = service.forVisit(visit.id(), 5);

        assertThat(recs).isEmpty();
    }
}
