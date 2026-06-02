package com.radarsocial.repositories;

import com.radarsocial.models.AlertChannel;
import com.radarsocial.models.PublicationAlert;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;

@Repository
public class PublicationAlertRepository {

    private final JdbcClient jdbcClient;

    public PublicationAlertRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public PublicationAlert save(long publicationId, AlertChannel channel, String title, String message) {
        jdbcClient.sql("""
                        insert into publication_alerts (publication_id, channel, title, message)
                        values (:publicationId, :channel, :title, :message)
                        """)
                .param("publicationId", publicationId)
                .param("channel", channel.name())
                .param("title", title)
                .param("message", message)
                .update();

        return jdbcClient.sql("""
                        select * from publication_alerts
                        where publication_id = :publicationId
                        order by id desc
                        limit 1
                        """)
                .param("publicationId", publicationId)
                .query(this::map)
                .single();
    }

    public List<PublicationAlert> findRecent(int limit) {
        return jdbcClient.sql("""
                        select * from publication_alerts
                        order by created_at desc
                        limit :limit
                        """)
                .param("limit", limit)
                .query(this::map)
                .list();
    }

    private PublicationAlert map(ResultSet rs, int rowNum) throws SQLException {
        return new PublicationAlert(
                rs.getLong("id"),
                rs.getLong("publication_id"),
                AlertChannel.valueOf(rs.getString("channel")),
                rs.getString("title"),
                rs.getString("message"),
                rs.getBoolean("delivered"),
                rs.getObject("created_at", OffsetDateTime.class)
        );
    }
}
