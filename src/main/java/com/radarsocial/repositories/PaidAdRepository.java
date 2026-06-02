package com.radarsocial.repositories;

import com.radarsocial.models.PaidAd;
import com.radarsocial.models.PaidAdAlert;
import com.radarsocial.models.PaidAdFormat;
import com.radarsocial.models.PaidAdGalleryFilter;
import com.radarsocial.models.PaidAdSource;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class PaidAdRepository {

    private final JdbcClient jdbcClient;

    public PaidAdRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public PaidAd save(PaidAd ad) {
        jdbcClient.sql("""
                        insert into paid_ads (
                            profile_id, source, external_id, creative_url, headline, body,
                            call_to_action, landing_url, format, positioning, offer,
                            visible_targeting, first_seen_at, last_seen_at, active
                        )
                        values (
                            :profileId, :source, :externalId, :creativeUrl, :headline, :body,
                            :callToAction, :landingUrl, :format, :positioning, :offer,
                            :visibleTargeting, :firstSeenAt, :lastSeenAt, :active
                        )
                        """)
                .param("profileId", ad.profileId())
                .param("source", ad.source().name())
                .param("externalId", ad.externalId())
                .param("creativeUrl", ad.creativeUrl())
                .param("headline", ad.headline())
                .param("body", ad.body())
                .param("callToAction", ad.callToAction())
                .param("landingUrl", ad.landingUrl())
                .param("format", ad.format().name())
                .param("positioning", ad.positioning())
                .param("offer", ad.offer())
                .param("visibleTargeting", ad.visibleTargeting())
                .param("firstSeenAt", ad.firstSeenAt())
                .param("lastSeenAt", ad.lastSeenAt())
                .param("active", ad.active())
                .update();

        return findBySourceAndExternalId(ad.source(), ad.externalId()).orElseThrow();
    }

    public Optional<PaidAd> findBySourceAndExternalId(PaidAdSource source, String externalId) {
        return jdbcClient.sql("""
                        select * from paid_ads
                        where source = :source and external_id = :externalId
                        """)
                .param("source", source.name())
                .param("externalId", externalId)
                .query(this::mapAd)
                .optional();
    }

    public PaidAd touch(long adId) {
        jdbcClient.sql("""
                        update paid_ads
                        set last_seen_at = current_timestamp,
                            active = true
                        where id = :adId
                        """)
                .param("adId", adId)
                .update();
        return jdbcClient.sql("select * from paid_ads where id = :adId")
                .param("adId", adId)
                .query(this::mapAd)
                .single();
    }

    public List<PaidAd> gallery(PaidAdGalleryFilter filter, int limit) {
        return jdbcClient.sql("""
                        select pa.* from paid_ads pa
                        join monitored_profiles mp on mp.id = pa.profile_id
                        where (:profileHandle is null or lower(mp.handle) = lower(:profileHandle))
                          and (:source is null or pa.source = :source)
                          and (:format is null or pa.format = :format)
                        order by pa.first_seen_at desc, pa.created_at desc
                        limit :limit
                        """)
                .param("profileHandle", blankToNull(filter.profileHandle()))
                .param("source", filter.source() == null ? null : filter.source().name())
                .param("format", filter.format() == null ? null : filter.format().name())
                .param("limit", limit)
                .query(this::mapAd)
                .list();
    }

    public PaidAdAlert saveAlert(long adId, String title, String message) {
        jdbcClient.sql("""
                        insert into paid_ad_alerts (ad_id, title, message)
                        values (:adId, :title, :message)
                        """)
                .param("adId", adId)
                .param("title", title)
                .param("message", message)
                .update();
        return jdbcClient.sql("""
                        select * from paid_ad_alerts
                        where ad_id = :adId
                        order by id desc
                        limit 1
                        """)
                .param("adId", adId)
                .query(this::mapAlert)
                .single();
    }

    public List<PaidAdAlert> recentAlerts(int limit) {
        return jdbcClient.sql("""
                        select * from paid_ad_alerts
                        order by created_at desc
                        limit :limit
                        """)
                .param("limit", limit)
                .query(this::mapAlert)
                .list();
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private PaidAd mapAd(ResultSet rs, int rowNum) throws SQLException {
        return new PaidAd(
                rs.getLong("id"),
                rs.getLong("profile_id"),
                PaidAdSource.valueOf(rs.getString("source")),
                rs.getString("external_id"),
                rs.getString("creative_url"),
                rs.getString("headline"),
                rs.getString("body"),
                rs.getString("call_to_action"),
                rs.getString("landing_url"),
                PaidAdFormat.valueOf(rs.getString("format")),
                rs.getString("positioning"),
                rs.getString("offer"),
                rs.getString("visible_targeting"),
                rs.getObject("first_seen_at", OffsetDateTime.class),
                rs.getObject("last_seen_at", OffsetDateTime.class),
                rs.getBoolean("active"),
                rs.getObject("created_at", OffsetDateTime.class)
        );
    }

    private PaidAdAlert mapAlert(ResultSet rs, int rowNum) throws SQLException {
        return new PaidAdAlert(
                rs.getLong("id"),
                rs.getLong("ad_id"),
                rs.getString("title"),
                rs.getString("message"),
                rs.getObject("created_at", OffsetDateTime.class)
        );
    }
}
