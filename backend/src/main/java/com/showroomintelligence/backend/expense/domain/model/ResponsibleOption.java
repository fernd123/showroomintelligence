package com.showroomintelligence.backend.expense.domain.model;

import java.util.UUID;

/**
 * Opción configurable de "A cargo de" para los gastos de la visita
 * (p. ej. Agente, Cliente, Comercial). La dan de alta los usuarios.
 */
public record ResponsibleOption(UUID id, String name, boolean active) {
    public ResponsibleOption {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name obligatorio");
        }
    }

    public ResponsibleOption deactivate() {
        return new ResponsibleOption(id, name, false);
    }
}
