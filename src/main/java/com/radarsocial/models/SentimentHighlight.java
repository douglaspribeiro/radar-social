package com.radarsocial.models;

public record SentimentHighlight(
        String profileHandle,
        String authorHandle,
        SentimentLabel sentiment,
        int sentimentScore,
        String text
) {
}
