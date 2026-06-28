package com.showroomintelligence.backend.gamification.application;

import com.showroomintelligence.backend.gamification.domain.model.Mission;
import com.showroomintelligence.backend.gamification.domain.port.in.ManageMissionUseCase;
import com.showroomintelligence.backend.gamification.domain.port.out.MissionRepository;
import com.showroomintelligence.backend.shared.domain.NotFoundException;
import com.showroomintelligence.backend.showroom.domain.port.out.ShowroomRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

/**
 * Caso de uso de configuración de misiones por parte del showroom.
 */
@Service
public class MissionService implements ManageMissionUseCase {

    private final MissionRepository missions;
    private final ShowroomRepository showrooms;

    public MissionService(MissionRepository missions, ShowroomRepository showrooms) {
        this.missions = missions;
        this.showrooms = showrooms;
    }

    @Override
    public Mission create(CreateMissionCommand cmd) {
        requireShowroom(cmd.showroomId());
        Mission mission = new Mission(UUID.randomUUID(), cmd.showroomId(), cmd.title(), cmd.icon(),
                cmd.goalType(), cmd.target(), cmd.xpReward(), true,
                cmd.availableInAll(), cmd.availableShowroomIds());
        return missions.save(mission);
    }

    @Override
    public Mission update(UUID id, CreateMissionCommand cmd) {
        Mission current = missions.findById(id)
                .orElseThrow(() -> new NotFoundException("Misión no encontrada: " + id));
        Mission updated = new Mission(current.id(), current.showroomId(),
                cmd.title() != null ? cmd.title() : current.title(),
                cmd.icon() != null ? cmd.icon() : current.icon(),
                cmd.goalType() != null ? cmd.goalType() : current.goalType(),
                cmd.target() > 0 ? cmd.target() : current.target(),
                cmd.xpReward() >= 0 ? cmd.xpReward() : current.xpReward(),
                current.active(),
                cmd.availableInAll(),
                cmd.availableShowroomIds() != null ? cmd.availableShowroomIds() : current.availableShowroomIds());
        return missions.save(updated);
    }

    @Override
    public List<Mission> listByShowroom(UUID showroomId, boolean includeInactive) {
        return missions.findByShowroom(showroomId, includeInactive);
    }

    @Override
    public void deactivate(UUID id) {
        Mission mission = missions.findById(id)
                .orElseThrow(() -> new NotFoundException("Misión no encontrada: " + id));
        missions.save(mission.deactivate());
    }

    private void requireShowroom(UUID showroomId) {
        if (showrooms.findById(showroomId).isEmpty()) {
            throw new NotFoundException("Showroom no encontrado: " + showroomId);
        }
    }
}
