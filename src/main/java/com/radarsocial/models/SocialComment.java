package com.radarsocial.models;

import java.time.OffsetDateTime;

public record SocialComment(
        long id,
        long publicationId,
        String authorHandle,
        String text,
        CommentCategory category,
        String demandTerm,
        OffsetDateTime capturedAt
) {
}

