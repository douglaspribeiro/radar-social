package com.radarsocial.models;

import jakarta.validation.constraints.NotBlank;

public record ProfileBriefingRequest(
        Long ownAccountId, @NotBlank String niche, @NotBlank String primaryGoal, @NotBlank String offerDestination,
        @NotBlank String audience, @NotBlank String voicePositioning, @NotBlank String editorialPillars,
        @NotBlank String restrictions) { }
