package com.showroomintelligence.backend.visit.application;

import com.showroomintelligence.backend.visit.domain.model.Visit;
import com.showroomintelligence.backend.visit.domain.port.in.QueryLeadsUseCase;
import com.showroomintelligence.backend.visit.domain.port.out.VisitRepository;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/**
 * Caso de uso de consulta de leads para el backoffice: ordena por Lead Score
 * descendente y permite filtrar solo los calientes.
 */
@Service
public class LeadQueryService implements QueryLeadsUseCase {

    private final VisitRepository visits;

    public LeadQueryService(VisitRepository visits) {
        this.visits = visits;
    }

    @Override
    public List<LeadView> leadsByShowroom(UUID showroomId, boolean onlyHot) {
        return visits.findByShowroom(showroomId).stream()
                .filter(v -> !onlyHot || v.isHotLead())
                .sorted(Comparator.comparingInt(Visit::leadScore).reversed())
                .map(this::toView)
                .toList();
    }

    private LeadView toView(Visit v) {
        return new LeadView(
                v.id(),
                v.visitorName(),
                v.companyName(),
                v.visitorType() != null ? v.visitorType() : null,
                v.leadScore(),
                v.isHotLead(),
                v.status().name(),
                v.interactions().size());
    }
}
