package com.showroomintelligence.backend.branding.infrastructure.in.web;

import com.showroomintelligence.backend.branding.domain.model.Branding;
import com.showroomintelligence.backend.branding.domain.port.in.GenerateQrUseCase;
import com.showroomintelligence.backend.branding.domain.port.in.GenerateQrUseCase.QrResult;
import com.showroomintelligence.backend.branding.domain.port.in.ManageBrandingUseCase;
import com.showroomintelligence.backend.branding.domain.port.in.ManageBrandingUseCase.BrandingCommand;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * Adaptador de entrada (REST) de la marca white-label y la generación de QR.
 * Marca — lectura: pública/autenticada (la app la necesita al arrancar); edición: ADMIN.
 */
@RestController
@RequestMapping("/api/v1/branding")
@Tag(name = "Marca y QR")
public class BrandingController {

    private final ManageBrandingUseCase branding;
    private final GenerateQrUseCase qr;

    public BrandingController(ManageBrandingUseCase branding, GenerateQrUseCase qr) {
        this.branding = branding;
        this.qr = qr;
    }

    @GetMapping
    @Operation(summary = "Configuración de marca (logo, color, idioma)")
    public BrandingResponse get() {
        return BrandingResponse.from(branding.get());
    }

    @PutMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Actualiza la marca white-label")
    public BrandingResponse update(@RequestBody BrandingRequest req) {
        return BrandingResponse.from(branding.update(new BrandingCommand(
                req.appName(), req.logoUrl(), req.backgroundUrl(),
                req.primaryColor(), req.onPrimaryColor(),
                req.backgroundColor(), req.textColor(), req.locale())));
    }

    @GetMapping("/qr/showroom/{showroomId}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "Genera el QR de entrada de un showroom")
    public QrResult showroomQr(@PathVariable UUID showroomId) {
        return qr.forShowroom(showroomId);
    }

    @GetMapping("/qr/collection")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "Genera el QR de una colección en una sede")
    public QrResult collectionQr(
            @RequestParam(name = "showroomId") UUID showroomId,
            @RequestParam(name = "collectionId") UUID collectionId) {
        return qr.forCollection(showroomId, collectionId);
    }

    // --- DTOs ---

    public record BrandingRequest(
            String appName, String logoUrl, String backgroundUrl,
            String primaryColor, String onPrimaryColor,
            String backgroundColor, String textColor, String locale) {}

    public record BrandingResponse(
            String appName, String logoUrl, String backgroundUrl,
            String primaryColor, String onPrimaryColor,
            String backgroundColor, String textColor, String locale) {
        static BrandingResponse from(Branding b) {
            return new BrandingResponse(b.appName(), b.logoUrl(), b.backgroundUrl(),
                    b.primaryColor(), b.onPrimaryColor(), b.backgroundColor(), b.textColor(), b.locale());
        }
    }
}
