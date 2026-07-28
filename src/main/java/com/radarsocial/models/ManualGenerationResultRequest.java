package com.radarsocial.models;

import jakarta.validation.constraints.NotBlank;

public record ManualGenerationResultRequest(long generationId, @NotBlank String resultText) { }
