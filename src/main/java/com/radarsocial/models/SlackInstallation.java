package com.radarsocial.models;

public record SlackInstallation(
        long accountId,
        String workspaceId,
        String workspaceName,
        String channelId,
        String channelName,
        String webhookUrl,
        boolean enabledEvents,
        AlertFrequency alertFrequency
) {
}
