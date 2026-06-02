package com.radarsocial.models;

import java.time.LocalDate;
import java.util.List;

public record StrategicTimelineReport(
        String profileHandle,
        String signalType,
        int periodDays,
        int retentionDays,
        LocalDate periodStart,
        LocalDate periodEnd,
        List<StrategicTimelineMonth> months,
        List<StrategicTimelineItem> highlights,
        StrategicPeriodComparison comparison
) {
}
