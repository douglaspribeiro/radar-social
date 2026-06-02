package com.radarsocial.models;

public record InfluencerNetworkEdge(
        String source,
        String target,
        int mentions,
        long estimatedReach,
        double engagementRate
) {
}
