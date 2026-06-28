-- Asignación de colecciones a zonas (pin de tipo ZONE). Las zonas son opcionales.
create table zone_collections (
    id uuid primary key,
    showroom_id uuid not null,
    zone_pin_id uuid not null,
    collection_id uuid not null
);
create index idx_zone_collections_zone on zone_collections (zone_pin_id);
