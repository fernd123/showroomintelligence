package com.showroomintelligence.backend.gamification.domain.model;

/** Tipo de objetivo de una misión: cómo se mide su cumplimiento (auto-evaluado). */
public enum MissionGoalType {
    VISIT_ZONES,        // recorrer N zonas distintas (pieza con pin de zona)
    DISCOVER_STYLES,    // descubrir N estilos distintos
    MARK_FAVORITES,     // marcar N favoritos (LOVE/LIKE/SAVE)
    COMPLETE_SURVEY,    // completar la encuesta de personalidad
    SCAN_PIECES,        // abrir N fichas (VIEW)
    LOVE_COLLECTIONS,   // dar N "me encanta" (LOVE)
    TAKE_PHOTOS,        // hacer N fotos (PHOTO)
    SHARE_REPORT,       // compartir la memoria
    DOWNLOAD_REPORT,    // descargar la memoria (PDF)
    FINISH_VISIT        // finalizar la visita
}
