package com.showroomintelligence.backend.auth.application;

import com.showroomintelligence.backend.auth.domain.InvalidCredentialsException;
import com.showroomintelligence.backend.auth.domain.model.Role;
import com.showroomintelligence.backend.auth.domain.model.User;
import com.showroomintelligence.backend.auth.domain.port.in.AuthenticateUseCase.AuthResult;
import com.showroomintelligence.backend.auth.domain.port.out.PasswordHasher;
import com.showroomintelligence.backend.auth.domain.port.out.TokenProvider;
import com.showroomintelligence.backend.auth.domain.port.out.UserRepository;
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
import static org.mockito.Mockito.when;

/**
 * Pruebas unitarias del caso de uso de autenticación.
 * El dominio se prueba aislado: los puertos de salida son dobles de Mockito.
 */
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock UserRepository users;
    @Mock PasswordHasher passwordHasher;
    @Mock TokenProvider tokenProvider;
    @InjectMocks AuthService authService;

    private User activeAdmin() {
        return new User(UUID.randomUUID(), "admin@marvella.com", "$hash", "Elena Ruiz", Role.ADMIN, null, true);
    }

    @Test
    @DisplayName("login correcto devuelve token y datos del usuario")
    void loginOk() {
        User user = activeAdmin();
        when(users.findByEmail("admin@marvella.com")).thenReturn(Optional.of(user));
        when(passwordHasher.matches("admin123", "$hash")).thenReturn(true);
        when(tokenProvider.issue(user)).thenReturn(new TokenProvider.IssuedToken("jwt-token", 28800));

        AuthResult result = authService.login("Admin@Marvella.com", "admin123");

        assertThat(result.token()).isEqualTo("jwt-token");
        assertThat(result.tokenType()).isEqualTo("Bearer");
        assertThat(result.expiresInSeconds()).isEqualTo(28800);
        assertThat(result.role()).isEqualTo(Role.ADMIN);
    }

    @Test
    @DisplayName("contraseña incorrecta lanza InvalidCredentialsException")
    void wrongPassword() {
        User user = activeAdmin();
        when(users.findByEmail("admin@marvella.com")).thenReturn(Optional.of(user));
        when(passwordHasher.matches("nope", "$hash")).thenReturn(false);

        assertThatThrownBy(() -> authService.login("admin@marvella.com", "nope"))
                .isInstanceOf(InvalidCredentialsException.class);
    }

    @Test
    @DisplayName("usuario inexistente lanza InvalidCredentialsException")
    void unknownUser() {
        when(users.findByEmail("ghost@marvella.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login("ghost@marvella.com", "x"))
                .isInstanceOf(InvalidCredentialsException.class);
    }

    @Test
    @DisplayName("usuario inactivo no puede iniciar sesión")
    void inactiveUser() {
        User inactive = new User(UUID.randomUUID(), "off@marvella.com", "$hash", "Off", Role.SALES, null, false);
        when(users.findByEmail("off@marvella.com")).thenReturn(Optional.of(inactive));

        assertThatThrownBy(() -> authService.login("off@marvella.com", "whatever"))
                .isInstanceOf(InvalidCredentialsException.class);
    }
}
