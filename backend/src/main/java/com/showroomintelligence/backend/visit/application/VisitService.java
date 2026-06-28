package com.showroomintelligence.backend.visit.application;

import com.showroomintelligence.backend.collection.domain.port.out.CollectionRepository;
import com.showroomintelligence.backend.shared.domain.NotFoundException;
import com.showroomintelligence.backend.showroom.domain.port.out.ShowroomRepository;
import com.showroomintelligence.backend.visit.domain.model.InteractionType;
import com.showroomintelligence.backend.visit.domain.model.Visit;
import com.showroomintelligence.backend.visit.domain.port.in.VisitUseCase;
import com.showroomintelligence.backend.visit.domain.port.out.VisitRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Caso de uso del ciclo de vida de la visita. Valida sede y colección antes de
 * delegar la lógica de negocio en el agregado {@link Visit}.
 */
@Service
public class VisitService implements VisitUseCase {

    private final VisitRepository visits;
    private final ShowroomRepository showrooms;
    private final CollectionRepository collections;

    public VisitService(VisitRepository visits, ShowroomRepository showrooms, CollectionRepository collections) {
        this.visits = visits;
        this.showrooms = showrooms;
        this.collections = collections;
    }

    @Override
    public Visit start(StartVisitCommand cmd) {
        if (showrooms.findById(cmd.showroomId()).isEmpty()) {
            throw new NotFoundException("Showroom no encontrado: " + cmd.showroomId());
        }
        // Idempotencia: si ya existe una visita ACTIVE para este email+showroom, la reutilizamos.
        if (cmd.visitorEmail() != null && !cmd.visitorEmail().isBlank()) {
            String normalized = cmd.visitorEmail().trim().toLowerCase();
            var existing = visits.findActiveByEmailAndShowroom(normalized, cmd.showroomId());
            if (existing.isPresent()) {
                return existing.get();
            }
        }
        Visit visit = Visit.start(cmd.showroomId(), cmd.visitorName(), cmd.visitorEmail(), cmd.visitorPhone(),
                cmd.visitorType(), cmd.companyName(), cmd.assignedSalesId(), cmd.initialVector());
        return visits.save(visit);
    }

    @Override
    public Visit update(UUID visitId, UpdateVisitCommand cmd) {
        Visit cur = getById(visitId);
        java.time.Instant startedAt = cmd.startedAt() != null ? cmd.startedAt() : cur.startedAt();
        String generalComments = cmd.generalComments() != null ? cmd.generalComments() : cur.generalComments();
        Visit updated = new Visit(cur.id(), cur.showroomId(),
                cmd.visitorName() != null ? cmd.visitorName() : cur.visitorName(),
                cmd.visitorEmail() != null ? cmd.visitorEmail() : cur.visitorEmail(),
                cmd.visitorPhone() != null ? cmd.visitorPhone() : cur.visitorPhone(),
                cmd.visitorType() != null ? cmd.visitorType() : cur.visitorType(),
                cmd.companyName(), cmd.assignedSalesId(),
                cur.initialVector(), cur.interactions(), generalComments,
                startedAt, cur.finishedAt(), cur.status());
        updated.restoreCancelReason(cur.cancelReason());
        return visits.save(updated);
    }

    @Override
    public Visit registerInteraction(UUID visitId, UUID collectionId, InteractionType type) {
        if (collections.findById(collectionId).isEmpty()) {
            throw new NotFoundException("Colección no encontrada: " + collectionId);
        }
        Visit visit = getById(visitId);
        visit.addInteraction(collectionId, type);
        return visits.save(visit);
    }

    @Override
    public Visit finish(UUID visitId) {
        Visit visit = getById(visitId);
        visit.finish();
        return visits.save(visit);
    }

    @Override
    public Visit cancel(UUID visitId, String reason) {
        Visit visit = getById(visitId);
        visit.cancel(reason);
        return visits.save(visit);
    }

    @Override
    public Visit getById(UUID visitId) {
        return visits.findById(visitId)
                .orElseThrow(() -> new NotFoundException("Visita no encontrada: " + visitId));
    }

    @Override
    public java.util.List<Visit> listByShowroom(UUID showroomId) {
        return visits.findByShowroom(showroomId);
    }
}
