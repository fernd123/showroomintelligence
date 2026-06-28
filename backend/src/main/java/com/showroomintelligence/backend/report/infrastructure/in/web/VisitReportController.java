package com.showroomintelligence.backend.report.infrastructure.in.web;

import com.showroomintelligence.backend.report.application.PdfReportService;
import com.showroomintelligence.backend.report.domain.model.VisitReport;
import com.showroomintelligence.backend.report.domain.port.in.VisitReportUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.UUID;

/**
 * Adaptador de entrada (REST) del informe de IA y del PDF descargable.
 */
@RestController
@RequestMapping("/api/v1/visits/{visitId}/report")
@Tag(name = "Informe de IA")
public class VisitReportController {

    private final VisitReportUseCase useCase;
    private final PdfReportService pdfService;

    public VisitReportController(VisitReportUseCase useCase, PdfReportService pdfService) {
        this.useCase = useCase;
        this.pdfService = pdfService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    @Operation(summary = "Solicita la generación asíncrona del informe")
    public void generate(@PathVariable UUID visitId) {
        useCase.requestGeneration(visitId);
    }

    @GetMapping
    @Operation(summary = "Consulta el informe (PENDING mientras se genera)")
    public ReportResponse get(@PathVariable UUID visitId) {
        return ReportResponse.from(useCase.get(visitId));
    }

    @GetMapping("/pdf")
    @Operation(summary = "Descarga el informe en PDF")
    public ResponseEntity<byte[]> pdf(@PathVariable UUID visitId) {
        byte[] bytes = pdfService.generate(visitId);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"informe-visita.pdf\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(bytes);
    }

    public record ReportResponse(UUID visitId, String status, String narrative, Instant generatedAt) {
        static ReportResponse from(VisitReport r) {
            return new ReportResponse(r.visitId(), r.status().name(), r.narrative(), r.generatedAt());
        }
    }
}
