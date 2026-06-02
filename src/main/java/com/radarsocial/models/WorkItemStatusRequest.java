package com.radarsocial.models;

import jakarta.validation.constraints.NotNull;

public record WorkItemStatusRequest(
        @NotNull Long actorMemberId,
        @NotNull WorkItemStatus status
) {
}
