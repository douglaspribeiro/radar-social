alter table whatsapp_configurations
    add column opted_in boolean not null default false;

alter table whatsapp_configurations
    add column verification_code varchar(20) not null default '123456';

alter table whatsapp_configurations
    add column enabled_events varchar(500) not null default 'ALL';

alter table whatsapp_configurations
    add column allowed_from_hour int not null default 0;

alter table whatsapp_configurations
    add column allowed_to_hour int not null default 23;
