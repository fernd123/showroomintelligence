package com.showroomintelligence.backend.showroom.application;

import com.showroomintelligence.backend.module.domain.model.PremiumModule;
import com.showroomintelligence.backend.module.domain.port.in.ModuleAccess;
import com.showroomintelligence.backend.shared.domain.NotFoundException;
import com.showroomintelligence.backend.showroom.domain.model.Showroom;
import com.showroomintelligence.backend.showroom.domain.port.in.ManageShowroomUseCase;
import com.showroomintelligence.backend.showroom.domain.port.out.ShowroomRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.text.Normalizer;
import java.util.List;
import java.util.UUID;

/**
 * Caso de uso de gestión de sedes. Genera el código si no se aporta y garantiza
 * su unicidad; el borrado es lógico (active = false).
 */
@Service
public class ShowroomService implements ManageShowroomUseCase {

    private final ShowroomRepository showrooms;
    private final ModuleAccess moduleAccess;

    public ShowroomService(ShowroomRepository showrooms, ModuleAccess moduleAccess) {
        this.showrooms = showrooms;
        this.moduleAccess = moduleAccess;
    }

    @Override
    public Showroom create(CreateShowroomCommand cmd) {
        if (!moduleAccess.isActive(PremiumModule.MULTIPLE_SITES)) {
            long activeCount = showrooms.findAll(false).size();
            if (activeCount >= 1) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                        "El módulo 'Múltiples sedes' no está activo. Solo se permite una sede.");
            }
        }
        String code = (cmd.code() == null || cmd.code().isBlank())
                ? deriveCode(cmd.name())
                : normalizeCode(cmd.code());
        code = ensureUnique(code);

        Showroom showroom = new Showroom(
                UUID.randomUUID(), cmd.name().trim(), code,
                cmd.address(), cmd.city(), cmd.responsible(), true);
        return showrooms.save(showroom);
    }

    @Override
    public Showroom update(UUID id, UpdateShowroomCommand cmd) {
        Showroom current = getById(id);
        Showroom updated = new Showroom(
                current.id(),
                cmd.name() != null ? cmd.name().trim() : current.name(),
                current.code(),
                cmd.address() != null ? cmd.address() : current.address(),
                cmd.city() != null ? cmd.city() : current.city(),
                cmd.responsible() != null ? cmd.responsible() : current.responsible(),
                current.active());
        return showrooms.save(updated);
    }

    @Override
    public Showroom getById(UUID id) {
        return showrooms.findById(id)
                .orElseThrow(() -> new NotFoundException("Showroom no encontrado: " + id));
    }

    @Override
    public List<Showroom> list(boolean includeInactive) {
        return showrooms.findAll(includeInactive);
    }

    @Override
    public void deactivate(UUID id) {
        Showroom showroom = getById(id);
        showrooms.save(showroom.deactivate());
    }

    private String ensureUnique(String base) {
        String code = base;
        int suffix = 2;
        while (showrooms.existsByCode(code)) {
            code = base + "-" + suffix++;
        }
        return code;
    }

    private String deriveCode(String name) {
        String[] words = name.trim().split("\\s+");
        // Ignora el prefijo genérico "Showroom" si hay más palabras (p. ej. "Showroom Madrid" -> MADRID)
        int idx = (words.length > 1 && words[0].equalsIgnoreCase("showroom")) ? 1 : 0;
        return normalizeCode(words[idx]);
    }

    private String normalizeCode(String raw) {
        String noAccents = Normalizer.normalize(raw, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return noAccents.toUpperCase().replaceAll("[^A-Z0-9]", "");
    }
}
