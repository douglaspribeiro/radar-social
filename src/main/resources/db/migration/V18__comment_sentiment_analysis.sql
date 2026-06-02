alter table social_comments
    add column sentiment varchar(20) not null default 'NEUTRAL';

alter table social_comments
    add column sentiment_score integer not null default 0;

alter table social_comments
    add column sentiment_language varchar(8) not null default 'unknown';

alter table social_comments
    add column negative_theme varchar(120);

alter table social_comments
    add column processing_status varchar(20) not null default 'PENDING';

alter table social_comments
    add column sentiment_processed_at timestamp with time zone;

create index idx_social_comments_sentiment
    on social_comments (sentiment, captured_at desc);

create index idx_social_comments_negative_theme
    on social_comments (negative_theme);
