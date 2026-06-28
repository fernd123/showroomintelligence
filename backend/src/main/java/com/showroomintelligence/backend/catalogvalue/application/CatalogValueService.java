package com.showroomintelligence.backend.catalogvalue.application;

import com.showroomintelligence.backend.catalogvalue.domain.model.CatalogValue;
import com.showroomintelligence.backend.catalogvalue.domain.model.CatalogValueType;
import com.showroomintelligence.backend.catalogvalue.domain.port.in.ManageCatalogValuesUseCase;
import com.showroomintelligence.backend.catalogvalue.domain.port.out.CatalogValueRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

/** Acabados/formatos reutilizables. create() es idempotente (no duplica el mismo valor). */
@Service
public class CatalogValueService implements ManageCatalogValuesUseCase {

    private final CatalogValueRepository repo;

    public CatalogValueService(CatalogValueRepository repo) {
        this.repo = repo;
    }

    @Override
    public List<CatalogValue> list(CatalogValueType type) {
        return repo.findByType(type);
    }

    @Override
    public CatalogValue create(CatalogValueType type, String value) {
        String v = value == null ? "" : value.trim();
        return repo.findByTypeAndValue(type, v)
                .orElseGet(() -> repo.save(new CatalogValue(UUID.randomUUID(), type, v)));
    }
}
