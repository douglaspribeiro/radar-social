package com.radarsocial.models;

import java.util.List;

public record HashtagTrendItem(
        String hashtag,
        int currentVolume,
        int previousVolume,
        double growthVelocity,
        List<Integer> sparkline
) {
}
