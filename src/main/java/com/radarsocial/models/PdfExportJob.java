package com.radarsocial.models;

import java.time.OffsetDateTime;

public record PdfExportJob(
        long id,
        long accountId,
        String title,
        String logoUrl,
        PdfExportStatus status,
        String filePath,
        OffsetDateTime createdAt
) {
}

