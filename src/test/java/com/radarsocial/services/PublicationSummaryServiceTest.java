package com.radarsocial.services;

import com.radarsocial.models.IntentTag;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PublicationSummaryServiceTest {

    private final PublicationSummaryService service = new PublicationSummaryService();

    @Test
    void classifiesLaunchIntent() {
        assertThat(service.classifyIntent("Chegou nosso novo produto em pre venda"))
                .isEqualTo(IntentTag.LAUNCH);
    }

    @Test
    void limitsSummaryLength() {
        String summary = service.summarize("a".repeat(180));

        assertThat(summary).hasSize(140);
        assertThat(summary).endsWith("...");
    }
}

