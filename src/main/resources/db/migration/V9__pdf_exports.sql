create table pdf_exports (
    id bigint auto_increment primary key,
    account_id bigint not null,
    title varchar(180) not null,
    logo_url varchar(1000),
    status varchar(40) not null,
    file_path varchar(1000),
    created_at timestamp not null default current_timestamp
);

create index idx_pdf_exports_account_created
    on pdf_exports (account_id, created_at desc);

