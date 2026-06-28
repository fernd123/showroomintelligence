package com.showroomintelligence.backend.visitortype.application;

import com.showroomintelligence.backend.shared.domain.NotFoundException;
import com.showroomintelligence.backend.visitortype.domain.model.VisitorTypeDef;
import com.showroomintelligence.backend.visitortype.domain.port.in.ManageVisitorTypeUseCase.VisitorTypeCommand;
import com.showroomintelligence.backend.visitortype.domain.port.out.VisitorTypeRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * Pruebas del caso de uso de tipos de visitante configurables.
 */
@ExtendWith(MockitoExtension.class)
class VisitorTypeServiceTest {

    @Mock VisitorTypeRepository repo;
    @InjectMocks VisitorTypeService service;

    @Test
    @DisplayName("crear persiste un tipo activo con sus datos")
    void create() {
        when(repo.save(any())).thenAnswer(inv -> inv.getArgument(0));

        VisitorTypeDef def = service.create(new VisitorTypeCommand(
                "Arquitecto", "architecture", "Enfocado en formatos grandes", "tecnico", 0));

        assertThat(def.name()).isEqualTo("Arquitecto");
        assertThat(def.styleBias()).isEqualTo("tecnico");
        assertThat(def.active()).isTrue();
        assertThat(def.id()).isNotNull();
    }

    @Test
    @DisplayName("actualizar un tipo inexistente lanza NotFound")
    void updateMissing() {
        UUID id = UUID.randomUUID();
        when(repo.findById(id)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.update(id, new VisitorTypeCommand("X", null, null, null, 0)))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    @DisplayName("desactivar marca el tipo como inactivo")
    void deactivate() {
        UUID id = UUID.randomUUID();
        VisitorTypeDef current = new VisitorTypeDef(id, "Particular", "home", "Hogar", null, 2, true);
        when(repo.findById(id)).thenReturn(Optional.of(current));
        when(repo.save(any())).thenAnswer(inv -> inv.getArgument(0));

        service.deactivate(id);

        org.mockito.ArgumentCaptor<VisitorTypeDef> captor = org.mockito.ArgumentCaptor.forClass(VisitorTypeDef.class);
        org.mockito.Mockito.verify(repo).save(captor.capture());
        assertThat(captor.getValue().active()).isFalse();
    }
}
