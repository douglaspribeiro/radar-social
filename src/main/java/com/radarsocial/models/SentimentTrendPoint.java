package com.radarsocial.models;

import java.time.LocalDate;

public record SentimentTrendPoint(
        String profileHandle,
        LocalDate day,
        long positive,
        long neutral,
        long negative
) {
}
