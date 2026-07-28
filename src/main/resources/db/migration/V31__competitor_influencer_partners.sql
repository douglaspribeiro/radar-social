create table public_influencer_profiles (
    id bigint auto_increment primary key,
    handle varchar(120) not null,
    network varchar(40) not null,
    display_name varchar(160),
    follower_count bigint not null default 0,
    average_engagement_rate decimal(10, 4) not null default 0,
    source varchar(40) not null default 'MENTION',
    created_at timestamp not null default current_timestamp,
    updated_at timestamp not null default current_timestamp,
    unique (handle, network)
);

create table competitor_influencer_mentions (
    id bigint auto_increment primary key,
    competitor_profile_id bigint not null references monitored_profiles(id),
    influencer_profile_id bigint not null references public_influencer_profiles(id),
    publication_id bigint not null references social_publications(id),
    network varchar(40) not null,
    mention_type varchar(40) not null,
    mention_text varchar(180) not null,
    estimated_reach bigint not null default 0,
    engagement_rate decimal(10, 4) not null default 0,
    mentioned_at timestamp not null,
    created_at timestamp not null default current_timestamp,
    unique (publication_id, influencer_profile_id, mention_type)
);

create index idx_influencer_mentions_competitor
    on competitor_influencer_mentions (competitor_profile_id, mentioned_at desc);

create index idx_influencer_mentions_influencer
    on competitor_influencer_mentions (influencer_profile_id, mentioned_at desc);
