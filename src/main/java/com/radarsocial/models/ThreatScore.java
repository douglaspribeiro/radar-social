package com.radarsocial.models;

import java.time.OffsetDateTime;

public record ThreatScore(
        long id,
        long profileId,
        String profileHandle,
        int score,
        int previousScore,
        int delta,
        String riskLevel,
        String components,
        OffsetDateTime calculatedAt
) {
}
