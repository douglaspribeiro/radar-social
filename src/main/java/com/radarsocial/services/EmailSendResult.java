package com.radarsocial.services;

public record EmailSendResult(
        String provider,
        String status,
        String providerMessageId
) {
}

