package com.radarsocial.models;

import java.time.OffsetDateTime;

public record SentimentAlertPreference(
        long accountId,
        int negativeThresholdPercent,
        boolean enabled,
        OffsetDateTime updatedAt
) {
}
