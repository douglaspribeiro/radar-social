package com.radarsocial.models;

import java.time.OffsetDateTime;

public record StrategicTimelineExport(
        long id,
        String profileHandle,
        String signalType,
        OffsetDateTime periodStart,
        OffsetDateTime periodEnd,
        String title,
        String htmlReport,
        OffsetDateTime createdAt
) {
}
