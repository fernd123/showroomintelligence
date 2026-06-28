package com.showroomintelligence.backend.report.application;

import com.showroomintelligence.backend.report.domain.model.ReportTemplate;
import com.showroomintelligence.backend.report.domain.port.in.ManageReportTemplateUseCase;
import com.showroomintelligence.backend.report.domain.port.out.ReportTemplateRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
public class ReportTemplateService implements ManageReportTemplateUseCase {

    private final ReportTemplateRepository repo;

    public ReportTemplateService(ReportTemplateRepository repo) {
        this.repo = repo;
    }

    @Override
    public ReportTemplate get(UUID showroomId) {
        return repo.findByShowroomId(showroomId)
                .orElseGet(() -> defaultTemplate(showroomId));
    }

    @Override
    public ReportTemplate save(UUID showroomId, SaveTemplateCommand cmd) {
        ReportTemplate existing = repo.findByShowroomId(showroomId).orElse(null);
        UUID id = existing != null ? existing.id() : UUID.randomUUID();
        ReportTemplate tmpl = new ReportTemplate(
                id, showroomId,
                cmd.logoUrl(), cmd.companyName(),
                cmd.accentColor() != null ? cmd.accentColor() : "#3B6CFF",
                cmd.bgColor()     != null ? cmd.bgColor()     : ReportTemplate.DEFAULT_BG,
                cmd.fontFamily()  != null ? cmd.fontFamily()  : ReportTemplate.DEFAULT_FONT,
                cmd.footerDate(),
                cmd.footerBrand(),
                cmd.pages() != null && !cmd.pages().isEmpty() ? cmd.pages() : ReportTemplate.defaultPages(),
                Instant.now()
        );
        return repo.save(tmpl);
    }

    private ReportTemplate defaultTemplate(UUID showroomId) {
        return new ReportTemplate(UUID.randomUUID(), showroomId, null, null,
                "#3B6CFF", ReportTemplate.DEFAULT_BG, ReportTemplate.DEFAULT_FONT,
                true, true, ReportTemplate.defaultPages(), Instant.now());
    }
}
