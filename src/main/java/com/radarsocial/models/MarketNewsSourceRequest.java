package com.radarsocial.models;

import jakarta.validation.constraints.NotBlank;

public record MarketNewsSourceRequest(
        @NotBlank String name,
        @NotBlank String sourceUrl,
        @NotBlank String keywords
) {
}
