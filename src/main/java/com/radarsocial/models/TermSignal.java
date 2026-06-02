package com.radarsocial.models;

import java.time.OffsetDateTime;

public record TermSignal(
        long id,
        long termId,
        String externalId,
        String originHandle,
        SocialNetwork network,
        String text,
        String sourceUrl,
        OffsetDateTime publishedAt,
        OffsetDateTime capturedAt
) {
}
