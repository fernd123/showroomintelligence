package com.showroomintelligence.backend.expense.infrastructure.in.web;

import com.showroomintelligence.backend.expense.domain.model.ResponsibleOption;
import com.showroomintelligence.backend.expense.domain.port.in.ManageResponsibleOptionsUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * Adaptador de entrada (REST) de las opciones "A cargo de" (módulo CRM premium).
 * Si el módulo VISIT_CRM está inactivo, responde 403.
 */
@RestController
@RequestMapping("/api/v1/visit-crm/responsible-options")
@Tag(name = "CRM de visitas · A cargo de (premium)")
public class ResponsibleOptionController {

    private final ManageResponsibleOptionsUseCase useCase;

    public ResponsibleOptionController(ManageResponsibleOptionsUseCase useCase) {
        this.useCase = useCase;
    }

    @GetMapping
    @Operation(summary = "Lista las opciones de 'A cargo de'")
    public List<OptionResponse> list(@RequestParam(name = "includeInactive", defaultValue = "false") boolean includeInactive) {
        return useCase.list(includeInactive).stream().map(OptionResponse::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "Da de alta una opción de 'A cargo de'")
    public OptionResponse create(@RequestBody CreateRequest req) {
        return OptionResponse.from(useCase.create(req.name()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "Desactiva una opción de 'A cargo de'")
    public void deactivate(@PathVariable UUID id) {
        useCase.deactivate(id);
    }

    public record CreateRequest(@NotBlank String name) {}

    public record OptionResponse(UUID id, String name, boolean active) {
        static OptionResponse from(ResponsibleOption o) {
            return new OptionResponse(o.id(), o.name(), o.active());
        }
    }
}
