package com.showroomintelligence.backend.auth.domain.port.in;

import com.showroomintelligence.backend.auth.domain.model.Role;

/**
 * Puerto de entrada: autenticar a un usuario y emitir un token.
 */
public interface AuthenticateUseCase {

    AuthResult login(String email, String rawPassword);

    /** Resultado de un login correcto. */
    record AuthResult(
            String token,
            String tokenType,   // "Bearer"
            long expiresInSeconds,
            String email,
            String fullName,
            Role role
    ) {}
}
