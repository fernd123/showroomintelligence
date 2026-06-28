package com.showroomintelligence.backend.zone.application;

import com.showroomintelligence.backend.shared.domain.NotFoundException;
import com.showroomintelligence.backend.showroom.domain.model.Showroom;
import com.showroomintelligence.backend.showroom.domain.port.out.ShowroomRepository;
import com.showroomintelligence.backend.zone.domain.model.Pin;
import com.showroomintelligence.backend.zone.domain.model.PinType;
import com.showroomintelligence.backend.zone.domain.model.ShowroomMap;
import com.showroomintelligence.backend.zone.domain.port.in.ManageMapUseCase.AddPinCommand;
import com.showroomintelligence.backend.zone.domain.port.out.ShowroomMapRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * Pruebas del caso de uso del mapa: validación de sede, alta de pin y ruta.
 */
@ExtendWith(MockitoExtension.class)
class MapServiceTest {

    @Mock ShowroomMapRepository maps;
    @Mock ShowroomRepository showrooms;
    @InjectMocks MapService service;

    private final UUID showroomId = UUID.randomUUID();

    private void showroomExists() {
        when(showrooms.findById(showroomId)).thenReturn(Optional.of(
                new Showroom(showroomId, "Madrid", "MADRID", null, "Madrid", null, true)));
    }

    @Test
    @DisplayName("getMap devuelve mapa vacío si la sede no tiene mapa todavía")
    void emptyMapWhenNone() {
        showroomExists();
        when(maps.findByShowroomId(showroomId)).thenReturn(Optional.empty());

        ShowroomMap map = service.getMap(showroomId);

        assertThat(map.pins()).isEmpty();
        assertThat(map.routeOrder()).isEmpty();
    }

    @Test
    @DisplayName("getMap valida que la sede exista")
    void validatesShowroom() {
        when(showrooms.findById(showroomId)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.getMap(showroomId)).isInstanceOf(NotFoundException.class);
    }

    @Test
    @DisplayName("addPin crea el pin y persiste el mapa")
    void addPin() {
        showroomExists();
        when(maps.findByShowroomId(showroomId)).thenReturn(Optional.empty());
        when(maps.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Pin pin = service.addPin(showroomId, new AddPinCommand("Zona A", PinType.ZONE, 0, 24, 30, null));

        assertThat(pin.id()).isNotNull();
        assertThat(pin.type()).isEqualTo(PinType.ZONE);
        assertThat(pin.x()).isEqualTo(24);
    }

    @Test
    @DisplayName("setRoute descarta ids de pin que no existen en el mapa")
    void setRouteFiltersUnknown() {
        showroomExists();
        UUID realPin = UUID.randomUUID();
        UUID ghostPin = UUID.randomUUID();
        ShowroomMap existing = new ShowroomMap(showroomId, null, List.of(),
                List.of(new Pin(realPin, "A", PinType.ZONE, 0, 10, 10, null)), List.of());
        when(maps.findByShowroomId(showroomId)).thenReturn(Optional.of(existing));
        when(maps.save(any())).thenAnswer(inv -> inv.getArgument(0));

        ShowroomMap updated = service.setRoute(showroomId, List.of(realPin, ghostPin));

        assertThat(updated.routeOrder()).containsExactly(realPin);
    }
}
