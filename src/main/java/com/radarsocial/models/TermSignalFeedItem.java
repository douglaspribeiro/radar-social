package com.radarsocial.models;

import java.time.OffsetDateTime;

public record TermSignalFeedItem(
        String term,
        TermType termType,
        long volume,
        String topOrigin,
        OffsetDateTime periodStart,
        OffsetDateTime periodEnd
) {
}
