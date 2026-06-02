package com.radarsocial.models;

public record NicheProfileCategory(
        long profileId,
        String displayName,
        String handle,
        SocialNetwork network,
        String nicheCategory
) {
}
