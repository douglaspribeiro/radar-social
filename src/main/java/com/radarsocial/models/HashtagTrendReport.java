package com.radarsocial.models;

import java.util.List;

public record HashtagTrendReport(
        SocialNetwork network,
        int periodDays,
        List<HashtagTrendItem> items
) {
}
