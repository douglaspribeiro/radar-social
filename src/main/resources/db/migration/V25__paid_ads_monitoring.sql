create table paid_ads (
    id bigint auto_increment primary key,
    profile_id bigint not null references monitored_profiles(id),
    source varchar(40) not null,
    external_id varchar(180) not null,
    creative_url varchar(1000),
    headline varchar(220) not null,
    body text not null,
    call_to_action varchar(120) not null,
    landing_url varchar(1000),
    format varchar(40) not null,
    positioning varchar(300) not null,
    offer varchar(220) not null,
    visible_targeting varchar(300) not null,
    first_seen_at timestamp not null,
    last_seen_at timestamp not null,
    active boolean not null default true,
    created_at timestamp not null default current_timestamp,
    unique (source, external_id)
);

create table paid_ad_alerts (
    id bigint auto_increment primary key,
    ad_id bigint not null references paid_ads(id),
    title varchar(180) not null,
    message varchar(500) not null,
    created_at timestamp not null default current_timestamp
);

create index idx_paid_ads_profile_seen
    on paid_ads (profile_id, last_seen_at desc);

create index idx_paid_ads_gallery
    on paid_ads (source, format, first_seen_at desc);
