package com.radarsocial.models;

import java.time.OffsetDateTime;

public record PublicShareLink(
        long id,
        long accountId,
        String panel,
        String title,
        String token,
        String passwordHash,
        OffsetDateTime expiresAt,
        boolean active,
        int views,
        int conversions,
        OffsetDateTime createdAt
) {
    public boolean passwordProtected() {
        return passwordHash != null && !passwordHash.isBlank();
    }

    public boolean expired(OffsetDateTime now) {
        return expiresAt != null && expiresAt.isBefore(now);
    }
}
