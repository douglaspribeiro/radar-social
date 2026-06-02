package com.radarsocial.models;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record ReferralPaymentRequest(
        @Email @NotBlank String referredEmail,
        @NotBlank String paymentId,
        boolean refunded
) {
}

