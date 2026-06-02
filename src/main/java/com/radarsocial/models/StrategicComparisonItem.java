package com.radarsocial.models;

public record StrategicComparisonItem(
        StrategySignalType signalType,
        int firstPeriodCount,
        int secondPeriodCount,
        int delta
) {
}
