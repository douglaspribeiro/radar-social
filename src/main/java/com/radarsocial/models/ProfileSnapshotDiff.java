package com.radarsocial.models;

import java.time.OffsetDateTime;

public record ProfileSnapshotDiff(
        long id,
        long profileId,
        long snapshotId,
        String changeType,
        String beforeValue,
        String afterValue,
        String annotation,
        OffsetDateTime createdAt
) {
}
