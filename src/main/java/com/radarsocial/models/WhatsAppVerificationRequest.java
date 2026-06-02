package com.radarsocial.models;

import jakarta.validation.constraints.NotBlank;

public record WhatsAppVerificationRequest(
        @NotBlank String code
) {
}
