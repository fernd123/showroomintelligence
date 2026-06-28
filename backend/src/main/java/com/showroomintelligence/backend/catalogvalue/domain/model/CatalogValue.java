package com.showroomintelligence.backend.catalogvalue.domain.model;

import java.util.UUID;

/** Valor de catálogo (acabado o formato) dado de alta en la plataforma. */
public record CatalogValue(UUID id, CatalogValueType type, String value) {
    public CatalogValue {
        if (type == null) throw new IllegalArgumentException("type obligatorio");
        if (value == null || value.isBlank()) throw new IllegalArgumentException("value obligatorio");
    }
}
