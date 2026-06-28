-- Zonas: soporte multi-planta y planos como texto (uploads base64).
alter table showroom_maps alter column floor_plan_url type text;
alter table map_pins add column floor integer default 0;

create table map_floors (
    showroom_id uuid not null,
    position integer not null,
    level integer,
    name varchar(255),
    plan_url text
);
