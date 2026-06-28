package com.showroomintelligence.backend.expense.application;

import com.showroomintelligence.backend.expense.domain.model.ExpenseCategory;
import com.showroomintelligence.backend.expense.domain.model.VisitExpense;
import com.showroomintelligence.backend.expense.domain.port.in.VisitExpenseUseCase;
import com.showroomintelligence.backend.expense.domain.port.out.VisitExpenseRepository;
import com.showroomintelligence.backend.module.domain.model.PremiumModule;
import com.showroomintelligence.backend.module.domain.port.in.ModuleAccess;
import com.showroomintelligence.backend.shared.domain.NotFoundException;
import com.showroomintelligence.backend.visit.domain.model.Visit;
import com.showroomintelligence.backend.visit.domain.port.out.VisitRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Caso de uso del CRM de visitas (módulo premium). CADA operación comprueba que
 * el módulo VISIT_CRM esté activo: si se desactiva, el API deja de aceptar y
 * servir gastos (y el frontend, en consecuencia, oculta la sección).
 */
@Service
public class VisitExpenseService implements VisitExpenseUseCase {

    private final VisitExpenseRepository expenses;
    private final VisitRepository visits;
    private final ModuleAccess modules;

    public VisitExpenseService(VisitExpenseRepository expenses, VisitRepository visits, ModuleAccess modules) {
        this.expenses = expenses;
        this.visits = visits;
        this.modules = modules;
    }

    @Override
    public VisitExpense add(UUID visitId, ExpenseCommand cmd) {
        modules.requireActive(PremiumModule.VISIT_CRM);
        if (visits.findById(visitId).isEmpty()) {
            throw new NotFoundException("Visita no encontrada: " + visitId);
        }
        VisitExpense expense = new VisitExpense(UUID.randomUUID(), visitId, cmd.category(), cmd.cost(),
                cmd.responsible(), cmd.people(), cmd.date(), cmd.time(), cmd.notes(),
                cmd.pickup(), cmd.destination(), cmd.serviceType(),
                cmd.rooms(), cmd.roomType(), cmd.checkIn(), cmd.checkOut(), cmd.location(),
                cmd.placeName(), cmd.mealType(), cmd.bags(), cmd.description());
        return expenses.save(expense);
    }

    @Override
    public List<VisitExpense> listByVisit(UUID visitId) {
        modules.requireActive(PremiumModule.VISIT_CRM);
        return expenses.findByVisit(visitId);
    }

    @Override
    public void delete(UUID visitId, UUID expenseId) {
        modules.requireActive(PremiumModule.VISIT_CRM);
        VisitExpense expense = expenses.findById(expenseId)
                .orElseThrow(() -> new NotFoundException("Gasto no encontrado: " + expenseId));
        expenses.deleteById(expense.id());
    }

    @Override
    public ExpenseSummary summaryByVisit(UUID visitId) {
        modules.requireActive(PremiumModule.VISIT_CRM);
        return summarize(expenses.findByVisit(visitId));
    }

    @Override
    public ExpenseSummary summaryByShowroom(UUID showroomId) {
        modules.requireActive(PremiumModule.VISIT_CRM);
        List<UUID> visitIds = visits.findByShowroom(showroomId).stream().map(Visit::id).toList();
        return summarize(expenses.findByVisitIds(visitIds));
    }

    @Override
    public ExpenseAnalytics analyticsByShowroom(UUID showroomId) {
        modules.requireActive(PremiumModule.VISIT_CRM);
        List<Visit> showroomVisits = visits.findByShowroom(showroomId);
        List<UUID> visitIds = showroomVisits.stream().map(Visit::id).toList();
        List<VisitExpense> all = expenses.findByVisitIds(visitIds);

        ExpenseSummary summary = summarize(all);
        long visitsWithExpenses = all.stream().map(VisitExpense::visitId).distinct().count();
        BigDecimal avgPerVisit = visitsWithExpenses == 0 ? BigDecimal.ZERO
                : summary.total().divide(BigDecimal.valueOf(visitsWithExpenses), 2, java.math.RoundingMode.HALF_UP);
        long hotLeads = showroomVisits.stream().filter(Visit::isHotLead).count();
        BigDecimal costPerHotLead = hotLeads == 0 ? BigDecimal.ZERO
                : summary.total().divide(BigDecimal.valueOf(hotLeads), 2, java.math.RoundingMode.HALF_UP);

        return new ExpenseAnalytics(summary.total(), summary.byCategory(),
                visitsWithExpenses, avgPerVisit, costPerHotLead);
    }

    private ExpenseSummary summarize(List<VisitExpense> list) {
        Map<ExpenseCategory, BigDecimal> byCategory = new LinkedHashMap<>();
        BigDecimal total = BigDecimal.ZERO;
        for (VisitExpense e : list) {
            byCategory.merge(e.category(), e.cost(), BigDecimal::add);
            total = total.add(e.cost());
        }
        return new ExpenseSummary(total, byCategory);
    }
}
