create table profile_briefings (
    id bigint auto_increment primary key,
    account_id bigint not null,
    own_account_id bigint null,
    niche varchar(500) not null,
    primary_goal varchar(500) not null,
    offer_destination varchar(1000) not null,
    audience text not null,
    voice_positioning text not null,
    editorial_pillars text not null,
    restrictions text not null,
    updated_at timestamp not null default current_timestamp on update current_timestamp,
    unique (account_id, own_account_id)
);

create table ai_credit_wallets (
    account_id bigint primary key,
    balance int not null default 30,
    updated_at timestamp not null default current_timestamp on update current_timestamp
);

create table ai_generations (
    id bigint auto_increment primary key,
    account_id bigint not null,
    idempotency_key varchar(100) not null,
    generation_type varchar(40) not null,
    cost_credits int not null,
    status varchar(20) not null,
    prompt_context text not null,
    result_text text null,
    provider_cost_usd decimal(12,6) null,
    error_message varchar(500) null,
    created_at timestamp not null default current_timestamp,
    completed_at timestamp null,
    unique (account_id, idempotency_key)
);

create table ai_credit_ledger (
    id bigint auto_increment primary key,
    account_id bigint not null,
    generation_id bigint null,
    amount int not null,
    reason varchar(40) not null,
    created_at timestamp not null default current_timestamp
);
