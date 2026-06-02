package com.radarsocial.models;

import java.time.OffsetDateTime;

public record CollaborativeWorkItem(
        long id,
        long accountId,
        String anchorType,
        long anchorId,
        long assigneeMemberId,
        String title,
        WorkItemStatus status,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
