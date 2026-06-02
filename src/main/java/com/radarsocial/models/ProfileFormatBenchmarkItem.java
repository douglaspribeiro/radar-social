package com.radarsocial.models;

public record ProfileFormatBenchmarkItem(
        String profileHandle,
        SocialNetwork network,
        ContentFormat format,
        double averageEngagementRate,
        int posts
) {
}
