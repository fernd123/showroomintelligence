package com.showroomintelligence.backend.module.domain.port.in;

import com.showroomintelligence.backend.module.domain.model.PremiumModule;

import java.util.List;

/**
 * Puerto de entrada (backoffice): gestionar el estado de los módulos premium.
 */
public interface ManageModulesUseCase {

    List<ModuleStatus> list();

    ModuleStatus setActive(PremiumModule module, boolean active);

    record ModuleStatus(PremiumModule module, String label, String description, boolean active) {}
}
