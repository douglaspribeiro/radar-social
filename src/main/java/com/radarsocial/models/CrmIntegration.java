package com.radarsocial.models;

import java.time.OffsetDateTime;

public record CrmIntegration(
        long id,
        long accountId,
        CrmProvider provider,
        String name,
        String accessToken,
        String apiBaseUrl,
        boolean active,
        OffsetDateTime createdAt
) {
}
