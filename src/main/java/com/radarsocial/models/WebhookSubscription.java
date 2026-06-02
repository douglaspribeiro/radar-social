package com.radarsocial.models;

import java.time.OffsetDateTime;

public record WebhookSubscription(
        long id,
        long accountId,
        String name,
        String targetUrl,
        String secret,
        String enabledEvents,
        boolean active,
        OffsetDateTime createdAt
) {
}
