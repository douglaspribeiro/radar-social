package com.radarsocial.models;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record WhiteLabelClientAccountRequest(
        @NotBlank String clientName,
        @Email @NotBlank String contactEmail,
        @NotNull WhiteLabelPermissionLevel permissionLevel,
        @PositiveOrZero long monthlyFeeCents
) {
}
