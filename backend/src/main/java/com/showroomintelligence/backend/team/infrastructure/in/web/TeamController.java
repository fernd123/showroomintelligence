package com.showroomintelligence.backend.team.infrastructure.in.web;

import com.showroomintelligence.backend.auth.domain.model.Role;
import com.showroomintelligence.backend.auth.domain.model.User;
import com.showroomintelligence.backend.team.domain.port.in.ManageTeamUseCase;
import com.showroomintelligence.backend.team.domain.port.in.ManageTeamUseCase.InviteCommand;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * Adaptador de entrada (REST) para la gestión del equipo. Solo ADMIN.
 */
@RestController
@RequestMapping("/api/v1/team")
@Tag(name = "Equipo")
@PreAuthorize("hasRole('ADMIN')")
public class TeamController {

    private final ManageTeamUseCase useCase;

    public TeamController(ManageTeamUseCase useCase) {
        this.useCase = useCase;
    }

    @GetMapping
    @Operation(summary = "Lista los usuarios del equipo")
    public List<TeamMemberResponse> list() {
        return useCase.list().stream().map(TeamMemberResponse::from).toList();
    }

    @PostMapping("/invite")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Invita a un nuevo usuario (queda inactivo hasta activar acceso)")
    public TeamMemberResponse invite(@RequestBody InviteRequest req) {
        return TeamMemberResponse.from(useCase.invite(
                new InviteCommand(req.email(), req.fullName(), req.role(), req.assignedShowroomId())));
    }

    @PutMapping("/{userId}/role")
    @Operation(summary = "Cambia el rol y/o la sede asignada de un usuario")
    public TeamMemberResponse changeRole(@PathVariable UUID userId, @RequestBody ChangeRoleRequest req) {
        return TeamMemberResponse.from(useCase.changeRole(userId, req.role(), req.assignedShowroomId()));
    }

    @PutMapping("/{userId}/credentials")
    @Operation(summary = "Fija la contraseña de acceso de un usuario y lo activa")
    public TeamMemberResponse setCredentials(@PathVariable UUID userId, @RequestBody CredentialsRequest req) {
        return TeamMemberResponse.from(useCase.setCredentials(userId, req.password()));
    }

    @DeleteMapping("/{userId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Desactiva un usuario")
    public void deactivate(@PathVariable UUID userId) {
        useCase.deactivate(userId);
    }

    // --- DTOs ---

    public record CredentialsRequest(String password) {}

    public record InviteRequest(
            @NotBlank @Email String email,
            @NotBlank String fullName,
            @NotNull Role role,
            UUID assignedShowroomId) {}

    public record ChangeRoleRequest(@NotNull Role role, UUID assignedShowroomId) {}

    public record TeamMemberResponse(
            UUID id, String email, String fullName, String role,
            UUID assignedShowroomId, boolean active) {

        static TeamMemberResponse from(User u) {
            return new TeamMemberResponse(u.id(), u.email(), u.fullName(),
                    u.role().name(), u.assignedShowroomId(), u.active());
        }
    }
}
