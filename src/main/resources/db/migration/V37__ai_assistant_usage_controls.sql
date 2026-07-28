alter table ai_generations add column parent_generation_id bigint null;
create index idx_ai_generations_account_created on ai_generations (account_id, created_at);
