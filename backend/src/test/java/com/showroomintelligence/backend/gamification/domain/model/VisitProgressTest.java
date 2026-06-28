package com.showroomintelligence.backend.gamification.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Pruebas del dominio de gamificación: niveles por XP y progreso de la visita.
 */
class VisitProgressTest {

    private Mission mission(int xp) {
        return new Mission(UUID.randomUUID(), UUID.randomUUID(), "Recorre 4 zonas", "explore",
                MissionGoalType.VISIT_ZONES, 4, xp, true, true, Set.of());
    }

    @Test
    @DisplayName("el nivel se deriva del XP acumulado")
    void levelFromXp() {
        assertThat(Level.forXp(0)).isEqualTo(Level.NOVATO);
        assertThat(Level.forXp(199)).isEqualTo(Level.NOVATO);
        assertThat(Level.forXp(200)).isEqualTo(Level.EXPLORADOR);
        assertThat(Level.forXp(500)).isEqualTo(Level.CONOCEDOR);
        assertThat(Level.forXp(5000)).isEqualTo(Level.EXPERTO);
    }

    @Test
    @DisplayName("completar una misión suma XP una sola vez (idempotente)")
    void completeMissionOnce() {
        VisitProgress progress = VisitProgress.start(UUID.randomUUID());
        Mission m = mission(40);

        assertThat(progress.completeMission(m)).isTrue();
        assertThat(progress.xp()).isEqualTo(40);

        // repetir la misma misión no vuelve a sumar
        assertThat(progress.completeMission(m)).isFalse();
        assertThat(progress.xp()).isEqualTo(40);
        assertThat(progress.completedMissionIds()).hasSize(1);
    }

    @Test
    @DisplayName("acumular XP sube de nivel y calcula lo que falta para el siguiente")
    void levelUp() {
        VisitProgress progress = VisitProgress.start(UUID.randomUUID());
        progress.completeMission(mission(150));
        progress.completeMission(mission(100));   // 250 -> EXPLORADOR (>=200)

        assertThat(progress.xp()).isEqualTo(250);
        assertThat(progress.level()).isEqualTo(Level.EXPLORADOR);
        assertThat(progress.xpToNextLevel()).isEqualTo(250); // 500 - 250
    }
}
