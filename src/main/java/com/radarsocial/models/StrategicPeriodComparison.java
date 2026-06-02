package com.radarsocial.models;

import java.time.LocalDate;
import java.util.List;

public record StrategicPeriodComparison(
        LocalDate firstStart,
        LocalDate firstEnd,
        LocalDate secondStart,
        LocalDate secondEnd,
        int firstTotal,
        int secondTotal,
        List<StrategicComparisonItem> items
) {
}
