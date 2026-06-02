package com.radarsocial.models;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record ReferralSignupRequest(
        @NotBlank String referralCode,
        @Email @NotBlank String referredEmail
) {
}

