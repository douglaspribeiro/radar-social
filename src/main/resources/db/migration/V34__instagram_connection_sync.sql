alter table own_social_accounts
    add column instagram_user_id varchar(80) null,
    add column last_synced_at timestamp null,
    add column sync_error varchar(500) null;
