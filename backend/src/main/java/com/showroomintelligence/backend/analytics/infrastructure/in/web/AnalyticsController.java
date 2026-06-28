package com.showroomintelligence.backend.analytics.infrastructure.in.web;

import com.showroomintelligence.backend.analytics.domain.port.in.AnalyticsUseCase;
import com.showroomintelligence.backend.analytics.domain.port.in.AnalyticsUseCase.ActivityItem;
import com.showroomintelligence.backend.analytics.domain.port.in.AnalyticsUseCase.AudienceSlice;
import com.showroomintelligence.backend.analytics.domain.port.in.AnalyticsUseCase.DashboardSummary;
import com.showroomintelligence.backend.analytics.domain.port.in.AnalyticsUseCase.FunnelStage;
import com.showroomintelligence.backend.analytics.domain.port.in.AnalyticsUseCase.TopCollection;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * Adaptador de entrada (REST) de analítica del backoffice. Solo lectura.
 */
@RestController
@RequestMapping("/api/v1/analytics")
@Tag(name = "Dashboard y Analítica")
@PreAuthorize("hasAnyRole('ADMIN','MANAGER','SALES')")
public class AnalyticsController {

    private final AnalyticsUseCase useCase;

    public AnalyticsController(AnalyticsUseCase useCase) {
        this.useCase = useCase;
    }

    @GetMapping("/dashboard")
    @Operation(summary = "Resumen del dashboard: visitantes hoy, activos, leads, score medio, conversión")
    public DashboardSummary dashboard(@RequestParam(name = "showroomId") UUID showroomId) {
        return useCase.dashboard(showroomId);
    }

    @GetMapping("/activity")
    @Operation(summary = "Actividad reciente de la sede")
    public List<ActivityItem> activity(
            @RequestParam(name = "showroomId") UUID showroomId,
            @RequestParam(name = "limit", defaultValue = "10") int limit) {
        return useCase.recentActivity(showroomId, limit);
    }

    @GetMapping("/funnel")
    @Operation(summary = "Embudo de conversión")
    public List<FunnelStage> funnel(@RequestParam(name = "showroomId") UUID showroomId) {
        return useCase.funnel(showroomId);
    }

    @GetMapping("/audience")
    @Operation(summary = "Distribución de perfiles de audiencia")
    public List<AudienceSlice> audience(@RequestParam(name = "showroomId") UUID showroomId) {
        return useCase.audience(showroomId);
    }

    @GetMapping("/top-collections")
    @Operation(summary = "Top colecciones por Interest Score")
    public List<TopCollection> topCollections(
            @RequestParam(name = "showroomId") UUID showroomId,
            @RequestParam(name = "limit", defaultValue = "5") int limit) {
        return useCase.topCollections(showroomId, limit);
    }
}
