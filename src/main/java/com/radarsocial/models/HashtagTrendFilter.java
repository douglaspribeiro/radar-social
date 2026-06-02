package com.radarsocial.models;

public record HashtagTrendFilter(
        SocialNetwork network,
        Integer periodDays
) {
}
