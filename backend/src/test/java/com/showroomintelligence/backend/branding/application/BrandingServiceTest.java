package com.showroomintelligence.backend.branding.application;

import com.showroomintelligence.backend.branding.domain.model.Branding;
import com.showroomintelligence.backend.branding.domain.port.in.ManageBrandingUseCase.BrandingCommand;
import com.showroomintelligence.backend.branding.domain.port.out.BrandingRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * Pruebas del caso de uso de marca white-label.
 */
@ExtendWith(MockitoExtension.class)
class BrandingServiceTest {

    @Mock BrandingRepository brandings;
    @InjectMocks BrandingService service;

    @Test
    @DisplayName("get devuelve marca por defecto (cobalto) si no existe")
    void defaultWhenMissing() {
        when(brandings.find()).thenReturn(Optional.empty());
        Branding b = service.get();
        assertThat(b.primaryColor()).isEqualTo("#3B6CFF");
        assertThat(b.locale()).isEqualTo("es");
    }

    @Test
    @DisplayName("update tiñe la app con el color corporativo (rojo)")
    void updateColor() {
        when(brandings.find()).thenReturn(Optional.empty());
        when(brandings.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Branding b = service.update(new BrandingCommand("Marvella", null, null, "#E5484D", "#FFFFFF", null, null, "es"));

        assertThat(b.primaryColor()).isEqualTo("#E5484D");
        assertThat(b.appName()).isEqualTo("Marvella");
    }

    @Test
    @DisplayName("un color no hexadecimal es rechazado")
    void invalidColorRejected() {
        when(brandings.find()).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(new BrandingCommand(null, null, null, "rojo", null, null, null, null)))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
