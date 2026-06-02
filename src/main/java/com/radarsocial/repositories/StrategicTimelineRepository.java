package com.radarsocial.repositories;

import com.radarsocial.models.StrategicTimelineExport;
import com.radarsocial.models.StrategicTimelineSourceEvent;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class StrategicTimelineRepository {

    private final JdbcClient jdbcClient;

    public StrategicTimelineRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public List<StrategicTimelineSourceEvent> collectedEvents(OffsetDateTime since, OffsetDateTime until, String profileHandle) {
        return jdbcClient.sql("""
                        select mp.handle as profile_handle,
                               'PUBLICATION' as source_type,
                               p.id as source_id,
                               p.intent_tag as primary_type,
                               p.text as text,
                               p.metadata_json as metadata_json,
                               p.published_at as occurred_at
                        from social_publications p
                        join monitored_profiles mp on mp.id = p.profile_id
                        where p.published_at >= :since
                          and p.published_at <= :until
                          and (:profileHandle is null or lower(mp.handle) = lower(:profileHandle))
                        union all
                        select mp.handle as profile_handle,
                               'PROFILE_DIFF' as source_type,
                               d.id as source_id,
                               d.change_type as primary_type,
                               d.annotation as text,
                               coalesce(d.after_value, d.before_value, '') as metadata_json,
                               d.created_at as occurred_at
                        from profile_snapshot_diffs d
                        join monitored_profiles mp on mp.id = d.profile_id
                        where d.created_at >= :since
                          and d.created_at <= :until
                          and (:profileHandle is null or lower(mp.handle) = lower(:profileHandle))
                        order by occurred_at desc
                        """)
                .param("since", since)
                .param("until", until)
                .param("profileHandle", blankToNull(profileHandle))
                .query(this::mapSourceEvent)
                .list();
    }

    public int retentionDays() {
        return jdbcClient.sql("""
                        select q.limit_value
                        from account_subscriptions s
                        join plan_quotas q on q.plan_code = s.plan_code
                        where s.account_id = 1 and q.resource = 'HISTORY_DAYS'
                        """)
                .query(Integer.class)
                .single();
    }

    public StrategicTimelineExport saveExport(String profileHandle, String signalType, OffsetDateTime periodStart,
                                              OffsetDateTime periodEnd, String title, String htmlReport) {
        jdbcClient.sql("""
                        insert into strategic_timeline_exports (
                            profile_handle, signal_type, period_start, period_end, title, html_report
                        )
                        values (:profileHandle, :signalType, :periodStart, :periodEnd, :title, :htmlReport)
                        """)
                .param("profileHandle", blankToNull(profileHandle))
                .param("signalType", blankToNull(signalType))
                .param("periodStart", periodStart)
                .param("periodEnd", periodEnd)
                .param("title", title)
                .param("htmlReport", htmlReport)
                .update();
        return latestExport().orElseThrow(() -> new IllegalStateException("Saved export was not found"));
    }

    public List<StrategicTimelineExport> recentExports(int limit) {
        return jdbcClient.sql("""
                        select * from strategic_timeline_exports
                        order by created_at desc, id desc
                        limit :limit
                        """)
                .param("limit", limit)
                .query(this::mapExport)
                .list();
    }

    public Optional<StrategicTimelineExport> findExport(long id) {
        return jdbcClient.sql("select * from strategic_timeline_exports where id = :id")
                .param("id", id)
                .query(this::mapExport)
                .optional();
    }

    private Optional<StrategicTimelineExport> latestExport() {
        return jdbcClient.sql("""
                        select * from strategic_timeline_exports
                        order by id desc
                        limit 1
                        """)
                .query(this::mapExport)
                .optional();
    }

    private StrategicTimelineSourceEvent mapSourceEvent(ResultSet rs, int rowNum) throws SQLException {
        return new StrategicTimelineSourceEvent(
                rs.getString("profile_handle"),
                rs.getString("source_type"),
                rs.getLong("source_id"),
                rs.getString("primary_type"),
                rs.getString("text"),
                rs.getString("metadata_json"),
                rs.getObject("occurred_at", OffsetDateTime.class)
        );
    }

    private StrategicTimelineExport mapExport(ResultSet rs, int rowNum) throws SQLException {
        return new StrategicTimelineExport(
                rs.getLong("id"),
                rs.getString("profile_handle"),
                rs.getString("signal_type"),
                rs.getObject("period_start", OffsetDateTime.class),
                rs.getObject("period_end", OffsetDateTime.class),
                rs.getString("title"),
                rs.getString("html_report"),
                rs.getObject("created_at", OffsetDateTime.class)
        );
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim().replaceFirst("^@", "");
    }
}
