package com.radarsocial.models;

import java.time.OffsetDateTime;

public record TermSpikeAlert(
        long id,
        long termId,
        int volume,
        OffsetDateTime periodStart,
        OffsetDateTime periodEnd,
        String title,
        String message,
        boolean emailed,
        OffsetDateTime createdAt
) {
}
