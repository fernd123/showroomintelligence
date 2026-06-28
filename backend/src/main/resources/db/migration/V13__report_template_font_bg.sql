-- Añade selector de tipografía y color de fondo a la plantilla del informe
ALTER TABLE report_templates
    ADD COLUMN IF NOT EXISTS font_family VARCHAR(100) NOT NULL DEFAULT 'Helvetica, Arial, sans-serif',
    ADD COLUMN IF NOT EXISTS bg_color    VARCHAR(20)  NOT NULL DEFAULT '#F5EFE6';
