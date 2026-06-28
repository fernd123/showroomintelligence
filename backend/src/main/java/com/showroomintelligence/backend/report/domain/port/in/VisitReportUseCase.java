package com.showroomintelligence.backend.report.domain.port.in;

import com.showroomintelligence.backend.report.domain.model.VisitReport;

import java.util.UUID;

/**
 * Puerto de entrada del informe de IA.
 */
public interface VisitReportUseCase {

    /** Encola la generación asíncrona del informe (al finalizar la visita). */
    void requestGeneration(UUID visitId);

    /** Devuelve el informe (PENDING mientras se genera). */
    VisitReport get(UUID visitId);
}
