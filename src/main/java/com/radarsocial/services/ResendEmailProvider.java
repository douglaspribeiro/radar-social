package com.radarsocial.services;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Map;
import java.util.UUID;

@Component
public class ResendEmailProvider implements EmailProvider {

    private final RestClient restClient;
    private final String apiKey;
    private final String from;

    public ResendEmailProvider(
            RestClient.Builder restClientBuilder,
            @Value("${radarsocial.email.resend.api-key:}") String apiKey,
            @Value("${radarsocial.email.from:RadarSocial <reports@radarsocial.local>}") String from
    ) {
        this.restClient = restClientBuilder.baseUrl("https://api.resend.com").build();
        this.apiKey = apiKey;
        this.from = from;
    }

    @Override
    public EmailSendResult send(EmailMessage message) {
        if (apiKey == null || apiKey.isBlank()) {
            return new EmailSendResult("resend", "queued_without_api_key", "local-" + UUID.randomUUID());
        }

        Map<?, ?> response = restClient.post()
                .uri("/emails")
                .header("Authorization", "Bearer " + apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of(
                        "from", from,
                        "to", message.to(),
                        "subject", message.subject(),
                        "html", message.htmlBody()
                ))
                .retrieve()
                .body(Map.class);

        String messageId = response == null ? null : String.valueOf(response.get("id"));
        return new EmailSendResult("resend", "sent", messageId);
    }
}

