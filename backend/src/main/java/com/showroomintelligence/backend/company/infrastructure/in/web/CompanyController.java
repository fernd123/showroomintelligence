package com.showroomintelligence.backend.company.infrastructure.in.web;

import com.showroomintelligence.backend.company.domain.model.Company;
import com.showroomintelligence.backend.company.domain.model.Plan;
import com.showroomintelligence.backend.company.domain.port.in.ManageCompanyUseCase;
import com.showroomintelligence.backend.company.domain.port.in.ManageCompanyUseCase.ProfileCommand;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

/**
 * Adaptador de entrada (REST) de la empresa y su plan.
 * Lectura: autenticado. Edición: solo ADMIN.
 */
@RestController
@RequestMapping("/api/v1/company")
@Tag(name = "Empresa y plan")
public class CompanyController {

    private final ManageCompanyUseCase useCase;

    public CompanyController(ManageCompanyUseCase useCase) {
        this.useCase = useCase;
    }

    @GetMapping
    @Operation(summary = "Datos de la empresa y su plan/licencia")
    public CompanyResponse get() {
        return CompanyResponse.from(useCase.get());
    }

    @PutMapping("/profile")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Actualiza los datos de la empresa")
    public CompanyResponse updateProfile(@RequestBody ProfileRequest req) {
        return CompanyResponse.from(useCase.updateProfile(
                new ProfileCommand(req.legalName(), req.taxId(), req.sector(), req.contactEmail())));
    }

    @PutMapping("/plan")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Actualiza el plan y la licencia")
    public CompanyResponse updatePlan(@RequestBody PlanRequest req) {
        return CompanyResponse.from(useCase.updatePlan(req.plan(), req.licenseActive(), req.renewalDate()));
    }

    // --- DTOs ---

    public record ProfileRequest(String legalName, String taxId, String sector, String contactEmail) {}
    public record PlanRequest(Plan plan, boolean licenseActive, LocalDate renewalDate) {}

    public record CompanyResponse(
            String legalName, String taxId, String sector, String contactEmail,
            String plan, String planLabel, int monthlyPriceEur, boolean licenseActive, LocalDate renewalDate) {

        static CompanyResponse from(Company c) {
            return new CompanyResponse(
                    c.legalName(), c.taxId(), c.sector(), c.contactEmail(),
                    c.plan().name(), c.plan().label(), c.plan().monthlyPriceEur(),
                    c.licenseActive(), c.renewalDate());
        }
    }
}
