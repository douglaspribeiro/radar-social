create table monitored_profile_categories (
    id bigint auto_increment primary key,
    profile_id bigint not null references monitored_profiles(id),
    niche_category varchar(120) not null,
    updated_at timestamp not null default current_timestamp,
    unique (profile_id)
);

create index idx_monitored_profile_categories_niche
    on monitored_profile_categories (niche_category);
