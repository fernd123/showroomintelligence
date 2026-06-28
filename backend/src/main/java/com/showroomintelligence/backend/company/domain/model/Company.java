package com.showroomintelligence.backend.company.domain.model;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Datos de la empresa cliente (instalación single-tenant). Hay un único registro
 * de empresa por instalación; su id es fijo ({@link #SINGLETON_ID}).
 */
public record Company(
        UUID id,
        String legalName,
        String taxId,        // CIF/NIF
        String sector,
        String contactEmail,
        Plan plan,
        boolean licenseActive,
        LocalDate renewalDate
) {
    /** Id fijo del único registro de empresa (single-tenant). */
    public static final UUID SINGLETON_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");

    public Company {
        if (legalName == null || legalName.isBlank()) {
            throw new IllegalArgumentException("legalName obligatorio");
        }
        if (plan == null) {
            plan = Plan.BUSINESS;
        }
    }
}
