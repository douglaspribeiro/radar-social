package com.radarsocial.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.OffsetDateTime;

public record PaidAdRequest(
        @NotBlank String profileHandle,
        @NotNull SocialNetwork network,
        @NotNull PaidAdSource source,
        @NotBlank String externalId,
        String creativeUrl,
        @NotBlank String headline,
        @NotBlank String body,
        String callToAction,
        String landingUrl,
        @NotNull PaidAdFormat format,
        String visibleTargeting,
        OffsetDateTime firstSeenAt
) {
}
