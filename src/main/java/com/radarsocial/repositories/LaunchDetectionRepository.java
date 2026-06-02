package com.radarsocial.repositories;

import com.radarsocial.models.LaunchDetection;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class LaunchDetectionRepository {

    private final JdbcClient jdbcClient;

    public LaunchDetectionRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public Optional<LaunchDetection> findByPublication(long publicationId) {
        return jdbcClient.sql("select * from launch_detections where publication_id = :publicationId")
                .param("publicationId", publicationId)
                .query(this::map)
                .optional();
    }

    public LaunchDetection save(long publicationId, long profileId, String matchedSignal, int urgencyScore) {
        jdbcClient.sql("""
                        insert into launch_detections (publication_id, profile_id, matched_signal, urgency_score)
                        values (:publicationId, :profileId, :matchedSignal, :urgencyScore)
                        """)
                .param("publicationId", publicationId)
                .param("profileId", profileId)
                .param("matchedSignal", matchedSignal)
                .param("urgencyScore", urgencyScore)
                .update();
        return findByPublication(publicationId).orElseThrow();
    }

    public void feedback(long detectionId, String feedback) {
        jdbcClient.sql("update launch_detections set feedback = :feedback where id = :id")
                .param("feedback", feedback)
                .param("id", detectionId)
                .update();
    }

    public List<LaunchDetection> recent() {
        return jdbcClient.sql("select * from launch_detections order by detected_at desc limit 30")
                .query(this::map)
                .list();
    }

    private LaunchDetection map(ResultSet rs, int rowNum) throws SQLException {
        return new LaunchDetection(
                rs.getLong("id"),
                rs.getLong("publication_id"),
                rs.getLong("profile_id"),
                rs.getString("matched_signal"),
                rs.getInt("urgency_score"),
                rs.getString("feedback"),
                rs.getObject("detected_at", OffsetDateTime.class)
        );
    }
}

