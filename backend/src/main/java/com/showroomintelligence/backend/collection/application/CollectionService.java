package com.showroomintelligence.backend.collection.application;

import com.showroomintelligence.backend.collection.domain.model.Collection;
import com.showroomintelligence.backend.collection.domain.port.in.ManageCollectionUseCase;
import com.showroomintelligence.backend.collection.domain.port.out.CollectionRepository;
import com.showroomintelligence.backend.shared.domain.NotFoundException;
import com.showroomintelligence.backend.showroom.domain.port.out.ShowroomRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Caso de uso del catálogo. Garantiza coherencia de la disponibilidad por sede:
 * si no es "disponible en todas", valida que las sedes indicadas existan.
 */
@Service
public class CollectionService implements ManageCollectionUseCase {

    private final CollectionRepository collections;
    private final ShowroomRepository showrooms;

    public CollectionService(CollectionRepository collections, ShowroomRepository showrooms) {
        this.collections = collections;
        this.showrooms = showrooms;
    }

    @Override
    public Collection create(CreateCollectionCommand cmd) {
        validateAvailability(cmd);
        Collection collection = new Collection(
                UUID.randomUUID(), cmd.name(), cmd.description(), cmd.brand(), cmd.externalUrl(), cmd.reference(),
                cmd.finishes(), cmd.formats(), cmd.attachments(), cmd.styleWeights(),
                cmd.relatedCollectionIds(), cmd.availableInAll(), cmd.availableShowroomIds(), true);
        return collections.save(collection);
    }

    @Override
    public Collection update(UUID id, CreateCollectionCommand cmd) {
        Collection current = getById(id);
        validateAvailability(cmd);
        Collection updated = new Collection(
                current.id(), cmd.name(), cmd.description(), cmd.brand(), cmd.externalUrl(), cmd.reference(),
                cmd.finishes(), cmd.formats(), cmd.attachments(), cmd.styleWeights(),
                cmd.relatedCollectionIds(), cmd.availableInAll(), cmd.availableShowroomIds(), current.active());
        return collections.save(updated);
    }

    @Override
    public Collection getById(UUID id) {
        return collections.findById(id)
                .orElseThrow(() -> new NotFoundException("Colección no encontrada: " + id));
    }

    @Override
    public List<Collection> list(boolean includeInactive) {
        return collections.findAll(includeInactive);
    }

    @Override
    public List<Collection> listByShowroom(UUID showroomId) {
        if (showrooms.findById(showroomId).isEmpty()) {
            throw new NotFoundException("Showroom no encontrado: " + showroomId);
        }
        return collections.findAvailableInShowroom(showroomId);
    }

    @Override
    public void deactivate(UUID id) {
        Collection collection = getById(id);
        collections.save(collection.deactivate());
    }

    /** Si no está disponible en todas, exige al menos una sede y que todas existan. */
    private void validateAvailability(CreateCollectionCommand cmd) {
        if (cmd.availableInAll()) {
            return;
        }
        Set<UUID> ids = cmd.availableShowroomIds();
        if (ids == null || ids.isEmpty()) {
            throw new IllegalArgumentException(
                    "Indica al menos un showroom o marca 'disponible en todas'");
        }
        for (UUID showroomId : ids) {
            if (showrooms.findById(showroomId).isEmpty()) {
                throw new NotFoundException("Showroom no encontrado: " + showroomId);
            }
        }
    }
}
