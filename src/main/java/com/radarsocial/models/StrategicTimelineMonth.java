package com.radarsocial.models;

import java.util.List;

public record StrategicTimelineMonth(
        String month,
        int totalEvents,
        boolean activityPeak,
        List<StrategicTimelineItem> items
) {
}
