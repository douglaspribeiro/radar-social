package com.radarsocial.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CollaborativeWorkItemRequest(
        @NotBlank String anchorType,
        @NotNull Long anchorId,
        @NotNull Long assigneeMemberId,
        @NotBlank String title
) {
}
