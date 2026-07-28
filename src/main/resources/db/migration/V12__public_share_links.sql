create table public_share_links (
    id bigint auto_increment primary key,
    account_id bigint not null,
    panel varchar(80) not null,
    title varchar(180) not null,
    token varchar(80) not null unique,
    password_hash varchar(128),
    expires_at timestamp,
    active boolean not null default true,
    created_at timestamp not null default current_timestamp
);

create table public_share_events (
    id bigint auto_increment primary key,
    share_id bigint not null references public_share_links(id),
    event_type varchar(40) not null,
    visitor_key varchar(160),
    created_at timestamp not null default current_timestamp
);

create index idx_public_share_links_account_created
    on public_share_links (account_id, created_at desc);

create index idx_public_share_events_share_type
    on public_share_events (share_id, event_type);
