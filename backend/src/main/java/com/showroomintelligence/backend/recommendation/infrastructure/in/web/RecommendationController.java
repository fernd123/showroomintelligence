package com.showroomintelligence.backend.recommendation.infrastructure.in.web;

import com.showroomintelligence.backend.recommendation.domain.port.in.RecommendationUseCase;
import com.showroomintelligence.backend.recommendation.domain.port.in.RecommendationUseCase.Recommendation;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * Adaptador de entrada (REST) del motor de recomendación (app del visitante).
 */
@RestController
@RequestMapping("/api/v1/visits/{visitId}/recommendations")
@Tag(name = "Recomendaciones")
public class RecommendationController {

    private final RecommendationUseCase useCase;

    public RecommendationController(RecommendationUseCase useCase) {
        this.useCase = useCase;
    }

    @GetMapping
    @Operation(summary = "Colecciones recomendadas para la visita según su perfil vivo")
    public List<Recommendation> forVisit(
            @PathVariable UUID visitId,
            @RequestParam(name = "limit", defaultValue = "5") int limit) {
        return useCase.forVisit(visitId, limit);
    }
}
