package com.showroomintelligence.backend.recommendation.domain.port.in;

import java.util.List;
import java.util.UUID;

/**
 * Puerto de entrada: recomienda al visitante qué ver a continuación según su
 * perfil en tiempo real (vector de la encuesta + interacciones acumuladas).
 *
 * <p>Es el núcleo del valor: no deja al visitante suelto, lo lleva de una pieza
 * a la siguiente más afín a su gusto.
 */
public interface RecommendationUseCase {

    /** Top colecciones recomendadas para la visita, dentro de su sede. */
    List<Recommendation> forVisit(UUID visitId, int limit);

    /**
     * @param matchPct afinidad 0..100 con el perfil actual del visitante
     * @param reason   eje de estilo dominante por el que se recomienda
     */
    record Recommendation(UUID collectionId, String name, int matchPct, String reason) {}
}
