create table subscription_plans (
    code varchar(40) primary key,
    name varchar(120) not null,
    checkout_url varchar(500) not null
);

create table plan_quotas (
    id bigint auto_increment primary key,
    plan_code varchar(40) not null references subscription_plans(code),
    resource varchar(40) not null,
    limit_value int not null,
    unique (plan_code, resource)
);

create table account_subscriptions (
    account_id bigint primary key,
    plan_code varchar(40) not null references subscription_plans(code),
    created_at timestamp not null default current_timestamp
);

create table quota_nudges (
    id bigint auto_increment primary key,
    account_id bigint not null,
    resource varchar(40) not null,
    usage_percent int not null,
    message varchar(500) not null,
    sent boolean not null default false,
    created_at timestamp not null default current_timestamp
);

insert into subscription_plans (code, name, checkout_url)
values
    ('freemium', 'Freemium', '/checkout?plan=pro'),
    ('pro', 'Pro', '/checkout?plan=pro');

insert into plan_quotas (plan_code, resource, limit_value)
values
    ('freemium', 'PROFILES', 2),
    ('freemium', 'ALERTS', 20),
    ('freemium', 'HISTORY_DAYS', 7),
    ('pro', 'PROFILES', 50),
    ('pro', 'ALERTS', 2000),
    ('pro', 'HISTORY_DAYS', 365);

insert into account_subscriptions (account_id, plan_code)
values (1, 'freemium');

