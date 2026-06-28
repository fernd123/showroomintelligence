package com.showroomintelligence.backend.showroom.application;

import com.showroomintelligence.backend.shared.domain.NotFoundException;
import com.showroomintelligence.backend.showroom.domain.model.Showroom;
import com.showroomintelligence.backend.showroom.domain.port.in.ManageShowroomUseCase.CreateShowroomCommand;
import com.showroomintelligence.backend.showroom.domain.port.out.ShowroomRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * Pruebas unitarias del caso de uso de sedes (puerto de salida mockeado).
 */
@ExtendWith(MockitoExtension.class)
class ShowroomServiceTest {

    @Mock ShowroomRepository showrooms;
    @InjectMocks ShowroomService service;

    @Test
    @DisplayName("crear deriva el código del nombre cuando no se aporta")
    void createDerivesCode() {
        when(showrooms.existsByCode("MADRID")).thenReturn(false);
        when(showrooms.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Showroom created = service.create(
                new CreateShowroomCommand("Showroom Madrid", null, "Serrano 24", "Madrid", "Elena"));

        assertThat(created.code()).isEqualTo("MADRID");
        assertThat(created.active()).isTrue();
        assertThat(created.id()).isNotNull();
    }

    @Test
    @DisplayName("crear normaliza acentos y resuelve colisión de código con sufijo")
    void createUniqueCode() {
        when(showrooms.existsByCode("LEON")).thenReturn(true);
        when(showrooms.existsByCode("LEON-2")).thenReturn(false);
        when(showrooms.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Showroom created = service.create(
                new CreateShowroomCommand("León", null, null, "León", null));

        assertThat(created.code()).isEqualTo("LEON-2");
    }

    @Test
    @DisplayName("getById lanza NotFound cuando no existe")
    void getMissing() {
        UUID id = UUID.randomUUID();
        when(showrooms.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getById(id))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    @DisplayName("deactivate guarda la sede con active=false")
    void deactivate() {
        UUID id = UUID.randomUUID();
        Showroom active = new Showroom(id, "Madrid", "MADRID", "Serrano 24", "Madrid", "Elena", true);
        when(showrooms.findById(id)).thenReturn(Optional.of(active));
        when(showrooms.save(any())).thenAnswer(inv -> inv.getArgument(0));

        service.deactivate(id);

        // la sede persistida queda inactiva
        org.mockito.ArgumentCaptor<Showroom> captor = org.mockito.ArgumentCaptor.forClass(Showroom.class);
        org.mockito.Mockito.verify(showrooms).save(captor.capture());
        assertThat(captor.getValue().active()).isFalse();
    }
}
