package com.radarsocial.services;

import com.radarsocial.models.NewPublicationRequest;
import com.radarsocial.models.PublicationType;
import com.radarsocial.models.SocialNetwork;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@SpringBootTest
class PublicationMonitoringServiceTest {

    @Autowired
    private PublicationMonitoringService service;

    @Test
    void ingestsNewPublicationAndCreatesAlert() {
        NewPublicationRequest request = new NewPublicationRequest(
                "concorrente",
                SocialNetwork.INSTAGRAM,
                "post-001",
                PublicationType.POST,
                "Lancamento de produto com oferta especial para a semana",
                "https://example.com/image.jpg",
                "{\"likes\":10}",
                null
        );

        var result = service.ingest(request);

        assertThat(result.created()).isTrue();
        assertThat(result.publication().summary()).contains("Lancamento");
        assertThat(result.alert()).isNotNull();
        assertThat(service.recentPublications())
                .anyMatch(publication -> publication.externalId().equals("post-001"));
        assertThat(service.recentAlerts())
                .anyMatch(alert -> alert.publicationId() == result.publication().id());
    }

    @Test
    void createsPricingAlertsForOfferSignals() {
        NewPublicationRequest request = new NewPublicationRequest(
                "pricing-brand",
                SocialNetwork.INSTAGRAM,
                "pricing-001",
                PublicationType.POST,
                "Novo plano com 30% de desconto e cupom BLACK",
                null,
                "{\"bio\":\"new price available\"}",
                null
        );

        var result = service.ingest(request);

        assertThat(result.created()).isTrue();
        assertThat(service.recentAlerts())
                .anyMatch(alert -> alert.publicationId() == result.publication().id()
                        && alert.title().contains("pricing")
                        && alert.message().contains("Link: http://localhost:8080/monitoring#publication-"));
        assertThat(service.recentAlerts())
                .anyMatch(alert -> alert.publicationId() == result.publication().id()
                        && alert.channel().name().equals("WHATSAPP"));
    }

    @Test
    void ignoresDuplicatePublication() {
        NewPublicationRequest request = new NewPublicationRequest(
                "duplicado",
                SocialNetwork.INSTAGRAM,
                "story-001",
                PublicationType.STORY,
                "Story com campanha nova",
                null,
                null,
                null
        );

        assertThat(service.ingest(request).created()).isTrue();
        assertThat(service.ingest(request).created()).isFalse();
    }
}
