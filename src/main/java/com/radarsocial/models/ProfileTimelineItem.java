package com.radarsocial.models;

import java.time.OffsetDateTime;

public record ProfileTimelineItem(
        String profileHandle,
        String changeType,
        String beforeValue,
        String afterValue,
        String annotation,
        OffsetDateTime createdAt
) {
}
