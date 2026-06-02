package com.radarsocial.models;

import java.time.OffsetDateTime;

public record MonitoredProfile(
        long id,
        String displayName,
        String handle,
        SocialNetwork network,
        boolean active,
        OffsetDateTime createdAt
) {
}

