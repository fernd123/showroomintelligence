package com.showroomintelligence.backend.module.domain;

import com.showroomintelligence.backend.shared.domain.DomainException;

/** Se intenta usar una función de un módulo premium que no está activo -> 403. */
public class ModuleDisabledException extends DomainException {
    public ModuleDisabledException(String moduleLabel) {
        super("El módulo '" + moduleLabel + "' no está activo en esta instalación");
    }
}
