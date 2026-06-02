package com.radarsocial.models;

public record SuggestedCompetitor(
        long id,
        String niche,
        String displayName,
        String handle,
        SocialNetwork network,
        String reason
) {
}

