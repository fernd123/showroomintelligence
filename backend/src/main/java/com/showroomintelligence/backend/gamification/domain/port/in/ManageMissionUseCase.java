package com.showroomintelligence.backend.gamification.domain.port.in;

import com.showroomintelligence.backend.gamification.domain.model.Mission;
import com.showroomintelligence.backend.gamification.domain.model.MissionGoalType;

import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Puerto de entrada (backoffice): el showroom configura sus misiones.
 */
public interface ManageMissionUseCase {

    Mission create(CreateMissionCommand command);

    Mission update(UUID id, CreateMissionCommand command);

    List<Mission> listByShowroom(UUID showroomId, boolean includeInactive);

    void deactivate(UUID id);

    record CreateMissionCommand(
            UUID showroomId,
            String title,
            String icon,
            MissionGoalType goalType,
            int target,
            int xpReward,
            boolean availableInAll,
            Set<UUID> availableShowroomIds) {}
}
