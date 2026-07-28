create table market_news_sources (
    id bigint auto_increment primary key,
    account_id bigint not null,
    name varchar(160) not null,
    source_url varchar(1000) not null,
    keywords varchar(500) not null,
    active boolean not null default true,
    created_at timestamp not null default current_timestamp
);

create table market_news_items (
    id bigint auto_increment primary key,
    source_id bigint references market_news_sources(id),
    external_id varchar(300) not null unique,
    title varchar(300) not null,
    url varchar(1000) not null,
    source_name varchar(160) not null,
    event_type varchar(60) not null,
    relevance_score double not null,
    summary_bullets text not null,
    published_at timestamp not null,
    captured_at timestamp not null default current_timestamp
);

create index idx_market_news_items_feed
    on market_news_items (event_type, relevance_score desc, published_at desc);
