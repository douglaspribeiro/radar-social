package com.radarsocial.models;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record WorkspaceInviteRequest(
        @Email @NotBlank String email,
        @NotBlank String displayName,
        @NotNull WorkspaceRole role
) {
}
