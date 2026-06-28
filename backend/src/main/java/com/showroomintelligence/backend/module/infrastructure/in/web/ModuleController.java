package com.showroomintelligence.backend.module.infrastructure.in.web;

import com.showroomintelligence.backend.module.domain.model.PremiumModule;
import com.showroomintelligence.backend.module.domain.port.in.ManageModulesUseCase;
import com.showroomintelligence.backend.module.domain.port.in.ManageModulesUseCase.ModuleStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Set;

/**
 * Adaptador de entrada (REST) de módulos premium.
 * Lectura: autenticado (el front decide qué mostrar). Activar/desactivar: ADMIN.
 */
@RestController
@RequestMapping("/api/v1/modules")
@Tag(name = "Módulos premium")
public class ModuleController {

    private final ManageModulesUseCase useCase;

    public ModuleController(ManageModulesUseCase useCase) {
        this.useCase = useCase;
    }

    @GetMapping
    @Operation(summary = "Lista los módulos premium y su estado (activo/inactivo)")
    public List<ModuleResponse> list() {
        return useCase.list().stream().map(ModuleResponse::from).toList();
    }

    private static final Set<PremiumModule> PREMIUM = Set.of(
            PremiumModule.VISIT_CRM,
            PremiumModule.MULTIPLE_SITES,
            PremiumModule.API_ACCESS,
            PremiumModule.REPORT);
    private static final String PREMIUM_PASSWORD = "111111";

    @PutMapping("/{module}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Activa o desactiva un módulo premium")
    public ModuleResponse setActive(@PathVariable PremiumModule module, @RequestBody ToggleRequest req) {
        if (req.active() && PREMIUM.contains(module)) {
            if (!PREMIUM_PASSWORD.equals(req.password())) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Contraseña incorrecta");
            }
        }
        return ModuleResponse.from(useCase.setActive(module, req.active()));
    }

    // --- DTOs ---

    public record ToggleRequest(boolean active, String password) {}

    public record ModuleResponse(String module, String label, String description, boolean active) {
        static ModuleResponse from(ModuleStatus s) {
            return new ModuleResponse(s.module().name(), s.label(), s.description(), s.active());
        }
    }
}
