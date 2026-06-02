package com.radarsocial.repositories;

import com.radarsocial.models.CommentCategory;
import com.radarsocial.models.DemandRankingItem;
import com.radarsocial.models.SocialComment;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;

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

    private SocialComment map(ResultSet rs, int rowNum) throws SQLException {
        return new SocialComment(
                rs.getLong("id"),
                rs.getLong("publication_id"),
                rs.getString("author_handle"),
                rs.getString("text"),
                CommentCategory.valueOf(rs.getString("category")),
                rs.getString("demand_term"),
                rs.getObject("captured_at", OffsetDateTime.class)
        );
    }
}

