package com.showroomintelligence.backend.team.domain.port.in;

import com.showroomintelligence.backend.auth.domain.model.Role;
import com.showroomintelligence.backend.auth.domain.model.User;

import java.util.List;
import java.util.UUID;

/**
 * Puerto de entrada: gestión del equipo (usuarios del backoffice) por parte del admin.
 */
public interface ManageTeamUseCase {

    List<User> list();

    /** Invita a un usuario nuevo: queda inactivo hasta que active su acceso. */
    User invite(InviteCommand command);

    User changeRole(UUID userId, Role role, UUID assignedShowroomId);

    /**
     * El admin fija (o restablece) las credenciales de acceso de un usuario y lo
     * deja activo, de modo que pueda entrar a la plataforma con su email y contraseña.
     */
    User setCredentials(UUID userId, String rawPassword);

    void deactivate(UUID userId);

    record InviteCommand(String email, String fullName, Role role, UUID assignedShowroomId) {}
}
