package com.showroomintelligence.backend.zone.domain.port.in;

import com.showroomintelligence.backend.zone.domain.model.Pin;
import com.showroomintelligence.backend.zone.domain.model.PinType;
import com.showroomintelligence.backend.zone.domain.model.ShowroomMap;

import java.util.List;
import java.util.UUID;

/**
 * Puerto de entrada: edición del mapa de un showroom (plano, pines y ruta).
 */
public interface ManageMapUseCase {

    /** Devuelve el mapa de la sede (lo crea vacío si aún no existe). */
    ShowroomMap getMap(UUID showroomId);

    ShowroomMap setFloorPlan(UUID showroomId, String floorPlanUrl);

    /** Define las plantas del showroom (nivel, nombre, plano). */
    ShowroomMap setFloors(UUID showroomId, List<FloorCommand> floors);

    Pin addPin(UUID showroomId, AddPinCommand command);

    ShowroomMap removePin(UUID showroomId, UUID pinId);

    /** Define el orden de la ruta sugerida (lista de ids de pin). */
    ShowroomMap setRoute(UUID showroomId, List<UUID> pinOrder);

    record FloorCommand(int level, String name, String planUrl) {}

    record AddPinCommand(String label, PinType type, int floor, double x, double y, UUID collectionId) {}
}
