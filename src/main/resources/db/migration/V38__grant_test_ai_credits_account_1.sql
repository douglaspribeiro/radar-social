insert into ai_credit_wallets (account_id, balance)
values (1, 1000000)
on duplicate key update balance = balance + 1000000;

insert into ai_credit_ledger (account_id, generation_id, amount, reason)
values (1, null, 1000000, 'TEST_GRANT');
