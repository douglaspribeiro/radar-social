package com.radarsocial.models;

import jakarta.validation.constraints.NotBlank;

public record AgencyBrandingRequest(
        @NotBlank String agencyName,
        @NotBlank String slug,
        String logoUrl,
        @NotBlank String primaryColor,
        String cnameDomain
) {
}
