package com.radarsocial.models;

import java.time.OffsetDateTime;

public record PaidAdAlert(
        long id,
        long adId,
        String title,
        String message,
        OffsetDateTime createdAt
) {
}
