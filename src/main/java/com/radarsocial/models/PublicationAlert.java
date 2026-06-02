package com.radarsocial.models;

import java.time.OffsetDateTime;

public record PublicationAlert(
        long id,
        long publicationId,
        AlertChannel channel,
        String title,
        String message,
        boolean delivered,
        OffsetDateTime createdAt
) {
}

