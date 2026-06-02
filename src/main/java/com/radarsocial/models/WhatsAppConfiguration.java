package com.radarsocial.models;

public record WhatsAppConfiguration(
        long accountId,
        String phoneNumberId,
        String recipientPhone,
        String accessToken,
        boolean enabled,
        AlertFrequency alertFrequency
) {
}
