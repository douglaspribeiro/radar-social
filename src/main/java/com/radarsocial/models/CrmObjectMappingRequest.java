package com.radarsocial.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CrmObjectMappingRequest(
        @Positive long profileId,
        @NotNull CrmProvider provider,
        @NotNull CrmObjectType objectType,
        @NotBlank String externalObjectId,
        @NotBlank String externalObjectName
) {
}
