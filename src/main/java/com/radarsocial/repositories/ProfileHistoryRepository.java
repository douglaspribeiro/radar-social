package com.radarsocial.repositories;

import com.radarsocial.models.ProfileSnapshot;
import com.radarsocial.models.ProfileSnapshotDiff;
import com.radarsocial.models.ProfileTimelineItem;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class ProfileHistoryRepository {

    private final JdbcClient jdbcClient;

    public ProfileHistoryRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public ProfileSnapshot saveSnapshot(long profileId, String bio, String avatarUrl, int postCount, BigDecimal averageEngagement) {
        jdbcClient.sql("""
                        insert into profile_snapshots (profile_id, bio, avatar_url, post_count, average_engagement)
                        values (:profileId, :bio, :avatarUrl, :postCount, :averageEngagement)
                        """)
                .param("profileId", profileId)
                .param("bio", bio)
                .param("avatarUrl", avatarUrl)
                .param("postCount", postCount)
                .param("averageEngagement", averageEngagement)
                .update();

        return latestSnapshot(profileId).orElseThrow();
    }

    public Optional<ProfileSnapshot> latestSnapshot(long profileId) {
        return jdbcClient.sql("""
                        select * from profile_snapshots
                        where profile_id = :profileId
                        order by captured_at desc, id desc
                        limit 1
                        """)
                .param("profileId", profileId)
                .query(this::mapSnapshot)
                .optional();
    }

    public void saveDiff(long profileId, long snapshotId, String changeType, String beforeValue, String afterValue, String annotation) {
        jdbcClient.sql("""
                        insert into profile_snapshot_diffs (
                            profile_id, snapshot_id, change_type, before_value, after_value, annotation
                        )
                        values (:profileId, :snapshotId, :changeType, :beforeValue, :afterValue, :annotation)
                        """)
                .param("profileId", profileId)
                .param("snapshotId", snapshotId)
                .param("changeType", changeType)
                .param("beforeValue", beforeValue)
                .param("afterValue", afterValue)
                .param("annotation", annotation)
                .update();
    }

    public List<ProfileTimelineItem> timeline(int limit) {
        return jdbcClient.sql("""
                        select mp.handle profile_handle, d.*
                        from profile_snapshot_diffs d
                        join monitored_profiles mp on mp.id = d.profile_id
                        order by d.created_at desc
                        limit :limit
                        """)
                .param("limit", limit)
                .query((rs, rowNum) -> new ProfileTimelineItem(
                        rs.getString("profile_handle"),
                        rs.getString("change_type"),
                        rs.getString("before_value"),
                        rs.getString("after_value"),
                        rs.getString("annotation"),
                        rs.getObject("created_at", OffsetDateTime.class)
                ))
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

    public void pruneOlderThan(int days) {
        jdbcClient.sql("""
                        delete from profile_snapshot_diffs
                        where created_at < dateadd('day', -:days, current_timestamp)
                        """)
                .param("days", days)
                .update();
        jdbcClient.sql("""
                        delete from profile_snapshots
                        where captured_at < dateadd('day', -:days, current_timestamp)
                        """)
                .param("days", days)
                .update();
    }

    private ProfileSnapshot mapSnapshot(ResultSet rs, int rowNum) throws SQLException {
        return new ProfileSnapshot(
                rs.getLong("id"),
                rs.getLong("profile_id"),
                rs.getString("bio"),
                rs.getString("avatar_url"),
                rs.getInt("post_count"),
                rs.getBigDecimal("average_engagement"),
                rs.getObject("captured_at", OffsetDateTime.class)
        );
    }
}
