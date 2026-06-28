package com.showroomintelligence.backend.gamification.domain.port.in;

import com.showroomintelligence.backend.gamification.domain.model.Mission;
import com.showroomintelligence.backend.gamification.domain.model.VisitProgress;

import java.util.List;
import java.util.UUID;

/**
 * Puerto de entrada (app del visitante): consultar y avanzar el progreso de gamificación.
 */
public interface VisitProgressUseCase {

    /** Progreso actual de la visita (lo crea a cero si no existía). */
    VisitProgress getProgress(UUID visitId);

    /** Marca una misión como completada para la visita y suma su XP. */
    VisitProgress completeMission(UUID visitId, UUID missionId);

    /** Misiones de la sede con el estado (auto-evaluado) para esa visita + premio final. */
    GamificationView missionsFor(UUID visitId, UUID showroomId);

    record MissionStatus(Mission mission, int current, boolean completed) {}

    record GamificationView(List<MissionStatus> missions, boolean allComplete, String reward,
                            int xp, String level, int xpToNextLevel) {}
}
