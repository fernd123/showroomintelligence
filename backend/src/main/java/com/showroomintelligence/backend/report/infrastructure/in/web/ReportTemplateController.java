package com.showroomintelligence.backend.report.infrastructure.in.web;

import com.showroomintelligence.backend.report.application.PdfReportService;
import com.showroomintelligence.backend.report.domain.model.PageConfig;
import com.showroomintelligence.backend.report.domain.model.PageType;
import com.showroomintelligence.backend.report.domain.model.ReportTemplate;
import com.showroomintelligence.backend.report.domain.port.in.ManageReportTemplateUseCase;
import com.showroomintelligence.backend.report.domain.port.in.ManageReportTemplateUseCase.SaveTemplateCommand;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/showrooms/{showroomId}/report-template")
@Tag(name = "Plantilla de informe")
public class ReportTemplateController {

    private final ManageReportTemplateUseCase useCase;
    private final PdfReportService pdfService;

    public ReportTemplateController(ManageReportTemplateUseCase useCase, PdfReportService pdfService) {
        this.useCase = useCase;
        this.pdfService = pdfService;
    }

    @GetMapping
    @Operation(summary = "Obtiene la plantilla del informe del showroom")
    public TemplateResponse get(@PathVariable UUID showroomId) {
        return TemplateResponse.from(useCase.get(showroomId));
    }

    @PutMapping
    @Operation(summary = "Guarda la plantilla del informe")
    public TemplateResponse save(@PathVariable UUID showroomId, @RequestBody TemplateRequest req) {
        List<PageConfig> pages = req.pages() != null
                ? req.pages().stream().map(p -> new PageConfig(
                        PageType.valueOf(p.type()), p.included(), p.title(), p.subtitle(), p.customText(), p.imageUrl())).toList()
                : null;
        return TemplateResponse.from(useCase.save(showroomId,
                new SaveTemplateCommand(req.logoUrl(), req.companyName(), req.accentColor(),
                        req.bgColor(), req.fontFamily(), req.footerDate(), req.footerBrand(), pages)));
    }

    @GetMapping("/preview-pdf")
    @Operation(summary = "Genera un PDF de muestra con datos ficticios para previsualizar la plantilla")
    public ResponseEntity<byte[]> previewPdf(@PathVariable UUID showroomId) {
        byte[] bytes = pdfService.generatePreview(showroomId);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"preview-informe.pdf\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(bytes);
    }

    // ── DTOs ──────────────────────────────────────────────────────────────────

    public record PageReq(String type, boolean included, String title, String subtitle, String customText, String imageUrl) {}

    public record TemplateRequest(String logoUrl, String companyName, String accentColor,
                                  String bgColor, String fontFamily,
                                  boolean footerDate, boolean footerBrand,
                                  List<PageReq> pages) {}

    public record PageRes(String type, boolean included, boolean fixed, String title, String subtitle, String customText, String imageUrl) {}

    public record TemplateResponse(UUID showroomId, String logoUrl, String companyName,
                                   String accentColor, String bgColor, String fontFamily,
                                   boolean footerDate, boolean footerBrand,
                                   List<PageRes> pages, Instant updatedAt) {
        static TemplateResponse from(ReportTemplate t) {
            List<PageRes> pages = t.pages().stream()
                    .map(p -> new PageRes(p.type().name(), p.included(), p.isFixed(),
                            p.title(), p.subtitle(), p.customText(), p.imageUrl()))
                    .toList();
            return new TemplateResponse(t.showroomId(), t.logoUrl(), t.companyName(),
                    t.accentColor(), t.bgColor(), t.fontFamily(),
                    t.footerDate(), t.footerBrand(),
                    pages, t.updatedAt());
        }
    }
}
