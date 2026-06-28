package com.showroomintelligence.backend.catalogvalue.infrastructure.in.web;

import com.showroomintelligence.backend.catalogvalue.domain.model.CatalogValue;
import com.showroomintelligence.backend.catalogvalue.domain.model.CatalogValueType;
import com.showroomintelligence.backend.catalogvalue.domain.port.in.ManageCatalogValuesUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Acabados/formatos reutilizables. Lectura autenticada; alta ADMIN/MANAGER (crear-al-escribir). */
@RestController
@RequestMapping("/api/v1/catalog-values")
@Tag(name = "Acabados y formatos")
public class CatalogValueController {

    private final ManageCatalogValuesUseCase useCase;

    public CatalogValueController(ManageCatalogValuesUseCase useCase) {
        this.useCase = useCase;
    }

    @GetMapping("/{type}")
    @Operation(summary = "Lista los valores (FINISH | FORMAT)")
    public List<ValueResponse> list(@PathVariable CatalogValueType type) {
        return useCase.list(type).stream().map(ValueResponse::from).toList();
    }

    @PostMapping("/{type}")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "Crea un valor nuevo (o devuelve el existente)")
    public ValueResponse create(@PathVariable CatalogValueType type, @RequestBody CreateRequest req) {
        return ValueResponse.from(useCase.create(type, req.value()));
    }

    public record CreateRequest(@NotBlank String value) {}
    public record ValueResponse(String id, String type, String value) {
        static ValueResponse from(CatalogValue v) { return new ValueResponse(v.id().toString(), v.type().name(), v.value()); }
    }
}
