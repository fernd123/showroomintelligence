package com.showroomintelligence.backend.branding.domain.port.in;

import java.util.UUID;

/**
 * Puerto de entrada: generación de códigos QR (entrada de showroom y piezas).
 *
 * <p>El backend genera el <b>contenido</b> del QR (un deep-link/identificador) y
 * un PNG renderizable; la app de escaneo lo resuelve vía el endpoint de resolución.
 */
public interface GenerateQrUseCase {

    /** QR de entrada de un showroom: codifica su id para iniciar/asociar visita. */
    QrResult forShowroom(UUID showroomId);

    /** QR de una colección/pieza: codifica showroom + colección. */
    QrResult forCollection(UUID showroomId, UUID collectionId);

    /**
     * @param content texto codificado en el QR (deep link)
     * @param pngBase64 imagen PNG del QR en base64 (data-URI sin prefijo)
     */
    record QrResult(String content, String pngBase64) {}
}
