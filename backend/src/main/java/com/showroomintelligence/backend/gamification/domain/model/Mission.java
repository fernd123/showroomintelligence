package com.showroomintelligence.backend.gamification.domain.model;

import java.util.Set;
import java.util.UUID;

/**
 * Misión configurada por el showroom (modelo de dominio puro).
 *
 * <p>La <b>disponibilidad por showroom</b> sigue el mismo patrón que las colecciones:
 * si {@code availableInAll} es true la misión aparece en todas las sedes;
 * en caso contrario, solo en las sedes de {@code availableShowroomIds}.
 *
 * @param target valor objetivo (p. ej. recorrer 4 zonas -> target = 4)
 * @param xpReward XP que otorga al completarse
 */
public record Mission(
        UUID id,
        UUID showroomId,
        String title,
        String icon,
        MissionGoalType goalType,
        int target,
        int xpReward,
        boolean active,
        boolean availableInAll,
        Set<UUID> availableShowroomIds
) {
    public Mission {
        if (showroomId == null) {
            throw new IllegalArgumentException("showroomId obligatorio");
        }
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("title obligatorio");
        }
        if (goalType == null) {
            throw new IllegalArgumentException("goalType obligatorio");
        }
        if (target <= 0) {
            throw new IllegalArgumentException("target debe ser > 0");
        }
        if (xpReward < 0) {
            throw new IllegalArgumentException("xpReward no puede ser negativo");
        }
        availableShowroomIds = availableShowroomIds == null ? Set.of() : Set.copyOf(availableShowroomIds);
    }

    /** ¿Está disponible esta misión en la sede indicada? */
    public boolean isAvailableIn(UUID targetShowroomId) {
        return availableInAll || availableShowroomIds.contains(targetShowroomId);
    }

    public Mission deactivate() {
        return new Mission(id, showroomId, title, icon, goalType, target, xpReward, false, availableInAll, availableShowroomIds);
    }
}
