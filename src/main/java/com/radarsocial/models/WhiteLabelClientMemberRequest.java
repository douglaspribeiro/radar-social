package com.radarsocial.models;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record WhiteLabelClientMemberRequest(
        @Positive long clientAccountId,
        @Email @NotBlank String email,
        @NotBlank String displayName,
        @NotNull WhiteLabelPermissionLevel permissionLevel,
        boolean canManageProfiles,
        boolean canExportReports
) {
}
