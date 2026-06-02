package com.radarsocial.models;

public record WhiteLabelUsageReportItem(
        WhiteLabelClientAccount client,
        int profileCount,
        int publicationCount,
        int alertCount,
        int exportCount,
        int crmActivityCount,
        long monthlyFeeCents
) {
}
