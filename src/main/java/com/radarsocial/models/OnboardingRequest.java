package com.radarsocial.models;

import jakarta.validation.constraints.NotNull;

public record OnboardingRequest(
        @NotNull OnboardingStep step,
        String niche,
        String primaryProduct,
        String selectedHandles
) {
}

