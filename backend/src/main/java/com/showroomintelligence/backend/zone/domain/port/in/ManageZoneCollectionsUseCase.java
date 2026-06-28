package com.showroomintelligence.backend.zone.domain.port.in;

import java.util.List;
import java.util.UUID;

/**
 * Asignación de colecciones a una zona (pin de tipo ZONE) del showroom.
 * Las zonas son opcionales: si no hay zonas, simplemente no hay asignaciones.
 */
public interface ManageZoneCollectionsUseCase {

    /** Colecciones asignadas a una zona. */
    List<UUID> listByZone(UUID showroomId, UUID zonePinId);

    /** Asigna una colección a una zona (idempotente). */
    void assign(UUID showroomId, UUID zonePinId, UUID collectionId);

    /** Asignación masiva: reemplaza el conjunto de colecciones de la zona. */
    void assignBulk(UUID showroomId, UUID zonePinId, List<UUID> collectionIds);

    /** Quita una colección de una zona. */
    void unassign(UUID showroomId, UUID zonePinId, UUID collectionId);
}
