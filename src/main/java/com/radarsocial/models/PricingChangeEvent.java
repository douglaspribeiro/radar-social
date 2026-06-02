package com.radarsocial.models;

import java.time.OffsetDateTime;

public record PricingChangeEvent(
        long id,
        long publicationId,
        long profileId,
        PricingSignalType signalType,
        PricingSeverity severity,
        String matchedTerm,
        String context,
        OffsetDateTime detectedAt
) {
}
