package com.showroomintelligence.backend.zone.domain.model;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Mapa de un showroom: el plano de fondo, los pines colocados sobre él y el
 * orden de la ruta sugerida (lista de ids de pin de tipo ZONE/ENTRANCE).
 *
 * <p>Hay un único mapa por showroom (su id coincide con el showroomId).
 */
public record ShowroomMap(
        UUID showroomId,
        String floorPlanUrl,
        List<Floor> floors,
        List<Pin> pins,
        List<UUID> routeOrder
) {
    public ShowroomMap {
        if (showroomId == null) {
            throw new IllegalArgumentException("showroomId obligatorio");
        }
        floors = floors == null ? List.of() : List.copyOf(floors);
        pins = pins == null ? List.of() : List.copyOf(pins);
        routeOrder = routeOrder == null ? List.of() : List.copyOf(routeOrder);
    }

    /** Mapa vacío inicial para una sede (una planta baja por defecto). */
    public static ShowroomMap empty(UUID showroomId) {
        return new ShowroomMap(showroomId, null,
                List.of(new Floor(0, "Planta baja", null)), List.of(), List.of());
    }

    /** Devuelve los pines en el orden de la ruta sugerida (ignora ids inexistentes). */
    public List<Pin> routePins() {
        List<Pin> ordered = new ArrayList<>();
        for (UUID pinId : routeOrder) {
            pins.stream().filter(p -> p.id().equals(pinId)).findFirst().ifPresent(ordered::add);
        }
        return ordered;
    }
}
