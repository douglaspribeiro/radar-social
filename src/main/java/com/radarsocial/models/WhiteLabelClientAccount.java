package com.radarsocial.models;

import java.time.OffsetDateTime;

public record WhiteLabelClientAccount(
        long id,
        long agencyId,
        long accountId,
        String clientName,
        String contactEmail,
        WhiteLabelPermissionLevel permissionLevel,
        long monthlyFeeCents,
        boolean active,
        OffsetDateTime createdAt
) {
}
