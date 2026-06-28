package com.showroomintelligence.backend.analytics.domain.port.in;

import java.util.List;
import java.util.UUID;

/**
 * Puerto de entrada: métricas agregadas del showroom para el dashboard y la analítica.
 * Todas las cifras se derivan de los datos reales de visitas (nunca inventadas).
 */
public interface AnalyticsUseCase {

    /** Tarjetas del dashboard: hoy y ahora. */
    DashboardSummary dashboard(UUID showroomId);

    /** Actividad reciente (últimas interacciones / hitos de visita). */
    List<ActivityItem> recentActivity(UUID showroomId, int limit);

    /** Embudo de conversión de la sede. */
    List<FunnelStage> funnel(UUID showroomId);

    /** Distribución de perfiles de audiencia (por tipo de visitante). */
    List<AudienceSlice> audience(UUID showroomId);

    /** Top colecciones por Interest Score acumulado. */
    List<TopCollection> topCollections(UUID showroomId, int limit);

    record DashboardSummary(
            long visitorsToday,
            long activeNow,
            long hotLeads,
            int avgLeadScore,
            int conversionPct) {}

    record ActivityItem(
            String visitorName,
            String action,      // p. ej. "marcó", "escaneó", "finalizó"
            String detail,      // p. ej. nombre de colección
            String when) {}     // ISO-8601

    record FunnelStage(String stage, long count, int pct) {}

    record AudienceSlice(String visitorType, long count, int pct) {}

    record TopCollection(UUID collectionId, String name, int interestScore) {}
}
