package com.showroomintelligence.backend.showroom.domain.model;

import java.util.UUID;

/**
 * Sede física del cliente (modelo de dominio puro).
 *
 * @param code código corto y único de la sede; se usa para el QR de entrada (p. ej. "MADRID").
 */
public record Showroom(
        UUID id,
        String name,
        String code,
        String address,
        String city,
        String responsible,
        boolean active
) {
    public Showroom {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("name obligatorio");
        }
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("code obligatorio");
        }
    }

    /** Devuelve una copia desactivada (borrado lógico). */
    public Showroom deactivate() {
        return new Showroom(id, name, code, address, city, responsible, false);
    }
}
