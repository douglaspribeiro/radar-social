create table profile_snapshots (
    id bigint auto_increment primary key,
    profile_id bigint not null references monitored_profiles(id),
    bio varchar(500) not null,
    avatar_url varchar(1000),
    post_count int not null,
    average_engagement decimal(12,2) not null,
    captured_at timestamp not null default current_timestamp
);

create table profile_snapshot_diffs (
    id bigint auto_increment primary key,
    profile_id bigint not null references monitored_profiles(id),
    snapshot_id bigint not null references profile_snapshots(id),
    change_type varchar(40) not null,
    before_value varchar(500),
    after_value varchar(500),
    annotation varchar(500) not null,
    created_at timestamp not null default current_timestamp
);

create index idx_profile_snapshots_profile_time
    on profile_snapshots (profile_id, captured_at desc);

create index idx_profile_snapshot_diffs_profile_time
    on profile_snapshot_diffs (profile_id, created_at desc);

update plan_quotas
set limit_value = 30
where plan_code = 'freemium' and resource = 'HISTORY_DAYS';

insert into subscription_plans (code, name, checkout_url)
values ('growth', 'Growth', '/checkout?plan=growth');

insert into plan_quotas (plan_code, resource, limit_value)
values
    ('growth', 'PROFILES', 15),
    ('growth', 'ALERTS', 500),
    ('growth', 'HISTORY_DAYS', 90);
