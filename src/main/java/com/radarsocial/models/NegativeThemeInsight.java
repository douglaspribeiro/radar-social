package com.radarsocial.models;

public record NegativeThemeInsight(
        String profileHandle,
        String theme,
        long mentions,
        String example
) {
}
