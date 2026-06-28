package com.showroomintelligence.backend.expense.domain.port.in;

import com.showroomintelligence.backend.expense.domain.model.ExpenseCategory;
import com.showroomintelligence.backend.expense.domain.model.VisitExpense;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Puerto de entrada del CRM de visitas (módulo premium). Todas las operaciones
 * exigen que el módulo VISIT_CRM esté activo; si no, se rechazan con 403.
 */
public interface VisitExpenseUseCase {

    VisitExpense add(UUID visitId, ExpenseCommand command);

    List<VisitExpense> listByVisit(UUID visitId);

    void delete(UUID visitId, UUID expenseId);

    /** Total de gasto de una visita y desglose por categoría. */
    ExpenseSummary summaryByVisit(UUID visitId);

    /** Total de gasto agregado de una sede (alimenta la analítica ampliada). */
    ExpenseSummary summaryByShowroom(UUID showroomId);

    /** Analítica de gasto ampliada de una sede (solo con el módulo activo). */
    ExpenseAnalytics analyticsByShowroom(UUID showroomId);

    record ExpenseCommand(
            ExpenseCategory category, BigDecimal cost, String responsible, Integer people,
            LocalDate date, String time, String notes,
            String pickup, String destination, String serviceType,
            Integer rooms, String roomType, LocalDate checkIn, LocalDate checkOut, String location,
            String placeName, String mealType, Integer bags, String description) {}

    record ExpenseSummary(BigDecimal total, Map<ExpenseCategory, BigDecimal> byCategory) {}

    /**
     * @param totalSpend gasto total de la sede
     * @param byCategory desglose por categoría
     * @param visitsWithExpenses nº de visitas que tienen algún gasto
     * @param avgSpendPerVisit gasto medio por visita con gasto
     * @param costPerHotLead gasto total / nº de leads calientes (coste de captación)
     */
    record ExpenseAnalytics(
            BigDecimal totalSpend,
            Map<ExpenseCategory, BigDecimal> byCategory,
            long visitsWithExpenses,
            BigDecimal avgSpendPerVisit,
            BigDecimal costPerHotLead) {}
}
