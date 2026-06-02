package com.radarsocial.models;

import java.time.OffsetDateTime;

public record CompetitorInfluencerMention(
        long id,
        long competitorProfileId,
        String competitorHandle,
        long influencerProfileId,
        String influencerHandle,
        SocialNetwork network,
        long publicationId,
        String mentionType,
        String mentionText,
        long estimatedReach,
        double engagementRate,
        OffsetDateTime mentionedAt
) {
}
