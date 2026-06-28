-- Añade control independiente de la marca (nombre empresa) en el pie de página
ALTER TABLE report_templates
    ADD COLUMN IF NOT EXISTS footer_brand BOOLEAN NOT NULL DEFAULT TRUE;
