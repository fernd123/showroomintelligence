package com.showroomintelligence.backend.visit.infrastructure.in.web;

import com.showroomintelligence.backend.visit.domain.model.Interaction;
import com.showroomintelligence.backend.visit.domain.model.InteractionType;
import com.showroomintelligence.backend.visit.domain.model.Visit;
import com.showroomintelligence.backend.visit.domain.port.in.VisitUseCase;
import com.showroomintelligence.backend.visit.domain.port.in.VisitUseCase.StartVisitCommand;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Adaptador de entrada (REST) de visitas. Lo consume la app del visitante.
 * Requiere JWT (token de sesión de la app); el login es el único endpoint público.
 */
@RestController
@RequestMapping("/api/v1/visits")
@Tag(name = "Visitas")
public class VisitController {

    private final VisitUseCase useCase;

    public VisitController(VisitUseCase useCase) {
        this.useCase = useCase;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Inicia una visita en una sede")
    public VisitResponse start(@RequestBody StartVisitRequest req) {
        return VisitResponse.from(useCase.start(new StartVisitCommand(
                req.showroomId(), req.visitorName(), req.visitorEmail(), req.visitorPhone(), req.visitorType(),
                req.companyName(), req.assignedSalesId(), req.initialVector())));
    }

    @PostMapping("/{id}/interactions")
    @Operation(summary = "Registra una interacción con una colección")
    public VisitResponse interact(@PathVariable UUID id, @RequestBody InteractionRequest req) {
        return VisitResponse.from(useCase.registerInteraction(id, req.collectionId(), req.type()));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualiza los datos del visitante de una visita")
    public VisitResponse update(@PathVariable UUID id, @RequestBody UpdateVisitRequest req) {
        return VisitResponse.from(useCase.update(id, new com.showroomintelligence.backend.visit.domain.port.in.VisitUseCase.UpdateVisitCommand(
                req.visitorName(), req.visitorEmail(), req.visitorPhone(), req.visitorType(),
                req.companyName(), req.assignedSalesId(), req.generalComments(), req.startedAt())));
    }

    @PostMapping("/{id}/finish")
    @Operation(summary = "Finaliza la visita")
    public VisitResponse finish(@PathVariable UUID id) {
        return VisitResponse.from(useCase.finish(id));
    }

    @PostMapping("/{id}/cancel")
    @Operation(summary = "Cancela la visita con un motivo")
    public VisitResponse cancel(@PathVariable UUID id, @RequestBody CancelRequest req) {
        return VisitResponse.from(useCase.cancel(id, req.reason()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtiene una visita y su estado actual")
    public VisitResponse get(@PathVariable UUID id) {
        return VisitResponse.from(useCase.getById(id));
    }

    @GetMapping
    @Operation(summary = "Lista todas las visitas de una sede (resumen + ficha)")
    public java.util.List<VisitResponse> list(@RequestParam(name = "showroomId") UUID showroomId) {
        return useCase.listByShowroom(showroomId).stream().map(VisitResponse::from).toList();
    }

    // --- DTOs ---

    public record CancelRequest(String reason) {}

    public record UpdateVisitRequest(
            String visitorName, String visitorEmail, String visitorPhone,
            String visitorType, String companyName, UUID assignedSalesId,
            String generalComments,
            // Opcional: si se envía, sobreescribe la fecha/hora de inicio de la visita.
            Instant startedAt) {}

    public record StartVisitRequest(
            @NotNull UUID showroomId,
            String visitorName,
            String visitorEmail,
            String visitorPhone,
            String visitorType,
            String companyName,
            UUID assignedSalesId,
            Map<String, Integer> initialVector) {}

    public record InteractionRequest(
            @NotNull UUID collectionId,
            @NotNull InteractionType type) {}

    public record InteractionResponse(UUID collectionId, String type, int weight, Instant occurredAt) {
        static InteractionResponse from(Interaction i) {
            return new InteractionResponse(i.collectionId(), i.type().name(), i.type().weight(), i.occurredAt());
        }
    }

    public record VisitResponse(
            UUID id, UUID showroomId, String visitorName, String visitorEmail, String visitorPhone, String visitorType, String companyName,
            UUID assignedSalesId, String status, int leadScore, boolean hotLead,
            Instant startedAt, String cancelReason, String generalComments,
            Map<String, Integer> initialVector, List<InteractionResponse> interactions,
            Map<UUID, Integer> interestScoreByCollection) {

        static VisitResponse from(Visit v) {
            return new VisitResponse(
                    v.id(), v.showroomId(), v.visitorName(), v.visitorEmail(), v.visitorPhone(),
                    v.visitorType(),
                    v.companyName(), v.assignedSalesId(), v.status().name(),
                    v.leadScore(), v.isHotLead(), v.startedAt(), v.cancelReason(), v.generalComments(), v.initialVector(),
                    v.interactions().stream().map(InteractionResponse::from).toList(),
                    v.interestScoreByCollection());
        }
    }
}
