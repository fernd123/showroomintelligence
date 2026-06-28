-- Auditoría retrofit: columnas createdAt/updatedAt/createdBy/updatedBy en las
-- entidades de recursos editables (showrooms, collections, missions).

alter table showrooms  add column created_at timestamptz;
alter table showrooms  add column updated_at timestamptz;
alter table showrooms  add column created_by varchar(255);
alter table showrooms  add column updated_by varchar(255);

alter table collections add column created_at timestamptz;
alter table collections add column updated_at timestamptz;
alter table collections add column created_by varchar(255);
alter table collections add column updated_by varchar(255);

alter table missions   add column created_at timestamptz;
alter table missions   add column updated_at timestamptz;
alter table missions   add column created_by varchar(255);
alter table missions   add column updated_by varchar(255);
