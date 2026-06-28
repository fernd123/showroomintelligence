package com.showroomintelligence.backend.visitor.domain.model;

import java.util.UUID;

/**
 * Cuenta ligera de visitante: permite "guardar la memoria" y recuperar
 * "mis visitas" entre sesiones. Se identifica por email.
 */
public record Visitor(UUID id, String email, String name) {
    public Visitor {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("email obligatorio");
        }
    }
}
