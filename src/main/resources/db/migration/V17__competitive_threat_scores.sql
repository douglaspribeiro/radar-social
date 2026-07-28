create table competitive_threat_scores (
    id bigint auto_increment primary key,
    profile_id bigint not null references monitored_profiles(id),
    score integer not null,
    previous_score integer not null,
    delta integer not null,
    risk_level varchar(40) not null,
    components varchar(800) not null,
    calculated_at timestamp not null default current_timestamp
);

create table competitive_threat_alerts (
    id bigint auto_increment primary key,
    profile_id bigint not null references monitored_profiles(id),
    score integer not null,
    delta integer not null,
    message varchar(500) not null,
    created_at timestamp not null default current_timestamp
);

create index idx_competitive_threat_scores_profile_time
    on competitive_threat_scores (profile_id, calculated_at desc);

create index idx_competitive_threat_scores_score
    on competitive_threat_scores (score desc, calculated_at desc);
