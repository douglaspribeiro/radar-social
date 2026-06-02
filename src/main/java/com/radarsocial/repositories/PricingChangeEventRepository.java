package com.radarsocial.repositories;

import com.radarsocial.models.PricingChangeEvent;
import com.radarsocial.models.PricingSeverity;
import com.radarsocial.models.PricingSignalType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;

@Repository
public class PricingChangeEventRepository {

    private final JdbcClient jdbcClient;

    public PricingChangeEventRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public PricingChangeEvent save(
            long publicationId,
            long profileId,
            PricingSignalType signalType,
            PricingSeverity severity,
            String matchedTerm,
            String context
    ) {
        jdbcClient.sql("""
                        insert into pricing_change_events (
                            publication_id, profile_id, signal_type, severity, matched_term, context
                        )
                        values (
                            :publicationId, :profileId, :signalType, :severity, :matchedTerm, :context
                        )
                        """)
                .param("publicationId", publicationId)
                .param("profileId", profileId)
                .param("signalType", signalType.name())
                .param("severity", severity.name())
                .param("matchedTerm", matchedTerm)
                .param("context", context)
                .update();

        return jdbcClient.sql("""
                        select * from pricing_change_events
                        where publication_id = :publicationId
                        order by id desc
                        limit 1
                        """)
                .param("publicationId", publicationId)
                .query(this::map)
                .single();
    }

    public List<PricingChangeEvent> findRecent(int limit) {
        return jdbcClient.sql("""
                        select * from pricing_change_events
                        order by detected_at desc
                        limit :limit
                        """)
                .param("limit", limit)
                .query(this::map)
                .list();
    }

    private PricingChangeEvent map(ResultSet rs, int rowNum) throws SQLException {
        return new PricingChangeEvent(
                rs.getLong("id"),
                rs.getLong("publication_id"),
                rs.getLong("profile_id"),
                PricingSignalType.valueOf(rs.getString("signal_type")),
                PricingSeverity.valueOf(rs.getString("severity")),
                rs.getString("matched_term"),
                rs.getString("context"),
                rs.getObject("detected_at", OffsetDateTime.class)
        );
    }
}
