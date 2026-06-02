package com.radarsocial.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CollaborationCommentRequest(
        @NotBlank String anchorType,
        @NotNull Long anchorId,
        Long parentCommentId,
        @NotNull Long authorMemberId,
        @NotBlank String body
) {
}
