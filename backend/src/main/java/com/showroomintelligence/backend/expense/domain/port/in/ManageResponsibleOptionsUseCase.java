package com.showroomintelligence.backend.expense.domain.port.in;

import com.showroomintelligence.backend.expense.domain.model.ResponsibleOption;

import java.util.List;
import java.util.UUID;

/**
 * Puerto de entrada: gestión de las opciones de "A cargo de" del módulo CRM de
 * visitas. Requiere el módulo VISIT_CRM activo.
 */
public interface ManageResponsibleOptionsUseCase {

    List<ResponsibleOption> list(boolean includeInactive);

    ResponsibleOption create(String name);

    void deactivate(UUID id);
}
