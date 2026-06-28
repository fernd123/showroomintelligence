package com.showroomintelligence.backend.auth.application;

import com.showroomintelligence.backend.auth.domain.InvalidCredentialsException;
import com.showroomintelligence.backend.auth.domain.model.User;
import com.showroomintelligence.backend.auth.domain.port.in.AuthenticateUseCase;
import com.showroomintelligence.backend.auth.domain.port.out.PasswordHasher;
import com.showroomintelligence.backend.auth.domain.port.out.TokenProvider;
import com.showroomintelligence.backend.auth.domain.port.out.UserRepository;
import org.springframework.stereotype.Service;

/**
 * Caso de uso de autenticación. Orquesta los puertos de salida (repositorio,
 * hasher, emisor de tokens) sin conocer detalles de infraestructura.
 */
@Service
public class AuthService implements AuthenticateUseCase {

    private final UserRepository users;
    private final PasswordHasher passwordHasher;
    private final TokenProvider tokenProvider;

    public AuthService(UserRepository users, PasswordHasher passwordHasher, TokenProvider tokenProvider) {
        this.users = users;
        this.passwordHasher = passwordHasher;
        this.tokenProvider = tokenProvider;
    }

    @Override
    public AuthResult login(String email, String rawPassword) {
        User user = users.findByEmail(normalize(email))
                .orElseThrow(InvalidCredentialsException::new);

        if (!user.active() || !passwordHasher.matches(rawPassword, user.passwordHash())) {
            throw new InvalidCredentialsException();
        }

        TokenProvider.IssuedToken token = tokenProvider.issue(user);
        return new AuthResult(
                token.value(),
                "Bearer",
                token.expiresInSeconds(),
                user.email(),
                user.fullName(),
                user.role());
    }

    private String normalize(String email) {
        return email == null ? "" : email.trim().toLowerCase();
    }
}
