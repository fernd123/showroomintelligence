package com.showroomintelligence.backend.zone.application;

import com.showroomintelligence.backend.shared.domain.NotFoundException;
import com.showroomintelligence.backend.showroom.domain.port.out.ShowroomRepository;
import com.showroomintelligence.backend.zone.domain.model.Pin;
import com.showroomintelligence.backend.zone.domain.model.ShowroomMap;
import com.showroomintelligence.backend.zone.domain.port.in.ManageMapUseCase;
import com.showroomintelligence.backend.zone.domain.port.out.ShowroomMapRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Caso de uso de edición del mapa de un showroom: plano, pines y ruta sugerida.
 */
@Service
public class MapService implements ManageMapUseCase {

    private final ShowroomMapRepository maps;
    private final ShowroomRepository showrooms;

    public MapService(ShowroomMapRepository maps, ShowroomRepository showrooms) {
        this.maps = maps;
        this.showrooms = showrooms;
    }

    @Override
    public ShowroomMap getMap(UUID showroomId) {
        requireShowroom(showroomId);
        return maps.findByShowroomId(showroomId).orElseGet(() -> ShowroomMap.empty(showroomId));
    }

    @Override
    public ShowroomMap setFloorPlan(UUID showroomId, String floorPlanUrl) {
        ShowroomMap current = getMap(showroomId);
        return maps.save(new ShowroomMap(showroomId, floorPlanUrl, current.floors(), current.pins(), current.routeOrder()));
    }

    @Override
    public ShowroomMap setFloors(UUID showroomId, List<FloorCommand> floors) {
        ShowroomMap current = getMap(showroomId);
        List<com.showroomintelligence.backend.zone.domain.model.Floor> mapped = floors.stream()
                .map(f -> new com.showroomintelligence.backend.zone.domain.model.Floor(f.level(), f.name(), f.planUrl()))
                .toList();
        return maps.save(new ShowroomMap(showroomId, current.floorPlanUrl(), mapped, current.pins(), current.routeOrder()));
    }

    @Override
    public Pin addPin(UUID showroomId, AddPinCommand cmd) {
        ShowroomMap current = getMap(showroomId);
        Pin pin = new Pin(UUID.randomUUID(), cmd.label(), cmd.type(), cmd.floor(), cmd.x(), cmd.y(), cmd.collectionId());
        List<Pin> pins = new ArrayList<>(current.pins());
        pins.add(pin);
        maps.save(new ShowroomMap(showroomId, current.floorPlanUrl(), current.floors(), pins, current.routeOrder()));
        return pin;
    }

    @Override
    public ShowroomMap removePin(UUID showroomId, UUID pinId) {
        ShowroomMap current = getMap(showroomId);
        List<Pin> pins = current.pins().stream().filter(p -> !p.id().equals(pinId)).toList();
        List<UUID> route = current.routeOrder().stream().filter(id -> !id.equals(pinId)).toList();
        return maps.save(new ShowroomMap(showroomId, current.floorPlanUrl(), current.floors(), pins, route));
    }

    @Override
    public ShowroomMap setRoute(UUID showroomId, List<UUID> pinOrder) {
        ShowroomMap current = getMap(showroomId);
        // Solo se admiten ids de pines existentes en el mapa.
        List<UUID> validIds = pinOrder.stream()
                .filter(id -> current.pins().stream().anyMatch(p -> p.id().equals(id)))
                .toList();
        return maps.save(new ShowroomMap(showroomId, current.floorPlanUrl(), current.floors(), current.pins(), validIds));
    }

    private void requireShowroom(UUID showroomId) {
        if (showrooms.findById(showroomId).isEmpty()) {
            throw new NotFoundException("Showroom no encontrado: " + showroomId);
        }
    }
}
