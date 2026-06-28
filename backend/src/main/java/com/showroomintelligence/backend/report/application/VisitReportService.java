package com.showroomintelligence.backend.report.application;

import com.showroomintelligence.backend.report.domain.model.VisitReport;
import com.showroomintelligence.backend.report.domain.port.in.VisitReportUseCase;
import com.showroomintelligence.backend.report.domain.port.out.NarrativeGenerator;
import com.showroomintelligence.backend.report.domain.port.out.VisitReportRepository;
import com.showroomintelligence.backend.shared.domain.NotFoundException;
import com.showroomintelligence.backend.visit.domain.model.Visit;
import com.showroomintelligence.backend.visit.domain.port.out.VisitRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.stream.Collectors;

/**
 * Caso de uso del informe de IA. La generación es ASÍNCRONA: al finalizar la
 * visita se encola, el visitante no espera, y al terminar el informe queda
 * disponible. Los hechos se construyen a partir de datos reales (nunca inventados).
 */
@Service
public class VisitReportService implements VisitReportUseCase {

    private static final Logger log = LoggerFactory.getLogger(VisitReportService.class);

    private final VisitRepository visits;
    private final VisitReportRepository reports;
    private final NarrativeGenerator narrativeGenerator;

    public VisitReportService(VisitRepository visits, VisitReportRepository reports,
                              NarrativeGenerator narrativeGenerator) {
        this.visits = visits;
        this.reports = reports;
        this.narrativeGenerator = narrativeGenerator;
    }

    @Override
    public void requestGeneration(java.util.UUID visitId) {
        Visit visit = visits.findById(visitId)
                .orElseThrow(() -> new NotFoundException("Visita no encontrada: " + visitId));
        reports.save(VisitReport.pending(visitId));
        generateAsync(visit);
    }

    @Override
    public VisitReport get(java.util.UUID visitId) {
        return reports.findByVisitId(visitId)
                .orElseThrow(() -> new NotFoundException("Informe no encontrado para la visita: " + visitId));
    }

    /** Tarea asíncrona: construye los hechos, pide la narrativa y persiste el resultado. */
    @Async
    public void generateAsync(Visit visit) {
        try {
            String facts = buildFacts(visit);
            String narrative = narrativeGenerator.generate(facts);
            reports.save(VisitReport.pending(visit.id()).ready(narrative));
            log.info("[report] informe generado para visita {}", visit.id());
        } catch (Exception e) {
            log.error("[report] fallo generando informe de visita {}", visit.id(), e);
            reports.save(VisitReport.pending(visit.id()).failed());
        }
    }

    /** Hechos reales de la visita en JSON sencillo (entrada del prompt). */
    private String buildFacts(Visit visit) {
        String vector = visit.initialVector().entrySet().stream()
                .map(e -> "\"" + e.getKey() + "\":" + e.getValue())
                .collect(Collectors.joining(",", "{", "}"));
        String favorites = visit.interestScoreByCollection().entrySet().stream()
                .map(e -> "{\"collectionId\":\"" + e.getKey() + "\",\"score\":" + e.getValue() + "}")
                .collect(Collectors.joining(",", "[", "]"));
        return "{"
                + "\"visitorType\":\"" + (visit.visitorType() != null ? visit.visitorType() : "") + "\","
                + "\"initialVector\":" + vector + ","
                + "\"leadScore\":" + visit.leadScore() + ","
                + "\"favorites\":" + favorites
                + "}";
    }
}
