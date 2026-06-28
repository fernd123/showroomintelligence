package com.showroomintelligence.backend.visit.infrastructure.in.web;

import com.showroomintelligence.backend.visit.domain.port.in.QueryLeadsUseCase;
import com.showroomintelligence.backend.visit.domain.port.in.QueryLeadsUseCase.LeadView;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * Adaptador de entrada (REST) para el backoffice: ranking de leads por sede.
 */
@RestController
@RequestMapping("/api/v1/leads")
@Tag(name = "Leads")
public class LeadController {

    private final QueryLeadsUseCase useCase;

    public LeadController(QueryLeadsUseCase useCase) {
        this.useCase = useCase;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','SALES')")
    @Operation(summary = "Lista los leads de una sede, ordenados por Lead Score")
    public List<LeadView> byShowroom(
            @RequestParam(name = "showroomId") UUID showroomId,
            @RequestParam(name = "onlyHot", defaultValue = "false") boolean onlyHot) {
        return useCase.leadsByShowroom(showroomId, onlyHot);
    }
}
