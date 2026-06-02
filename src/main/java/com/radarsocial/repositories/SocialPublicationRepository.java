package com.radarsocial.repositories;

import com.radarsocial.models.IntentTag;
import com.radarsocial.models.PublicationType;
import com.radarsocial.models.SocialPublication;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class SocialPublicationRepository {

    private final JdbcClient jdbcClient;

    public SocialPublicationRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public SocialPublication save(SocialPublication publication) {
        jdbcClient.sql("""
                        insert into social_publications (
                            profile_id, external_id, publication_type, text, image_url,
                            metadata_json, summary, intent_tag, published_at
                        )
                        values (
                            :profileId, :externalId, :type, :text, :imageUrl,
                            :metadataJson, :summary, :intentTag, :publishedAt
                        )
                        """)
                .param("profileId", publication.profileId())
                .param("externalId", publication.externalId())
                .param("type", publication.type().name())
                .param("text", publication.text())
                .param("imageUrl", publication.imageUrl())
                .param("metadataJson", publication.metadataJson())
                .param("summary", publication.summary())
                .param("intentTag", publication.intentTag().name())
                .param("publishedAt", publication.publishedAt())
                .update();

        return findByProfileAndExternalId(publication.profileId(), publication.externalId())
                .orElseThrow(() -> new IllegalStateException("Saved publication was not found"));
    }

    public Optional<SocialPublication> findByProfileAndExternalId(long profileId, String externalId) {
        return jdbcClient.sql("""
                        select * from social_publications
                        where profile_id = :profileId and external_id = :externalId
                        """)
                .param("profileId", profileId)
                .param("externalId", externalId)
                .query(this::map)
                .optional();
    }

    public List<SocialPublication> findRecent(int limit) {
        return jdbcClient.sql("""
                        select * from social_publications
                        order by published_at desc, captured_at desc
                        limit :limit
                        """)
                .param("limit", limit)
                .query(this::map)
                .list();
    }

    private SocialPublication map(ResultSet rs, int rowNum) throws SQLException {
        return new SocialPublication(
                rs.getLong("id"),
                rs.getLong("profile_id"),
                rs.getString("external_id"),
                PublicationType.valueOf(rs.getString("publication_type")),
                rs.getString("text"),
                rs.getString("image_url"),
                rs.getString("metadata_json"),
                rs.getString("summary"),
                IntentTag.valueOf(rs.getString("intent_tag")),
                rs.getObject("published_at", OffsetDateTime.class),
                rs.getObject("captured_at", OffsetDateTime.class)
        );
    }
}
