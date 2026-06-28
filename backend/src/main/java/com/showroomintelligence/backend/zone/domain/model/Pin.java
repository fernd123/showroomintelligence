package com.showroomintelligence.backend.zone.domain.model;

import java.util.UUID;

/**
 * Pin colocado sobre el plano del showroom.
 *
 * @param floor nivel de planta al que pertenece el pin (0 por defecto)
 * @param x coordenada relativa 0..100 (porcentaje del ancho del plano)
 * @param y coordenada relativa 0..100 (porcentaje del alto del plano)
 * @param collectionId opcional: colección asociada cuando el pin es una pieza
 */
public record Pin(
        UUID id,
        String label,
        PinType type,
        int floor,
        double x,
        double y,
        UUID collectionId
) {
    public Pin {
        if (type == null) {
            throw new IllegalArgumentException("type obligatorio");
        }
        if (x < 0 || x > 100 || y < 0 || y > 100) {
            throw new IllegalArgumentException("coordenadas fuera de rango (0..100)");
        }
    }
}
