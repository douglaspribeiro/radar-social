package com.radarsocial.services;

import com.radarsocial.models.MarketNewsEventType;
import com.radarsocial.models.MarketNewsItemRequest;
import com.radarsocial.models.MarketNewsSourceRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;

import java.time.OffsetDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@SpringBootTest
class MarketNewsServiceTest {

    @Autowired
    private MarketNewsService service;

    @Test
    void addsSourcesAndIngestsRankedSummarizedNewsItems() {
        service.addSource(new MarketNewsSourceRequest(
                "Google News SaaS",
                "https://news.google.com/rss/search?q=saas",
                "saas crm automacao vendas"
        ));

        var item = service.ingest(new MarketNewsItemRequest(
                "Startup SaaS lança parceria para automacao de vendas",
                "https://example.com/news/1",
                "Example News",
                "A empresa anunciou uma parceria estrategica para CRM, automacao comercial e produtividade de times de vendas.",
                "saas crm automacao vendas",
                OffsetDateTime.now()
        ));

        assertThat(service.sources()).hasSize(1);
        assertThat(item.eventType()).isEqualTo(MarketNewsEventType.PARTNERSHIP);
        assertThat(item.relevanceScore()).isGreaterThan(0.5);
        assertThat(item.summaryBullets().split("\\n")).hasSize(3);
        assertThat(service.feed(null)).extracting("title").contains(item.title());
    }

    @Test
    void classifiesCommonMarketEvents() {
        assertThat(service.classify("empresa recebe funding em rodada series a")).isEqualTo(MarketNewsEventType.FUNDING);
        assertThat(service.classify("concorrente anuncia acquisition e fusao")).isEqualTo(MarketNewsEventType.ACQUISITION);
        assertThat(service.classify("marca faz launch de novo produto")).isEqualTo(MarketNewsEventType.LAUNCH);
    }

    @Test
    void deduplicatesItemsByUrlAndTitle() {
        MarketNewsItemRequest request = new MarketNewsItemRequest(
                "Rodada de investimento em retail tech",
                "https://example.com/news/2",
                "Example News",
                "Retail tech recebeu investimento para expandir produto.",
                "retail investimento produto",
                OffsetDateTime.now()
        );

        var first = service.ingest(request);
        var second = service.ingest(request);

        assertThat(second.id()).isEqualTo(first.id());
        assertThat(service.feed(MarketNewsEventType.FUNDING)).hasSize(1);
    }
}
