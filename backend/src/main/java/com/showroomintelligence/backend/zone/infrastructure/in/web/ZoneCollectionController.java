package com.showroomintelligence.backend.zone.infrastructure.in.web;

import com.showroomintelligence.backend.zone.domain.port.in.ManageZoneCollectionsUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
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
 * Asignación de colecciones a zonas (pin de tipo ZONE). Lectura: autenticado;
 * escritura: ADMIN/MANAGER. Las zonas son opcionales.
 */
@RestController
@RequestMapping("/api/v1/showrooms/{showroomId}/zones/{zonePinId}/collections")
@Tag(name = "Zonas · Colecciones")
public class ZoneCollectionController {

    private final ManageZoneCollectionsUseCase useCase;

    public ZoneCollectionController(ManageZoneCollectionsUseCase useCase) {
        this.useCase = useCase;
    }

    @GetMapping
    @Operation(summary = "Colecciones asignadas a la zona")
    public List<UUID> list(@PathVariable UUID showroomId, @PathVariable UUID zonePinId) {
        return useCase.listByZone(showroomId, zonePinId);
    }

    @PostMapping("/{collectionId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "Asigna una colección a la zona")
    public void assign(@PathVariable UUID showroomId, @PathVariable UUID zonePinId, @PathVariable UUID collectionId) {
        useCase.assign(showroomId, zonePinId, collectionId);
    }

    @PutMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "Asignación masiva: reemplaza las colecciones de la zona")
    public void assignBulk(@PathVariable UUID showroomId, @PathVariable UUID zonePinId, @RequestBody BulkRequest req) {
        useCase.assignBulk(showroomId, zonePinId, req.collectionIds());
    }

    @DeleteMapping("/{collectionId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "Quita una colección de la zona")
    public void unassign(@PathVariable UUID showroomId, @PathVariable UUID zonePinId, @PathVariable UUID collectionId) {
        useCase.unassign(showroomId, zonePinId, collectionId);
    }

    public record BulkRequest(List<UUID> collectionIds) {}
}
