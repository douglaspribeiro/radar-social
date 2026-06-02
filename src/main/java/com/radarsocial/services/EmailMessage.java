package com.radarsocial.services;

public record EmailMessage(
        String to,
        String subject,
        String htmlBody
) {
}

