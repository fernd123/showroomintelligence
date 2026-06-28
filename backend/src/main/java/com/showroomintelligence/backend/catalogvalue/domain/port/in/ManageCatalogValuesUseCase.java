package com.showroomintelligence.backend.catalogvalue.domain.port.in;

import com.showroomintelligence.backend.catalogvalue.domain.model.CatalogValue;
import com.showroomintelligence.backend.catalogvalue.domain.model.CatalogValueType;

import java.util.List;

/** Gestión de acabados/formatos: listar y crear (crear-al-escribir desde el front). */
public interface ManageCatalogValuesUseCase {
    List<CatalogValue> list(CatalogValueType type);
    CatalogValue create(CatalogValueType type, String value);
}
