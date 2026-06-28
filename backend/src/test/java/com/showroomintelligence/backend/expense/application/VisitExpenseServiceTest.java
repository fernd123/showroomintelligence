package com.showroomintelligence.backend.expense.application;

import com.showroomintelligence.backend.expense.domain.model.ExpenseCategory;
import com.showroomintelligence.backend.expense.domain.port.in.VisitExpenseUseCase.ExpenseCommand;
import com.showroomintelligence.backend.expense.domain.port.out.VisitExpenseRepository;
import com.showroomintelligence.backend.module.domain.ModuleDisabledException;
import com.showroomintelligence.backend.module.domain.model.PremiumModule;
import com.showroomintelligence.backend.module.domain.port.in.ModuleAccess;
import com.showroomintelligence.backend.shared.domain.NotFoundException;
import com.showroomintelligence.backend.showroom.domain.model.Showroom;
import com.showroomintelligence.backend.visit.domain.model.Visit;
import com.showroomintelligence.backend.visit.domain.model.VisitorType;
import com.showroomintelligence.backend.visit.domain.port.out.VisitRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * Pruebas del módulo CRM de visitas: el gating por módulo es lo esencial.
 */
@ExtendWith(MockitoExtension.class)
class VisitExpenseServiceTest {

    @Mock VisitExpenseRepository expenses;
    @Mock VisitRepository visits;
    @Mock ModuleAccess modules;
    @InjectMocks VisitExpenseService service;

    private final UUID visitId = UUID.randomUUID();

    private ExpenseCommand cmd() {
        return new ExpenseCommand(ExpenseCategory.CATERING, new BigDecimal("120.00"), "Elena", 5,
                null, null, "Coffee break", null, null, null, null, null, null, null, "Madrid",
                null, "COMIDA", null, null);
    }

    @Test
    @DisplayName("si el módulo VISIT_CRM está activo, añade el gasto")
    void addWhenModuleActive() {
        org.mockito.Mockito.doNothing().when(modules).requireActive(PremiumModule.VISIT_CRM);
        when(visits.findById(visitId)).thenReturn(Optional.of(
                Visit.start(UUID.randomUUID(), "Marta", null, null, "Arquitecto", null, null, Map.of())));
        when(expenses.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var expense = service.add(visitId, cmd());

        assertThat(expense.category()).isEqualTo(ExpenseCategory.CATERING);
        assertThat(expense.cost()).isEqualByComparingTo("120.00");
    }

    @Test
    @DisplayName("si el módulo está desactivado, rechaza con ModuleDisabledException (403)")
    void rejectedWhenModuleInactive() {
        org.mockito.Mockito.doThrow(new ModuleDisabledException("CRM de visitas"))
                .when(modules).requireActive(PremiumModule.VISIT_CRM);

        assertThatThrownBy(() -> service.add(visitId, cmd()))
                .isInstanceOf(ModuleDisabledException.class);
    }

    @Test
    @DisplayName("summaryByVisit suma costes y agrupa por categoría")
    void summary() {
        org.mockito.Mockito.doNothing().when(modules).requireActive(PremiumModule.VISIT_CRM);
        when(expenses.findByVisit(visitId)).thenReturn(java.util.List.of(
                new com.showroomintelligence.backend.expense.domain.model.VisitExpense(
                        UUID.randomUUID(), visitId, ExpenseCategory.HOTEL, new BigDecimal("200"), null, 2, null, null, null,
                        null, null, null, null, null, null, null, null, null, null, null, null),
                new com.showroomintelligence.backend.expense.domain.model.VisitExpense(
                        UUID.randomUUID(), visitId, ExpenseCategory.CATERING, new BigDecimal("120"), null, 5, null, null, null,
                        null, null, null, null, null, null, null, null, null, null, null, null)));

        var summary = service.summaryByVisit(visitId);

        assertThat(summary.total()).isEqualByComparingTo("320");
        assertThat(summary.byCategory()).containsEntry(ExpenseCategory.HOTEL, new BigDecimal("200"));
    }
}
