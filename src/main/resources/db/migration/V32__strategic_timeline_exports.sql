create table strategic_timeline_exports (
    id bigint auto_increment primary key,
    profile_handle varchar(120),
    signal_type varchar(40),
    period_start timestamp not null,
    period_end timestamp not null,
    title varchar(180) not null,
    html_report text not null,
    created_at timestamp not null default current_timestamp
);

create index idx_strategic_timeline_exports_created
    on strategic_timeline_exports (created_at desc);
