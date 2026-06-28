package com.showroomintelligence.backend.shared.domain;

/**
 * Excepción base del dominio. Las específicas (no encontrado, credenciales, etc.)
 * heredan de aquí y el manejador web las traduce a códigos HTTP.
 */
public abstract class DomainException extends RuntimeException {
    protected DomainException(String message) {
        super(message);
    }
}
