package com.showroomintelligence.backend.gamification.domain.model;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Progreso de gamificación de una visita: XP acumulado y misiones ya completadas.
 *
 * <p>Se vincula a la visita (visitId). El nivel se deriva del XP.
 */
public class VisitProgress {

    private final UUID visitId;
    private int xp;
    private final Set<UUID> completedMissionIds;

    public VisitProgress(UUID visitId, int xp, Set<UUID> completedMissionIds) {
        if (visitId == null) {
            throw new IllegalArgumentException("visitId obligatorio");
        }
        this.visitId = visitId;
        this.xp = Math.max(0, xp);
        this.completedMissionIds = completedMissionIds == null ? new HashSet<>() : new HashSet<>(completedMissionIds);
    }

    public static VisitProgress start(UUID visitId) {
        return new VisitProgress(visitId, 0, new HashSet<>());
    }

    /**
     * Completa una misión si no estaba ya completada, sumando su XP.
     * @return true si se aplicó (no estaba completada), false si era repetida.
     */
    public boolean completeMission(Mission mission) {
        if (completedMissionIds.contains(mission.id())) {
            return false;
        }
        completedMissionIds.add(mission.id());
        this.xp += mission.xpReward();
        return true;
    }

    public Level level() {
        return Level.forXp(xp);
    }

    /** XP que falta para el siguiente nivel (0 si ya es el máximo). */
    public int xpToNextLevel() {
        int next = level().nextThreshold();
        return next < 0 ? 0 : next - xp;
    }

    public UUID visitId() { return visitId; }
    public int xp() { return xp; }
    public Set<UUID> completedMissionIds() { return Set.copyOf(completedMissionIds); }
}
