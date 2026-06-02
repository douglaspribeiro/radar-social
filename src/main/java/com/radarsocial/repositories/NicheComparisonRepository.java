package com.radarsocial.repositories;

import com.radarsocial.models.IntentTag;
import com.radarsocial.models.NicheProfileCategory;
import com.radarsocial.models.NichePublicationSignal;
import com.radarsocial.models.SocialNetwork;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;

@Repository
public class NicheComparisonRepository {

    private final JdbcClient jdbcClient;

    public NicheComparisonRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public void upsertCategory(long profileId, String nicheCategory) {
        int exists = jdbcClient.sql("""
                        select count(*) from monitored_profile_categories
                        where profile_id = :profileId
                        """)
                .param("profileId", profileId)
                .query(Integer.class)
                .single();
        if (exists > 0) {
            jdbcClient.sql("""
                            update monitored_profile_categories
                            set niche_category = :nicheCategory, updated_at = current_timestamp
                            where profile_id = :profileId
                            """)
                    .param("profileId", profileId)
                    .param("nicheCategory", normalize(nicheCategory))
                    .update();
            return;
        }
        jdbcClient.sql("""
                        insert into monitored_profile_categories (profile_id, niche_category)
                        values (:profileId, :nicheCategory)
                        """)
                .param("profileId", profileId)
                .param("nicheCategory", normalize(nicheCategory))
                .update();
    }

    public List<NicheProfileCategory> profiles(String nicheCategory) {
        return jdbcClient.sql("""
                        select mp.id as profile_id,
                               mp.display_name,
                               mp.handle,
                               mp.network,
                               coalesce(c.niche_category, 'geral') as niche_category
                        from monitored_profiles mp
                        left join monitored_profile_categories c on c.profile_id = mp.id
                        where mp.active = true
                          and (:nicheCategory is null or lower(coalesce(c.niche_category, 'geral')) = lower(:nicheCategory))
                        order by coalesce(c.niche_category, 'geral'), mp.handle
                        """)
                .param("nicheCategory", blankToNull(nicheCategory))
                .query(this::mapProfile)
                .list();
    }

    public List<NichePublicationSignal> publicationsSince(OffsetDateTime since, String nicheCategory) {
        return jdbcClient.sql("""
                        select p.profile_id,
                               mp.handle as profile_handle,
                               p.text,
                               p.metadata_json,
                               p.intent_tag,
                               p.published_at
                        from social_publications p
                        join monitored_profiles mp on mp.id = p.profile_id
                        left join monitored_profile_categories c on c.profile_id = mp.id
                        where p.published_at >= :since
                          and (:nicheCategory is null or lower(coalesce(c.niche_category, 'geral')) = lower(:nicheCategory))
                        order by p.published_at desc
                        """)
                .param("since", since)
                .param("nicheCategory", blankToNull(nicheCategory))
                .query(this::mapPublication)
                .list();
    }

    private NicheProfileCategory mapProfile(ResultSet rs, int rowNum) throws SQLException {
        return new NicheProfileCategory(
                rs.getLong("profile_id"),
                rs.getString("display_name"),
                rs.getString("handle"),
                SocialNetwork.valueOf(rs.getString("network")),
                rs.getString("niche_category")
        );
    }

    private NichePublicationSignal mapPublication(ResultSet rs, int rowNum) throws SQLException {
        return new NichePublicationSignal(
                rs.getLong("profile_id"),
                rs.getString("profile_handle"),
                rs.getString("text"),
                rs.getString("metadata_json"),
                IntentTag.valueOf(rs.getString("intent_tag")),
                rs.getObject("published_at", OffsetDateTime.class)
        );
    }

    private String normalize(String value) {
        return value == null || value.isBlank() ? "geral" : value.trim().toLowerCase();
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : normalize(value);
    }
}
