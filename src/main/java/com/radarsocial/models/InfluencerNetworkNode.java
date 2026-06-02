package com.radarsocial.models;

public record InfluencerNetworkNode(
        String id,
        String label,
        String type,
        long weight
) {
}
