package com.radarsocial.models;

public record InfluencerPartnerReportItem(
        String competitorHandle,
        String influencerHandle,
        SocialNetwork network,
        long followerCount,
        double averageEngagementRate,
        long estimatedReach,
        int mentions,
        int taggedPosts,
        double partnerScore
) {
}
