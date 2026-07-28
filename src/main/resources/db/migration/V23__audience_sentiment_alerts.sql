create table sentiment_alert_preferences (
    account_id bigint primary key,
    negative_threshold_percent int not null default 60,
    enabled boolean not null default true,
    updated_at timestamp not null default current_timestamp
);

create table sentiment_alerts (
    id bigint auto_increment primary key,
    profile_id bigint not null references monitored_profiles(id),
    negative_percent int not null,
    threshold_percent int not null,
    total_comments int not null,
    title varchar(180) not null,
    message varchar(500) not null,
    created_at timestamp not null default current_timestamp
);

insert into sentiment_alert_preferences (account_id, negative_threshold_percent, enabled)
values (1, 60, true);

create index idx_sentiment_alerts_profile_time
    on sentiment_alerts (profile_id, created_at desc);
