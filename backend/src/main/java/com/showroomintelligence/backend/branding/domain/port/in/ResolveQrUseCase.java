package com.showroomintelligence.backend.branding.domain.port.in;

import java.util.UUID;

/**
 * Puerto de entrada: resuelve el contenido de un QR escaneado a su destino
 * (sede y, opcionalmente, colección), validando que existan.
 */
public interface ResolveQrUseCase {

    Resolved resolve(String scannedContent);

    /** @param collectionId null si el QR es solo de entrada de sede. */
    record Resolved(UUID showroomId, String showroomName, UUID collectionId, String collectionName) {}
}
