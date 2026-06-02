package com.radarsocial.services;

import com.radarsocial.models.WebhookEventType;
import com.radarsocial.models.WebhookSubscriptionRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@SpringBootTest
class WebhookIntegrationServiceTest {

    @Autowired
    private WebhookIntegrationService service;

    @Test
    void createsSubscriptionSignsPayloadAndLogsDelivery() {
        var subscription = service.create(new WebhookSubscriptionRequest(
                "Zapier",
                "http://localhost:9/webhook",
                "secret",
                "ALERT,KEYWORD_ALERT"
        ));

        var deliveries = service.dispatch(WebhookEventType.ALERT, Map.of("title", "Teste"));

        assertThat(subscription.secret()).isEqualTo("secret");
        assertThat(deliveries).hasSize(1);
        assertThat(deliveries.get(0).signature()).startsWith("sha256=");
        assertThat(deliveries.get(0).status()).isIn("RETRY", "FAILED");
        assertThat(service.deliveries()).extracting("eventType").contains(WebhookEventType.ALERT);
    }

    @Test
    void exposesZapierEventCatalogAndSamples() {
        assertThat(service.eventCatalog()).contains("POST", "STORY", "ALERT", "KEYWORD_ALERT", "COMPETITOR_MOVE");
        assertThat(service.zapierSample(WebhookEventType.COMPETITOR_MOVE))
                .containsEntry("event", "COMPETITOR_MOVE");
    }

    @Test
    void doesNotDispatchEventsOutsideSubscriptionFilter() {
        service.create(new WebhookSubscriptionRequest(
                "Only keyword",
                "http://localhost:9/webhook",
                "secret",
                "KEYWORD_ALERT"
        ));

        assertThat(service.dispatch(WebhookEventType.POST, Map.of("id", "post-1"))).isEmpty();
    }
}
