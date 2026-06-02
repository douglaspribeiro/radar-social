package com.radarsocial.models;

import java.time.OffsetDateTime;

public record LaunchDetection(
        long id,
        long publicationId,
        long profileId,
        String matchedSignal,
        int urgencyScore,
        String feedback,
        OffsetDateTime detectedAt
) {
}

