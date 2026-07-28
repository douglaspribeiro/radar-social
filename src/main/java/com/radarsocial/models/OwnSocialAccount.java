package com.radarsocial.models;

import java.time.OffsetDateTime;

public record OwnSocialAccount(
        long id,
        long accountId,
        SocialNetwork network,
        String profileHandle,
        String accessToken,
        String instagramUserId,
        boolean active,
        OffsetDateTime connectedAt
) {
}
