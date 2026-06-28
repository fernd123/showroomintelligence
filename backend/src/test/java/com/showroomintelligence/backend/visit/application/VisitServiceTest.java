package com.showroomintelligence.backend.visit.application;

import com.showroomintelligence.backend.collection.domain.model.Collection;
import com.showroomintelligence.backend.collection.domain.port.out.CollectionRepository;
import com.showroomintelligence.backend.shared.domain.NotFoundException;
import com.showroomintelligence.backend.showroom.domain.model.Showroom;
import com.showroomintelligence.backend.showroom.domain.port.out.ShowroomRepository;
import com.showroomintelligence.backend.visit.domain.model.InteractionType;
import com.showroomintelligence.backend.visit.domain.model.Visit;
import com.showroomintelligence.backend.visit.domain.port.in.VisitUseCase.StartVisitCommand;
import com.showroomintelligence.backend.visit.domain.port.in.VisitUseCase.UpdateVisitCommand;
import com.showroomintelligence.backend.visit.domain.port.out.VisitRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * Pruebas del caso de uso de visitas: validaciones de sede y colección.
 */
@ExtendWith(MockitoExtension.class)
class VisitServiceTest {

    @Mock VisitRepository visits;
    @Mock ShowroomRepository showrooms;
    @Mock CollectionRepository collections;
    @InjectMocks VisitService service;

    private final UUID showroomId = UUID.randomUUID();

    private StartVisitCommand startCmd() {
        return new StartVisitCommand(showroomId, "Marta", "marta@mf.com", null,
                "Arquitecto", "Estudio MF", null, Map.of("minimalista", 70));
    }

    @Test
    @DisplayName("start valida que la sede exista")
    void startValidatesShowroom() {
        when(showrooms.findById(showroomId)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.start(startCmd())).isInstanceOf(NotFoundException.class);
    }

    @Test
    @DisplayName("start persiste una visita activa")
    void startCreatesActiveVisit() {
        when(showrooms.findById(showroomId)).thenReturn(Optional.of(
                new Showroom(showroomId, "Madrid", "MADRID", null, "Madrid", null, true)));
        when(visits.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Visit visit = service.start(startCmd());

        assertThat(visit.showroomId()).isEqualTo(showroomId);
        assertThat(visit.status().name()).isEqualTo("ACTIVE");
    }

    @Test
    @DisplayName("registerInteraction valida que la colección exista")
    void interactionValidatesCollection() {
        UUID collectionId = UUID.randomUUID();
        when(collections.findById(collectionId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.registerInteraction(UUID.randomUUID(), collectionId, InteractionType.LOVE))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    @DisplayName("registerInteraction añade la interacción y recalcula el score")
    void interactionAddsAndScores() {
        UUID collectionId = UUID.randomUUID();
        UUID visitId = UUID.randomUUID();
        Visit visit = Visit.start(showroomId, "Marta", null, null, "Arquitecto", null, null, Map.of());
        when(collections.findById(collectionId)).thenReturn(Optional.of(
                new Collection(collectionId, "Petra", null, "Marvella", null, null,
                        null, null, null, null, null, true, null, true)));
        when(visits.findById(visitId)).thenReturn(Optional.of(visit));
        when(visits.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Visit updated = service.registerInteraction(visitId, collectionId, InteractionType.LOVE);

        assertThat(updated.leadScore()).isEqualTo(50);
        assertThat(updated.interactions()).hasSize(1);
    }

    @Test
    @DisplayName("update reemplaza startedAt cuando se proporciona en el comando")
    void updateReplacesStartedAt() {
        UUID visitId = UUID.randomUUID();
        Visit existing = new Visit(visitId, showroomId, "Marta", "marta@mf.com", null, "Arquitecto", null, null,
                Map.of(), java.util.List.of(), "Comentario inicial", Instant.now().minus(1, ChronoUnit.DAYS), null,
                com.showroomintelligence.backend.visit.domain.model.VisitStatus.ACTIVE);
        Instant customStart = Instant.now().minus(2, ChronoUnit.HOURS).truncatedTo(ChronoUnit.SECONDS);

        when(visits.findById(visitId)).thenReturn(Optional.of(existing));
        when(visits.save(any())).thenAnswer(inv -> inv.getArgument(0));

        UpdateVisitCommand cmd = new UpdateVisitCommand(null, null, null, null, null, null, null, customStart);
        Visit result = service.update(visitId, cmd);

        assertThat(result.startedAt()).isEqualTo(customStart);
    }

    @Test
    @DisplayName("update preserva startedAt original cuando no se proporciona en el comando")
    void updatePreservesStartedAtWhenNull() {
        UUID visitId = UUID.randomUUID();
        Visit existing = new Visit(visitId, showroomId, "Marta", "marta@mf.com", null, "Arquitecto", null, null,
                Map.of(), java.util.List.of(), "Comentario original", Instant.now().minus(1, ChronoUnit.DAYS), null,
                com.showroomintelligence.backend.visit.domain.model.VisitStatus.ACTIVE);
        Instant originalStart = existing.startedAt();

        when(visits.findById(visitId)).thenReturn(Optional.of(existing));
        when(visits.save(any())).thenAnswer(inv -> inv.getArgument(0));

        UpdateVisitCommand cmd = new UpdateVisitCommand("Nuevo Nombre", null, null, null, null, null, null, null);
        Visit result = service.update(visitId, cmd);

        assertThat(result.startedAt()).isEqualTo(originalStart);
        assertThat(result.visitorName()).isEqualTo("Nuevo Nombre");
    }

    @Test
    @DisplayName("update reemplaza generalComments cuando se proporciona en el comando")
    void updateReplacesGeneralComments() {
        UUID visitId = UUID.randomUUID();
        Visit existing = new Visit(visitId, showroomId, "Marta", "marta@mf.com", null, "Arquitecto", null, null,
                Map.of(), java.util.List.of(), "Comentario inicial", Instant.now().minus(1, ChronoUnit.DAYS), null,
                com.showroomintelligence.backend.visit.domain.model.VisitStatus.ACTIVE);

        when(visits.findById(visitId)).thenReturn(Optional.of(existing));
        when(visits.save(any())).thenAnswer(inv -> inv.getArgument(0));

        UpdateVisitCommand cmd = new UpdateVisitCommand(null, null, null, null, null, null, "Comentario actualizado", null);
        Visit result = service.update(visitId, cmd);

        assertThat(result.generalComments()).isEqualTo("Comentario actualizado");
    }

    @Test
    @DisplayName("update preserva generalComments original cuando no se proporciona en el comando")
    void updatePreservesGeneralCommentsWhenNull() {
        UUID visitId = UUID.randomUUID();
        Visit existing = new Visit(visitId, showroomId, "Marta", "marta@mf.com", null, "Arquitecto", null, null,
                Map.of(), java.util.List.of(), "Comentario original", Instant.now().minus(1, ChronoUnit.DAYS), null,
                com.showroomintelligence.backend.visit.domain.model.VisitStatus.ACTIVE);

        when(visits.findById(visitId)).thenReturn(Optional.of(existing));
        when(visits.save(any())).thenAnswer(inv -> inv.getArgument(0));

        UpdateVisitCommand cmd = new UpdateVisitCommand(null, "nuevo@mail.com", null, null, null, null, null, null);
        Visit result = service.update(visitId, cmd);

        assertThat(result.generalComments()).isEqualTo("Comentario original");
        assertThat(result.visitorEmail()).isEqualTo("nuevo@mail.com");
    }
}
