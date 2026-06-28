package com.showroomintelligence.backend.visitor.infrastructure.in.web;

import com.showroomintelligence.backend.visitor.domain.model.Visitor;
import com.showroomintelligence.backend.visitor.domain.port.in.VisitorUseCase;
import com.showroomintelligence.backend.visitor.domain.port.in.VisitorUseCase.VisitSummary;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * Adaptador de entrada (REST) de la identidad de visitante (app del visitante).
 * Público: el visitante aún no está autenticado en el backoffice.
 */
@RestController
@RequestMapping("/api/v1/visitor")
@Tag(name = "Identidad de visitante")
@SecurityRequirements
public class VisitorController {

    private final VisitorUseCase useCase;

    public VisitorController(VisitorUseCase useCase) {
        this.useCase = useCase;
    }

    @PostMapping("/register")
    @Operation(summary = "Registra o recupera la cuenta del visitante por email")
    public VisitorResponse register(@RequestBody RegisterRequest req) {
        Visitor v = useCase.registerOrGet(req.email(), req.name());
        return new VisitorResponse(v.id(), v.email(), v.name());
    }

    @GetMapping("/visits")
    @Operation(summary = "Mis visitas: historial del visitante por email")
    public List<VisitSummary> myVisits(@RequestParam(name = "email") String email) {
        return useCase.myVisits(email);
    }

    public record RegisterRequest(@NotBlank @Email String email, String name) {}

    public record VisitorResponse(UUID id, String email, String name) {}
}
