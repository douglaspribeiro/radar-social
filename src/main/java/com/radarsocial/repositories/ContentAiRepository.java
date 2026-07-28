package com.radarsocial.repositories;

import com.radarsocial.models.ProfileBriefingRequest;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.util.Map;

@Repository
public class ContentAiRepository {
    private final JdbcClient jdbc;
    public ContentAiRepository(JdbcClient jdbc) { this.jdbc = jdbc; }
    public void saveBriefing(long accountId, ProfileBriefingRequest b) {
        jdbc.sql("insert into profile_briefings (account_id,own_account_id,niche,primary_goal,offer_destination,audience,voice_positioning,editorial_pillars,restrictions) values (:a,:o,:n,:g,:d,:u,:v,:p,:r) on duplicate key update niche=values(niche),primary_goal=values(primary_goal),offer_destination=values(offer_destination),audience=values(audience),voice_positioning=values(voice_positioning),editorial_pillars=values(editorial_pillars),restrictions=values(restrictions)")
                .param("a",accountId).param("o",b.ownAccountId()).param("n",b.niche()).param("g",b.primaryGoal()).param("d",b.offerDestination()).param("u",b.audience()).param("v",b.voicePositioning()).param("p",b.editorialPillars()).param("r",b.restrictions()).update();
    }
    public Map<String,Object> briefing(long accountId) { return jdbc.sql("select * from profile_briefings where account_id=:a order by updated_at desc limit 1").param("a",accountId).query().singleRow(); }
    public int balance(long accountId) { jdbc.sql("insert ignore into ai_credit_wallets(account_id) values(:a)").param("a",accountId).update(); return jdbc.sql("select balance from ai_credit_wallets where account_id=:a").param("a",accountId).query(Integer.class).single(); }
    public long createPending(long accountId, String key, String type, int cost, String prompt) {
        jdbc.sql("insert into ai_generations(account_id,idempotency_key,generation_type,cost_credits,status,prompt_context) values(:a,:k,:t,:c,'PENDING',:p)")
                .param("a",accountId).param("k",key).param("t",type).param("c",cost).param("p",prompt).update();
        return jdbc.sql("select id from ai_generations where account_id=:a and idempotency_key=:k").param("a",accountId).param("k",key).query(Long.class).single();
    }
    public int debit(long accountId, int cost) { return jdbc.sql("update ai_credit_wallets set balance=balance-:c where account_id=:a and balance>=:c").param("a",accountId).param("c",cost).update(); }
    public void ledger(long accountId, long generationId, int amount, String reason) { jdbc.sql("insert into ai_credit_ledger(account_id,generation_id,amount,reason) values(:a,:g,:n,:r)").param("a",accountId).param("g",generationId).param("n",amount).param("r",reason).update(); }
    public void complete(long accountId, long generationId, String result) { jdbc.sql("update ai_generations set status='COMPLETED', result_text=:r, completed_at=current_timestamp where id=:g and account_id=:a and status='PENDING'").param("a",accountId).param("g",generationId).param("r",result).update(); }
    public java.util.List<java.util.Map<String,Object>> history(long accountId) { return jdbc.sql("select id,generation_type,cost_credits,status,result_text,created_at from ai_generations where account_id=:a order by id desc limit 20").param("a",accountId).query().listOfRows(); }
    public int creditsUsedToday(long accountId) { Integer value=jdbc.sql("select coalesce(sum(cost_credits),0) from ai_generations where account_id=:a and status in ('PENDING','COMPLETED') and created_at >= current_date").param("a",accountId).query(Integer.class).single(); return value==null?0:value; }
    public java.util.List<java.util.Map<String,Object>> instagramContext(long accountId) { return jdbc.sql("select a.profile_handle, count(p.id) posts, min(p.published_at) first_post, max(p.published_at) last_post, avg(cast(json_unquote(json_extract(p.metadata_json,'$.likes')) as decimal(12,2))) avg_likes, avg(cast(json_unquote(json_extract(p.metadata_json,'$.comments')) as decimal(12,2))) avg_comments, max(cast(json_unquote(json_extract(p.metadata_json,'$.reach')) as decimal(12,2))) max_reach from own_social_accounts a left join own_social_publications p on p.own_account_id=a.id where a.account_id=:a and a.network='INSTAGRAM' group by a.id,a.profile_handle").param("a",accountId).query().listOfRows(); }
}
