package com.radarsocial.models;

import java.util.List;

public record BusinessDirectionSummary(
        String periodNarrative,
        String focusShift,
        List<BusinessDirectionSignal> signals
) {
}
