package com.radarsocial.models;

import java.time.OffsetDateTime;

public record CrmTimelineActivity(
        long id,
        long integrationId,
        long mappingId,
        long profileId,
        Long publicationId,
        CrmProvider provider,
        String eventType,
        String title,
        String body,
        String payload,
        String status,
        String externalActivityId,
        String responseBody,
        OffsetDateTime syncedAt
) {
}
