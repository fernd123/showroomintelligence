package com.showroomintelligence.backend.gamification.application;

import com.showroomintelligence.backend.gamification.domain.model.Mission;
import com.showroomintelligence.backend.gamification.domain.model.MissionGoalType;
import com.showroomintelligence.backend.gamification.domain.model.VisitProgress;
import com.showroomintelligence.backend.gamification.domain.port.out.MissionRepository;
import com.showroomintelligence.backend.gamification.domain.port.out.VisitProgressRepository;
import com.showroomintelligence.backend.shared.domain.NotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * Pruebas del caso de uso de progreso: completar misión suma XP y valida existencia.
 */
@ExtendWith(MockitoExtension.class)
class ProgressServiceTest {

    @Mock VisitProgressRepository progressRepo;
    @Mock MissionRepository missions;
    @InjectMocks ProgressService service;

    private final UUID visitId = UUID.randomUUID();

    @Test
    @DisplayName("completeMission valida que la misión exista")
    void missionMustExist() {
        UUID missionId = UUID.randomUUID();
        when(missions.findById(missionId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.completeMission(visitId, missionId))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    @DisplayName("completeMission suma el XP de la misión al progreso")
    void completeAddsXp() {
        UUID missionId = UUID.randomUUID();
        Mission mission = new Mission(missionId, UUID.randomUUID(), "Descubre 5 estilos", "palette",
                MissionGoalType.DISCOVER_STYLES, 5, 50, true, true, Set.of());
        when(missions.findById(missionId)).thenReturn(Optional.of(mission));
        when(progressRepo.findByVisitId(visitId)).thenReturn(Optional.empty());
        when(progressRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));

        VisitProgress result = service.completeMission(visitId, missionId);

        assertThat(result.xp()).isEqualTo(50);
        assertThat(result.completedMissionIds()).contains(missionId);
    }
}
