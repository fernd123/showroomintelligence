package com.showroomintelligence.backend.recommendation.application;

import com.showroomintelligence.backend.collection.domain.model.Collection;
import com.showroomintelligence.backend.collection.domain.model.StyleWeight;
import com.showroomintelligence.backend.collection.domain.port.out.CollectionRepository;
import com.showroomintelligence.backend.recommendation.domain.port.in.RecommendationUseCase;
import com.showroomintelligence.backend.shared.domain.NotFoundException;
import com.showroomintelligence.backend.visit.domain.model.Interaction;
import com.showroomintelligence.backend.visit.domain.model.Visit;
import com.showroomintelligence.backend.visit.domain.port.out.VisitRepository;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Motor de recomendación. Construye el "perfil vivo" del visitante (vector inicial
 * + pesos de las colecciones con las que ha interactuado) y puntúa las colecciones
 * disponibles en su sede que aún no ha visto, por afinidad con ese perfil.
 */
@Service
public class RecommendationService implements RecommendationUseCase {

    private final VisitRepository visits;
    private final CollectionRepository collections;

    public RecommendationService(VisitRepository visits, CollectionRepository collections) {
        this.visits = visits;
        this.collections = collections;
    }

    @Override
    public List<Recommendation> forVisit(UUID visitId, int limit) {
        Visit visit = visits.findById(visitId)
                .orElseThrow(() -> new NotFoundException("Visita no encontrada: " + visitId));

        // Colecciones ya tocadas (no se recomiendan otra vez).
        Set<UUID> seen = visit.interactions().stream()
                .map(Interaction::collectionId).collect(Collectors.toSet());

        List<Collection> available = collections.findAvailableInShowroom(visit.showroomId());

        // Perfil vivo: vector inicial + pesos de las colecciones tocadas.
        Map<String, Integer> profile = new LinkedHashMap<>(visit.initialVector());
        for (Collection c : available) {
            if (seen.contains(c.id())) {
                for (StyleWeight w : c.styleWeights()) {
                    profile.merge(w.style(), w.weight(), Integer::sum);
                }
            }
        }

        int maxScore = available.stream()
                .filter(c -> !seen.contains(c.id()))
                .mapToInt(c -> affinity(profile, c)).max().orElse(0);

        return available.stream()
                .filter(c -> !seen.contains(c.id()) && c.active())
                .map(c -> new Recommendation(c.id(), c.name(),
                        normalize(affinity(profile, c), maxScore), dominantReason(profile, c)))
                .sorted(Comparator.comparingInt(Recommendation::matchPct).reversed())
                .limit(limit)
                .toList();
    }

    /** Producto escalar entre el perfil y los pesos de la colección. */
    private int affinity(Map<String, Integer> profile, Collection c) {
        int score = 0;
        for (StyleWeight w : c.styleWeights()) {
            score += profile.getOrDefault(w.style(), 0) * w.weight();
        }
        return score;
    }

    private int normalize(int score, int max) {
        if (max <= 0) {
            return 0;
        }
        return Math.round(100f * score / max);
    }

    /** Eje de estilo de la colección con mayor peso en el perfil del visitante. */
    private String dominantReason(Map<String, Integer> profile, Collection c) {
        return c.styleWeights().stream()
                .max(Comparator.comparingInt(w -> profile.getOrDefault(w.style(), 0) * w.weight()))
                .map(StyleWeight::style)
                .orElse(null);
    }
}
