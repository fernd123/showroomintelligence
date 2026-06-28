package com.showroomintelligence.backend.visitor.application;

import com.showroomintelligence.backend.visit.domain.model.Interaction;
import com.showroomintelligence.backend.visit.domain.model.InteractionType;
import com.showroomintelligence.backend.visit.domain.model.Visit;
import com.showroomintelligence.backend.visit.domain.model.VisitStatus;
import com.showroomintelligence.backend.visit.domain.port.out.VisitRepository;
import com.showroomintelligence.backend.visitor.domain.port.in.VisitorUseCase.VisitSummary;
import com.showroomintelligence.backend.visitor.domain.port.out.VisitorRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VisitorServiceTest {

    @Mock VisitorRepository visitors;
    @Mock VisitRepository visits;
    @InjectMocks VisitorService service;

    @Test
    @DisplayName("myVisits normaliza email antes de consultar el repositorio")
    void myVisitsNormalizesEmail() {
        when(visits.findByVisitorEmail("luis@gmail.com")).thenReturn(List.of());

        service.myVisits("  LUIS@GMAIL.COM ");

        verify(visits).findByVisitorEmail("luis@gmail.com");
    }

    @Test
    @DisplayName("myVisits ordena por startedAt descendente")
    void myVisitsSortsByStartDesc() {
        UUID showroomId = UUID.randomUUID();
        UUID collectionId = UUID.randomUUID();
        Instant older = Instant.parse("2026-06-20T10:00:00Z");
        Instant newer = Instant.parse("2026-06-21T10:00:00Z");

        Visit first = new Visit(UUID.randomUUID(), showroomId, "Luis", "luis@gmail.com", null,
                "Particular", null, null, Map.of(), List.of(
                new Interaction(UUID.randomUUID(), collectionId, InteractionType.VIEW, older)
        ), older, null, VisitStatus.ACTIVE);

        Visit second = new Visit(UUID.randomUUID(), showroomId, "Luis", "luis@gmail.com", null,
                "Particular", null, null, Map.of(), List.of(
                new Interaction(UUID.randomUUID(), collectionId, InteractionType.LOVE, newer)
        ), newer, null, VisitStatus.ACTIVE);

        when(visits.findByVisitorEmail("luis@gmail.com")).thenReturn(List.of(first, second));

        List<VisitSummary> result = service.myVisits("luis@gmail.com");

        assertThat(result).hasSize(2);
        assertThat(result.get(0).startedAt()).isEqualTo(newer);
        assertThat(result.get(1).startedAt()).isEqualTo(older);
    }
}

