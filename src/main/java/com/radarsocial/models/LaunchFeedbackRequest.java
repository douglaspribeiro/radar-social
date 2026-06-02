package com.radarsocial.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record LaunchFeedbackRequest(
        @Positive long detectionId,
        @NotBlank String feedback
) {
}

