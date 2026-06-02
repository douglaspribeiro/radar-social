package com.radarsocial.models;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record SentimentAlertPreferenceRequest(
        @Min(1) @Max(100) int negativeThresholdPercent,
        boolean enabled
) {
}
