package com.radarsocial.models;

import java.time.OffsetDateTime;

public record StrategicTimelineItem(
        String profileHandle,
        StrategySignalType signalType,
        String title,
        String description,
        String sourceType,
        long sourceId,
        OffsetDateTime occurredAt,
        boolean significant
) {
}
