package com.radarsocial.models;

import java.time.OffsetDateTime;

public record MonitoredTerm(
        long id,
        long accountId,
        String term,
        String normalizedTerm,
        TermType termType,
        boolean active,
        int spikeThreshold,
        OffsetDateTime createdAt
) {
}
