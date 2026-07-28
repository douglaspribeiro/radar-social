create table auth_users (
    id bigint auto_increment primary key,
    email varchar(190) not null unique,
    display_name varchar(120) not null,
    password_hash varchar(500) not null,
    created_at timestamp not null default current_timestamp
);
