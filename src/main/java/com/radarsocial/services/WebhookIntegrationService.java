package com.radarsocial.services;

import com.radarsocial.models.WebhookDelivery;
import com.radarsocial.models.WebhookEventType;
import com.radarsocial.models.WebhookSubscription;
import com.radarsocial.models.WebhookSubscriptionRequest;
import com.radarsocial.repositories.WebhookRepository;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.OffsetDateTime;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class WebhookIntegrationService {

    private static final long DEFAULT_ACCOUNT_ID = QuotaService.DEFAULT_ACCOUNT_ID;

    private final WebhookRepository repository;
    private final RestClient restClient;

    public WebhookIntegrationService(WebhookRepository repository, RestClient.Builder restClientBuilder) {
        this.repository = repository;
        this.restClient = restClientBuilder.build();
    }

    public WebhookSubscription create(WebhookSubscriptionRequest request) {
        String secret = request.secret() == null || request.secret().isBlank() ? randomSecret() : request.secret().trim();
        return repository.save(new WebhookSubscription(
                0,
                DEFAULT_ACCOUNT_ID,
                request.name().trim(),
                request.targetUrl().trim(),
                secret,
                normalizeEvents(request.enabledEvents()),
                true,
                null
        ));
    }

    public List<WebhookSubscription> subscriptions() {
        return repository.findAll(DEFAULT_ACCOUNT_ID);
    }

    public List<WebhookDelivery> deliveries() {
        return repository.recentDeliveries(30);
    }

    public List<String> eventCatalog() {
        return List.of("POST", "STORY", "ALERT", "KEYWORD_ALERT", "COMPETITOR_MOVE");
    }

    public Map<String, Object> zapierSample(WebhookEventType eventType) {
        return Map.of(
                "event", eventType.name(),
                "id", "sample-" + eventType.name().toLowerCase(Locale.ROOT),
                "title", "RadarSocial " + eventType.name(),
                "occurredAt", OffsetDateTime.now().toString(),
                "url", "http://localhost:8080/monitoring"
        );
    }

    public List<WebhookDelivery> dispatch(WebhookEventType eventType, Map<String, Object> payload) {
        String json = jsonPayload(eventType, payload);
        return repository.findActiveForEvent(DEFAULT_ACCOUNT_ID, eventType).stream()
                .map(subscription -> deliver(subscription, eventType, json, 1))
                .toList();
    }

    public WebhookDelivery test(long subscriptionId, WebhookEventType eventType) {
        WebhookSubscription subscription = repository.findById(subscriptionId)
                .orElseThrow(() -> new IllegalArgumentException("Webhook nao encontrado"));
        return deliver(subscription, eventType, jsonPayload(eventType, zapierSample(eventType)), 1);
    }

    WebhookDelivery deliver(WebhookSubscription subscription, WebhookEventType eventType, String payload, int attempt) {
        String signature = signature(subscription.secret(), payload);
        try {
            String response = restClient.post()
                    .uri(subscription.targetUrl())
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("X-RadarSocial-Event", eventType.name())
                    .header("X-RadarSocial-Signature", signature)
                    .body(payload)
                    .retrieve()
                    .body(String.class);
            return repository.saveDelivery(subscription, eventType, payload, signature, "DELIVERED", 200, response, attempt, null);
        } catch (RuntimeException exception) {
            OffsetDateTime retryAt = attempt >= 3 ? null : OffsetDateTime.now().plusMinutes(5L * attempt);
            String status = attempt >= 3 ? "FAILED" : "RETRY";
            return repository.saveDelivery(subscription, eventType, payload, signature, status, null, exception.getMessage(), attempt, retryAt);
        }
    }

    String signature(String secret, String payload) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return "sha256=" + HexFormat.of().formatHex(mac.doFinal(payload.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception exception) {
            throw new IllegalStateException("Nao foi possivel assinar webhook", exception);
        }
    }

    private String jsonPayload(WebhookEventType eventType, Map<String, Object> payload) {
        StringBuilder builder = new StringBuilder("{\"event\":\"").append(eventType.name()).append("\"");
        for (Map.Entry<String, Object> entry : payload.entrySet()) {
            builder.append(",\"").append(entry.getKey()).append("\":\"")
                    .append(String.valueOf(entry.getValue()).replace("\"", "\\\""))
                    .append("\"");
        }
        return builder.append("}").toString();
    }

    private String normalizeEvents(String events) {
        if (events == null || events.isBlank()) {
            return "ALL";
        }
        return events.trim().toUpperCase(Locale.ROOT);
    }

    private String randomSecret() {
        byte[] bytes = new byte[16];
        new SecureRandom().nextBytes(bytes);
        return HexFormat.of().formatHex(bytes);
    }
}
