package com.showroomintelligence.backend.visitor.domain.port.in;

import com.showroomintelligence.backend.visitor.domain.model.Visitor;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Puerto de entrada de la identidad de visitante (app).
 */
public interface VisitorUseCase {

    /** Registra o recupera la cuenta del visitante por email (idempotente). */
    Visitor registerOrGet(String email, String name);

    /** "Mis visitas": historial del visitante a partir de su email. */
    List<VisitSummary> myVisits(String email);

    record VisitSummary(
            UUID visitId, UUID showroomId, String status,
            int leadScore, int interactions, Instant startedAt) {}
}
