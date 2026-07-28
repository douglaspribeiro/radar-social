create table own_social_accounts (
    id bigint auto_increment primary key,
    account_id bigint not null,
    network varchar(40) not null,
    profile_handle varchar(120) not null,
    access_token varchar(1000) not null,
    active boolean not null default true,
    connected_at timestamp not null default current_timestamp,
    unique (account_id, network, profile_handle)
);

create table own_social_publications (
    id bigint auto_increment primary key,
    own_account_id bigint not null references own_social_accounts(id),
    external_id varchar(160) not null,
    publication_type varchar(40) not null,
    text text not null,
    metadata_json text,
    published_at timestamp not null,
    captured_at timestamp not null default current_timestamp,
    unique (own_account_id, external_id)
);

create index idx_own_social_publications_account
    on own_social_publications (own_account_id, published_at desc);
