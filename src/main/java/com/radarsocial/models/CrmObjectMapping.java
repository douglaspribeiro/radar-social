package com.radarsocial.models;

import java.time.OffsetDateTime;

public record CrmObjectMapping(
        long id,
        long accountId,
        long profileId,
        CrmProvider provider,
        CrmObjectType objectType,
        String externalObjectId,
        String externalObjectName,
        OffsetDateTime createdAt
) {
}
