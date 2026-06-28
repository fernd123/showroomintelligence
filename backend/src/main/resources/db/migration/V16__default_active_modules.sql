-- Activa por defecto ZONES, SURVEY y OBJECTIVES en instalaciones nuevas.
-- INSERT OR IGNORE (ON CONFLICT DO NOTHING) para no romper instancias que ya tienen estado propio.
INSERT INTO module_state (module, active)
VALUES
    ('ZONES',      true),
    ('SURVEY',     true),
    ('OBJECTIVES', true)
ON CONFLICT (module) DO NOTHING;
