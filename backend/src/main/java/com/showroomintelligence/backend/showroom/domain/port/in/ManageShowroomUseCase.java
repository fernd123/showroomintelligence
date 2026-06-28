package com.showroomintelligence.backend.showroom.domain.port.in;

import com.showroomintelligence.backend.showroom.domain.model.Showroom;

import java.util.List;
import java.util.UUID;

/**
 * Puerto de entrada: gestión de las sedes (showrooms) de la empresa.
 */
public interface ManageShowroomUseCase {

    Showroom create(CreateShowroomCommand command);

    Showroom update(UUID id, UpdateShowroomCommand command);

    Showroom getById(UUID id);

    List<Showroom> list(boolean includeInactive);

    void deactivate(UUID id);

    /** Si {@code code} viene vacío, el servicio lo deriva del nombre. */
    record CreateShowroomCommand(String name, String code, String address, String city, String responsible) {}

    record UpdateShowroomCommand(String name, String address, String city, String responsible) {}
}
