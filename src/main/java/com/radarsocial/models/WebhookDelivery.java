package com.radarsocial.models;

import java.time.OffsetDateTime;

public record WebhookDelivery(
        long id,
        long subscriptionId,
        WebhookEventType eventType,
        String payload,
        String signature,
        String status,
        Integer responseStatus,
        String responseBody,
        int attemptCount,
        OffsetDateTime nextRetryAt,
        OffsetDateTime createdAt
) {
}
