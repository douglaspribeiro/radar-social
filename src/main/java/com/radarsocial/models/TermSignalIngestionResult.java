package com.radarsocial.models;

import java.util.List;

public record TermSignalIngestionResult(
        int matchedTerms,
        List<TermSignal> signals,
        List<TermSpikeAlert> alerts
) {
}
