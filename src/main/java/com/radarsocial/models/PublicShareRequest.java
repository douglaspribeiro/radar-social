package com.radarsocial.models;

import jakarta.validation.constraints.NotBlank;

import java.time.OffsetDateTime;

public record PublicShareRequest(
        @NotBlank String panel,
        @NotBlank String title,
        String password,
        OffsetDateTime expiresAt
) {
}
