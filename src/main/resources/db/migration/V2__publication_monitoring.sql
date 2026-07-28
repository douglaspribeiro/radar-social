create table monitored_profiles (
    id bigint auto_increment primary key,
    display_name varchar(160) not null,
    handle varchar(120) not null,
    network varchar(40) not null,
    active boolean not null default true,
    created_at timestamp not null default current_timestamp,
    unique (handle, network)
);

create table social_publications (
    id bigint auto_increment primary key,
    profile_id bigint not null references monitored_profiles(id),
    external_id varchar(160) not null,
    publication_type varchar(40) not null,
    text text not null,
    image_url varchar(1000),
    metadata_json text,
    summary varchar(180) not null,
    intent_tag varchar(40) not null,
    published_at timestamp not null,
    captured_at timestamp not null default current_timestamp,
    unique (profile_id, external_id)
);

create table publication_alerts (
    id bigint auto_increment primary key,
    publication_id bigint not null references social_publications(id),
    channel varchar(40) not null,
    title varchar(180) not null,
    message varchar(500) not null,
    delivered boolean not null default false,
    created_at timestamp not null default current_timestamp
);

create index idx_social_publications_profile_published
    on social_publications (profile_id, published_at desc);

create index idx_publication_alerts_created
    on publication_alerts (created_at desc);

