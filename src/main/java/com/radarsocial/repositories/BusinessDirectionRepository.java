package com.radarsocial.repositories;

import com.radarsocial.models.BusinessDirectionSignal;
import com.radarsocial.models.IntentTag;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class BusinessDirectionRepository {

    private final JdbcClient jdbcClient;

    public BusinessDirectionRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public Optional<BusinessDirectionSignal> findByPublication(long publicationId) {
        return jdbcClient.sql("select * from business_direction_signals where publication_id = :publicationId")
                .param("publicationId", publicationId)
                .query(this::map)
                .optional();
    }

    public BusinessDirectionSignal save(long publicationId, long profileId, IntentTag intentTag, String narrative, String tone, String focusArea, LocalDate weekStart) {
        jdbcClient.sql("""
                        insert into business_direction_signals (
                            publication_id, profile_id, intent_tag, narrative, tone, focus_area, week_start
                        )
                        values (:publicationId, :profileId, :intentTag, :narrative, :tone, :focusArea, :weekStart)
                        """)
                .param("publicationId", publicationId)
                .param("profileId", profileId)
                .param("intentTag", intentTag.name())
                .param("narrative", narrative)
                .param("tone", tone)
                .param("focusArea", focusArea)
                .param("weekStart", weekStart)
                .update();
        return findByPublication(publicationId).orElseThrow();
    }

    public List<BusinessDirectionSignal> recent(int limit) {
        return jdbcClient.sql("""
                        select * from business_direction_signals
                        order by week_start desc, created_at desc
                        limit :limit
                        """)
                .param("limit", limit)
                .query(this::map)
                .list();
    }

    public List<BusinessDirectionSignal> forWeek(LocalDate weekStart) {
        return jdbcClient.sql("""
                        select * from business_direction_signals
                        where week_start = :weekStart
                        order by created_at desc
                        """)
                .param("weekStart", weekStart)
                .query(this::map)
                .list();
    }

    private BusinessDirectionSignal map(ResultSet rs, int rowNum) throws SQLException {
        return new BusinessDirectionSignal(
                rs.getLong("id"),
                rs.getLong("publication_id"),
                rs.getLong("profile_id"),
                IntentTag.valueOf(rs.getString("intent_tag")),
                rs.getString("narrative"),
                rs.getString("tone"),
                rs.getString("focus_area"),
                rs.getObject("week_start", LocalDate.class),
                rs.getObject("created_at", OffsetDateTime.class)
        );
    }
}
