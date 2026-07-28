alter table slack_installations add column alert_frequency varchar(40) not null default 'REALTIME';

create table whatsapp_configurations (
    account_id bigint primary key,
    phone_number_id varchar(160) not null,
    recipient_phone varchar(40) not null,
    access_token varchar(1000) not null,
    enabled boolean not null default true,
    alert_frequency varchar(40) not null default 'REALTIME',
    updated_at timestamp not null default current_timestamp
);

create table whatsapp_deliveries (
    id bigint auto_increment primary key,
    account_id bigint not null,
    publication_id bigint not null,
    status varchar(40) not null,
    created_at timestamp not null default current_timestamp
);
