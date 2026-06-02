package com.radarsocial.models;

import jakarta.validation.constraints.NotBlank;

public record SlackInstallRequest(
        @NotBlank String workspaceId,
        @NotBlank String workspaceName,
        @NotBlank String channelId,
        @NotBlank String channelName,
        @NotBlank String webhookUrl,
        AlertFrequency alertFrequency
) {
}
