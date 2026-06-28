package com.showroomintelligence.backend.company.application;

import com.showroomintelligence.backend.company.domain.model.Company;
import com.showroomintelligence.backend.company.domain.model.Plan;
import com.showroomintelligence.backend.company.domain.port.in.ManageCompanyUseCase.ProfileCommand;
import com.showroomintelligence.backend.company.domain.port.out.CompanyRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * Pruebas del caso de uso de empresa: registro por defecto y actualizaciones.
 */
@ExtendWith(MockitoExtension.class)
class CompanyServiceTest {

    @Mock CompanyRepository companies;
    @InjectMocks CompanyService service;

    @Test
    @DisplayName("get devuelve empresa por defecto (plan Business) si no existe")
    void defaultWhenMissing() {
        when(companies.find()).thenReturn(Optional.empty());
        Company c = service.get();
        assertThat(c.plan()).isEqualTo(Plan.BUSINESS);
        assertThat(c.plan().monthlyPriceEur()).isEqualTo(490);
        assertThat(c.licenseActive()).isTrue();
    }

    @Test
    @DisplayName("updateProfile conserva el plan y cambia los datos")
    void updateProfileKeepsPlan() {
        when(companies.find()).thenReturn(Optional.of(new Company(
                Company.SINGLETON_ID, "Vieja", "B1", "Cerámica", "a@a.com",
                Plan.BUSINESS, true, LocalDate.of(2026, 7, 1))));
        when(companies.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Company updated = service.updateProfile(new ProfileCommand("Marvella S.L.", "B48217650", null, null));

        assertThat(updated.legalName()).isEqualTo("Marvella S.L.");
        assertThat(updated.taxId()).isEqualTo("B48217650");
        assertThat(updated.sector()).isEqualTo("Cerámica");      // conservado
        assertThat(updated.plan()).isEqualTo(Plan.BUSINESS);     // conservado
    }

    @Test
    @DisplayName("updatePlan cambia plan, licencia y renovación")
    void updatePlan() {
        when(companies.find()).thenReturn(Optional.of(new Company(
                Company.SINGLETON_ID, "Marvella", null, null, null,
                Plan.BUSINESS, true, null)));
        when(companies.save(any())).thenAnswer(inv -> inv.getArgument(0));

        LocalDate renewal = LocalDate.of(2027, 1, 1);
        Company updated = service.updatePlan(Plan.ENTERPRISE, true, renewal);

        assertThat(updated.plan()).isEqualTo(Plan.ENTERPRISE);
        assertThat(updated.renewalDate()).isEqualTo(renewal);
    }
}
