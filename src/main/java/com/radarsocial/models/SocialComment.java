package com.radarsocial.models;

import java.time.OffsetDateTime;

public record SocialComment(
        long id,
        long publicationId,
        String authorHandle,
        String text,
        CommentCategory category,
        String demandTerm,
        SentimentLabel sentiment,
        int sentimentScore,
        String sentimentLanguage,
        String negativeTheme,
        CommentProcessingStatus processingStatus,
        OffsetDateTime sentimentProcessedAt,
        OffsetDateTime capturedAt
) {
}
