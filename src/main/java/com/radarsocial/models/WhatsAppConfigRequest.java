package com.radarsocial.models;

import jakarta.validation.constraints.NotBlank;

public record WhatsAppConfigRequest(
        @NotBlank String phoneNumberId,
        @NotBlank String recipientPhone,
        @NotBlank String accessToken,
        AlertFrequency alertFrequency
) {
}
