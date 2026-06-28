package com.showroomintelligence.backend.visitortype.application;

import com.showroomintelligence.backend.shared.domain.NotFoundException;
import com.showroomintelligence.backend.visitortype.domain.model.VisitorTypeDef;
import com.showroomintelligence.backend.visitortype.domain.port.in.ManageVisitorTypeUseCase;
import com.showroomintelligence.backend.visitortype.domain.port.out.VisitorTypeRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

/**
 * Caso de uso de gestión de tipos de visitante configurables.
 */
@Service
public class VisitorTypeService implements ManageVisitorTypeUseCase {

    private final VisitorTypeRepository repo;

    public VisitorTypeService(VisitorTypeRepository repo) {
        this.repo = repo;
    }

    @Override
    public List<VisitorTypeDef> list(boolean includeInactive) {
        return repo.findAll(includeInactive);
    }

    @Override
    public VisitorTypeDef create(VisitorTypeCommand cmd) {
        VisitorTypeDef def = new VisitorTypeDef(UUID.randomUUID(), cmd.name(), cmd.icon(),
                cmd.description(), cmd.styleBias(), cmd.order(), true);
        return repo.save(def);
    }

    @Override
    public VisitorTypeDef update(UUID id, VisitorTypeCommand cmd) {
        VisitorTypeDef current = repo.findById(id)
                .orElseThrow(() -> new NotFoundException("Tipo de visitante no encontrado: " + id));
        VisitorTypeDef updated = new VisitorTypeDef(current.id(),
                cmd.name() != null ? cmd.name() : current.name(),
                cmd.icon() != null ? cmd.icon() : current.icon(),
                cmd.description() != null ? cmd.description() : current.description(),
                cmd.styleBias() != null ? cmd.styleBias() : current.styleBias(),
                cmd.order() >= 0 ? cmd.order() : current.order(),
                current.active());
        return repo.save(updated);
    }

    @Override
    public void deactivate(UUID id) {
        VisitorTypeDef current = repo.findById(id)
                .orElseThrow(() -> new NotFoundException("Tipo de visitante no encontrado: " + id));
        repo.save(current.deactivate());
    }
}
