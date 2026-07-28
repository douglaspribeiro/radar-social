create table referral_incentive_emails (
    id bigint auto_increment primary key,
    account_id bigint not null,
    recipient varchar(254) not null,
    status varchar(40) not null,
    created_at timestamp not null default current_timestamp,
    unique (account_id)
);

