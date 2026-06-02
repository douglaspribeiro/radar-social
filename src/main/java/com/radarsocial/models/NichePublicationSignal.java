package com.radarsocial.models;

import java.time.OffsetDateTime;

public record NichePublicationSignal(
        long profileId,
        String profileHandle,
        String text,
        String metadataJson,
        IntentTag intentTag,
        OffsetDateTime publishedAt
) {
}
