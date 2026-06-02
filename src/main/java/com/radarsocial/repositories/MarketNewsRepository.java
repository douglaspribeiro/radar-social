package com.radarsocial.repositories;

import com.radarsocial.models.MarketNewsEventType;
import com.radarsocial.models.MarketNewsItem;
import com.radarsocial.models.MarketNewsSource;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class MarketNewsRepository {

    private final JdbcClient jdbcClient;

    public MarketNewsRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public MarketNewsSource saveSource(MarketNewsSource source) {
        jdbcClient.sql("""
                        insert into market_news_sources (account_id, name, source_url, keywords, active)
                        values (:accountId, :name, :sourceUrl, :keywords, :active)
                        """)
                .param("accountId", source.accountId())
                .param("name", source.name())
                .param("sourceUrl", source.sourceUrl())
                .param("keywords", source.keywords())
                .param("active", source.active())
                .update();
        return jdbcClient.sql("select * from market_news_sources where account_id = :accountId order by id desc limit 1")
                .param("accountId", source.accountId())
                .query(this::mapSource)
                .single();
    }

    public List<MarketNewsSource> sources(long accountId) {
        return jdbcClient.sql("select * from market_news_sources where account_id = :accountId order by created_at desc")
                .param("accountId", accountId)
                .query(this::mapSource)
                .list();
    }

    public Optional<MarketNewsItem> findByExternalId(String externalId) {
        return jdbcClient.sql("select * from market_news_items where external_id = :externalId")
                .param("externalId", externalId)
                .query(this::mapItem)
                .optional();
    }

    public MarketNewsItem saveItem(MarketNewsItem item) {
        jdbcClient.sql("""
                        insert into market_news_items (
                            source_id, external_id, title, url, source_name, event_type,
                            relevance_score, summary_bullets, published_at
                        )
                        values (
                            :sourceId, :externalId, :title, :url, :sourceName, :eventType,
                            :relevanceScore, :summaryBullets, :publishedAt
                        )
                        """)
                .param("sourceId", item.sourceId())
                .param("externalId", item.externalId())
                .param("title", item.title())
                .param("url", item.url())
                .param("sourceName", item.sourceName())
                .param("eventType", item.eventType().name())
                .param("relevanceScore", item.relevanceScore())
                .param("summaryBullets", item.summaryBullets())
                .param("publishedAt", item.publishedAt())
                .update();
        return findByExternalId(item.externalId()).orElseThrow();
    }

    public List<MarketNewsItem> feed(MarketNewsEventType eventType, int limit) {
        return jdbcClient.sql("""
                        select * from market_news_items
                        where (:eventType is null or event_type = :eventType)
                        order by relevance_score desc, published_at desc
                        limit :limit
                        """)
                .param("eventType", eventType == null ? null : eventType.name())
                .param("limit", limit)
                .query(this::mapItem)
                .list();
    }

    private MarketNewsSource mapSource(ResultSet rs, int rowNum) throws SQLException {
        return new MarketNewsSource(
                rs.getLong("id"),
                rs.getLong("account_id"),
                rs.getString("name"),
                rs.getString("source_url"),
                rs.getString("keywords"),
                rs.getBoolean("active"),
                rs.getObject("created_at", OffsetDateTime.class)
        );
    }

    private MarketNewsItem mapItem(ResultSet rs, int rowNum) throws SQLException {
        return new MarketNewsItem(
                rs.getLong("id"),
                (Long) rs.getObject("source_id"),
                rs.getString("external_id"),
                rs.getString("title"),
                rs.getString("url"),
                rs.getString("source_name"),
                MarketNewsEventType.valueOf(rs.getString("event_type")),
                rs.getDouble("relevance_score"),
                rs.getString("summary_bullets"),
                rs.getObject("published_at", OffsetDateTime.class),
                rs.getObject("captured_at", OffsetDateTime.class)
        );
    }
}
