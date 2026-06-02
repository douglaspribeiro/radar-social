package com.radarsocial.models;

import java.time.OffsetDateTime;

public record ReferralRecord(
        long id,
        long referrerAccountId,
        String referralCode,
        String referredEmail,
        ReferralStatus status,
        String paymentId,
        OffsetDateTime createdAt
) {
}

