package com.radarsocial.models;

import java.time.OffsetDateTime;

public record StrategicTimelineSourceEvent(
        String profileHandle,
        String sourceType,
        long sourceId,
        String primaryType,
        String text,
        String metadataJson,
        OffsetDateTime occurredAt
) {
}
