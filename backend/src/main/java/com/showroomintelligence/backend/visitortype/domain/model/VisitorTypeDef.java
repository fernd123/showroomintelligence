package com.showroomintelligence.backend.visitortype.domain.model;

import java.util.UUID;

/**
 * Tipo de visitante configurable por el showroom (arquitecto, interiorista, particular…).
 *
 * <p>A diferencia del enum técnico {@code VisitorType}, esto es contenido editable:
 * icono, nombre, descripción y un sesgo de recomendación (eje de estilo que se
 * potencia para ese perfil).
 *
 * @param styleBias eje de estilo que se prioriza (p. ej. "tecnico", "ambientes"); puede ser null
 * @param order     posición en el onboarding
 */
public record VisitorTypeDef(
        UUID id,
        String name,
        String icon,
        String description,
        String styleBias,
        int order,
        boolean active
) {
    public VisitorTypeDef {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name obligatorio");
        }
    }

    public VisitorTypeDef deactivate() {
        return new VisitorTypeDef(id, name, icon, description, styleBias, order, false);
    }
}
