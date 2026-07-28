create table report_preferences (
    account_id bigint primary key,
    email varchar(254) not null,
    send_day varchar(20) not null,
    send_time time not null,
    timezone varchar(80) not null,
    subscribed boolean not null default true,
    unsubscribe_token varchar(120) not null unique,
    updated_at timestamp not null default current_timestamp
);

create table weekly_reports (
    id bigint auto_increment primary key,
    account_id bigint not null,
    period_start timestamp not null,
    period_end timestamp not null,
    subject varchar(180) not null,
    html_body text not null,
    publication_count int not null,
    alert_count int not null,
    created_at timestamp not null default current_timestamp
);

create table email_deliveries (
    id bigint auto_increment primary key,
    report_id bigint not null references weekly_reports(id),
    provider varchar(80) not null,
    recipient varchar(254) not null,
    status varchar(80) not null,
    provider_message_id varchar(160),
    created_at timestamp not null default current_timestamp
);

insert into report_preferences (
    account_id, email, send_day, send_time, timezone, subscribed, unsubscribe_token
)
values (
    1, 'owner@radarsocial.local', 'MONDAY', '08:00:00', 'America/Sao_Paulo', true, 'default-1'
);

