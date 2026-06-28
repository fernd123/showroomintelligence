package com.showroomintelligence.backend.collection.application;

import com.showroomintelligence.backend.collection.domain.model.Collection;
import com.showroomintelligence.backend.collection.domain.port.in.ManageCollectionUseCase.CreateCollectionCommand;
import com.showroomintelligence.backend.collection.domain.port.out.CollectionRepository;
import com.showroomintelligence.backend.shared.domain.NotFoundException;
import com.showroomintelligence.backend.showroom.domain.model.Showroom;
import com.showroomintelligence.backend.showroom.domain.port.out.ShowroomRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * Pruebas unitarias del catálogo: foco en la validación de disponibilidad por sede.
 */
@ExtendWith(MockitoExtension.class)
class CollectionServiceTest {

    @Mock CollectionRepository collections;
    @Mock ShowroomRepository showrooms;
    @InjectMocks CollectionService service;

    private CreateCollectionCommand cmd(boolean all, Set<UUID> showroomIds) {
        return new CreateCollectionCommand("Colección Petra", "Piedra natural", "Marvella",
                "https://marvella.com/petra", "REF-PETRA", List.of("Pulido", "Mate"), List.of("120x120"),
                List.of(), List.of(), List.of(), all, showroomIds);
    }

    @Test
    @DisplayName("crear 'disponible en todas' no valida sedes y persiste")
    void createAvailableInAll() {
        when(collections.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Collection created = service.create(cmd(true, Set.of()));

        assertThat(created.availableInAll()).isTrue();
        assertThat(created.isAvailableIn(UUID.randomUUID())).isTrue();
    }

    @Test
    @DisplayName("crear por sedes válidas persiste con la disponibilidad indicada")
    void createForSpecificShowrooms() {
        UUID madrid = UUID.randomUUID();
        when(showrooms.findById(madrid)).thenReturn(Optional.of(
                new Showroom(madrid, "Madrid", "MADRID", null, "Madrid", null, true)));
        when(collections.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Collection created = service.create(cmd(false, Set.of(madrid)));

        assertThat(created.availableInAll()).isFalse();
        assertThat(created.isAvailableIn(madrid)).isTrue();
        assertThat(created.isAvailableIn(UUID.randomUUID())).isFalse();
    }

    @Test
    @DisplayName("crear sin 'todas' y sin sedes lanza IllegalArgument")
    void createWithoutAvailabilityFails() {
        assertThatThrownBy(() -> service.create(cmd(false, Set.of())))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("crear con una sede inexistente lanza NotFound")
    void createWithUnknownShowroomFails() {
        UUID ghost = UUID.randomUUID();
        when(showrooms.findById(ghost)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.create(cmd(false, Set.of(ghost))))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    @DisplayName("listByShowroom valida que la sede exista")
    void listByShowroomValidates() {
        UUID ghost = UUID.randomUUID();
        when(showrooms.findById(ghost)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.listByShowroom(ghost))
                .isInstanceOf(NotFoundException.class);
    }
}
