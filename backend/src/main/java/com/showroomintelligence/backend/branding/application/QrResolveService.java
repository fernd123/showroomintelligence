package com.showroomintelligence.backend.branding.application;

import com.showroomintelligence.backend.branding.domain.port.in.ResolveQrUseCase;
import com.showroomintelligence.backend.collection.domain.model.Collection;
import com.showroomintelligence.backend.collection.domain.port.out.CollectionRepository;
import com.showroomintelligence.backend.shared.domain.NotFoundException;
import com.showroomintelligence.backend.showroom.domain.model.Showroom;
import com.showroomintelligence.backend.showroom.domain.port.out.ShowroomRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Resuelve el deep-link de un QR. Acepta tanto la URL completa
 * (".../s/{showroom}[/c/{collection}]") como el path suelto.
 */
@Service
public class QrResolveService implements ResolveQrUseCase {

    private static final Pattern PATTERN = Pattern.compile(
            "/s/([0-9a-fA-F-]{36})(?:/c/([0-9a-fA-F-]{36}))?");

    private final ShowroomRepository showrooms;
    private final CollectionRepository collections;

    public QrResolveService(ShowroomRepository showrooms, CollectionRepository collections) {
        this.showrooms = showrooms;
        this.collections = collections;
    }

    @Override
    public Resolved resolve(String scannedContent) {
        if (scannedContent == null) {
            throw new IllegalArgumentException("Contenido de QR vacío");
        }
        Matcher m = PATTERN.matcher(scannedContent.trim());
        if (!m.find()) {
            throw new IllegalArgumentException("QR no reconocido");
        }
        UUID showroomId = UUID.fromString(m.group(1));
        Showroom showroom = showrooms.findById(showroomId)
                .orElseThrow(() -> new NotFoundException("Showroom no encontrado: " + showroomId));

        UUID collectionId = m.group(2) != null ? UUID.fromString(m.group(2)) : null;
        String collectionName = null;
        if (collectionId != null) {
            Collection collection = collections.findById(collectionId)
                    .orElseThrow(() -> new NotFoundException("Colección no encontrada: " + collectionId));
            collectionName = collection.name();
        }
        return new Resolved(showroom.id(), showroom.name(), collectionId, collectionName);
    }
}
