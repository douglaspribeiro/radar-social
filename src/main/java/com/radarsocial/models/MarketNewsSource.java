package com.radarsocial.models;

import java.time.OffsetDateTime;

public record MarketNewsSource(
        long id,
        long accountId,
        String name,
        String sourceUrl,
        String keywords,
        boolean active,
        OffsetDateTime createdAt
) {
}
