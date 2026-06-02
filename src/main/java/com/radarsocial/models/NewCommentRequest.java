package com.radarsocial.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record NewCommentRequest(
        @Positive long publicationId,
        @NotBlank String authorHandle,
        @NotBlank String text
) {
}

