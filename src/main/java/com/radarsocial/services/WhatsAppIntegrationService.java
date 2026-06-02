package com.radarsocial.services;

import com.radarsocial.models.AlertFrequency;
import com.radarsocial.models.PricingChangeEvent;
import com.radarsocial.models.SocialPublication;
import com.radarsocial.models.WhatsAppConfigRequest;
import com.radarsocial.models.WhatsAppConfiguration;
import com.radarsocial.repositories.WhatsAppIntegrationRepository;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import static com.radarsocial.services.QuotaService.DEFAULT_ACCOUNT_ID;

@Service
public class WhatsAppIntegrationService {

    private final WhatsAppIntegrationRepository repository;
    private final RestClient restClient;

    public WhatsAppIntegrationService(WhatsAppIntegrationRepository repository, RestClient.Builder restClientBuilder) {
        this.repository = repository;
        this.restClient = restClientBuilder.build();
    }

    public WhatsAppConfiguration configuration() {
        return repository.find(DEFAULT_ACCOUNT_ID).orElse(null);
    }

    public WhatsAppConfiguration configure(WhatsAppConfigRequest request) {
        return repository.save(new WhatsAppConfiguration(
                DEFAULT_ACCOUNT_ID,
                request.phoneNumberId(),
                request.recipientPhone(),
                request.accessToken(),
                true,
                request.alertFrequency() == null ? AlertFrequency.REALTIME : request.alertFrequency(),
                false,
                "123456",
                blankDefault(request.enabledEvents(), "ALL"),
                hourDefault(request.allowedFromHour(), 0),
                hourDefault(request.allowedToHour(), 23)
        ));
    }

    public WhatsAppConfiguration verifyOptIn(String code) {
        WhatsAppConfiguration configuration = configuration();
        if (configuration == null || !configuration.verificationCode().equals(code)) {
            throw new IllegalArgumentException("Codigo de verificacao invalido");
        }
        return repository.markVerified(DEFAULT_ACCOUNT_ID);
    }

    public void sendPublicationAlert(SocialPublication publication) {
        WhatsAppConfiguration configuration = configuration();
        if (!canSend(configuration, publication.intentTag().name())) {
            return;
        }
        if (configuration.alertFrequency() == AlertFrequency.DIGEST) {
            repository.recordDelivery(DEFAULT_ACCOUNT_ID, publication.id(), "queued_digest");
            return;
        }
        String status = "queued";
        if (configuration.accessToken().startsWith("EAA")) {
            restClient.post()
                    .uri("https://graph.facebook.com/v19.0/{phoneNumberId}/messages", configuration.phoneNumberId())
                    .header("Authorization", "Bearer " + configuration.accessToken())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(payload(configuration, publication))
                    .retrieve()
                    .toBodilessEntity();
            status = "sent";
        }
        repository.recordDelivery(DEFAULT_ACCOUNT_ID, publication.id(), status);
    }

    public void sendPricingAlert(SocialPublication publication, PricingChangeEvent event) {
        WhatsAppConfiguration configuration = configuration();
        if (!canSend(configuration, "PRICING")) {
            return;
        }
        String status = "queued_pricing";
        if (configuration.alertFrequency() == AlertFrequency.DIGEST) {
            repository.recordDelivery(DEFAULT_ACCOUNT_ID, publication.id(), "queued_pricing_digest");
            return;
        }
        if (configuration.accessToken().startsWith("EAA")) {
            restClient.post()
                    .uri("https://graph.facebook.com/v19.0/{phoneNumberId}/messages", configuration.phoneNumberId())
                    .header("Authorization", "Bearer " + configuration.accessToken())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(pricingPayload(configuration, publication, event))
                    .retrieve()
                    .toBodilessEntity();
            status = "sent_pricing";
        }
        repository.recordDelivery(DEFAULT_ACCOUNT_ID, publication.id(), status);
    }

    String payload(WhatsAppConfiguration configuration, SocialPublication publication) {
        String text = templateFor(publication.intentTag().name()) + ": " + publication.intentTag()
                + " detectado. " + publication.summary()
                + " Abrir painel: http://localhost:8080/monitoring";
        return """
                {
                  "messaging_product": "whatsapp",
                  "to": "%s",
                  "type": "text",
                  "text": {"preview_url": true, "body": "%s"}
                }
                """.formatted(configuration.recipientPhone(), escape(text));
    }

    String pricingPayload(WhatsAppConfiguration configuration, SocialPublication publication, PricingChangeEvent event) {
        String text = templateFor("PRICING") + ": " + event.signalType()
                + " em " + event.severity()
                + ". Termo: " + event.matchedTerm()
                + ". " + event.context()
                + " Abrir: http://localhost:8080/monitoring#publication-" + publication.id();
        return """
                {
                  "messaging_product": "whatsapp",
                  "to": "%s",
                  "type": "text",
                  "text": {"preview_url": true, "body": "%s"}
                }
                """.formatted(configuration.recipientPhone(), escape(text));
    }

    private String escape(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private boolean canSend(WhatsAppConfiguration configuration, String event) {
        if (configuration == null || !configuration.enabled() || !configuration.optedIn()) {
            return false;
        }
        int hour = java.time.LocalTime.now().getHour();
        boolean inWindow = configuration.allowedFromHour() <= configuration.allowedToHour()
                ? hour >= configuration.allowedFromHour() && hour <= configuration.allowedToHour()
                : hour >= configuration.allowedFromHour() || hour <= configuration.allowedToHour();
        return inWindow && (configuration.enabledEvents().contains("ALL") || configuration.enabledEvents().contains(event));
    }

    private String templateFor(String event) {
        return switch (event) {
            case "PRICING" -> "RadarSocial pricing critico";
            case "LAUNCH" -> "RadarSocial lancamento competitivo";
            case "PROMOTION" -> "RadarSocial promocao concorrente";
            default -> "RadarSocial alerta competitivo";
        };
    }

    private String blankDefault(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value.trim();
    }

    private int hourDefault(Integer value, int fallback) {
        if (value == null) {
            return fallback;
        }
        return Math.max(0, Math.min(23, value));
    }
}
