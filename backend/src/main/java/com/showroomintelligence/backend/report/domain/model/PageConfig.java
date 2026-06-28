package com.showroomintelligence.backend.report.domain.model;

/** Configuración de una página del informe: título, texto, imagen y si está incluida. */
public record PageConfig(
        PageType type,
        boolean included,
        String title,
        String subtitle,
        String customText,
        String imageUrl
) {
    public boolean isFixed() {
        return type == PageType.COVER || type == PageType.CLOSING;
    }
}
