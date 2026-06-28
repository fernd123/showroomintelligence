package com.showroomintelligence.backend.gamification.infrastructure.in.web;

import com.showroomintelligence.backend.gamification.domain.model.Mission;
import com.showroomintelligence.backend.gamification.domain.model.MissionGoalType;
import com.showroomintelligence.backend.gamification.domain.port.in.ManageMissionUseCase;
import com.showroomintelligence.backend.gamification.domain.port.in.ManageMissionUseCase.CreateMissionCommand;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Adaptador de entrada (REST) para configurar las misiones de un showroom (backoffice).
 */
@RestController
@RequestMapping("/api/v1/missions")
@Tag(name = "Gamificación · Misiones")
public class MissionController {

    private final ManageMissionUseCase useCase;
    private final com.showroomintelligence.backend.gamification.domain.port.out.RewardRepository rewards;

    public MissionController(ManageMissionUseCase useCase,
                            com.showroomintelligence.backend.gamification.domain.port.out.RewardRepository rewards) {
        this.useCase = useCase;
        this.rewards = rewards;
    }

    @GetMapping("/reward")
    @Operation(summary = "Premio final al completar todas las misiones de la sede")
    public RewardResponse getReward(@RequestParam(name = "showroomId") UUID showroomId) {
        return new RewardResponse(rewards.find(showroomId).orElse(null));
    }

    @PutMapping("/reward")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "Define el premio final de la sede")
    public RewardResponse setReward(@RequestParam(name = "showroomId") UUID showroomId, @RequestBody RewardResponse req) {
        rewards.save(showroomId, req.reward());
        return new RewardResponse(req.reward());
    }

    public record RewardResponse(String reward) {}

    @GetMapping
    @Operation(summary = "Lista las misiones de una sede")
    public List<MissionResponse> list(
            @RequestParam(name = "showroomId") UUID showroomId,
            @RequestParam(name = "includeInactive", defaultValue = "false") boolean includeInactive) {
        return useCase.listByShowroom(showroomId, includeInactive).stream().map(MissionResponse::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "Crea una misión")
    public MissionResponse create(@RequestBody MissionRequest req) {
        return MissionResponse.from(useCase.create(new CreateMissionCommand(
                req.showroomId(), req.title(), req.icon(), req.goalType(), req.target(), req.xpReward(),
                req.availableInAll(), req.availableShowroomIds() != null ? req.availableShowroomIds() : Set.of())));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "Actualiza una misión")
    public MissionResponse update(@PathVariable UUID id, @RequestBody MissionRequest req) {
        return MissionResponse.from(useCase.update(id, new CreateMissionCommand(
                req.showroomId(), req.title(), req.icon(), req.goalType(), req.target(), req.xpReward(),
                req.availableInAll(), req.availableShowroomIds() != null ? req.availableShowroomIds() : Set.of())));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "Desactiva una misión")
    public void deactivate(@PathVariable UUID id) {
        useCase.deactivate(id);
    }

    // --- DTOs ---

    public record MissionRequest(
            @NotNull UUID showroomId,
            String title,
            String icon,
            MissionGoalType goalType,
            int target,
            int xpReward,
            boolean availableInAll,
            Set<UUID> availableShowroomIds) {}

    public record MissionResponse(
            UUID id, UUID showroomId, String title, String icon,
            String goalType, int target, int xpReward, boolean active,
            boolean availableInAll, Set<UUID> availableShowroomIds) {
        static MissionResponse from(Mission m) {
            return new MissionResponse(m.id(), m.showroomId(), m.title(), m.icon(),
                    m.goalType().name(), m.target(), m.xpReward(), m.active(),
                    m.availableInAll(), m.availableShowroomIds());
        }
    }
}
