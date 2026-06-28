package com.showroomintelligence.backend.api.infrastructure.in.web;

import com.showroomintelligence.backend.analytics.domain.port.in.AnalyticsUseCase;
import com.showroomintelligence.backend.collection.domain.model.Collection;
import com.showroomintelligence.backend.collection.domain.port.in.ManageCollectionUseCase;
import com.showroomintelligence.backend.module.domain.model.PremiumModule;
import com.showroomintelligence.backend.module.domain.port.in.ModuleAccess;
import com.showroomintelligence.backend.report.domain.model.VisitReport;
import com.showroomintelligence.backend.report.domain.port.in.VisitReportUseCase;
import com.showroomintelligence.backend.showroom.domain.model.Showroom;
import com.showroomintelligence.backend.showroom.domain.port.in.ManageShowroomUseCase;
import com.showroomintelligence.backend.visit.domain.model.Visit;
import com.showroomintelligence.backend.visit.domain.port.in.VisitUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

/**
 * API REST pública (autenticada con JWT) para integración con herramientas externas.
 * Disponible únicamente cuando el módulo API_ACCESS está activo.
 */
@RestController
@RequestMapping("/api/v1/public")
@Tag(name = "API pública", description = "Endpoints de integración para herramientas externas. Requiere módulo API_ACCESS activo.")
public class PublicApiController {

    private final ModuleAccess moduleAccess;
    private final ManageShowroomUseCase showroomUseCase;
    private final VisitUseCase visitUseCase;
    private final VisitReportUseCase visitReportUseCase;
    private final ManageCollectionUseCase collectionUseCase;
    private final AnalyticsUseCase analyticsUseCase;

    public PublicApiController(ModuleAccess moduleAccess,
                               ManageShowroomUseCase showroomUseCase,
                               VisitUseCase visitUseCase,
                               VisitReportUseCase visitReportUseCase,
                               ManageCollectionUseCase collectionUseCase,
                               AnalyticsUseCase analyticsUseCase) {
        this.moduleAccess = moduleAccess;
        this.showroomUseCase = showroomUseCase;
        this.visitUseCase = visitUseCase;
        this.visitReportUseCase = visitReportUseCase;
        this.collectionUseCase = collectionUseCase;
        this.analyticsUseCase = analyticsUseCase;
    }

    // ── Sedes ────────────────────────────────────────────────────────────────

    @GetMapping("/showrooms")
    @Operation(summary = "Lista todas las sedes activas")
    public List<Showroom> listShowrooms() {
        checkAccess();
        return showroomUseCase.list(false);
    }

    @GetMapping("/showrooms/{showroomId}")
    @Operation(summary = "Detalle de una sede")
    public Showroom getShowroom(@PathVariable UUID showroomId) {
        checkAccess();
        return showroomUseCase.getById(showroomId);
    }

    // ── Visitas ──────────────────────────────────────────────────────────────

    @GetMapping("/showrooms/{showroomId}/visits")
    @Operation(summary = "Lista todas las visitas de una sede")
    public List<Visit> listVisits(@PathVariable UUID showroomId) {
        checkAccess();
        return visitUseCase.listByShowroom(showroomId);
    }

    @GetMapping("/visits/{visitId}")
    @Operation(summary = "Detalle de una visita")
    public Visit getVisit(@PathVariable UUID visitId) {
        checkAccess();
        return visitUseCase.getById(visitId);
    }

    // ── Leads ────────────────────────────────────────────────────────────────

    @GetMapping("/showrooms/{showroomId}/leads")
    @Operation(summary = "Visitas con lead score ≥ umbral (por defecto 50)")
    public List<Visit> listLeads(@PathVariable UUID showroomId,
                                  @RequestParam(defaultValue = "50") int minScore) {
        checkAccess();
        return visitUseCase.listByShowroom(showroomId).stream()
                .filter(v -> v.leadScore() >= minScore)
                .toList();
    }

    // ── Informes ─────────────────────────────────────────────────────────────

    @GetMapping("/visits/{visitId}/report")
    @Operation(summary = "Datos del informe generado para una visita")
    public VisitReport getReport(@PathVariable UUID visitId) {
        checkAccess();
        return visitReportUseCase.get(visitId);
    }

    // ── Colecciones ──────────────────────────────────────────────────────────

    @GetMapping("/collections")
    @Operation(summary = "Catálogo completo de colecciones activas")
    public List<Collection> listCollections() {
        checkAccess();
        return collectionUseCase.list(false);
    }

    @GetMapping("/showrooms/{showroomId}/collections")
    @Operation(summary = "Colecciones disponibles en una sede")
    public List<Collection> listCollectionsByShowroom(@PathVariable UUID showroomId) {
        checkAccess();
        return collectionUseCase.listByShowroom(showroomId);
    }

    // ── Analítica ────────────────────────────────────────────────────────────

    @GetMapping("/showrooms/{showroomId}/analytics/dashboard")
    @Operation(summary = "Resumen del dashboard (hoy, activos, leads, conversión)")
    public AnalyticsUseCase.DashboardSummary dashboard(@PathVariable UUID showroomId) {
        checkAccess();
        return analyticsUseCase.dashboard(showroomId);
    }

    @GetMapping("/showrooms/{showroomId}/analytics/funnel")
    @Operation(summary = "Embudo de conversión")
    public List<AnalyticsUseCase.FunnelStage> funnel(@PathVariable UUID showroomId) {
        checkAccess();
        return analyticsUseCase.funnel(showroomId);
    }

    @GetMapping("/showrooms/{showroomId}/analytics/audience")
    @Operation(summary = "Distribución de perfiles de audiencia")
    public List<AnalyticsUseCase.AudienceSlice> audience(@PathVariable UUID showroomId) {
        checkAccess();
        return analyticsUseCase.audience(showroomId);
    }

    @GetMapping("/showrooms/{showroomId}/analytics/top-collections")
    @Operation(summary = "Top colecciones por Interest Score")
    public List<AnalyticsUseCase.TopCollection> topCollections(@PathVariable UUID showroomId,
                                                                @RequestParam(defaultValue = "10") int limit) {
        checkAccess();
        return analyticsUseCase.topCollections(showroomId, limit);
    }

    // ─────────────────────────────────────────────────────────────────────────

    private void checkAccess() {
        if (!moduleAccess.isActive(PremiumModule.API_ACCESS)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "El módulo 'API de integración' no está activo.");
        }
    }
}
