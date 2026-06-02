package com.radarsocial.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record CrmEventPushRequest(
        @Positive long profileId,
        Long publicationId,
        @NotBlank String eventType,
        @NotBlank String title,
        @NotBlank String body
) {
}
