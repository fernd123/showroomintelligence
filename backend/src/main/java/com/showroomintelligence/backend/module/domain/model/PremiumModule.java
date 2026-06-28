package com.showroomintelligence.backend.module.domain.model;

/**
 * Módulos premium de la plataforma. Cada uno se puede activar/desactivar por
 * instalación; al desactivarse, sus funciones y datos asociados dejan de estar
 * disponibles en el API (y, por tanto, desaparecen del frontend).
 */
public enum PremiumModule {
    RECOMMENDER_AI("Recomendador IA en VIVO", "Sugerencias dinámicas pieza a pieza durante la visita"),
    VISIT_CRM("CRM de Visitas", "Historial completo de visitas, gastos y seguimiento de clientes"),
    ZONES("Zonas y Mapas", "Plano interactivo del showroom con zonas navegables"),
    SURVEY("Encuesta de personalidad", "Quiz de estilo para personalizar la experiencia del visitante"),
    OBJECTIVES("Objetivos y gamificación", "Misiones, XP, niveles y confeti para motivar al visitante"),
    MULTIPLE_SITES("Múltiples sedes", "Gestiona más de una sede desde un mismo backoffice"),
    API_ACCESS("API de integración", "Activa el acceso a la API REST para conectar herramientas externas"),
    REPORT("Informe de visita", "Genera y envía informes PDF personalizados al finalizar cada visita");

    private final String label;
    private final String description;

    PremiumModule(String label, String description) {
        this.label = label;
        this.description = description;
    }

    public String label() { return label; }
    public String description() { return description; }
}
