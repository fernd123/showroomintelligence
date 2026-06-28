package com.showroomintelligence.backend.zone.infrastructure.in.web;

import com.showroomintelligence.backend.zone.domain.model.Pin;
import com.showroomintelligence.backend.zone.domain.model.PinType;
import com.showroomintelligence.backend.zone.domain.model.ShowroomMap;
import com.showroomintelligence.backend.zone.domain.port.in.ManageMapUseCase;
import com.showroomintelligence.backend.zone.domain.port.in.ManageMapUseCase.AddPinCommand;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * Adaptador de entrada (REST) del mapa de un showroom: plano, pines y ruta.
 * Lectura: autenticado (la app del visitante consulta la ruta). Edición: ADMIN/MANAGER.
 */
@RestController
@RequestMapping("/api/v1/showrooms/{showroomId}/map")
@Tag(name = "Mapa y recorrido")
public class MapController {

    private final ManageMapUseCase useCase;

    public MapController(ManageMapUseCase useCase) {
        this.useCase = useCase;
    }

    @GetMapping
    @Operation(summary = "Obtiene el mapa de la sede (plano, pines y ruta)")
    public MapResponse get(@PathVariable UUID showroomId) {
        return MapResponse.from(useCase.getMap(showroomId));
    }

    @PutMapping("/floor-plan")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "Establece la URL del plano de fondo")
    public MapResponse setFloorPlan(@PathVariable UUID showroomId, @RequestBody FloorPlanRequest req) {
        return MapResponse.from(useCase.setFloorPlan(showroomId, req.floorPlanUrl()));
    }

    @PutMapping("/floors")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "Define las plantas del showroom (nivel, nombre y plano)")
    public MapResponse setFloors(@PathVariable UUID showroomId, @RequestBody FloorsRequest req) {
        List<ManageMapUseCase.FloorCommand> floors = req.floors().stream()
                .map(f -> new ManageMapUseCase.FloorCommand(f.level(), f.name(), f.planUrl()))
                .toList();
        return MapResponse.from(useCase.setFloors(showroomId, floors));
    }

    @PostMapping("/pins")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "Añade un pin al plano")
    public PinResponse addPin(@PathVariable UUID showroomId, @RequestBody AddPinRequest req) {
        return PinResponse.from(useCase.addPin(showroomId,
                new AddPinCommand(req.label(), req.type(), req.floor(), req.x(), req.y(), req.collectionId())));
    }

    @DeleteMapping("/pins/{pinId}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "Elimina un pin del plano")
    public MapResponse removePin(@PathVariable UUID showroomId, @PathVariable UUID pinId) {
        return MapResponse.from(useCase.removePin(showroomId, pinId));
    }

    @PutMapping("/route")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "Define el orden de la ruta sugerida")
    public MapResponse setRoute(@PathVariable UUID showroomId, @RequestBody RouteRequest req) {
        return MapResponse.from(useCase.setRoute(showroomId, req.pinOrder()));
    }

    // --- DTOs ---

    public record FloorPlanRequest(String floorPlanUrl) {}
    public record FloorReq(int level, String name, String planUrl) {}
    public record FloorsRequest(List<FloorReq> floors) {}
    public record AddPinRequest(String label, @NotNull PinType type, int floor, double x, double y, UUID collectionId) {}
    public record RouteRequest(List<UUID> pinOrder) {}

    public record PinResponse(UUID id, String label, String type, int floor, double x, double y, UUID collectionId) {
        static PinResponse from(Pin p) {
            return new PinResponse(p.id(), p.label(), p.type().name(), p.floor(), p.x(), p.y(), p.collectionId());
        }
    }

    public record FloorResponse(int level, String name, String planUrl) {
        static FloorResponse from(com.showroomintelligence.backend.zone.domain.model.Floor f) {
            return new FloorResponse(f.level(), f.name(), f.planUrl());
        }
    }

    public record MapResponse(UUID showroomId, String floorPlanUrl, List<FloorResponse> floors,
                              List<PinResponse> pins, List<UUID> routeOrder) {
        static MapResponse from(ShowroomMap m) {
            return new MapResponse(
                    m.showroomId(), m.floorPlanUrl(),
                    m.floors().stream().map(FloorResponse::from).toList(),
                    m.pins().stream().map(PinResponse::from).toList(),
                    m.routeOrder());
        }
    }
}
