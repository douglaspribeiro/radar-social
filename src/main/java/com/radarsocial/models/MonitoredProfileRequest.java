package com.radarsocial.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record MonitoredProfileRequest(
        @NotBlank String displayName,
        @NotBlank String handle,
        @NotNull SocialNetwork network
) {
}

