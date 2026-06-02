package com.radarsocial.models;

import jakarta.validation.constraints.Positive;

public record WebhookTestRequest(
        @Positive long subscriptionId,
        WebhookEventType eventType
) {
}
