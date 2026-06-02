package com.radarsocial.models;

public record QuotaStatus(
        QuotaResource resource,
        int used,
        int limit,
        int usagePercent,
        boolean nearLimit,
        boolean limitReached,
        String checkoutUrl
) {
}

