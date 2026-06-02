package com.radarsocial.services;

public record CrmPushPayload(
        String endpoint,
        String body
) {
}
