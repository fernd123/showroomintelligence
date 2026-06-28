package com.showroomintelligence.backend.analytics.application;

import com.showroomintelligence.backend.analytics.domain.port.in.AnalyticsUseCase.DashboardSummary;
import com.showroomintelligence.backend.analytics.domain.port.in.AnalyticsUseCase.TopCollection;
import com.showroomintelligence.backend.collection.domain.model.Collection;
import com.showroomintelligence.backend.collection.domain.port.out.CollectionRepository;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

/**
 * Pruebas del servicio de analítica: las métricas se derivan de visitas reales.
 */
@ExtendWith(MockitoExtension.class)
class AnalyticsServiceTest {

    @Mock VisitRepository visits;
    @Mock CollectionRepository collections;
    @InjectMocks AnalyticsService service;

    private final UUID showroomId = UUID.randomUUID();

    private Visit hotVisit() {
        Visit v = Visit.start(showroomId, "Marta", "m@mf.com", null, "Arquitecto", "MF", null, Map.of());
        UUID petra = UUID.randomUUID();
        v.addInteraction(petra, InteractionType.LOVE);   // 50
        v.addInteraction(petra, InteractionType.SAVE);   // 25
        v.addInteraction(petra, InteractionType.PHOTO);  // 20
        v.addInteraction(petra, InteractionType.VIEW);   // 5 -> 100 (hot)
        return v;
    }

    @Test
    @DisplayName("dashboard sin datos devuelve ceros")
    void dashboardEmpty() {
        when(visits.findByShowroom(showroomId)).thenReturn(List.of());
        DashboardSummary s = service.dashboard(showroomId);
        assertThat(s.visitorsToday()).isZero();
        assertThat(s.hotLeads()).isZero();
        assertThat(s.conversionPct()).isZero();
    }

    @Test
    @DisplayName("dashboard cuenta lead caliente y score medio reales")
    void dashboardWithData() {
        when(visits.findByShowroom(showroomId)).thenReturn(List.of(hotVisit()));
        DashboardSummary s = service.dashboard(showroomId);
        assertThat(s.hotLeads()).isEqualTo(1);
        assertThat(s.activeNow()).isEqualTo(1);
        assertThat(s.avgLeadScore()).isEqualTo(100);
        assertThat(s.conversionPct()).isEqualTo(100);
    }

    @Test
    @DisplayName("topCollections ordena por Interest Score y resuelve el nombre")
    void topCollections() {
        Visit v = hotVisit();
        UUID cid = v.interestScoreByCollection().keySet().iterator().next();
        when(visits.findByShowroom(showroomId)).thenReturn(List.of(v));
        lenient().when(collections.findById(any())).thenReturn(Optional.of(
                new Collection(cid, "Colección Petra", null, "Marvella", null, null,
                        null, null, null, null, null, true, null, true)));

        List<TopCollection> top = service.topCollections(showroomId, 5);

        assertThat(top).hasSize(1);
        assertThat(top.get(0).interestScore()).isEqualTo(100);
        assertThat(top.get(0).name()).isEqualTo("Colección Petra");
    }
}
