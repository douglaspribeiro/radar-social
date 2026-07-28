create table webhook_subscriptions (
    id bigint auto_increment primary key,
    account_id bigint not null,
    name varchar(120) not null,
    target_url varchar(1000) not null,
    secret varchar(120) not null,
    enabled_events varchar(500) not null,
    active boolean not null default true,
    created_at timestamp not null default current_timestamp
);

create table webhook_deliveries (
    id bigint auto_increment primary key,
    subscription_id bigint not null references webhook_subscriptions(id),
    event_type varchar(60) not null,
    payload text not null,
    signature varchar(160) not null,
    status varchar(40) not null,
    response_status int,
    response_body varchar(1000),
    attempt_count int not null default 1,
    next_retry_at timestamp,
    created_at timestamp not null default current_timestamp
);

create index idx_webhook_subscriptions_account_active
    on webhook_subscriptions (account_id, active);

create index idx_webhook_deliveries_retry
    on webhook_deliveries (status, next_retry_at);
