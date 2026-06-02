package com.radarsocial.models;

public record PublicationIngestionResult(
        boolean created,
        SocialPublication publication,
        PublicationAlert alert
) {
}

