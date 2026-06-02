package com.radarsocial.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.OffsetDateTime;

public record NewPublicationRequest(
        @NotBlank String profileHandle,
        @NotNull SocialNetwork network,
        @NotBlank String externalId,
        @NotNull PublicationType type,
        @NotBlank String text,
        String imageUrl,
        String metadataJson,
        OffsetDateTime publishedAt
) {
}

