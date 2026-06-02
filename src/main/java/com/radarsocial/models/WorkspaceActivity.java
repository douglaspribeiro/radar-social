package com.radarsocial.models;

import java.time.OffsetDateTime;

public record WorkspaceActivity(
        long id,
        long accountId,
        long actorMemberId,
        String eventType,
        String description,
        OffsetDateTime createdAt
) {
}
