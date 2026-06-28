package com.showroomintelligence.backend.company.application;

import com.showroomintelligence.backend.company.domain.model.Company;
import com.showroomintelligence.backend.company.domain.model.Plan;
import com.showroomintelligence.backend.company.domain.port.in.ManageCompanyUseCase;
import com.showroomintelligence.backend.company.domain.port.out.CompanyRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

/**
 * Caso de uso de gestión de la empresa (registro único). Si aún no existe,
 * devuelve un registro por defecto con plan Business.
 */
@Service
public class CompanyService implements ManageCompanyUseCase {

    private final CompanyRepository companies;

    public CompanyService(CompanyRepository companies) {
        this.companies = companies;
    }

    @Override
    public Company get() {
        return companies.find().orElseGet(this::defaultCompany);
    }

    @Override
    public Company updateProfile(ProfileCommand cmd) {
        Company c = get();
        Company updated = new Company(Company.SINGLETON_ID,
                cmd.legalName() != null ? cmd.legalName() : c.legalName(),
                cmd.taxId() != null ? cmd.taxId() : c.taxId(),
                cmd.sector() != null ? cmd.sector() : c.sector(),
                cmd.contactEmail() != null ? cmd.contactEmail() : c.contactEmail(),
                c.plan(), c.licenseActive(), c.renewalDate());
        return companies.save(updated);
    }

    @Override
    public Company updatePlan(Plan plan, boolean licenseActive, LocalDate renewalDate) {
        Company c = get();
        Company updated = new Company(Company.SINGLETON_ID, c.legalName(), c.taxId(), c.sector(),
                c.contactEmail(), plan, licenseActive, renewalDate);
        return companies.save(updated);
    }

    private Company defaultCompany() {
        return new Company(Company.SINGLETON_ID, "Mi Empresa", null, null, null,
                Plan.BUSINESS, true, LocalDate.now().plusMonths(1));
    }
}
