package com.radarsocial.models;

import java.time.OffsetDateTime;

public record ReferralCredit(
        long id,
        long accountId,
        long referralId,
        int months,
        boolean redeemed,
        OffsetDateTime createdAt
) {
}

