package com.radarsocial.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.OffsetDateTime;

public record TermSignalRequest(
        @NotBlank String externalId,
        @NotBlank String originHandle,
        @NotNull SocialNetwork network,
        @NotBlank String text,
        String sourceUrl,
        OffsetDateTime publishedAt
) {
}
