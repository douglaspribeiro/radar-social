package com.radarsocial.models;

public record NicheComparisonProfileItem(
        String profileHandle,
        String displayName,
        SocialNetwork network,
        String nicheCategory,
        int postCount,
        double postsPerWeek,
        double averageEngagementRate,
        String dominantTheme,
        int strategicSignalCount,
        double activityScore,
        double engagementScore,
        double themeScore,
        double aggregateScore,
        boolean leader
) {
}
