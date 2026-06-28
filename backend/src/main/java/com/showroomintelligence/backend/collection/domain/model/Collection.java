package com.showroomintelligence.backend.collection.domain.model;

import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Colección de producto (modelo de dominio puro).
 *
 * <p>La <b>disponibilidad por showroom</b> es el conjunto {@code availableShowroomIds}:
 * si está vacío y {@code availableInAll} es true, la colección se muestra en todas las sedes;
 * en caso contrario, solo en las sedes indicadas.
 */
public record Collection(
        UUID id,
        String name,
        String description,
        String brand,
        String externalUrl,
        String reference,
        List<String> finishes,        // acabados: pulido, mate, satinado...
        List<String> formats,         // formatos: 120x120, 60x120...
        List<Attachment> attachments,
        List<StyleWeight> styleWeights,
        List<UUID> relatedCollectionIds,
        boolean availableInAll,
        Set<UUID> availableShowroomIds,
        boolean active
) {
    public Collection {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name obligatorio");
        }
        finishes = finishes == null ? List.of() : List.copyOf(finishes);
        formats = formats == null ? List.of() : List.copyOf(formats);
        attachments = attachments == null ? List.of() : List.copyOf(attachments);
        styleWeights = styleWeights == null ? List.of() : List.copyOf(styleWeights);
        relatedCollectionIds = relatedCollectionIds == null ? List.of() : List.copyOf(relatedCollectionIds);
        availableShowroomIds = availableShowroomIds == null ? Set.of() : Set.copyOf(availableShowroomIds);
    }

    /** ¿Está disponible esta colección en la sede indicada? */
    public boolean isAvailableIn(UUID showroomId) {
        return availableInAll || availableShowroomIds.contains(showroomId);
    }

    public Collection deactivate() {
        return new Collection(id, name, description, brand, externalUrl, reference, finishes, formats,
                attachments, styleWeights, relatedCollectionIds, availableInAll, availableShowroomIds, false);
    }
}
