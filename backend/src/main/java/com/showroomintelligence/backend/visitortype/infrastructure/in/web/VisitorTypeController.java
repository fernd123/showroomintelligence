package com.showroomintelligence.backend.visitortype.infrastructure.in.web;

import com.showroomintelligence.backend.visitortype.domain.model.VisitorTypeDef;
import com.showroomintelligence.backend.visitortype.domain.port.in.ManageVisitorTypeUseCase;
import com.showroomintelligence.backend.visitortype.domain.port.in.ManageVisitorTypeUseCase.VisitorTypeCommand;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * Adaptador de entrada (REST) de tipos de visitante.
 * Lectura: autenticado (la app los muestra en el onboarding). Edición: ADMIN/MANAGER.
 */
@RestController
@RequestMapping("/api/v1/visitor-types")
@Tag(name = "Tipos de visitante")
public class VisitorTypeController {

    private final ManageVisitorTypeUseCase useCase;

    public VisitorTypeController(ManageVisitorTypeUseCase useCase) {
        this.useCase = useCase;
    }

    @GetMapping
    @Operation(summary = "Lista los tipos de visitante")
    public List<VisitorTypeResponse> list(@RequestParam(name = "includeInactive", defaultValue = "false") boolean includeInactive) {
        return useCase.list(includeInactive).stream().map(VisitorTypeResponse::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "Crea un tipo de visitante")
    public VisitorTypeResponse create(@RequestBody VisitorTypeRequest req) {
        return VisitorTypeResponse.from(useCase.create(
                new VisitorTypeCommand(req.name(), req.icon(), req.description(), req.styleBias(), req.order())));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "Actualiza un tipo de visitante")
    public VisitorTypeResponse update(@PathVariable UUID id, @RequestBody VisitorTypeRequest req) {
        return VisitorTypeResponse.from(useCase.update(id,
                new VisitorTypeCommand(req.name(), req.icon(), req.description(), req.styleBias(), req.order())));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "Desactiva un tipo de visitante")
    public void deactivate(@PathVariable UUID id) {
        useCase.deactivate(id);
    }

    // --- DTOs ---

    public record VisitorTypeRequest(
            @NotBlank String name, String icon, String description, String styleBias, int order) {}

    public record VisitorTypeResponse(
            UUID id, String name, String icon, String description, String styleBias, int order, boolean active) {
        static VisitorTypeResponse from(VisitorTypeDef d) {
            return new VisitorTypeResponse(d.id(), d.name(), d.icon(), d.description(),
                    d.styleBias(), d.order(), d.active());
        }
    }
}
