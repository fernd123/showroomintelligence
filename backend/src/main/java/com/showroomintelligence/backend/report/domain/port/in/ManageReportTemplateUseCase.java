package com.showroomintelligence.backend.report.domain.port.in;

import com.showroomintelligence.backend.report.domain.model.PageConfig;
import com.showroomintelligence.backend.report.domain.model.ReportTemplate;

import java.util.List;
import java.util.UUID;

public interface ManageReportTemplateUseCase {

    ReportTemplate get(UUID showroomId);

    ReportTemplate save(UUID showroomId, SaveTemplateCommand cmd);

    record SaveTemplateCommand(
            String logoUrl,
            String companyName,
            String accentColor,
            String bgColor,
            String fontFamily,
            boolean footerDate,
            boolean footerBrand,
            List<PageConfig> pages
    ) {}
}
