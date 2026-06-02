package com.radarsocial.models;

import java.time.OffsetDateTime;

public record MarketNewsItem(
        long id,
        Long sourceId,
        String externalId,
        String title,
        String url,
        String sourceName,
        MarketNewsEventType eventType,
        double relevanceScore,
        String summaryBullets,
        OffsetDateTime publishedAt,
        OffsetDateTime capturedAt
) {
}
