create table hashtag_observations (
    id bigint auto_increment primary key,
    profile_id bigint not null references monitored_profiles(id),
    publication_id bigint not null references social_publications(id),
    network varchar(40) not null,
    hashtag varchar(120) not null,
    observed_date date not null,
    occurrences int not null default 1,
    created_at timestamp not null default current_timestamp,
    unique (publication_id, hashtag)
);

create index idx_hashtag_observations_trend
    on hashtag_observations (network, hashtag, observed_date);

create index idx_hashtag_observations_date
    on hashtag_observations (observed_date desc);
