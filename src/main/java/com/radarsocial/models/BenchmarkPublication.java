package com.radarsocial.models;

import java.time.OffsetDateTime;

public record BenchmarkPublication(
        String profileHandle,
        SocialNetwork network,
        PublicationType type,
        String metadataJson,
        OffsetDateTime publishedAt,
        boolean ownAccount
) {
}
