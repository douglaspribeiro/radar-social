package com.radarsocial.models;

import java.time.OffsetDateTime;

public record PaidAd(
        long id,
        long profileId,
        PaidAdSource source,
        String externalId,
        String creativeUrl,
        String headline,
        String body,
        String callToAction,
        String landingUrl,
        PaidAdFormat format,
        String positioning,
        String offer,
        String visibleTargeting,
        OffsetDateTime firstSeenAt,
        OffsetDateTime lastSeenAt,
        boolean active,
        OffsetDateTime createdAt
) {
}
