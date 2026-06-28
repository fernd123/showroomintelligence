package com.showroomintelligence.backend.expense.infrastructure.in.web;

import com.showroomintelligence.backend.expense.domain.model.ExpenseCategory;
import com.showroomintelligence.backend.expense.domain.model.VisitExpense;
import com.showroomintelligence.backend.expense.domain.port.in.VisitExpenseUseCase;
import com.showroomintelligence.backend.expense.domain.port.in.VisitExpenseUseCase.ExpenseCommand;
import com.showroomintelligence.backend.expense.domain.port.in.VisitExpenseUseCase.ExpenseSummary;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Adaptador de entrada (REST) del CRM de visitas (módulo premium VISIT_CRM).
 * Si el módulo está desactivado, el servicio responde 403 en todas las rutas.
 */
@RestController
@RequestMapping("/api/v1/visits/{visitId}/expenses")
@Tag(name = "CRM de visitas · Gastos (premium)")
public class VisitExpenseController {

    private final VisitExpenseUseCase useCase;

    public VisitExpenseController(VisitExpenseUseCase useCase) {
        this.useCase = useCase;
    }

    @GetMapping
    @Operation(summary = "Lista los gastos de la visita")
    public List<ExpenseResponse> list(@PathVariable UUID visitId) {
        return useCase.listByVisit(visitId).stream().map(ExpenseResponse::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Añade un gasto a la visita")
    public ExpenseResponse add(@PathVariable UUID visitId, @RequestBody ExpenseRequest r) {
        return ExpenseResponse.from(useCase.add(visitId, new ExpenseCommand(
                r.category(), r.cost(), r.responsible(), r.people(), r.date(), r.time(), r.notes(),
                r.pickup(), r.destination(), r.serviceType(),
                r.rooms(), r.roomType(), r.checkIn(), r.checkOut(), r.location(),
                r.placeName(), r.mealType(), r.bags(), r.description())));
    }

    @DeleteMapping("/{expenseId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Elimina un gasto")
    public void delete(@PathVariable UUID visitId, @PathVariable UUID expenseId) {
        useCase.delete(visitId, expenseId);
    }

    @GetMapping("/summary")
    @Operation(summary = "Total de gasto de la visita y desglose por categoría")
    public SummaryResponse summary(@PathVariable UUID visitId) {
        return SummaryResponse.from(useCase.summaryByVisit(visitId));
    }

    // --- DTOs ---

    public record ExpenseRequest(
            ExpenseCategory category, BigDecimal cost, String responsible, Integer people,
            LocalDate date, String time, String notes,
            String pickup, String destination, String serviceType,
            Integer rooms, String roomType, LocalDate checkIn, LocalDate checkOut, String location,
            String placeName, String mealType, Integer bags, String description) {}

    public record ExpenseResponse(
            UUID id, UUID visitId, String category, BigDecimal cost, String responsible, Integer people,
            LocalDate date, String time, String notes,
            String pickup, String destination, String serviceType,
            Integer rooms, String roomType, LocalDate checkIn, LocalDate checkOut, String location,
            String placeName, String mealType, Integer bags, String description) {
        static ExpenseResponse from(VisitExpense e) {
            return new ExpenseResponse(e.id(), e.visitId(), e.category().name(), e.cost(), e.responsible(), e.people(),
                    e.date(), e.time(), e.notes(), e.pickup(), e.destination(), e.serviceType(),
                    e.rooms(), e.roomType(), e.checkIn(), e.checkOut(), e.location(),
                    e.placeName(), e.mealType(), e.bags(), e.description());
        }
    }

    public record SummaryResponse(BigDecimal total, Map<ExpenseCategory, BigDecimal> byCategory) {
        static SummaryResponse from(ExpenseSummary s) {
            return new SummaryResponse(s.total(), s.byCategory());
        }
    }
}
