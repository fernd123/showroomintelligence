package com.showroomintelligence.backend.report.domain.model;

import java.time.Instant;
import java.util.UUID;

/**
 * Informe de IA de una visita: la "memoria de diseño" narrada. Se genera de forma
 * asíncrona al finalizar la visita y se persiste para consultarlo desde la app.
 */
public record VisitReport(
        UUID visitId,
        Status status,
        String narrative,
        Instant generatedAt
) {
    public enum Status { PENDING, READY, FAILED }

    public static VisitReport pending(UUID visitId) {
        return new VisitReport(visitId, Status.PENDING, null, null);
    }

    public VisitReport ready(String narrative) {
        return new VisitReport(visitId, Status.READY, narrative, Instant.now());
    }

    public VisitReport failed() {
        return new VisitReport(visitId, Status.FAILED, null, Instant.now());
    }
}
