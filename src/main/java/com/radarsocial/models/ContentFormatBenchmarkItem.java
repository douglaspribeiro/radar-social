package com.radarsocial.models;

public record ContentFormatBenchmarkItem(
        ContentFormat format,
        double competitorAverageRate,
        double ownAverageRate,
        int competitorPosts,
        int ownPosts
) {
}
