package com.showroomintelligence.backend.showroom.infrastructure.in.web;

import com.showroomintelligence.backend.showroom.domain.model.Showroom;
import com.showroomintelligence.backend.showroom.domain.port.in.ManageShowroomUseCase;
import com.showroomintelligence.backend.showroom.domain.port.in.ManageShowroomUseCase.CreateShowroomCommand;
import com.showroomintelligence.backend.showroom.domain.port.in.ManageShowroomUseCase.UpdateShowroomCommand;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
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
 * Adaptador de entrada (REST) para la gestión de sedes.
 * Lectura: cualquier usuario autenticado. Escritura: ADMIN o MANAGER.
 */
@RestController
@RequestMapping("/api/v1/showrooms")
@Tag(name = "Showrooms")
public class ShowroomController {

    private final ManageShowroomUseCase useCase;

    public ShowroomController(ManageShowroomUseCase useCase) {
        this.useCase = useCase;
    }

    @GetMapping
    @Operation(summary = "Lista las sedes")
    public List<ShowroomResponse> list(@RequestParam(name = "includeInactive", defaultValue = "false") boolean includeInactive) {
        return useCase.list(includeInactive).stream().map(ShowroomResponse::from).toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtiene una sede por id")
    public ShowroomResponse get(@PathVariable UUID id) {
        return ShowroomResponse.from(useCase.getById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "Crea una sede")
    public ShowroomResponse create(@Valid @RequestBody CreateShowroomRequest req) {
        return ShowroomResponse.from(useCase.create(
                new CreateShowroomCommand(req.name(), req.code(), req.address(), req.city(), req.responsible())));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "Actualiza una sede")
    public ShowroomResponse update(@PathVariable UUID id, @Valid @RequestBody UpdateShowroomRequest req) {
        return ShowroomResponse.from(useCase.update(id,
                new UpdateShowroomCommand(req.name(), req.address(), req.city(), req.responsible())));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Desactiva una sede (borrado lógico)")
    public void deactivate(@PathVariable UUID id) {
        useCase.deactivate(id);
    }

    // --- DTOs ---

    public record CreateShowroomRequest(
            @NotBlank String name,
            String code,
            String address,
            String city,
            String responsible) {}

    public record UpdateShowroomRequest(
            String name,
            String address,
            String city,
            String responsible) {}

    public record ShowroomResponse(
            UUID id, String name, String code, String address,
            String city, String responsible, boolean active) {

        static ShowroomResponse from(Showroom s) {
            return new ShowroomResponse(s.id(), s.name(), s.code(),
                    s.address(), s.city(), s.responsible(), s.active());
        }
    }
}
