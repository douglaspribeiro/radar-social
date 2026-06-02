package com.radarsocial.models;

import java.time.OffsetDateTime;

public record WorkspaceMember(
        long id,
        long accountId,
        String email,
        String displayName,
        WorkspaceRole role,
        OffsetDateTime invitedAt,
        OffsetDateTime joinedAt
) {
}
