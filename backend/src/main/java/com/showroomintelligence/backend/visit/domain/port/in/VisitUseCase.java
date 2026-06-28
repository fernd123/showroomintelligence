package com.showroomintelligence.backend.visit.domain.port.in;

import com.showroomintelligence.backend.visit.domain.model.InteractionType;
import com.showroomintelligence.backend.visit.domain.model.Visit;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Puerto de entrada: ciclo de vida de una visita y registro de interacciones.
 */
public interface VisitUseCase {

    Visit start(StartVisitCommand command);

    /** Actualiza los datos del visitante de una visita existente (preserva interacciones/estado). */
    Visit update(UUID visitId, UpdateVisitCommand command);

    Visit registerInteraction(UUID visitId, UUID collectionId, InteractionType type);

    Visit finish(UUID visitId);

    Visit cancel(UUID visitId, String reason);

    Visit getById(UUID visitId);

    /** Lista todas las visitas de una sede (resumen para el backoffice). */
    java.util.List<Visit> listByShowroom(UUID showroomId);

    record StartVisitCommand(
            UUID showroomId,
            String visitorName,
            String visitorEmail,
            String visitorPhone,
            String visitorType,
            String companyName,
            UUID assignedSalesId,
            Map<String, Integer> initialVector) {}

    record UpdateVisitCommand(
            String visitorName,
            String visitorEmail,
            String visitorPhone,
            String visitorType,
            String companyName,
            UUID assignedSalesId,
            String generalComments,
            // Si no es null, reemplaza la fecha/hora de inicio de la visita.
            Instant startedAt) {}
}
