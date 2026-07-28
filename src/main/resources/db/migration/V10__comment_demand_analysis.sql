create table social_comments (
    id bigint auto_increment primary key,
    publication_id bigint not null references social_publications(id),
    author_handle varchar(160) not null,
    text text not null,
    category varchar(40) not null,
    demand_term varchar(120),
    captured_at timestamp not null default current_timestamp
);

create index idx_social_comments_publication
    on social_comments (publication_id, captured_at desc);

create index idx_social_comments_demand
    on social_comments (demand_term);

