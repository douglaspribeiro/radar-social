package com.radarsocial.models;

public record PlatformStatus(
        String headline,
        String summary,
        int monitoredProfiles,
        int signalsToday
) {
}

