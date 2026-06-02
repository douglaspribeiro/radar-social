package com.radarsocial.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CrmIntegrationRequest(
        @NotNull CrmProvider provider,
        @NotBlank String name,
        @NotBlank String accessToken,
        String apiBaseUrl
) {
}
