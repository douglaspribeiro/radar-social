package com.radarsocial.models;

import java.time.OffsetDateTime;

public record SentimentAlert(
        long id,
        long profileId,
        int negativePercent,
        int thresholdPercent,
        int totalComments,
        String title,
        String message,
        OffsetDateTime createdAt
) {
}
