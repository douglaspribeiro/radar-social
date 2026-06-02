package com.radarsocial.models;

import java.time.OffsetDateTime;

public record PdfExportJob(
        long id,
        long accountId,
        String title,
        String logoUrl,
        String brandName,
        String primaryColor,
        boolean includeSummary,
        boolean includeInsights,
        boolean includeAlerts,
        OffsetDateTime periodStart,
        OffsetDateTime periodEnd,
        String profileHandle,
        String contentType,
        PdfExportStatus status,
        String filePath,
        OffsetDateTime createdAt
) {
}
