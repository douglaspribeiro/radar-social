package com.radarsocial.models;

import java.time.OffsetDateTime;

public record InfluencerProfile(
        long id,
        String handle,
        SocialNetwork network,
        String displayName,
        long followerCount,
        double averageEngagementRate,
        String source,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
