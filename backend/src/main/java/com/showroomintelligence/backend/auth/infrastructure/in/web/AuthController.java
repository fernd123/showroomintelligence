package com.showroomintelligence.backend.auth.infrastructure.in.web;

import com.showroomintelligence.backend.auth.domain.port.in.AuthenticateUseCase;
import com.showroomintelligence.backend.auth.domain.port.in.AuthenticateUseCase.AuthResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Adaptador de entrada (REST) del contexto de autenticación.
 * El login es el único endpoint público; el resto del API exige JWT.
 */
@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Autenticación")
public class AuthController {

    private final AuthenticateUseCase authenticate;

    public AuthController(AuthenticateUseCase authenticate) {
        this.authenticate = authenticate;
    }

    @PostMapping("/login")
    @SecurityRequirements // sin seguridad: endpoint público
    @Operation(summary = "Inicia sesión y devuelve un token JWT")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        AuthResult result = authenticate.login(request.email(), request.password());
        return new LoginResponse(
                result.token(),
                result.tokenType(),
                result.expiresInSeconds(),
                new LoginResponse.UserInfo(result.email(), result.fullName(), result.role().name()));
    }

    public record LoginRequest(
            @NotBlank @Email String email,
            @NotBlank String password) {}

    public record LoginResponse(
            String token,
            String tokenType,
            long expiresInSeconds,
            UserInfo user) {
        public record UserInfo(String email, String fullName, String role) {}
    }
}
