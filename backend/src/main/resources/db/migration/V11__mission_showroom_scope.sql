-- Añade disponibilidad por sede a las misiones (mismo patrón que collections).
ALTER TABLE missions ADD COLUMN available_in_all boolean NOT NULL DEFAULT true;

CREATE TABLE mission_showrooms (
    mission_id uuid NOT NULL REFERENCES missions(id) ON DELETE CASCADE,
    showroom_id uuid NOT NULL,
    PRIMARY KEY (mission_id, showroom_id)
);

CREATE INDEX idx_mission_showrooms_showroom ON mission_showrooms (showroom_id);
