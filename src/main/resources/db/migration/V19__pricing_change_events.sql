create table pricing_change_events (
    id bigint auto_increment primary key,
    publication_id bigint not null references social_publications(id),
    profile_id bigint not null references monitored_profiles(id),
    signal_type varchar(40) not null,
    severity varchar(20) not null,
    matched_term varchar(120) not null,
    context varchar(500) not null,
    detected_at timestamp not null default current_timestamp
);

create index idx_pricing_events_profile_detected
    on pricing_change_events (profile_id, detected_at desc);

create index idx_pricing_events_publication
    on pricing_change_events (publication_id);
