package com.radarsocial.models;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record ProfileSnapshot(
        long id,
        long profileId,
        String bio,
        String avatarUrl,
        int postCount,
        BigDecimal averageEngagement,
        OffsetDateTime capturedAt
) {
}
