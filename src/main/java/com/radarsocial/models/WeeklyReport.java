package com.radarsocial.models;

import java.time.OffsetDateTime;

public record WeeklyReport(
        long id,
        long accountId,
        OffsetDateTime periodStart,
        OffsetDateTime periodEnd,
        String subject,
        String htmlBody,
        int publicationCount,
        int alertCount
) {
}

