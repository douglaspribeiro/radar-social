package com.radarsocial.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AiGenerationRequest(@NotNull AiGenerationType type, @NotBlank String idempotencyKey, @NotBlank String instruction) { }
