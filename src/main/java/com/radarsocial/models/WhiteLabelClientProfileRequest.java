package com.radarsocial.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record WhiteLabelClientProfileRequest(
        @Positive long clientAccountId,
        @NotBlank String displayName,
        @NotBlank String handle,
        @NotNull SocialNetwork network
) {
}
