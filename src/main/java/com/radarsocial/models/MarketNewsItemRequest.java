package com.radarsocial.models;

import jakarta.validation.constraints.NotBlank;

import java.time.OffsetDateTime;

public record MarketNewsItemRequest(
        @NotBlank String title,
        @NotBlank String url,
        @NotBlank String sourceName,
        @NotBlank String articleText,
        @NotBlank String keywords,
        OffsetDateTime publishedAt
) {
}
