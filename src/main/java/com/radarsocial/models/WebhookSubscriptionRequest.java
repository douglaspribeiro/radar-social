package com.radarsocial.models;

import jakarta.validation.constraints.NotBlank;

public record WebhookSubscriptionRequest(
        @NotBlank String name,
        @NotBlank String targetUrl,
        String secret,
        String enabledEvents
) {
}
