package com.radarsocial.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record NicheProfileCategoryRequest(
        @NotBlank String profileHandle,
        @NotNull SocialNetwork network,
        @NotBlank String nicheCategory
) {
}
