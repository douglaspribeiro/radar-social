package com.radarsocial.models;

import java.time.DayOfWeek;
import java.time.LocalTime;

public record ReportPreference(
        long accountId,
        String email,
        DayOfWeek sendDay,
        LocalTime sendTime,
        String timezone,
        boolean subscribed,
        String unsubscribeToken
) {
}

