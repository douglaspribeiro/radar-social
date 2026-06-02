package com.radarsocial.models;

import jakarta.validation.constraints.NotBlank;

import java.time.OffsetDateTime;

public record PdfExportRequest(
        @NotBlank String title,
        String logoUrl,
        String brandName,
        String primaryColor,
        Boolean includeSummary,
        Boolean includeInsights,
        Boolean includeAlerts,
        OffsetDateTime periodStart,
        OffsetDateTime periodEnd,
        String profileHandle,
        String contentType
) {
    public boolean summaryEnabled() {
        return includeSummary == null || includeSummary;
    }

    public boolean insightsEnabled() {
        return includeInsights == null || includeInsights;
    }

    public boolean alertsEnabled() {
        return includeAlerts == null || includeAlerts;
    }
}
