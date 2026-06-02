package com.radarsocial.models;

import java.time.OffsetDateTime;

public record EmailDelivery(
        long id,
        long reportId,
        String provider,
        String recipient,
        String status,
        String providerMessageId,
        OffsetDateTime createdAt
) {
}

