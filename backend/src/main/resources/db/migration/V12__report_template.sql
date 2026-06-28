-- Plantilla del informe PDF por showroom
CREATE TABLE report_templates (
    id             UUID                        PRIMARY KEY,
    showroom_id    UUID                        NOT NULL UNIQUE,
    logo_url       VARCHAR(500),
    company_name   VARCHAR(200),
    accent_color   VARCHAR(20)                 NOT NULL DEFAULT '#3B6CFF',
    footer_date    BOOLEAN                     NOT NULL DEFAULT TRUE,
    pages_json     TEXT                        NOT NULL,
    updated_at     TIMESTAMP WITH TIME ZONE    NOT NULL
);
