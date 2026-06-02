package com.radarsocial.repositories;

import com.radarsocial.models.ThreatScore;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class ThreatScoreRepository {

    private final JdbcClient jdbcClient;

    public ThreatScoreRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public int publicationsLastDays(long profileId, int days) {
        return jdbcClient.sql("""
                        select count(*) from social_publications
                        where profile_id = :profileId
                          and published_at >= :since
                        """)
                .param("profileId", profileId)
                .param("since", OffsetDateTime.now().minusDays(days))
                .query(Integer.class)
                .single();
    }

    public int strategicSignalsLastDays(long profileId, int days) {
        return jdbcClient.sql("""
                        select count(*) from social_publications
                        where profile_id = :profileId
                          and published_at >= :since
                          and intent_tag in ('LAUNCH', 'CAMPAIGN', 'REPOSITIONING', 'EXPANSION', 'PARTNERSHIP')
                        """)
                .param("profileId", profileId)
                .param("since", OffsetDateTime.now().minusDays(days))
                .query(Integer.class)
                .single();
    }

    public int launchSignalsLastDays(long profileId, int days) {
        return jdbcClient.sql("""
                        select count(*) from launch_detections ld
                        join social_publications sp on sp.id = ld.publication_id
                        where sp.profile_id = :profileId
                          and ld.detected_at >= :since
                        """)
                .param("profileId", profileId)
                .param("since", OffsetDateTime.now().minusDays(days))
                .query(Integer.class)
                .single();
    }

    public int hashtagSignalsLastDays(long profileId, int days) {
        return jdbcClient.sql("""
                        select count(*) from social_publications
                        where profile_id = :profileId
                          and published_at >= :since
                          and (text like '%#%' or metadata_json like '%hashtag%')
                        """)
                .param("profileId", profileId)
                .param("since", OffsetDateTime.now().minusDays(days))
                .query(Integer.class)
                .single();
    }

    public int commentSignalsLastDays(long profileId, int days) {
        return jdbcClient.sql("""
                        select count(*) from social_comments sc
                        join social_publications sp on sp.id = sc.publication_id
                        where sp.profile_id = :profileId
                          and sc.captured_at >= :since
                        """)
                .param("profileId", profileId)
                .param("since", OffsetDateTime.now().minusDays(days))
                .query(Integer.class)
                .single();
    }

    public Optional<ThreatScore> latestForProfile(long profileId) {
        return jdbcClient.sql("""
                        select s.*, mp.handle as profile_handle
                        from competitive_threat_scores s
                        join monitored_profiles mp on mp.id = s.profile_id
                        where s.profile_id = :profileId
                        order by s.calculated_at desc
                        limit 1
                        """)
                .param("profileId", profileId)
                .query(this::map)
                .optional();
    }

    public ThreatScore save(long profileId, int score, int previousScore, int delta, String riskLevel, String components) {
        jdbcClient.sql("""
                        insert into competitive_threat_scores (
                            profile_id, score, previous_score, delta, risk_level, components
                        )
                        values (:profileId, :score, :previousScore, :delta, :riskLevel, :components)
                        """)
                .param("profileId", profileId)
                .param("score", score)
                .param("previousScore", previousScore)
                .param("delta", delta)
                .param("riskLevel", riskLevel)
                .param("components", components)
                .update();
        return latestForProfile(profileId).orElseThrow();
    }

    public void recordAlert(long profileId, int score, int delta, String message) {
        jdbcClient.sql("""
                        insert into competitive_threat_alerts (profile_id, score, delta, message)
                        values (:profileId, :score, :delta, :message)
                        """)
                .param("profileId", profileId)
                .param("score", score)
                .param("delta", delta)
                .param("message", message)
                .update();
    }

    public List<ThreatScore> ranking() {
        return jdbcClient.sql("""
                        select s.*, mp.handle as profile_handle
                        from competitive_threat_scores s
                        join monitored_profiles mp on mp.id = s.profile_id
                        where s.calculated_at = (
                            select max(s2.calculated_at)
                            from competitive_threat_scores s2
                            where s2.profile_id = s.profile_id
                        )
                        order by s.score desc, s.delta desc
                        """)
                .query(this::map)
                .list();
    }

    private ThreatScore map(ResultSet rs, int rowNum) throws SQLException {
        return new ThreatScore(
                rs.getLong("id"),
                rs.getLong("profile_id"),
                rs.getString("profile_handle"),
                rs.getInt("score"),
                rs.getInt("previous_score"),
                rs.getInt("delta"),
                rs.getString("risk_level"),
                rs.getString("components"),
                rs.getObject("calculated_at", OffsetDateTime.class)
        );
    }
}
