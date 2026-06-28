package com.showroomintelligence.backend.visitor.application;

import com.showroomintelligence.backend.visit.domain.model.Visit;
import com.showroomintelligence.backend.visit.domain.port.out.VisitRepository;
import com.showroomintelligence.backend.visitor.domain.model.Visitor;
import com.showroomintelligence.backend.visitor.domain.port.in.VisitorUseCase;
import com.showroomintelligence.backend.visitor.domain.port.out.VisitorRepository;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/**
 * Caso de uso de identidad de visitante. El registro es idempotente por email
 * (recupera la cuenta si ya existe), y "mis visitas" agrega el historial por email.
 */
@Service
public class VisitorService implements VisitorUseCase {

    private final VisitorRepository visitors;
    private final VisitRepository visits;

    public VisitorService(VisitorRepository visitors, VisitRepository visits) {
        this.visitors = visitors;
        this.visits = visits;
    }

    @Override
    public Visitor registerOrGet(String email, String name) {
        String normalized = normalize(email);
        return visitors.findByEmail(normalized)
                .orElseGet(() -> visitors.save(new Visitor(UUID.randomUUID(), normalized, name)));
    }

    @Override
    public List<VisitSummary> myVisits(String email) {
        return visits.findByVisitorEmail(normalize(email)).stream()
                .sorted(Comparator.comparing(Visit::startedAt).reversed())
                .map(v -> new VisitSummary(v.id(), v.showroomId(), v.status().name(),
                        v.leadScore(), v.interactions().size(), v.startedAt()))
                .toList();
    }

    private String normalize(String email) {
        return email == null ? "" : email.trim().toLowerCase();
    }
}
