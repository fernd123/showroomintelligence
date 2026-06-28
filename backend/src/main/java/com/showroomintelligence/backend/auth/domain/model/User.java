package com.showroomintelligence.backend.auth.domain.model;

import java.util.UUID;

/**
 * Usuario del backoffice (modelo de dominio puro, sin anotaciones de infraestructura).
 *
 * @param passwordHash hash BCrypt; el dominio nunca maneja la contraseña en claro.
 */
public record User(
        UUID id,
        String email,
        String passwordHash,
        String fullName,
        Role role,
        UUID assignedShowroomId,   // sede asignada; null = acceso global (ADMIN/MANAGER)
        boolean active
) {
    public User {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("email obligatorio");
        }
        if (role == null) {
            throw new IllegalArgumentException("role obligatorio");
        }
    }

    public User deactivate() {
        return new User(id, email, passwordHash, fullName, role, assignedShowroomId, false);
    }
}
