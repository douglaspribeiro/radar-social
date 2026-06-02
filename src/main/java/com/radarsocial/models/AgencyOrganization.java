package com.radarsocial.models;

import java.time.OffsetDateTime;

public record AgencyOrganization(
        long id,
        long accountId,
        String agencyName,
        String slug,
        String logoUrl,
        String primaryColor,
        String cnameDomain,
        boolean active,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
