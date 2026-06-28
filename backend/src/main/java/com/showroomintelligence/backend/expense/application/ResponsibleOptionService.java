package com.showroomintelligence.backend.expense.application;

import com.showroomintelligence.backend.expense.domain.model.ResponsibleOption;
import com.showroomintelligence.backend.expense.domain.port.in.ManageResponsibleOptionsUseCase;
import com.showroomintelligence.backend.expense.domain.port.out.ResponsibleOptionRepository;
import com.showroomintelligence.backend.module.domain.model.PremiumModule;
import com.showroomintelligence.backend.module.domain.port.in.ModuleAccess;
import com.showroomintelligence.backend.shared.domain.NotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

/**
 * Caso de uso de las opciones "A cargo de" (módulo CRM de visitas). Gated por
 * VISIT_CRM: si el módulo está inactivo, las operaciones se rechazan con 403.
 */
@Service
public class ResponsibleOptionService implements ManageResponsibleOptionsUseCase {

    private final ResponsibleOptionRepository options;
    private final ModuleAccess modules;

    public ResponsibleOptionService(ResponsibleOptionRepository options, ModuleAccess modules) {
        this.options = options;
        this.modules = modules;
    }

    @Override
    public List<ResponsibleOption> list(boolean includeInactive) {
        modules.requireActive(PremiumModule.VISIT_CRM);
        return options.findAll(includeInactive);
    }

    @Override
    public ResponsibleOption create(String name) {
        modules.requireActive(PremiumModule.VISIT_CRM);
        return options.save(new ResponsibleOption(UUID.randomUUID(), name.trim(), true));
    }

    @Override
    public void deactivate(UUID id) {
        modules.requireActive(PremiumModule.VISIT_CRM);
        ResponsibleOption current = options.findById(id)
                .orElseThrow(() -> new NotFoundException("Opción no encontrada: " + id));
        options.save(current.deactivate());
    }
}
