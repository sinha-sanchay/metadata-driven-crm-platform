create extension if not exists pgcrypto;

create table organizations (
    id uuid primary key default gen_random_uuid(),
    name varchar(160) not null,
    slug varchar(120) not null unique,
    status varchar(32) not null default 'ACTIVE',
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);

create table crm_users (
    id uuid primary key default gen_random_uuid(),
    tenant_id uuid not null references organizations(id),
    external_subject varchar(200) not null,
    email varchar(320) not null,
    display_name varchar(200) not null,
    active boolean not null default true,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    unique (tenant_id, external_subject),
    unique (tenant_id, email)
);

create table roles (
    id uuid primary key default gen_random_uuid(),
    tenant_id uuid not null references organizations(id),
    name varchar(120) not null,
    description varchar(500),
    created_at timestamptz not null default now(),
    unique (tenant_id, name)
);

create table permissions (
    id uuid primary key default gen_random_uuid(),
    tenant_id uuid not null references organizations(id),
    role_id uuid not null references roles(id) on delete cascade,
    object_name varchar(120) not null,
    action varchar(64) not null,
    field_name varchar(120),
    created_at timestamptz not null default now(),
    unique (tenant_id, role_id, object_name, action, field_name)
);

create table user_roles (
    tenant_id uuid not null references organizations(id),
    user_id uuid not null references crm_users(id) on delete cascade,
    role_id uuid not null references roles(id) on delete cascade,
    primary key (tenant_id, user_id, role_id)
);

create table metadata_objects (
    id uuid primary key default gen_random_uuid(),
    tenant_id uuid not null references organizations(id),
    object_name varchar(120) not null,
    label varchar(160) not null,
    description varchar(1000),
    version integer not null,
    active boolean not null default true,
    created_by uuid,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    unique (tenant_id, object_name, version)
);

create unique index ux_metadata_objects_active
    on metadata_objects (tenant_id, object_name)
    where active = true;

create table metadata_fields (
    id uuid primary key default gen_random_uuid(),
    tenant_id uuid not null references organizations(id),
    object_id uuid not null references metadata_objects(id) on delete cascade,
    field_name varchar(120) not null,
    label varchar(160) not null,
    field_type varchar(40) not null,
    required boolean not null default false,
    indexed boolean not null default false,
    unique_value boolean not null default false,
    max_length integer,
    precision_value integer,
    scale_value integer,
    enum_values jsonb,
    default_value jsonb,
    created_at timestamptz not null default now(),
    unique (tenant_id, object_id, field_name)
);

create table validation_rules (
    id uuid primary key default gen_random_uuid(),
    tenant_id uuid not null references organizations(id),
    object_id uuid not null references metadata_objects(id) on delete cascade,
    name varchar(140) not null,
    expression varchar(1000) not null,
    error_message varchar(500) not null,
    active boolean not null default true,
    created_at timestamptz not null default now(),
    unique (tenant_id, object_id, name)
);

create table dynamic_records (
    id uuid primary key default gen_random_uuid(),
    tenant_id uuid not null references organizations(id),
    object_name varchar(120) not null,
    metadata_version integer not null,
    record_data jsonb not null,
    deleted boolean not null default false,
    created_by uuid,
    updated_by uuid,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);

create index ix_dynamic_records_tenant_object
    on dynamic_records (tenant_id, object_name, deleted, updated_at desc);

create index ix_dynamic_records_data_gin
    on dynamic_records using gin (record_data jsonb_path_ops);

create table workflows (
    id uuid primary key default gen_random_uuid(),
    tenant_id uuid not null references organizations(id),
    object_name varchar(120) not null,
    name varchar(160) not null,
    trigger_type varchar(64) not null,
    condition_expression varchar(1000) not null,
    active boolean not null default true,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now(),
    unique (tenant_id, object_name, name)
);

create table workflow_actions (
    id uuid primary key default gen_random_uuid(),
    tenant_id uuid not null references organizations(id),
    workflow_id uuid not null references workflows(id) on delete cascade,
    action_type varchar(64) not null,
    action_config jsonb not null,
    execution_order integer not null default 0,
    created_at timestamptz not null default now()
);

create table audit_logs (
    id uuid primary key default gen_random_uuid(),
    tenant_id uuid not null references organizations(id),
    actor_user_id uuid,
    object_name varchar(120) not null,
    record_id uuid,
    operation varchar(40) not null,
    before_value jsonb,
    after_value jsonb,
    correlation_id varchar(120),
    created_at timestamptz not null default now()
);

create index ix_audit_logs_tenant_time
    on audit_logs (tenant_id, created_at desc);

create table event_log (
    id uuid primary key default gen_random_uuid(),
    tenant_id uuid not null references organizations(id),
    event_type varchar(160) not null,
    aggregate_type varchar(120) not null,
    aggregate_id varchar(120) not null,
    payload jsonb not null,
    correlation_id varchar(120),
    published boolean not null default false,
    created_at timestamptz not null default now(),
    published_at timestamptz
);

create index ix_event_log_unpublished on event_log (published, created_at);

insert into organizations (id, name, slug)
values ('00000000-0000-0000-0000-000000000001', 'Acme Sales', 'acme-sales')
on conflict do nothing;

insert into roles (id, tenant_id, name, description)
values
('00000000-0000-0000-0000-000000000101', '00000000-0000-0000-0000-000000000001', 'Admin', 'Tenant administrator'),
('00000000-0000-0000-0000-000000000102', '00000000-0000-0000-0000-000000000001', 'Manager', 'Sales manager'),
('00000000-0000-0000-0000-000000000103', '00000000-0000-0000-0000-000000000001', 'Sales Rep', 'Sales representative')
on conflict do nothing;

insert into permissions (tenant_id, role_id, object_name, action, field_name)
values
('00000000-0000-0000-0000-000000000001', '00000000-0000-0000-0000-000000000101', '*', '*', null),
('00000000-0000-0000-0000-000000000001', '00000000-0000-0000-0000-000000000102', '*', 'READ', null),
('00000000-0000-0000-0000-000000000001', '00000000-0000-0000-0000-000000000102', 'Opportunity', 'APPROVE', null),
('00000000-0000-0000-0000-000000000001', '00000000-0000-0000-0000-000000000103', 'Lead', 'CREATE', null),
('00000000-0000-0000-0000-000000000001', '00000000-0000-0000-0000-000000000103', 'Lead', 'READ', null),
('00000000-0000-0000-0000-000000000001', '00000000-0000-0000-0000-000000000103', 'Lead', 'UPDATE', null)
on conflict do nothing;
