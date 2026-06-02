package com.radarsocial.models;

import java.time.OffsetDateTime;

public record OnboardingProgress(
        long accountId,
        OnboardingStep step,
        String niche,
        String primaryProduct,
        String selectedHandles,
        boolean completed,
        OffsetDateTime updatedAt
) {
}

