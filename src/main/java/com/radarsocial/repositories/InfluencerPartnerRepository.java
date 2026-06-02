package com.radarsocial.repositories;

import com.radarsocial.models.CompetitorInfluencerMention;
import com.radarsocial.models.InfluencerPartnerReportItem;
import com.radarsocial.models.InfluencerProfile;
import com.radarsocial.models.SocialNetwork;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class InfluencerPartnerRepository {

    private final JdbcClient jdbcClient;

    public InfluencerPartnerRepository(JdbcClient jdbcClient) {
        this.jdbcClient = jdbcClient;
    }

    public InfluencerProfile upsertInfluencer(String handle, SocialNetwork network, String displayName,
                                              long followerCount, double engagementRate, String source) {
        String normalized = normalizeHandle(handle);
        Optional<InfluencerProfile> existing = findInfluencer(normalized, network);
        if (existing.isPresent()) {
            InfluencerProfile profile = existing.get();
            long resolvedFollowers = Math.max(profile.followerCount(), followerCount);
            double resolvedEngagement = engagementRate > 0 ? engagementRate : profile.averageEngagementRate();
            jdbcClient.sql("""
                            update public_influencer_profiles
                            set display_name = coalesce(:displayName, display_name),
                                follower_count = :followerCount,
                                average_engagement_rate = :engagementRate,
                                source = :source,
                                updated_at = current_timestamp
                            where id = :id
                            """)
                    .param("displayName", blankToNull(displayName))
                    .param("followerCount", resolvedFollowers)
                    .param("engagementRate", resolvedEngagement)
                    .param("source", source)
                    .param("id", profile.id())
                    .update();
            return findInfluencer(normalized, network)
                    .orElseThrow(() -> new IllegalStateException("Updated influencer was not found"));
        }

        jdbcClient.sql("""
                        insert into public_influencer_profiles (
                            handle, network, display_name, follower_count, average_engagement_rate, source
                        )
                        values (:handle, :network, :displayName, :followerCount, :engagementRate, :source)
                        """)
                .param("handle", normalized)
                .param("network", network.name())
                .param("displayName", blankToNull(displayName))
                .param("followerCount", Math.max(0, followerCount))
                .param("engagementRate", Math.max(0, engagementRate))
                .param("source", source)
                .update();
        return findInfluencer(normalized, network)
                .orElseThrow(() -> new IllegalStateException("Saved influencer was not found"));
    }

    public Optional<InfluencerProfile> findInfluencer(String handle, SocialNetwork network) {
        return jdbcClient.sql("""
                        select * from public_influencer_profiles
                        where handle = :handle and network = :network
                        """)
                .param("handle", normalizeHandle(handle))
                .param("network", network.name())
                .query(this::mapInfluencer)
                .optional();
    }

    public void saveMention(long competitorProfileId, long influencerProfileId, long publicationId,
                            SocialNetwork network, String mentionType, String mentionText,
                            long estimatedReach, double engagementRate, OffsetDateTime mentionedAt) {
        boolean exists = jdbcClient.sql("""
                        select count(*) from competitor_influencer_mentions
                        where publication_id = :publicationId
                          and influencer_profile_id = :influencerProfileId
                          and mention_type = :mentionType
                        """)
                .param("publicationId", publicationId)
                .param("influencerProfileId", influencerProfileId)
                .param("mentionType", mentionType)
                .query(Integer.class)
                .single() > 0;
        if (exists) {
            return;
        }

        jdbcClient.sql("""
                        insert into competitor_influencer_mentions (
                            competitor_profile_id, influencer_profile_id, publication_id, network, mention_type,
                            mention_text, estimated_reach, engagement_rate, mentioned_at
                        )
                        values (
                            :competitorProfileId, :influencerProfileId, :publicationId, :network, :mentionType,
                            :mentionText, :estimatedReach, :engagementRate, :mentionedAt
                        )
                        """)
                .param("competitorProfileId", competitorProfileId)
                .param("influencerProfileId", influencerProfileId)
                .param("publicationId", publicationId)
                .param("network", network.name())
                .param("mentionType", mentionType)
                .param("mentionText", mentionText)
                .param("estimatedReach", Math.max(0, estimatedReach))
                .param("engagementRate", Math.max(0, engagementRate))
                .param("mentionedAt", mentionedAt)
                .update();
    }

    public List<InfluencerPartnerReportItem> reportItems(OffsetDateTime since, String competitorHandle) {
        return jdbcClient.sql("""
                        select mp.handle as competitor_handle,
                               ip.handle as influencer_handle,
                               ip.network,
                               max(ip.follower_count) as follower_count,
                               max(ip.average_engagement_rate) as average_engagement_rate,
                               sum(m.estimated_reach) as estimated_reach,
                               count(*) as mentions,
                               sum(case when m.mention_type = 'TAG' then 1 else 0 end) as tagged_posts
                        from competitor_influencer_mentions m
                        join monitored_profiles mp on mp.id = m.competitor_profile_id
                        join public_influencer_profiles ip on ip.id = m.influencer_profile_id
                        where m.mentioned_at >= :since
                          and (:competitorHandle is null or lower(mp.handle) = lower(:competitorHandle))
                        group by mp.handle, ip.handle, ip.network
                        order by mentions desc, estimated_reach desc, follower_count desc, influencer_handle
                        limit 40
                        """)
                .param("since", since)
                .param("competitorHandle", blankToNull(competitorHandle))
                .query(this::mapReportItem)
                .list();
    }

    public List<CompetitorInfluencerMention> recentMentions(int limit) {
        return jdbcClient.sql("""
                        select m.*, mp.handle as competitor_handle, ip.handle as influencer_handle
                        from competitor_influencer_mentions m
                        join monitored_profiles mp on mp.id = m.competitor_profile_id
                        join public_influencer_profiles ip on ip.id = m.influencer_profile_id
                        order by m.mentioned_at desc, m.created_at desc
                        limit :limit
                        """)
                .param("limit", limit)
                .query(this::mapMention)
                .list();
    }

    private InfluencerProfile mapInfluencer(ResultSet rs, int rowNum) throws SQLException {
        return new InfluencerProfile(
                rs.getLong("id"),
                rs.getString("handle"),
                SocialNetwork.valueOf(rs.getString("network")),
                rs.getString("display_name"),
                rs.getLong("follower_count"),
                rs.getDouble("average_engagement_rate"),
                rs.getString("source"),
                rs.getObject("created_at", OffsetDateTime.class),
                rs.getObject("updated_at", OffsetDateTime.class)
        );
    }

    private InfluencerPartnerReportItem mapReportItem(ResultSet rs, int rowNum) throws SQLException {
        int mentions = rs.getInt("mentions");
        int taggedPosts = rs.getInt("tagged_posts");
        long estimatedReach = rs.getLong("estimated_reach");
        long followers = rs.getLong("follower_count");
        double engagementRate = rs.getDouble("average_engagement_rate");
        double score = mentions * 10.0 + taggedPosts * 5.0 + Math.log10(Math.max(10, estimatedReach + followers));
        return new InfluencerPartnerReportItem(
                rs.getString("competitor_handle"),
                rs.getString("influencer_handle"),
                SocialNetwork.valueOf(rs.getString("network")),
                followers,
                engagementRate,
                estimatedReach,
                mentions,
                taggedPosts,
                Math.round(score * 100.0) / 100.0
        );
    }

    private CompetitorInfluencerMention mapMention(ResultSet rs, int rowNum) throws SQLException {
        return new CompetitorInfluencerMention(
                rs.getLong("id"),
                rs.getLong("competitor_profile_id"),
                rs.getString("competitor_handle"),
                rs.getLong("influencer_profile_id"),
                rs.getString("influencer_handle"),
                SocialNetwork.valueOf(rs.getString("network")),
                rs.getLong("publication_id"),
                rs.getString("mention_type"),
                rs.getString("mention_text"),
                rs.getLong("estimated_reach"),
                rs.getDouble("engagement_rate"),
                rs.getObject("mentioned_at", OffsetDateTime.class)
        );
    }

    private String normalizeHandle(String handle) {
        return handle == null ? "" : handle.trim().replaceFirst("^@", "").toLowerCase();
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
