package com.showroomintelligence.backend.module.domain.port.in;

import com.showroomintelligence.backend.module.domain.model.PremiumModule;

/**
 * Puerto de acceso a módulos: lo consultan otros contextos para decidir si una
 * función premium está disponible. Es la pieza central del "concepto de módulo".
 */
public interface ModuleAccess {

    boolean isActive(PremiumModule module);

    /** Lanza {@link com.showroomintelligence.backend.module.domain.ModuleDisabledException} si no está activo. */
    void requireActive(PremiumModule module);
}
