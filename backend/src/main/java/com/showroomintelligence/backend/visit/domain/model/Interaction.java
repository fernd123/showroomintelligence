package com.showroomintelligence.backend.visit.domain.model;

import java.time.Instant;
import java.util.UUID;

/**
 * Interacción registrada del visitante con una colección durante la visita.
 */
public record Interaction(
        UUID id,
        UUID collectionId,
        InteractionType type,
        Instant occurredAt
) {
    public Interaction {
        if (collectionId == null) {
            throw new IllegalArgumentException("collectionId obligatorio");
        }
        if (type == null) {
            throw new IllegalArgumentException("type obligatorio");
        }
        if (occurredAt == null) {
            occurredAt = Instant.now();
        }
    }
}
