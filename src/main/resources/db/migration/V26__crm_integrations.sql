create table crm_integrations (
    id bigint auto_increment primary key,
    account_id bigint not null,
    provider varchar(40) not null,
    name varchar(140) not null,
    access_token varchar(1000) not null,
    api_base_url varchar(500) not null,
    active boolean not null default true,
    created_at timestamp not null default current_timestamp
);

create table crm_object_mappings (
    id bigint auto_increment primary key,
    account_id bigint not null,
    profile_id bigint not null references monitored_profiles(id),
    provider varchar(40) not null,
    object_type varchar(40) not null,
    external_object_id varchar(160) not null,
    external_object_name varchar(220) not null,
    created_at timestamp not null default current_timestamp,
    unique (account_id, profile_id, provider, object_type, external_object_id)
);

create table crm_timeline_activities (
    id bigint auto_increment primary key,
    integration_id bigint not null references crm_integrations(id),
    mapping_id bigint not null references crm_object_mappings(id),
    profile_id bigint not null references monitored_profiles(id),
    publication_id bigint,
    provider varchar(40) not null,
    event_type varchar(80) not null,
    title varchar(220) not null,
    body text not null,
    payload text not null,
    status varchar(40) not null,
    external_activity_id varchar(180),
    response_body varchar(1000),
    synced_at timestamp not null default current_timestamp
);

create index idx_crm_integrations_account_provider
    on crm_integrations (account_id, provider, active);

create index idx_crm_mappings_profile
    on crm_object_mappings (profile_id, provider);

create index idx_crm_activities_recent
    on crm_timeline_activities (synced_at desc);
