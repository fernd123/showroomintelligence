package com.showroomintelligence.backend.auth.domain;

import com.showroomintelligence.backend.shared.domain.DomainException;

/** Credenciales inválidas o usuario inactivo -> 401. */
public class InvalidCredentialsException extends DomainException {
    public InvalidCredentialsException() {
        super("Credenciales inválidas");
    }
}
