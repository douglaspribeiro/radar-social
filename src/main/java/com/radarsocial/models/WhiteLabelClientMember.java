package com.radarsocial.models;

import java.time.OffsetDateTime;

public record WhiteLabelClientMember(
        long id,
        long clientAccountId,
        String email,
        String displayName,
        WhiteLabelPermissionLevel permissionLevel,
        boolean canManageProfiles,
        boolean canExportReports,
        OffsetDateTime createdAt
) {
}
