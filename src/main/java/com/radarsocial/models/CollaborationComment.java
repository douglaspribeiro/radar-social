package com.radarsocial.models;

import java.time.OffsetDateTime;

public record CollaborationComment(
        long id,
        long accountId,
        String anchorType,
        long anchorId,
        Long parentCommentId,
        long authorMemberId,
        String body,
        OffsetDateTime createdAt
) {
}
