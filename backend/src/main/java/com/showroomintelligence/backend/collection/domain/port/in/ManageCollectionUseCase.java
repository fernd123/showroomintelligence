package com.showroomintelligence.backend.collection.domain.port.in;

import com.showroomintelligence.backend.collection.domain.model.Attachment;
import com.showroomintelligence.backend.collection.domain.model.Collection;
import com.showroomintelligence.backend.collection.domain.model.StyleWeight;

import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Puerto de entrada: gestión del catálogo de colecciones y su disponibilidad por sede.
 */
public interface ManageCollectionUseCase {

    Collection create(CreateCollectionCommand command);

    Collection update(UUID id, CreateCollectionCommand command);

    Collection getById(UUID id);

    /** Lista todas las colecciones (backoffice). */
    List<Collection> list(boolean includeInactive);

    /** Lista las colecciones disponibles en una sede concreta (app del visitante). */
    List<Collection> listByShowroom(UUID showroomId);

    void deactivate(UUID id);

    record CreateCollectionCommand(
            String name,
            String description,
            String brand,
            String externalUrl,
            String reference,
            List<String> finishes,
            List<String> formats,
            List<Attachment> attachments,
            List<StyleWeight> styleWeights,
            List<UUID> relatedCollectionIds,
            boolean availableInAll,
            Set<UUID> availableShowroomIds) {}
}
