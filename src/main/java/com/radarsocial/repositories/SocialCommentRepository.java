package com.radarsocial.repositories;

import com.radarsocial.models.CommentCategory;
import com.radarsocial.models.CommentProcessingStatus;
import com.radarsocial.models.DemandRankingItem;
import com.radarsocial.models.NegativeThemeInsight;
import com.radarsocial.models.SentimentDistributionItem;
import com.radarsocial.models.SentimentAlert;
import com.radarsocial.models.SentimentAlertPreference;
import com.radarsocial.models.SentimentHighlight;
import com.radarsocial.models.SentimentLabel;
import com.radarsocial.models.SentimentTrendPoint;
import com.radarsocial.models.SocialComment;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class SocialCommentRepository {

    private final JdbcClient jdbcClient;

    public SocialCommentRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public SocialComment save(long publicationId, String authorHandle, String text, CommentCategory category, String demandTerm) {
        jdbcClient.sql("""
                        insert into social_comments (publication_id, author_handle, text, category, demand_term)
                        values (:publicationId, :authorHandle, :text, :category, :demandTerm)
                        """)
                .param("publicationId", publicationId)
                .param("authorHandle", authorHandle)
                .param("text", text)
                .param("category", category.name())
                .param("demandTerm", demandTerm)
                .update();

        return jdbcClient.sql("select * from social_comments where publication_id = :publicationId order by id desc limit 1")
                .param("publicationId", publicationId)
                .query(this::map)
                .single();
    }

    public List<SocialComment> recent(int limit) {
        return jdbcClient.sql("select * from social_comments order by captured_at desc limit :limit")
                .param("limit", limit)
                .query(this::map)
                .list();
    }

    public Optional<SocialComment> findById(long id) {
        return jdbcClient.sql("select * from social_comments where id = :id")
                .param("id", id)
                .query(this::map)
                .optional();
    }

    public SocialComment updateSentiment(long id, SentimentLabel sentiment, int score, String language, String negativeTheme) {
        jdbcClient.sql("""
                        update social_comments
                        set sentiment = :sentiment,
                            sentiment_score = :score,
                            sentiment_language = :language,
                            negative_theme = :negativeTheme,
                            processing_status = 'PROCESSED',
                            sentiment_processed_at = current_timestamp
                        where id = :id
                        """)
                .param("sentiment", sentiment.name())
                .param("score", score)
                .param("language", language)
                .param("negativeTheme", negativeTheme)
                .param("id", id)
                .update();

        return findById(id).orElseThrow(() -> new IllegalStateException("Updated comment was not found"));
    }

    public List<DemandRankingItem> demandRanking(int limit) {
        return jdbcClient.sql("""
                        select demand_term, count(*) mentions
                        from social_comments
                        where demand_term is not null
                        group by demand_term
                        order by mentions desc, demand_term
                        limit :limit
                        """)
                .param("limit", limit)
                .query((rs, rowNum) -> new DemandRankingItem(rs.getString("demand_term"), rs.getLong("mentions")))
                .list();
    }

    public List<SentimentDistributionItem> sentimentDistribution(int days) {
        return jdbcClient.sql("""
                        select mp.handle profile_handle, sc.sentiment, count(*) total
                        from social_comments sc
                        join social_publications sp on sp.id = sc.publication_id
                        join monitored_profiles mp on mp.id = sp.profile_id
                        where sc.captured_at >= dateadd('day', -:days, current_timestamp)
                        group by mp.handle, sc.sentiment
                        order by mp.handle, sc.sentiment
                        """)
                .param("days", days)
                .query((rs, rowNum) -> new SentimentDistributionItem(
                        rs.getString("profile_handle"),
                        SentimentLabel.valueOf(rs.getString("sentiment")),
                        rs.getLong("total")
                ))
                .list();
    }

    public List<NegativeThemeInsight> negativeThemes(int days, int limit) {
        return jdbcClient.sql("""
                        select mp.handle profile_handle, sc.negative_theme, count(*) mentions, min(sc.text) example
                        from social_comments sc
                        join social_publications sp on sp.id = sc.publication_id
                        join monitored_profiles mp on mp.id = sp.profile_id
                        where sc.captured_at >= dateadd('day', -:days, current_timestamp)
                          and sc.sentiment = 'NEGATIVE'
                          and sc.negative_theme is not null
                        group by mp.handle, sc.negative_theme
                        order by mentions desc, mp.handle, sc.negative_theme
                        limit :limit
                        """)
                .param("days", days)
                .param("limit", limit)
                .query((rs, rowNum) -> new NegativeThemeInsight(
                        rs.getString("profile_handle"),
                        rs.getString("negative_theme"),
                        rs.getLong("mentions"),
                        rs.getString("example")
                ))
                .list();
    }

    public List<SentimentTrendPoint> sentimentTrend(int days) {
        return jdbcClient.sql("""
                        select mp.handle profile_handle,
                               cast(sc.captured_at as date) sentiment_day,
                               sum(case when sc.sentiment = 'POSITIVE' then 1 else 0 end) positive,
                               sum(case when sc.sentiment = 'NEUTRAL' then 1 else 0 end) neutral,
                               sum(case when sc.sentiment = 'NEGATIVE' then 1 else 0 end) negative
                        from social_comments sc
                        join social_publications sp on sp.id = sc.publication_id
                        join monitored_profiles mp on mp.id = sp.profile_id
                        where sc.captured_at >= dateadd('day', -:days, current_timestamp)
                        group by mp.handle, cast(sc.captured_at as date)
                        order by sentiment_day, mp.handle
                        """)
                .param("days", days)
                .query((rs, rowNum) -> new SentimentTrendPoint(
                        rs.getString("profile_handle"),
                        rs.getObject("sentiment_day", LocalDate.class),
                        rs.getLong("positive"),
                        rs.getLong("neutral"),
                        rs.getLong("negative")
                ))
                .list();
    }

    public List<SentimentHighlight> weeklyHighlights(int limit) {
        return jdbcClient.sql("""
                        select mp.handle profile_handle,
                               sc.author_handle,
                               sc.sentiment,
                               sc.sentiment_score,
                               sc.text
                        from social_comments sc
                        join social_publications sp on sp.id = sc.publication_id
                        join monitored_profiles mp on mp.id = sp.profile_id
                        where sc.captured_at >= dateadd('day', -7, current_timestamp)
                          and sc.sentiment in ('POSITIVE', 'NEGATIVE')
                        order by abs(sc.sentiment_score) desc, sc.captured_at desc
                        limit :limit
                        """)
                .param("limit", limit)
                .query((rs, rowNum) -> new SentimentHighlight(
                        rs.getString("profile_handle"),
                        rs.getString("author_handle"),
                        SentimentLabel.valueOf(rs.getString("sentiment")),
                        rs.getInt("sentiment_score"),
                        rs.getString("text")
                ))
                .list();
    }

    public Optional<Long> profileIdForComment(long commentId) {
        return jdbcClient.sql("""
                        select sp.profile_id
                        from social_comments sc
                        join social_publications sp on sp.id = sc.publication_id
                        where sc.id = :commentId
                        """)
                .param("commentId", commentId)
                .query(Long.class)
                .optional();
    }

    public SentimentAlertPreference preference(long accountId) {
        return jdbcClient.sql("select * from sentiment_alert_preferences where account_id = :accountId")
                .param("accountId", accountId)
                .query(this::mapPreference)
                .single();
    }

    public SentimentAlertPreference savePreference(long accountId, int negativeThresholdPercent, boolean enabled) {
        jdbcClient.sql("""
                        merge into sentiment_alert_preferences (
                            account_id, negative_threshold_percent, enabled, updated_at
                        )
                        key (account_id)
                        values (
                            :accountId, :negativeThresholdPercent, :enabled, current_timestamp
                        )
                        """)
                .param("accountId", accountId)
                .param("negativeThresholdPercent", negativeThresholdPercent)
                .param("enabled", enabled)
                .update();
        return preference(accountId);
    }

    public SentimentWindowStats sentimentWindowStats(long profileId, int days) {
        return jdbcClient.sql("""
                        select count(*) total,
                               sum(case when sc.sentiment = 'NEGATIVE' then 1 else 0 end) negative
                        from social_comments sc
                        join social_publications sp on sp.id = sc.publication_id
                        where sp.profile_id = :profileId
                          and sc.captured_at >= dateadd('day', -:days, current_timestamp)
                          and sc.processing_status = 'PROCESSED'
                        """)
                .param("profileId", profileId)
                .param("days", days)
                .query((rs, rowNum) -> new SentimentWindowStats(rs.getInt("total"), rs.getInt("negative")))
                .single();
    }

    public boolean hasRecentSentimentAlert(long profileId, int days) {
        return jdbcClient.sql("""
                        select count(*) from sentiment_alerts
                        where profile_id = :profileId
                          and created_at >= dateadd('day', -:days, current_timestamp)
                        """)
                .param("profileId", profileId)
                .param("days", days)
                .query(Integer.class)
                .single() > 0;
    }

    public SentimentAlert saveSentimentAlert(long profileId, int negativePercent, int thresholdPercent,
                                             int totalComments, String title, String message) {
        jdbcClient.sql("""
                        insert into sentiment_alerts (
                            profile_id, negative_percent, threshold_percent, total_comments, title, message
                        )
                        values (
                            :profileId, :negativePercent, :thresholdPercent, :totalComments, :title, :message
                        )
                        """)
                .param("profileId", profileId)
                .param("negativePercent", negativePercent)
                .param("thresholdPercent", thresholdPercent)
                .param("totalComments", totalComments)
                .param("title", title)
                .param("message", message)
                .update();

        return jdbcClient.sql("""
                        select * from sentiment_alerts
                        where profile_id = :profileId
                        order by id desc
                        limit 1
                        """)
                .param("profileId", profileId)
                .query(this::mapSentimentAlert)
                .single();
    }

    public List<SentimentAlert> recentSentimentAlerts(int limit) {
        return jdbcClient.sql("""
                        select * from sentiment_alerts
                        order by created_at desc
                        limit :limit
                        """)
                .param("limit", limit)
                .query(this::mapSentimentAlert)
                .list();
    }

    private SocialComment map(ResultSet rs, int rowNum) throws SQLException {
        return new SocialComment(
                rs.getLong("id"),
                rs.getLong("publication_id"),
                rs.getString("author_handle"),
                rs.getString("text"),
                CommentCategory.valueOf(rs.getString("category")),
                rs.getString("demand_term"),
                SentimentLabel.valueOf(rs.getString("sentiment")),
                rs.getInt("sentiment_score"),
                rs.getString("sentiment_language"),
                rs.getString("negative_theme"),
                CommentProcessingStatus.valueOf(rs.getString("processing_status")),
                rs.getObject("sentiment_processed_at", OffsetDateTime.class),
                rs.getObject("captured_at", OffsetDateTime.class)
        );
    }

    private SentimentAlertPreference mapPreference(ResultSet rs, int rowNum) throws SQLException {
        return new SentimentAlertPreference(
                rs.getLong("account_id"),
                rs.getInt("negative_threshold_percent"),
                rs.getBoolean("enabled"),
                rs.getObject("updated_at", OffsetDateTime.class)
        );
    }

    private SentimentAlert mapSentimentAlert(ResultSet rs, int rowNum) throws SQLException {
        return new SentimentAlert(
                rs.getLong("id"),
                rs.getLong("profile_id"),
                rs.getInt("negative_percent"),
                rs.getInt("threshold_percent"),
                rs.getInt("total_comments"),
                rs.getString("title"),
                rs.getString("message"),
                rs.getObject("created_at", OffsetDateTime.class)
        );
    }

    public record SentimentWindowStats(int total, int negative) {
    }
}
