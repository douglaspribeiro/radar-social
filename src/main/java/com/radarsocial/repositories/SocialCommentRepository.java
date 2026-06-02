package com.radarsocial.repositories;

import com.radarsocial.models.CommentCategory;
import com.radarsocial.models.CommentProcessingStatus;
import com.radarsocial.models.DemandRankingItem;
import com.radarsocial.models.NegativeThemeInsight;
import com.radarsocial.models.SentimentDistributionItem;
import com.radarsocial.models.SentimentLabel;
import com.radarsocial.models.SocialComment;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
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
}
