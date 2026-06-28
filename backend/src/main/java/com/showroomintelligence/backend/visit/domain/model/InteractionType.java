package com.showroomintelligence.backend.visit.domain.model;

/**
 * Tipo de interacción del visitante con una colección. El peso alimenta tanto el
 * Interest Score de la pieza como el vector de personalidad del visitante.
 */
public enum InteractionType {
    VIEW(5),        // abrió la ficha
    PHOTO(20),      // hizo foto
    SAVE(25),       // guardó
    LIKE(40),       // me gusta
    LOVE(50),       // me encanta
    SHARE(40);      // compartió

    private final int weight;

    InteractionType(int weight) {
        this.weight = weight;
    }

    public int weight() {
        return weight;
    }
}
