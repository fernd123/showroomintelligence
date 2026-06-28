-- Branding: colores de fondo y texto + logo/fondo como texto (uploads base64).
alter table branding add column background_color varchar(32);
alter table branding add column text_color varchar(32);
alter table branding alter column logo_url type text;
alter table branding alter column background_url type text;
