package com.showroomintelligence.backend.gamification.application;

import com.showroomintelligence.backend.collection.domain.model.Collection;
import com.showroomintelligence.backend.collection.domain.model.StyleWeight;
import com.showroomintelligence.backend.collection.domain.port.out.CollectionRepository;
import com.showroomintelligence.backend.gamification.domain.model.Mission;
import com.showroomintelligence.backend.gamification.domain.model.MissionGoalType;
import com.showroomintelligence.backend.gamification.domain.model.VisitProgress;
import com.showroomintelligence.backend.gamification.domain.port.in.VisitProgressUseCase;
import com.showroomintelligence.backend.gamification.domain.port.out.MissionRepository;
import com.showroomintelligence.backend.gamification.domain.port.out.RewardRepository;
import com.showroomintelligence.backend.gamification.domain.port.out.VisitProgressRepository;
import com.showroomintelligence.backend.shared.domain.NotFoundException;
import com.showroomintelligence.backend.visit.domain.model.Interaction;
import com.showroomintelligence.backend.visit.domain.model.InteractionType;
import com.showroomintelligence.backend.visit.domain.model.Visit;
import com.showroomintelligence.backend.visit.domain.model.VisitStatus;
import com.showroomintelligence.backend.visit.domain.port.out.VisitRepository;
import com.showroomintelligence.backend.zone.domain.port.out.ShowroomMapRepository;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Progreso de gamificación AUTO-EVALUADO: el progreso de cada misión se calcula a
 * partir de los datos reales de la visita (interacciones + eventos), de modo que
 * "marcar un favorito" o "escanear una pieza" cuentan automáticamente.
 *
 * <p>Las misiones por evento (encuesta, compartir, descargar, finalizar) se marcan
 * vía {@link #completeMission} desde la app cuando ocurre el evento.
 */
@Service
public class ProgressService implements VisitProgressUseCase {

    private final VisitProgressRepository progressRepo;
    private final MissionRepository missions;
    private final VisitRepository visits;
    private final CollectionRepository collections;
    private final ShowroomMapRepository maps;
    private final RewardRepository rewards;

    public ProgressService(VisitProgressRepository progressRepo, MissionRepository missions,
                           VisitRepository visits, CollectionRepository collections,
                           ShowroomMapRepository maps, RewardRepository rewards) {
        this.progressRepo = progressRepo;
        this.missions = missions;
        this.visits = visits;
        this.collections = collections;
        this.maps = maps;
        this.rewards = rewards;
    }

    @Override
    public VisitProgress getProgress(UUID visitId) {
        return progressRepo.findByVisitId(visitId).orElseGet(() -> VisitProgress.start(visitId));
    }

    /** Marca un evento de misión (encuesta/compartir/descargar/finalizar). */
    @Override
    public VisitProgress completeMission(UUID visitId, UUID missionId) {
        Mission mission = missions.findById(missionId)
                .orElseThrow(() -> new NotFoundException("Misión no encontrada: " + missionId));
        VisitProgress progress = getProgress(visitId);
        progress.completeMission(mission);
        return progressRepo.save(progress);
    }

    @Override
    public GamificationView missionsFor(UUID visitId, UUID showroomId) {
        Visit visit = visits.findById(visitId).orElse(null);
        VisitProgress progress = getProgress(visitId);
        List<Interaction> ix = visit != null ? visit.interactions() : List.of();

        List<Mission> active = missions.findByShowroom(showroomId, false);
        List<MissionStatus> statuses = active.stream().map(m -> {
            int current = currentFor(m.id(), m.goalType(), ix, visit, progress, showroomId);
            boolean done = current >= m.target();
            return new MissionStatus(m, Math.min(current, m.target()), done);
        }).toList();

        boolean allComplete = !statuses.isEmpty() && statuses.stream().allMatch(MissionStatus::completed);
        String reward = rewards.find(showroomId).orElse(null);

        // XP y nivel derivados de las misiones realmente completadas (auto-evaluadas).
        int xp = statuses.stream().filter(MissionStatus::completed).mapToInt(s -> s.mission().xpReward()).sum();
        com.showroomintelligence.backend.gamification.domain.model.Level lvl =
                com.showroomintelligence.backend.gamification.domain.model.Level.forXp(xp);
        int toNext = lvl.nextThreshold() < 0 ? 0 : lvl.nextThreshold() - xp;

        return new GamificationView(statuses, allComplete, reward, xp, lvl.label(), toNext);
    }

    /** Progreso actual de una misión según su tipo, a partir de datos reales. */
    private int currentFor(UUID missionId, MissionGoalType type, List<Interaction> ix, Visit visit,
                           VisitProgress progress, UUID showroomId) {
        return switch (type) {
            case MARK_FAVORITES -> (int) ix.stream().filter(i ->
                    i.type() == InteractionType.LOVE || i.type() == InteractionType.LIKE || i.type() == InteractionType.SAVE)
                    .map(Interaction::collectionId).distinct().count();
            case LOVE_COLLECTIONS -> countType(ix, InteractionType.LOVE);
            case TAKE_PHOTOS -> countType(ix, InteractionType.PHOTO);
            case SCAN_PIECES -> (int) ix.stream().filter(i -> i.type() == InteractionType.VIEW)
                    .map(Interaction::collectionId).distinct().count();
            case DISCOVER_STYLES -> distinctStyles(ix);
            case VISIT_ZONES -> visitedZones(ix, showroomId);
            // Eventos: se marcan vía completeMission — comprobamos esta misión específica.
            case COMPLETE_SURVEY, SHARE_REPORT, DOWNLOAD_REPORT ->
                    progress.completedMissionIds().contains(missionId) ? 1 : 0;
            case FINISH_VISIT -> (visit != null && visit.status() == VisitStatus.FINISHED) ? 1 : 0;
        };
    }

    private int countType(List<Interaction> ix, InteractionType t) {
        return (int) ix.stream().filter(i -> i.type() == t).count();
    }

    private int distinctStyles(List<Interaction> ix) {
        Set<UUID> touched = ix.stream().map(Interaction::collectionId).collect(Collectors.toSet());
        Set<String> styles = new HashSet<>();
        for (UUID cid : touched) {
            collections.findById(cid).ifPresent(c -> c.styleWeights().forEach(w -> styles.add(w.style())));
        }
        return styles.size();
    }

    /** Zonas distintas visitadas: colecciones tocadas que tienen pin de zona en el mapa. */
    private int visitedZones(List<Interaction> ix, UUID showroomId) {
        var map = maps.findByShowroomId(showroomId).orElse(null);
        if (map == null) return 0;
        Set<UUID> touched = ix.stream().map(Interaction::collectionId).collect(Collectors.toSet());
        return (int) map.pins().stream()
                .filter(p -> p.collectionId() != null && touched.contains(p.collectionId()))
                .map(p -> p.label() != null ? p.label() : p.id().toString())
                .distinct().count();
    }
}
