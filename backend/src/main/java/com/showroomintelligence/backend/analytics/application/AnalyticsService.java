package com.showroomintelligence.backend.analytics.application;

import com.showroomintelligence.backend.analytics.domain.port.in.AnalyticsUseCase;
import com.showroomintelligence.backend.collection.domain.model.Collection;
import com.showroomintelligence.backend.collection.domain.port.out.CollectionRepository;
import com.showroomintelligence.backend.visit.domain.model.Interaction;
import com.showroomintelligence.backend.visit.domain.model.InteractionType;
import com.showroomintelligence.backend.visit.domain.model.Visit;
import com.showroomintelligence.backend.visit.domain.model.VisitStatus;
import com.showroomintelligence.backend.visit.domain.port.out.VisitRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Caso de uso de analítica. Deriva todas las métricas de las visitas reales de la
 * sede: nada se inventa. Si no hay datos, devuelve ceros / listas vacías.
 */
@Service
public class AnalyticsService implements AnalyticsUseCase {

    private final VisitRepository visits;
    private final CollectionRepository collections;

    public AnalyticsService(VisitRepository visits, CollectionRepository collections) {
        this.visits = visits;
        this.collections = collections;
    }

    @Override
    public DashboardSummary dashboard(UUID showroomId) {
        List<Visit> all = visits.findByShowroom(showroomId);
        Instant startOfToday = Instant.now().truncatedTo(ChronoUnit.DAYS);

        long today = all.stream().filter(v -> v.startedAt().isAfter(startOfToday)).count();
        long active = all.stream().filter(v -> v.status() == VisitStatus.ACTIVE).count();
        long hot = all.stream().filter(Visit::isHotLead).count();

        int avg = (int) Math.round(all.stream().mapToInt(Visit::leadScore).average().orElse(0));
        int conversion = all.isEmpty() ? 0 : (int) Math.round(100.0 * hot / all.size());

        return new DashboardSummary(today, active, hot, avg, conversion);
    }

    @Override
    public List<ActivityItem> recentActivity(UUID showroomId, int limit) {
        return visits.findByShowroom(showroomId).stream()
                .flatMap(v -> v.interactions().stream().map(i -> new RawActivity(v.visitorName(), i)))
                .sorted(Comparator.comparing((RawActivity r) -> r.interaction().occurredAt()).reversed())
                .limit(limit)
                .map(r -> new ActivityItem(
                        r.visitorName() != null ? r.visitorName() : "Visitante",
                        actionLabel(r.interaction().type()),
                        collectionName(r.interaction().collectionId()),
                        r.interaction().occurredAt().toString()))
                .toList();
    }

    @Override
    public List<FunnelStage> funnel(UUID showroomId) {
        List<Visit> all = visits.findByShowroom(showroomId);
        long total = all.size();
        long withViews = all.stream().filter(v -> hasType(v, InteractionType.VIEW)).count();
        long withFav = all.stream().filter(v -> hasType(v, InteractionType.LOVE)
                || hasType(v, InteractionType.LIKE) || hasType(v, InteractionType.SAVE)).count();
        long finished = all.stream().filter(v -> v.status() == VisitStatus.FINISHED).count();
        long hot = all.stream().filter(Visit::isHotLead).count();

        return List.of(
                stage("Visitas", total, total),
                stage("Fichas abiertas", withViews, total),
                stage("Favoritos", withFav, total),
                stage("Informes", finished, total),
                stage("Leads calientes", hot, total));
    }

    @Override
    public List<AudienceSlice> audience(UUID showroomId) {
        List<Visit> all = visits.findByShowroom(showroomId);
        long total = all.size();
        Map<String, Long> byType = new LinkedHashMap<>();
        for (Visit v : all) {
            String key = v.visitorType() != null ? v.visitorType() : "DESCONOCIDO";
            byType.merge(key, 1L, Long::sum);
        }
        return byType.entrySet().stream()
                .map(e -> new AudienceSlice(e.getKey(), e.getValue(),
                        total == 0 ? 0 : (int) Math.round(100.0 * e.getValue() / total)))
                .sorted(Comparator.comparingLong(AudienceSlice::count).reversed())
                .toList();
    }

    @Override
    public List<TopCollection> topCollections(UUID showroomId, int limit) {
        Map<UUID, Integer> scores = new LinkedHashMap<>();
        for (Visit v : visits.findByShowroom(showroomId)) {
            v.interestScoreByCollection().forEach((cid, score) -> scores.merge(cid, score, Integer::sum));
        }
        return scores.entrySet().stream()
                .sorted(Map.Entry.<UUID, Integer>comparingByValue().reversed())
                .limit(limit)
                .map(e -> new TopCollection(e.getKey(), collectionName(e.getKey()), e.getValue()))
                .toList();
    }

    // --- helpers ---

    private record RawActivity(String visitorName, Interaction interaction) {}

    private boolean hasType(Visit v, InteractionType type) {
        return v.interactions().stream().anyMatch(i -> i.type() == type);
    }

    private FunnelStage stage(String name, long count, long total) {
        int pct = total == 0 ? 0 : (int) Math.round(100.0 * count / total);
        return new FunnelStage(name, count, pct);
    }

    private String actionLabel(InteractionType type) {
        return switch (type) {
            case LOVE, LIKE -> "marcó";
            case SAVE -> "guardó";
            case PHOTO -> "fotografió";
            case SHARE -> "compartió";
            case VIEW -> "escaneó";
        };
    }

    private String collectionName(UUID collectionId) {
        return collections.findById(collectionId).map(Collection::name).orElse("Colección");
    }
}
