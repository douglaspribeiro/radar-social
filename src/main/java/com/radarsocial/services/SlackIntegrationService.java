package com.radarsocial.services;

import com.radarsocial.models.AlertFrequency;
import com.radarsocial.models.SlackInstallRequest;
import com.radarsocial.models.SlackInstallation;
import com.radarsocial.models.SocialPublication;
import com.radarsocial.repositories.SlackIntegrationRepository;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import static com.radarsocial.services.QuotaService.DEFAULT_ACCOUNT_ID;

@Service
public class SlackIntegrationService {

    private final SlackIntegrationRepository repository;
    private final SlackBlockKitFormatter formatter;
    private final RestClient restClient;

    public SlackIntegrationService(
            SlackIntegrationRepository repository,
            SlackBlockKitFormatter formatter,
            RestClient.Builder restClientBuilder
    ) {
        this.repository = repository;
        this.formatter = formatter;
        this.restClient = restClientBuilder.build();
    }

    public SlackInstallation installation() {
        return repository.find(DEFAULT_ACCOUNT_ID).orElse(null);
    }

    public SlackInstallation install(SlackInstallRequest request) {
        return repository.save(new SlackInstallation(
                DEFAULT_ACCOUNT_ID,
                request.workspaceId(),
                request.workspaceName(),
                request.channelId(),
                request.channelName(),
                request.webhookUrl(),
                true,
                request.alertFrequency() == null ? AlertFrequency.REALTIME : request.alertFrequency()
        ));
    }

    public String oauthUrl() {
        return "https://slack.com/oauth/v2/authorize?scope=incoming-webhook,chat:write&redirect_uri=http://localhost:8080/slack/oauth/callback";
    }

    public void sendPublicationAlert(SocialPublication publication) {
        SlackInstallation installation = installation();
        if (installation == null || !installation.enabledEvents()) {
            return;
        }
        String status = "queued";
        if (installation.alertFrequency() == AlertFrequency.DIGEST) {
            repository.recordDelivery(DEFAULT_ACCOUNT_ID, publication.id(), "queued_digest");
            return;
        }
        if (installation.webhookUrl().startsWith("https://hooks.slack.com/")) {
            restClient.post()
                    .uri(installation.webhookUrl())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(formatter.format(publication))
                    .retrieve()
                    .toBodilessEntity();
            status = "sent";
        }
        repository.recordDelivery(DEFAULT_ACCOUNT_ID, publication.id(), status);
    }
}
