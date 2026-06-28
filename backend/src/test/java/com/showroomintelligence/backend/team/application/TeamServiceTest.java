package com.showroomintelligence.backend.team.application;

import com.showroomintelligence.backend.auth.domain.model.Role;
import com.showroomintelligence.backend.auth.domain.model.User;
import com.showroomintelligence.backend.auth.domain.port.out.PasswordHasher;
import com.showroomintelligence.backend.auth.domain.port.out.UserRepository;
import com.showroomintelligence.backend.shared.domain.NotFoundException;
import com.showroomintelligence.backend.showroom.domain.model.Showroom;
import com.showroomintelligence.backend.showroom.domain.port.out.ShowroomRepository;
import com.showroomintelligence.backend.team.domain.port.in.ManageTeamUseCase.InviteCommand;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

/**
 * Pruebas del caso de uso de equipo: invitación, validaciones y cambio de rol.
 */
@ExtendWith(MockitoExtension.class)
class TeamServiceTest {

    @Mock UserRepository users;
    @Mock PasswordHasher passwordHasher;
    @Mock ShowroomRepository showrooms;
    @InjectMocks TeamService service;

    @Test
    @DisplayName("invitar crea un usuario inactivo")
    void inviteCreatesInactive() {
        when(users.existsByEmail("nuevo@marvella.com")).thenReturn(false);
        when(passwordHasher.hash(any())).thenReturn("$temp");
        when(users.save(any())).thenAnswer(inv -> inv.getArgument(0));

        User invited = service.invite(new InviteCommand("Nuevo@Marvella.com", "Nuevo", Role.SALES, null));

        assertThat(invited.active()).isFalse();
        assertThat(invited.email()).isEqualTo("nuevo@marvella.com");
        assertThat(invited.role()).isEqualTo(Role.SALES);
    }

    @Test
    @DisplayName("invitar con email existente falla")
    void inviteDuplicateFails() {
        when(users.existsByEmail("dup@marvella.com")).thenReturn(true);
        assertThatThrownBy(() -> service.invite(new InviteCommand("dup@marvella.com", "Dup", Role.SALES, null)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("invitar con sede inexistente falla")
    void inviteUnknownShowroomFails() {
        UUID ghost = UUID.randomUUID();
        when(users.existsByEmail(any())).thenReturn(false);
        when(showrooms.findById(ghost)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.invite(new InviteCommand("x@marvella.com", "X", Role.SALES, ghost)))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    @DisplayName("cambiar rol asigna rol y sede a un usuario existente")
    void changeRole() {
        UUID userId = UUID.randomUUID();
        UUID showroomId = UUID.randomUUID();
        User current = new User(userId, "u@marvella.com", "$h", "U", Role.SALES, null, true);
        when(users.findById(userId)).thenReturn(Optional.of(current));
        lenient().when(showrooms.findById(showroomId)).thenReturn(Optional.of(
                new Showroom(showroomId, "Madrid", "MADRID", null, "Madrid", null, true)));
        when(users.save(any())).thenAnswer(inv -> inv.getArgument(0));

        User updated = service.changeRole(userId, Role.MANAGER, showroomId);

        assertThat(updated.role()).isEqualTo(Role.MANAGER);
        assertThat(updated.assignedShowroomId()).isEqualTo(showroomId);
    }

    @Test
    @DisplayName("desactivar marca el usuario como inactivo")
    void deactivate() {
        UUID userId = UUID.randomUUID();
        User current = new User(userId, "u@marvella.com", "$h", "U", Role.SALES, null, true);
        when(users.findById(userId)).thenReturn(Optional.of(current));
        when(users.save(any())).thenAnswer(inv -> inv.getArgument(0));

        service.deactivate(userId);

        org.mockito.ArgumentCaptor<User> captor = org.mockito.ArgumentCaptor.forClass(User.class);
        org.mockito.Mockito.verify(users).save(captor.capture());
        assertThat(captor.getValue().active()).isFalse();
    }
}
