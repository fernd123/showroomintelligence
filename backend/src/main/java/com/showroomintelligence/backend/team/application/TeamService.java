package com.showroomintelligence.backend.team.application;

import com.showroomintelligence.backend.auth.domain.model.Role;
import com.showroomintelligence.backend.auth.domain.model.User;
import com.showroomintelligence.backend.auth.domain.port.out.PasswordHasher;
import com.showroomintelligence.backend.auth.domain.port.out.UserRepository;
import com.showroomintelligence.backend.shared.domain.NotFoundException;
import com.showroomintelligence.backend.showroom.domain.port.out.ShowroomRepository;
import com.showroomintelligence.backend.team.domain.port.in.ManageTeamUseCase;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

/**
 * Caso de uso de gestión del equipo. Reutiliza el repositorio de usuarios del
 * contexto auth; el alta por invitación crea el usuario inactivo con una
 * contraseña temporal aleatoria (el flujo de activación se define más adelante).
 */
@Service
public class TeamService implements ManageTeamUseCase {

    private final UserRepository users;
    private final PasswordHasher passwordHasher;
    private final ShowroomRepository showrooms;

    public TeamService(UserRepository users, PasswordHasher passwordHasher, ShowroomRepository showrooms) {
        this.users = users;
        this.passwordHasher = passwordHasher;
        this.showrooms = showrooms;
    }

    @Override
    public List<User> list() {
        return users.findAll();
    }

    @Override
    public User invite(InviteCommand cmd) {
        String email = normalize(cmd.email());
        if (users.existsByEmail(email)) {
            throw new IllegalArgumentException("Ya existe un usuario con ese email");
        }
        validateShowroom(cmd.assignedShowroomId());
        // Contraseña temporal aleatoria: el usuario queda inactivo hasta activar acceso.
        String tempHash = passwordHasher.hash(UUID.randomUUID().toString());
        User invited = new User(UUID.randomUUID(), email, tempHash, cmd.fullName(),
                cmd.role(), cmd.assignedShowroomId(), false);
        return users.save(invited);
    }

    @Override
    public User changeRole(UUID userId, Role role, UUID assignedShowroomId) {
        User current = users.findById(userId)
                .orElseThrow(() -> new NotFoundException("Usuario no encontrado: " + userId));
        validateShowroom(assignedShowroomId);
        User updated = new User(current.id(), current.email(), current.passwordHash(),
                current.fullName(), role, assignedShowroomId, current.active());
        return users.save(updated);
    }

    @Override
    public void deactivate(UUID userId) {
        User current = users.findById(userId)
                .orElseThrow(() -> new NotFoundException("Usuario no encontrado: " + userId));
        users.save(current.deactivate());
    }

    @Override
    public User setCredentials(UUID userId, String rawPassword) {
        if (rawPassword == null || rawPassword.length() < 8) {
            throw new IllegalArgumentException("La contraseña debe tener al menos 8 caracteres");
        }
        User current = users.findById(userId)
                .orElseThrow(() -> new NotFoundException("Usuario no encontrado: " + userId));
        // Fija la contraseña y deja al usuario activo para que pueda iniciar sesión.
        User updated = new User(current.id(), current.email(), passwordHasher.hash(rawPassword),
                current.fullName(), current.role(), current.assignedShowroomId(), true);
        return users.save(updated);
    }

    private void validateShowroom(UUID showroomId) {
        if (showroomId != null && showrooms.findById(showroomId).isEmpty()) {
            throw new NotFoundException("Showroom no encontrado: " + showroomId);
        }
    }

    private String normalize(String email) {
        return email == null ? "" : email.trim().toLowerCase();
    }
}
