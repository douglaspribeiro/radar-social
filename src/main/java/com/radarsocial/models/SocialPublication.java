package com.radarsocial.models;

import java.time.OffsetDateTime;

public record SocialPublication(
        long id,
        long profileId,
        String externalId,
        PublicationType type,
        String text,
        String imageUrl,
        String metadataJson,
        String summary,
        IntentTag intentTag,
        OffsetDateTime publishedAt,
        OffsetDateTime capturedAt
) {
}

