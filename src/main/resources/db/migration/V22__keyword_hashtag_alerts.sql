create table monitored_terms (
    id bigint auto_increment primary key,
    account_id bigint not null,
    term varchar(120) not null,
    normalized_term varchar(120) not null,
    term_type varchar(40) not null,
    active boolean not null default true,
    spike_threshold int not null default 3,
    created_at timestamp not null default current_timestamp,
    unique (account_id, normalized_term, term_type)
);

create table term_signals (
    id bigint auto_increment primary key,
    term_id bigint not null references monitored_terms(id),
    external_id varchar(180) not null,
    origin_handle varchar(120) not null,
    network varchar(40) not null,
    text text not null,
    source_url varchar(1000),
    published_at timestamp not null,
    captured_at timestamp not null default current_timestamp,
    unique (term_id, external_id)
);

create table term_spike_alerts (
    id bigint auto_increment primary key,
    term_id bigint not null references monitored_terms(id),
    volume int not null,
    period_start timestamp not null,
    period_end timestamp not null,
    title varchar(180) not null,
    message varchar(500) not null,
    emailed boolean not null default false,
    created_at timestamp not null default current_timestamp
);

alter table plan_quotas add constraint chk_plan_quotas_resource
    check (resource in ('PROFILES', 'ALERTS', 'HISTORY_DAYS', 'TERMS'));

insert into plan_quotas (plan_code, resource, limit_value)
values
    ('freemium', 'TERMS', 3),
    ('pro', 'TERMS', 100);

create index idx_monitored_terms_account_active
    on monitored_terms (account_id, active);

create index idx_term_signals_term_published
    on term_signals (term_id, published_at desc);

create index idx_term_spike_alerts_term_time
    on term_spike_alerts (term_id, created_at desc);
