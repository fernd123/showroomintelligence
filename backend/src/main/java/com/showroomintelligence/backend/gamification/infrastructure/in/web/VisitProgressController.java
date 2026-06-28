package com.showroomintelligence.backend.gamification.infrastructure.in.web;

import com.showroomintelligence.backend.gamification.domain.model.VisitProgress;
import com.showroomintelligence.backend.gamification.domain.port.in.VisitProgressUseCase;
import com.showroomintelligence.backend.gamification.domain.port.in.VisitProgressUseCase.MissionStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * Adaptador de entrada (REST) del progreso de gamificación (app del visitante).
 */
@RestController
@RequestMapping("/api/v1/visits/{visitId}/gamification")
@Tag(name = "Gamificación · Progreso")
public class VisitProgressController {

    private final VisitProgressUseCase useCase;

    public VisitProgressController(VisitProgressUseCase useCase) {
        this.useCase = useCase;
    }

    @GetMapping
    @Operation(summary = "Progreso de la visita: XP, nivel y misiones completadas")
    public ProgressResponse progress(@PathVariable UUID visitId) {
        return ProgressResponse.from(useCase.getProgress(visitId));
    }

    @GetMapping("/missions")
    @Operation(summary = "Misiones de la sede con su estado para esta visita + premio final")
    public GamificationResponse missions(
            @PathVariable UUID visitId,
            @RequestParam(name = "showroomId") UUID showroomId) {
        var v = useCase.missionsFor(visitId, showroomId);
        return new GamificationResponse(
                v.missions().stream().map(MissionStatusResponse::from).toList(),
                v.allComplete(), v.reward(), v.xp(), v.level(), v.xpToNextLevel());
    }

    @PostMapping("/missions/{missionId}/complete")
    @Operation(summary = "Marca una misión como completada y suma su XP")
    public ProgressResponse complete(@PathVariable UUID visitId, @PathVariable UUID missionId) {
        return ProgressResponse.from(useCase.completeMission(visitId, missionId));
    }

    // --- DTOs ---

    public record GamificationResponse(List<MissionStatusResponse> missions, boolean allComplete,
                                       String reward, int xp, String level, int xpToNextLevel) {}

    public record ProgressResponse(UUID visitId, int xp, String level, int xpToNextLevel, int completedMissions) {
        static ProgressResponse from(VisitProgress p) {
            return new ProgressResponse(p.visitId(), p.xp(), p.level().label(),
                    p.xpToNextLevel(), p.completedMissionIds().size());
        }
    }

    public record MissionStatusResponse(
            UUID id, String title, String icon, String goalType, int target, int current, int xpReward, boolean completed) {
        static MissionStatusResponse from(MissionStatus s) {
            return new MissionStatusResponse(
                    s.mission().id(), s.mission().title(), s.mission().icon(),
                    s.mission().goalType().name(), s.mission().target(), s.current(), s.mission().xpReward(), s.completed());
        }
    }
}
