package com.radarsocial.models;

public record WhatsAppConfiguration(
        long accountId,
        String phoneNumberId,
        String recipientPhone,
        String accessToken,
        boolean enabled,
        AlertFrequency alertFrequency,
        boolean optedIn,
        String verificationCode,
        String enabledEvents,
        int allowedFromHour,
        int allowedToHour
) {
}
