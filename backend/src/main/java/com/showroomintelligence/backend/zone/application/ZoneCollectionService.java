package com.showroomintelligence.backend.zone.application;

import com.showroomintelligence.backend.zone.domain.port.in.ManageZoneCollectionsUseCase;
import com.showroomintelligence.backend.zone.domain.port.out.ZoneCollectionRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

/** Caso de uso de asignación de colecciones a zonas. */
@Service
public class ZoneCollectionService implements ManageZoneCollectionsUseCase {

    private final ZoneCollectionRepository repo;

    public ZoneCollectionService(ZoneCollectionRepository repo) {
        this.repo = repo;
    }

    @Override
    public List<UUID> listByZone(UUID showroomId, UUID zonePinId) {
        return repo.findCollectionsByZone(zonePinId);
    }

    @Override
    public void assign(UUID showroomId, UUID zonePinId, UUID collectionId) {
        if (!repo.exists(zonePinId, collectionId)) {
            repo.add(showroomId, zonePinId, collectionId);
        }
    }

    @Override
    public void assignBulk(UUID showroomId, UUID zonePinId, List<UUID> collectionIds) {
        repo.removeAllForZone(zonePinId);
        if (collectionIds != null) {
            collectionIds.stream().distinct().forEach(cid -> repo.add(showroomId, zonePinId, cid));
        }
    }

    @Override
    public void unassign(UUID showroomId, UUID zonePinId, UUID collectionId) {
        repo.remove(zonePinId, collectionId);
    }
}
