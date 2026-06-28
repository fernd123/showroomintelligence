package com.showroomintelligence.backend.collection.domain.model;

/**
 * Fichero adjunto de una colección (catálogo PDF, ficha técnica, imagen de ambiente).
 *
 * @param url   URL del recurso (almacenamiento del cliente)
 * @param label nombre visible
 * @param type  tipo libre: "pdf", "image", "spec"...
 */
public record Attachment(String url, String label, String type) {
    public Attachment {
        if (url == null || url.isBlank()) {
            throw new IllegalArgumentException("url del adjunto obligatoria");
        }
    }
}
