package com.radarsocial.models;

public record ReferralLink(
        long accountId,
        String code,
        String url
) {
}

