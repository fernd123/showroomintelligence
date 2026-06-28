package com.showroomintelligence.backend.collection.infrastructure.in.web;

import com.showroomintelligence.backend.collection.domain.model.Attachment;
import com.showroomintelligence.backend.collection.domain.model.Collection;
import com.showroomintelligence.backend.collection.domain.model.StyleWeight;
import com.showroomintelligence.backend.collection.domain.port.in.ManageCollectionUseCase;
import com.showroomintelligence.backend.collection.domain.port.in.ManageCollectionUseCase.CreateCollectionCommand;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Adaptador de entrada (REST) del catálogo.
 * Lectura: autenticado. Escritura: ADMIN o MANAGER.
 */
@RestController
@RequestMapping("/api/v1/collections")
@Tag(name = "Colecciones")
public class CollectionController {

    private final ManageCollectionUseCase useCase;

    public CollectionController(ManageCollectionUseCase useCase) {
        this.useCase = useCase;
    }

    @GetMapping
    @Operation(summary = "Lista el catálogo. Filtra por showroom con ?showroomId=")
    public List<CollectionResponse> list(
            @RequestParam(name = "showroomId", required = false) UUID showroomId,
            @RequestParam(name = "includeInactive", defaultValue = "false") boolean includeInactive) {
        List<Collection> result = (showroomId != null)
                ? useCase.listByShowroom(showroomId)
                : useCase.list(includeInactive);
        return result.stream().map(CollectionResponse::from).toList();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtiene una colección por id")
    public CollectionResponse get(@PathVariable UUID id) {
        return CollectionResponse.from(useCase.getById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "Crea una colección")
    public CollectionResponse create(@RequestBody CollectionRequest req) {
        return CollectionResponse.from(useCase.create(req.toCommand()));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @Operation(summary = "Actualiza una colección")
    public CollectionResponse update(@PathVariable UUID id, @RequestBody CollectionRequest req) {
        return CollectionResponse.from(useCase.update(id, req.toCommand()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Desactiva una colección (borrado lógico)")
    public void deactivate(@PathVariable UUID id) {
        useCase.deactivate(id);
    }

    // --- DTOs ---

    public record AttachmentDto(String url, String label, String type) {}
    public record StyleWeightDto(String style, int weight) {}

    public record CollectionRequest(
            @NotBlank String name,
            String description,
            String brand,
            String externalUrl,
            String reference,
            List<String> finishes,
            List<String> formats,
            List<AttachmentDto> attachments,
            List<StyleWeightDto> styleWeights,
            List<UUID> relatedCollectionIds,
            boolean availableInAll,
            Set<UUID> availableShowroomIds) {

        CreateCollectionCommand toCommand() {
            List<Attachment> att = attachments == null ? List.of()
                    : attachments.stream().map(a -> new Attachment(a.url(), a.label(), a.type())).toList();
            List<StyleWeight> sw = styleWeights == null ? List.of()
                    : styleWeights.stream().map(s -> new StyleWeight(s.style(), s.weight())).toList();
            return new CreateCollectionCommand(
                    name, description, brand, externalUrl, reference,
                    finishes, formats, att, sw, relatedCollectionIds,
                    availableInAll, availableShowroomIds);
        }
    }

    public record CollectionResponse(
            UUID id, String name, String description, String brand, String externalUrl, String reference,
            List<String> finishes, List<String> formats,
            List<AttachmentDto> attachments, List<StyleWeightDto> styleWeights,
            List<UUID> relatedCollectionIds, boolean availableInAll,
            Set<UUID> availableShowroomIds, boolean active) {

        static CollectionResponse from(Collection c) {
            return new CollectionResponse(
                    c.id(), c.name(), c.description(), c.brand(), c.externalUrl(), c.reference(),
                    c.finishes(), c.formats(),
                    c.attachments().stream().map(a -> new AttachmentDto(a.url(), a.label(), a.type())).toList(),
                    c.styleWeights().stream().map(s -> new StyleWeightDto(s.style(), s.weight())).toList(),
                    c.relatedCollectionIds(), c.availableInAll(),
                    c.availableShowroomIds(), c.active());
        }
    }
}
