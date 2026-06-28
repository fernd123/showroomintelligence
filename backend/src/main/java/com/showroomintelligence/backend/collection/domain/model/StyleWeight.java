package com.showroomintelligence.backend.collection.domain.model;

/**
 * Peso de un estilo dentro de una colección. Alimenta el vector de personalidad:
 * cuando un visitante interactúa con la colección, estos pesos suman a sus ejes.
 *
 * @param style eje de estilo (p. ej. "minimalista", "natural", "industrial")
 * @param weight peso entero (típicamente 1..5)
 */
public record StyleWeight(String style, int weight) {
    public StyleWeight {
        if (style == null || style.isBlank()) {
            throw new IllegalArgumentException("style obligatorio");
        }
        if (weight < 0) {
            throw new IllegalArgumentException("weight no puede ser negativo");
        }
    }
}
