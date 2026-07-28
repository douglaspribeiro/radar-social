create table referral_links (
    account_id bigint primary key,
    code varchar(120) not null unique,
    created_at timestamp not null default current_timestamp
);

create table referrals (
    id bigint auto_increment primary key,
    referrer_account_id bigint not null,
    referral_code varchar(120) not null,
    referred_email varchar(254) not null,
    status varchar(40) not null,
    payment_id varchar(160),
    created_at timestamp not null default current_timestamp
);

create table referral_credits (
    id bigint auto_increment primary key,
    account_id bigint not null,
    referral_id bigint not null references referrals(id),
    months int not null,
    redeemed boolean not null default false,
    created_at timestamp not null default current_timestamp,
    unique (referral_id)
);

create index idx_referrals_referrer
    on referrals (referrer_account_id, created_at desc);

create index idx_referrals_email
    on referrals (referred_email);

