package com.showroomintelligence.backend.visitortype.domain.port.in;

import com.showroomintelligence.backend.visitortype.domain.model.VisitorTypeDef;

import java.util.List;
import java.util.UUID;

/**
 * Puerto de entrada: gestión de los tipos de visitante configurables.
 */
public interface ManageVisitorTypeUseCase {

    List<VisitorTypeDef> list(boolean includeInactive);

    VisitorTypeDef create(VisitorTypeCommand command);

    VisitorTypeDef update(UUID id, VisitorTypeCommand command);

    void deactivate(UUID id);

    record VisitorTypeCommand(String name, String icon, String description, String styleBias, int order) {}
}
