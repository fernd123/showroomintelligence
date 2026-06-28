package com.showroomintelligence.backend.zone.domain.model;

/**
 * Planta de un showroom (para edificios de varias plantas). Cada planta tiene su
 * propio plano de fondo.
 *
 * @param level   nivel de la planta (0 = planta baja, 1, 2…); también -1 sótano
 * @param name    nombre visible (p. ej. "Planta baja", "Primera planta")
 * @param planUrl URL del plano de esa planta
 */
public record Floor(int level, String name, String planUrl) {
    public Floor {
        if (name == null || name.isBlank()) {
            name = "Planta " + level;
        }
    }
}
