-- Showroom Intelligence — esquema baseline (Flyway, perfil postgres).
-- Generado para coincidir con las entidades JPA. Hibernate no toca el esquema (ddl-auto: none).

-- ===== Auth / Equipo =====
create table users (
    id uuid primary key,
    email varchar(255) not null unique,
    password_hash varchar(255) not null,
    full_name varchar(255) not null,
    role varchar(40) not null,
    assigned_showroom_id uuid,
    active boolean not null,
    created_at timestamptz,
    updated_at timestamptz,
    created_by varchar(255),
    updated_by varchar(255)
);

-- ===== Showrooms =====
create table showrooms (
    id uuid primary key,
    name varchar(255) not null,
    code varchar(255) not null unique,
    address varchar(255),
    city varchar(255),
    responsible varchar(255),
    active boolean not null
);

-- ===== Colecciones =====
create table collections (
    id uuid primary key,
    name varchar(255) not null,
    description varchar(4000),
    brand varchar(255),
    external_url varchar(255),
    available_in_all boolean not null,
    active boolean not null
);
create table collection_finishes (collection_id uuid not null, finish varchar(255));
create table collection_formats (collection_id uuid not null, format varchar(255));
create table collection_attachments (collection_id uuid not null, url text, label varchar(255), type varchar(255));
create table collection_style_weights (collection_id uuid not null, style varchar(255), weight integer);
create table collection_related (collection_id uuid not null, related_id uuid);
create table collection_showrooms (collection_id uuid not null, showroom_id uuid);

-- ===== Visitas =====
create table visits (
    id uuid primary key,
    showroom_id uuid not null,
    visitor_name varchar(255),
    visitor_email varchar(255),
    visitor_type varchar(40),
    company_name varchar(255),
    assigned_sales_id uuid,
    started_at timestamptz,
    finished_at timestamptz,
    visitor_phone varchar(255),
    status varchar(40) not null
);
alter table visits add column cancel_reason varchar(1000);
create table visit_initial_vector (visit_id uuid not null, style varchar(255) not null, weight integer);
create table visit_interactions (
    visit_id uuid not null,
    interaction_id uuid,
    collection_id uuid,
    interaction_type varchar(40),
    occurred_at timestamptz
);

-- ===== Mapa / Zonas =====
create table showroom_maps (showroom_id uuid primary key, floor_plan_url varchar(1000));
create table map_pins (
    showroom_id uuid not null,
    pin_id uuid,
    label varchar(255),
    pin_type varchar(40),
    x double precision,
    y double precision,
    collection_id uuid
);
create table map_route (showroom_id uuid not null, position integer not null, pin_id uuid);

-- ===== Gamificación =====
create table missions (
    id uuid primary key,
    showroom_id uuid not null,
    title varchar(255) not null,
    icon varchar(255),
    goal_type varchar(40) not null,
    target integer,
    xp_reward integer,
    active boolean not null
);
create table visit_progress (visit_id uuid primary key, xp integer);
create table visit_completed_missions (visit_id uuid not null, mission_id uuid);

-- ===== Tipos de visitante =====
create table visitor_types (
    id uuid primary key,
    name varchar(255) not null,
    icon varchar(255),
    description varchar(1000),
    style_bias varchar(255),
    display_order integer,
    active boolean not null,
    created_at timestamptz,
    updated_at timestamptz,
    created_by varchar(255),
    updated_by varchar(255)
);

-- ===== Encuesta =====
create table survey_questions (
    id uuid primary key,
    text varchar(1000) not null,
    type varchar(40) not null,
    display_order integer,
    active boolean not null,
    created_at timestamptz,
    updated_at timestamptz,
    created_by varchar(255),
    updated_by varchar(255)
);
create table survey_options (
    question_id uuid not null,
    position integer not null,
    option_id uuid,
    label varchar(255),
    image_url varchar(255),
    style_weights varchar(1000)
);

-- ===== Empresa / Plan =====
create table company (
    id uuid primary key,
    legal_name varchar(255) not null,
    tax_id varchar(255),
    sector varchar(255),
    contact_email varchar(255),
    plan varchar(40) not null,
    license_active boolean not null,
    renewal_date date,
    created_at timestamptz,
    updated_at timestamptz,
    created_by varchar(255),
    updated_by varchar(255)
);

-- ===== Marca white-label =====
create table branding (
    id uuid primary key,
    app_name varchar(255),
    logo_url varchar(1000),
    background_url varchar(1000),
    primary_color varchar(255),
    on_primary_color varchar(255),
    locale varchar(255),
    created_at timestamptz,
    updated_at timestamptz,
    created_by varchar(255),
    updated_by varchar(255)
);

-- ===== Módulos premium =====
create table module_state (module varchar(40) primary key, active boolean not null);

-- ===== CRM de visitas (módulo premium) =====
create table visit_expenses (
    id uuid primary key,
    visit_id uuid not null,
    category varchar(40) not null,
    cost numeric(19,2) not null,
    responsible varchar(255),
    people integer,
    date date,
    expense_time varchar(10),
    notes varchar(2000),
    pickup varchar(255),
    destination varchar(255),
    service_type varchar(40),
    rooms integer,
    room_type varchar(255),
    check_in date,
    check_out date,
    location varchar(255),
    place_name varchar(255),
    meal_type varchar(40),
    bags integer,
    description varchar(1000),
    created_at timestamptz,
    updated_at timestamptz,
    created_by varchar(255),
    updated_by varchar(255)
);
create table expense_responsible_options (
    id uuid primary key,
    name varchar(255) not null,
    active boolean not null,
    created_at timestamptz,
    updated_at timestamptz,
    created_by varchar(255),
    updated_by varchar(255)
);

-- ===== Identidad de visitante =====
create table visitors (
    id uuid primary key,
    email varchar(255) not null unique,
    name varchar(255),
    created_at timestamptz,
    updated_at timestamptz,
    created_by varchar(255),
    updated_by varchar(255)
);

-- ===== Informe de IA =====
create table visit_reports (
    visit_id uuid primary key,
    status varchar(40) not null,
    narrative varchar(4000),
    generated_at timestamptz
);

-- Índices de apoyo a las consultas más frecuentes.
create index idx_visits_showroom on visits (showroom_id);
create index idx_missions_showroom on missions (showroom_id);
create index idx_visit_expenses_visit on visit_expenses (visit_id);
create index idx_collection_showrooms on collection_showrooms (showroom_id);

create table catalog_values (
    id uuid primary key,
    type varchar(20) not null,
    val varchar(255) not null
);
