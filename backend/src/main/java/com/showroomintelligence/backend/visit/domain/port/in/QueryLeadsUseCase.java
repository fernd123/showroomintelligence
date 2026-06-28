package com.showroomintelligence.backend.visit.domain.port.in;

import com.showroomintelligence.backend.visit.domain.model.Visit;

import java.util.List;
import java.util.UUID;

/**
 * Puerto de entrada para el backoffice: consulta de leads y visitas.
 */
public interface QueryLeadsUseCase {

    /** Visitas de una sede ordenadas por Lead Score descendente. */
    List<LeadView> leadsByShowroom(UUID showroomId, boolean onlyHot);

    /** Proyección de lectura para la tabla de leads. */
    record LeadView(
            UUID visitId,
            String visitorName,
            String company,
            String visitorType,
            int leadScore,
            boolean hot,
            String status,
            int interactionCount) {}
}
