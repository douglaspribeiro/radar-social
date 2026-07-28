alter table monitored_profiles
    add column account_id bigint not null default 1;

create index idx_monitored_profiles_account
    on monitored_profiles (account_id, active);

create table agency_organizations (
    id bigint auto_increment primary key,
    account_id bigint not null unique,
    agency_name varchar(180) not null,
    slug varchar(80) not null unique,
    logo_url varchar(1000),
    primary_color varchar(20) not null,
    cname_domain varchar(220),
    active boolean not null default true,
    created_at timestamp not null default current_timestamp,
    updated_at timestamp not null default current_timestamp
);

create table white_label_client_accounts (
    id bigint auto_increment primary key,
    agency_id bigint not null references agency_organizations(id),
    account_id bigint not null unique,
    client_name varchar(180) not null,
    contact_email varchar(180) not null,
    permission_level varchar(40) not null,
    monthly_fee_cents bigint not null default 0,
    active boolean not null default true,
    created_at timestamp not null default current_timestamp
);

create table white_label_client_members (
    id bigint auto_increment primary key,
    client_account_id bigint not null references white_label_client_accounts(id),
    email varchar(180) not null,
    display_name varchar(160) not null,
    permission_level varchar(40) not null,
    can_manage_profiles boolean not null default false,
    can_export_reports boolean not null default false,
    created_at timestamp not null default current_timestamp,
    unique (client_account_id, email)
);

create index idx_white_label_clients_agency
    on white_label_client_accounts (agency_id, active);

create index idx_white_label_members_client
    on white_label_client_members (client_account_id, permission_level);
