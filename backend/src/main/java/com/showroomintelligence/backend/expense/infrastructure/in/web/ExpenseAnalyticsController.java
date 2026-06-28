package com.showroomintelligence.backend.expense.infrastructure.in.web;

import com.showroomintelligence.backend.expense.domain.port.in.VisitExpenseUseCase;
import com.showroomintelligence.backend.expense.domain.port.in.VisitExpenseUseCase.ExpenseSummary;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

import com.showroomintelligence.backend.expense.domain.model.ExpenseCategory;

/**
 * Analítica de gasto a nivel de sede (módulo premium VISIT_CRM). Es la parte de
 * "la analítica crece cuando el módulo se activa": si está desactivado, responde 403.
 */
@RestController
@RequestMapping("/api/v1/analytics/expenses")
@Tag(name = "CRM de visitas · Analítica de gasto (premium)")
public class ExpenseAnalyticsController {

    private final VisitExpenseUseCase useCase;

    public ExpenseAnalyticsController(VisitExpenseUseCase useCase) {
        this.useCase = useCase;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','SALES')")
    @Operation(summary = "Gasto total y por categoría de una sede")
    public SummaryResponse byShowroom(@RequestParam(name = "showroomId") UUID showroomId) {
        ExpenseSummary s = useCase.summaryByShowroom(showroomId);
        return new SummaryResponse(s.total(), s.byCategory());
    }

    @GetMapping("/analytics")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER','SALES')")
    @Operation(summary = "Analítica de gasto ampliada: medio por visita y coste por lead caliente")
    public com.showroomintelligence.backend.expense.domain.port.in.VisitExpenseUseCase.ExpenseAnalytics analytics(
            @RequestParam(name = "showroomId") UUID showroomId) {
        return useCase.analyticsByShowroom(showroomId);
    }

    public record SummaryResponse(BigDecimal total, Map<ExpenseCategory, BigDecimal> byCategory) {}
}
