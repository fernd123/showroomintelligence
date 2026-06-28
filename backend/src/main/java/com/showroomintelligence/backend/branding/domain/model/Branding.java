package com.showroomintelligence.backend.branding.domain.model;

import java.util.UUID;

/**
 * Configuración de marca white-label de la instalación (registro único).
 * La app del visitante se tiñe con estos valores.
 *
 * @param primaryColor color corporativo en hex (p. ej. "#E5484D")
 * @param onPrimaryColor color del texto sobre el primario
 * @param logoUrl logo claro
 * @param backgroundUrl imagen de fondo opcional para la bienvenida
 * @param appName nombre visible de la app
 * @param locale idioma por defecto (p. ej. "es", "en")
 */
public record Branding(
        UUID id,
        String appName,
        String logoUrl,
        String backgroundUrl,
        String primaryColor,
        String onPrimaryColor,
        String backgroundColor,
        String textColor,
        String locale
) {
    public static final UUID SINGLETON_ID = UUID.fromString("00000000-0000-0000-0000-000000000002");

    public Branding {
        if (primaryColor != null && !primaryColor.matches("#[0-9a-fA-F]{6}")) {
            throw new IllegalArgumentException("primaryColor debe ser hex #RRGGBB");
        }
        if (backgroundColor != null && !backgroundColor.matches("#[0-9a-fA-F]{6}")) {
            throw new IllegalArgumentException("backgroundColor debe ser hex #RRGGBB");
        }
        if (textColor != null && !textColor.matches("#[0-9a-fA-F]{6}")) {
            throw new IllegalArgumentException("textColor debe ser hex #RRGGBB");
        }
        if (locale == null || locale.isBlank()) {
            locale = "es";
        }
    }
}
