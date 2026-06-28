package com.showroomintelligence.backend.module.application;

import com.showroomintelligence.backend.module.domain.ModuleDisabledException;
import com.showroomintelligence.backend.module.domain.model.PremiumModule;
import com.showroomintelligence.backend.module.domain.port.in.ManageModulesUseCase;
import com.showroomintelligence.backend.module.domain.port.in.ModuleAccess;
import com.showroomintelligence.backend.module.domain.port.out.ModuleStateRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

/**
 * Servicio de módulos premium. Implementa tanto la gestión (backoffice) como el
 * acceso ({@link ModuleAccess}) que consultan otros contextos para activar o
 * esconder funciones según el módulo esté activo.
 */
@Service
public class ModuleService implements ManageModulesUseCase, ModuleAccess {

    private final ModuleStateRepository repo;

    public ModuleService(ModuleStateRepository repo) {
        this.repo = repo;
    }

    @Override
    public List<ModuleStatus> list() {
        Set<PremiumModule> active = repo.findActive();
        return java.util.Arrays.stream(PremiumModule.values())
                .map(m -> new ModuleStatus(m, m.label(), m.description(), active.contains(m)))
                .toList();
    }

    @Override
    public ModuleStatus setActive(PremiumModule module, boolean active) {
        repo.setActive(module, active);
        return new ModuleStatus(module, module.label(), module.description(), active);
    }

    @Override
    public boolean isActive(PremiumModule module) {
        return repo.findActive().contains(module);
    }

    @Override
    public void requireActive(PremiumModule module) {
        if (!isActive(module)) {
            throw new ModuleDisabledException(module.label());
        }
    }
}
