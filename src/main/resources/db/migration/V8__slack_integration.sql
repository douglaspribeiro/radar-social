create table slack_installations (
    account_id bigint primary key,
    workspace_id varchar(120) not null,
    workspace_name varchar(160) not null,
    channel_id varchar(120) not null,
    channel_name varchar(160) not null,
    webhook_url varchar(1000) not null,
    enabled_events boolean not null default true,
    updated_at timestamp not null default current_timestamp
);

create table slack_deliveries (
    id bigint auto_increment primary key,
    account_id bigint not null,
    publication_id bigint not null,
    status varchar(40) not null,
    created_at timestamp not null default current_timestamp
);

