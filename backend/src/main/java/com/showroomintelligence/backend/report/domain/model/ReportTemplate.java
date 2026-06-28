package com.showroomintelligence.backend.report.domain.model;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Plantilla de informe PDF: marca, colores y configuración de páginas por showroom. */
public record ReportTemplate(
        UUID id,
        UUID showroomId,
        String logoUrl,
        String companyName,
        String accentColor,
        String bgColor,
        String fontFamily,
        boolean footerDate,
        boolean footerBrand,
        List<PageConfig> pages,
        Instant updatedAt
) {
    public static final String DEFAULT_BG   = "#F5EFE6";
    public static final String DEFAULT_FONT = "Lato, Helvetica, Arial, sans-serif";

    /** Páginas por defecto cuando no hay plantilla guardada. */
    public static List<PageConfig> defaultPages() {
        return List.of(
                new PageConfig(PageType.COVER,             true,  "Tu memoria de diseño",       null,                             null, null),
                new PageConfig(PageType.HEATMAP,           true,  "Mapa del showroom",           "Tu recorrido por el espacio",    null, null),
                new PageConfig(PageType.PERSONALITY,       true,  "Tu perfil de estilo",         "Comparativa con otros visitantes", null, null),
                new PageConfig(PageType.FAVORITES,         true,  "Colecciones que te han gustado", null,                          null, null),
                new PageConfig(PageType.COLLECTION_DETAIL, true,  "Ficha técnica",               "Referencias y detalles",         null, null),
                new PageConfig(PageType.WORKSPACE,         true,  "Tu espacio",                  "Describe tu proyecto",           null, null),
                new PageConfig(PageType.NEWS,              true,  "Novedades del showroom",      "Próximas incorporaciones",        null, null),
                new PageConfig(PageType.CLOSING,           true,  "Gracias por tu visita",       null,                             null, null)
        );
    }
}
