package com.radarsocial.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record MonitoredTermRequest(
        @NotBlank String term,
        @NotNull TermType termType,
        Integer spikeThreshold
) {
}
