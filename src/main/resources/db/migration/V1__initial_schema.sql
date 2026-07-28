create table app_metadata (
    id bigint auto_increment primary key,
    metadata_key varchar(120) not null unique,
    metadata_value varchar(500) not null,
    created_at timestamp not null default current_timestamp
);

insert into app_metadata (metadata_key, metadata_value)
values ('schema', 'initial');

