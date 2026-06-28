package com.showroomintelligence.backend.branding.infrastructure.in.web;

import com.showroomintelligence.backend.branding.domain.port.in.ResolveQrUseCase;
import com.showroomintelligence.backend.branding.domain.port.in.ResolveQrUseCase.Resolved;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Adaptador de entrada (REST): la app envía el contenido del QR escaneado y
 * recibe la sede/colección a la que apunta.
 */
@RestController
@RequestMapping("/api/v1/qr")
@Tag(name = "QR · Resolución")
public class QrResolveController {

    private final ResolveQrUseCase useCase;

    public QrResolveController(ResolveQrUseCase useCase) {
        this.useCase = useCase;
    }

    @PostMapping("/resolve")
    @Operation(summary = "Resuelve el contenido de un QR escaneado a sede/colección")
    public Resolved resolve(@RequestBody ResolveRequest req) {
        return useCase.resolve(req.content());
    }

    public record ResolveRequest(String content) {}
}
