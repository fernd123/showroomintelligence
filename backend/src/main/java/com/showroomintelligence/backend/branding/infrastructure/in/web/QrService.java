package com.showroomintelligence.backend.branding.infrastructure.in.web;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.showroomintelligence.backend.branding.domain.port.in.GenerateQrUseCase;
import com.showroomintelligence.backend.branding.infrastructure.QrProperties;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.util.Base64;
import java.util.UUID;

/**
 * Implementación del caso de uso de QR con ZXing. Codifica un deep-link que la
 * app resuelve al escanear (ver endpoint de resolución de QR).
 */
@Service
public class QrService implements GenerateQrUseCase {

    private static final int SIZE = 512;
    private final QrProperties props;

    public QrService(QrProperties props) {
        this.props = props;
    }

    @Override
    public QrResult forShowroom(UUID showroomId) {
        String content = props.baseUrl() + "/s/" + showroomId;
        return new QrResult(content, png(content));
    }

    @Override
    public QrResult forCollection(UUID showroomId, UUID collectionId) {
        String content = props.baseUrl() + "/s/" + showroomId + "/c/" + collectionId;
        return new QrResult(content, png(content));
    }

    private String png(String content) {
        try {
            BitMatrix matrix = new QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, SIZE, SIZE);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(matrix, "PNG", out);
            return Base64.getEncoder().encodeToString(out.toByteArray());
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo generar el QR", e);
        }
    }
}
