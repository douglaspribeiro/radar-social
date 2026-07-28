create table business_direction_signals (
    id bigint auto_increment primary key,
    publication_id bigint not null references social_publications(id),
    profile_id bigint not null references monitored_profiles(id),
    intent_tag varchar(40) not null,
    narrative varchar(500) not null,
    tone varchar(80) not null,
    focus_area varchar(120) not null,
    week_start date not null,
    created_at timestamp not null default current_timestamp,
    unique (publication_id)
);

create index idx_business_direction_profile_week
    on business_direction_signals (profile_id, week_start desc);
