package com.showroomintelligence.backend.branding.application;

import com.showroomintelligence.backend.branding.domain.model.Branding;
import com.showroomintelligence.backend.branding.domain.port.in.ManageBrandingUseCase;
import com.showroomintelligence.backend.branding.domain.port.out.BrandingRepository;
import org.springframework.stereotype.Service;

/**
 * Caso de uso de la marca white-label (registro único). Devuelve unos valores por
 * defecto (cobalto) si aún no se ha configurado.
 */
@Service
public class BrandingService implements ManageBrandingUseCase {

    private final BrandingRepository brandings;

    public BrandingService(BrandingRepository brandings) {
        this.brandings = brandings;
    }

    @Override
    public Branding get() {
        return brandings.find().orElseGet(this::defaultBranding);
    }

    @Override
    public Branding update(BrandingCommand cmd) {
        Branding c = get();
        Branding updated = new Branding(Branding.SINGLETON_ID,
                cmd.appName() != null ? cmd.appName() : c.appName(),
                cmd.logoUrl() != null ? cmd.logoUrl() : c.logoUrl(),
                cmd.backgroundUrl() != null ? cmd.backgroundUrl() : c.backgroundUrl(),
                cmd.primaryColor() != null ? cmd.primaryColor() : c.primaryColor(),
                cmd.onPrimaryColor() != null ? cmd.onPrimaryColor() : c.onPrimaryColor(),
                cmd.backgroundColor() != null ? cmd.backgroundColor() : c.backgroundColor(),
                cmd.textColor() != null ? cmd.textColor() : c.textColor(),
                cmd.locale() != null ? cmd.locale() : c.locale());
        return brandings.save(updated);
    }

    private Branding defaultBranding() {
        return new Branding(Branding.SINGLETON_ID, "Showroom Intelligence", null, null,
                "#3B6CFF", "#EAF1FF", "#0F0F11", "#FFFFFF", "es");
    }
}
