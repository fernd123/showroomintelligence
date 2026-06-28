package com.showroomintelligence.backend.company.domain.port.in;

import com.showroomintelligence.backend.company.domain.model.Company;
import com.showroomintelligence.backend.company.domain.model.Plan;

import java.time.LocalDate;

/**
 * Puerto de entrada: consulta y edición de los datos de la empresa y su plan.
 */
public interface ManageCompanyUseCase {

    Company get();

    Company updateProfile(ProfileCommand command);

    Company updatePlan(Plan plan, boolean licenseActive, LocalDate renewalDate);

    record ProfileCommand(String legalName, String taxId, String sector, String contactEmail) {}
}
