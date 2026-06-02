package com.radarsocial.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record OwnSocialAccountRequest(
        @NotNull SocialNetwork network,
        @NotBlank String profileHandle,
        @NotBlank String accessToken
) {
}
