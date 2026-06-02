package com.radarsocial.models;

import java.time.LocalDate;
import java.time.OffsetDateTime;

public record BusinessDirectionSignal(
        long id,
        long publicationId,
        long profileId,
        IntentTag intentTag,
        String narrative,
        String tone,
        String focusArea,
        LocalDate weekStart,
        OffsetDateTime createdAt
) {
}
