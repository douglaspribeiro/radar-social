package com.radarsocial.models;

public record SentimentDistributionItem(
        String profileHandle,
        SentimentLabel sentiment,
        long total
) {
}
