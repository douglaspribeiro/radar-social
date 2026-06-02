package com.radarsocial.repositories;

import com.radarsocial.models.OnboardingProgress;
import com.radarsocial.models.OnboardingStep;
import com.radarsocial.models.SocialNetwork;
import com.radarsocial.models.SuggestedCompetitor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class OnboardingRepository {

    private final JdbcClient jdbcClient;

    public OnboardingRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public OnboardingProgress findOrCreate(long accountId) {
        return find(accountId).orElseGet(() -> {
            jdbcClient.sql("""
                            insert into onboarding_progress (account_id, step)
                            values (:accountId, :step)
                            """)
                    .param("accountId", accountId)
                    .param("step", OnboardingStep.NICHE.name())
                    .update();
            return find(accountId).orElseThrow();
        });
    }

    public Optional<OnboardingProgress> find(long accountId) {
        return jdbcClient.sql("select * from onboarding_progress where account_id = :accountId")
                .param("accountId", accountId)
                .query(this::mapProgress)
                .optional();
    }

    public OnboardingProgress save(OnboardingProgress progress) {
        jdbcClient.sql("""
                        merge into onboarding_progress (
                            account_id, step, niche, primary_product, selected_handles, completed, updated_at
                        )
                        key(account_id)
                        values (
                            :accountId, :step, :niche, :primaryProduct, :selectedHandles, :completed, current_timestamp
                        )
                        """)
                .param("accountId", progress.accountId())
                .param("step", progress.step().name())
                .param("niche", progress.niche())
                .param("primaryProduct", progress.primaryProduct())
                .param("selectedHandles", progress.selectedHandles())
                .param("completed", progress.completed())
                .update();
        return find(progress.accountId()).orElseThrow();
    }

    public List<SuggestedCompetitor> suggestions(String niche) {
        return jdbcClient.sql("""
                        select * from suggested_competitors
                        where lower(niche) = lower(:niche)
                        order by display_name
                        """)
                .param("niche", niche)
                .query(this::mapSuggestion)
                .list();
    }

    public void queueFirstInsight(long accountId) {
        jdbcClient.sql("""
                        merge into first_insight_jobs (account_id, due_at, status)
                        key(account_id)
                        values (:accountId, dateadd('hour', 24, current_timestamp), 'queued')
                        """)
                .param("accountId", accountId)
                .update();
    }

    private OnboardingProgress mapProgress(ResultSet rs, int rowNum) throws SQLException {
        return new OnboardingProgress(
                rs.getLong("account_id"),
                OnboardingStep.valueOf(rs.getString("step")),
                rs.getString("niche"),
                rs.getString("primary_product"),
                rs.getString("selected_handles"),
                rs.getBoolean("completed"),
                rs.getObject("updated_at", OffsetDateTime.class)
        );
    }

    private SuggestedCompetitor mapSuggestion(ResultSet rs, int rowNum) throws SQLException {
        return new SuggestedCompetitor(
                rs.getLong("id"),
                rs.getString("niche"),
                rs.getString("display_name"),
                rs.getString("handle"),
                SocialNetwork.valueOf(rs.getString("network")),
                rs.getString("reason")
        );
    }
}

