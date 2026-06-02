package com.radarsocial.repositories;

import com.radarsocial.models.PublicShareLink;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class PublicShareRepository {

    private final JdbcClient jdbcClient;

    public PublicShareRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public PublicShareLink create(long accountId, String panel, String title, String token, String passwordHash, OffsetDateTime expiresAt) {
        jdbcClient.sql("""
                        insert into public_share_links (account_id, panel, title, token, password_hash, expires_at)
                        values (:accountId, :panel, :title, :token, :passwordHash, :expiresAt)
                        """)
                .param("accountId", accountId)
                .param("panel", panel)
                .param("title", title)
                .param("token", token)
                .param("passwordHash", passwordHash)
                .param("expiresAt", expiresAt)
                .update();

        return findByToken(token).orElseThrow(() -> new IllegalStateException("Public share link was not found"));
    }

    public List<PublicShareLink> recent(long accountId) {
        return jdbcClient.sql("""
                        select l.*,
                               (select count(*) from public_share_events e where e.share_id = l.id and e.event_type = 'VIEW') as views,
                               (select count(*) from public_share_events e where e.share_id = l.id and e.event_type = 'CONVERSION') as conversions
                        from public_share_links l
                        where l.account_id = :accountId
                        order by l.created_at desc
                        """)
                .param("accountId", accountId)
                .query(this::map)
                .list();
    }

    public Optional<PublicShareLink> findByToken(String token) {
        return jdbcClient.sql("""
                        select l.*,
                               (select count(*) from public_share_events e where e.share_id = l.id and e.event_type = 'VIEW') as views,
                               (select count(*) from public_share_events e where e.share_id = l.id and e.event_type = 'CONVERSION') as conversions
                        from public_share_links l
                        where l.token = :token
                        """)
                .param("token", token)
                .query(this::map)
                .optional();
    }

    public void recordEvent(long shareId, String eventType, String visitorKey) {
        jdbcClient.sql("""
                        insert into public_share_events (share_id, event_type, visitor_key)
                        values (:shareId, :eventType, :visitorKey)
                        """)
                .param("shareId", shareId)
                .param("eventType", eventType)
                .param("visitorKey", visitorKey)
                .update();
    }

    private PublicShareLink map(ResultSet rs, int rowNum) throws SQLException {
        return new PublicShareLink(
                rs.getLong("id"),
                rs.getLong("account_id"),
                rs.getString("panel"),
                rs.getString("title"),
                rs.getString("token"),
                rs.getString("password_hash"),
                rs.getObject("expires_at", OffsetDateTime.class),
                rs.getBoolean("active"),
                rs.getInt("views"),
                rs.getInt("conversions"),
                rs.getObject("created_at", OffsetDateTime.class)
        );
    }
}
