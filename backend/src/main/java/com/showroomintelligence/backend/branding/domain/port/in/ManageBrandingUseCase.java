package com.showroomintelligence.backend.branding.domain.port.in;

import com.showroomintelligence.backend.branding.domain.model.Branding;

/**
 * Puerto de entrada: consulta y edición de la marca white-label.
 */
public interface ManageBrandingUseCase {

    Branding get();

    Branding update(BrandingCommand command);

    record BrandingCommand(
            String appName, String logoUrl, String backgroundUrl,
            String primaryColor, String onPrimaryColor,
            String backgroundColor, String textColor, String locale) {}
}
