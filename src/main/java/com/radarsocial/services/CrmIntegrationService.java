package com.radarsocial.services;

import com.radarsocial.models.CrmEventPushRequest;
import com.radarsocial.models.CrmIntegration;
import com.radarsocial.models.CrmIntegrationRequest;
import com.radarsocial.models.CrmObjectMapping;
import com.radarsocial.models.CrmObjectMappingRequest;
import com.radarsocial.models.CrmProvider;
import com.radarsocial.models.CrmTimelineActivity;
import com.radarsocial.models.MonitoredProfile;
import com.radarsocial.models.SocialPublication;
import com.radarsocial.repositories.CrmIntegrationRepository;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
public class CrmIntegrationService {

    private static final long DEFAULT_ACCOUNT_ID = QuotaService.DEFAULT_ACCOUNT_ID;

    private final CrmIntegrationRepository repository;
    private final RestClient restClient;
    private final Map<CrmProvider, CrmConnector> connectors;

    public CrmIntegrationService(
            CrmIntegrationRepository repository,
            RestClient.Builder restClientBuilder,
            List<CrmConnector> connectorList
    ) {
        this.repository = repository;
        this.restClient = restClientBuilder.build();
        this.connectors = new EnumMap<>(CrmProvider.class);
        connectorList.forEach(connector -> this.connectors.put(connector.provider(), connector));
    }

    public CrmIntegration connect(CrmIntegrationRequest request) {
        return repository.saveIntegration(new CrmIntegration(
                0,
                DEFAULT_ACCOUNT_ID,
                request.provider(),
                request.name().trim(),
                request.accessToken().trim(),
                apiBaseUrl(request),
                true,
                null
        ));
    }

    public CrmObjectMapping mapObject(CrmObjectMappingRequest request) {
        return repository.saveMapping(new CrmObjectMapping(
                0,
                DEFAULT_ACCOUNT_ID,
                request.profileId(),
                request.provider(),
                request.objectType(),
                request.externalObjectId().trim(),
                request.externalObjectName().trim(),
                null
        ));
    }

    public List<CrmTimelineActivity> push(CrmEventPushRequest request) {
        return pushEvent(
                request.profileId(),
                request.publicationId(),
                request.eventType().trim(),
                request.title().trim(),
                request.body().trim()
        );
    }

    public List<CrmTimelineActivity> pushPublication(MonitoredProfile profile, SocialPublication publication) {
        return pushEvent(
                profile.id(),
                publication.id(),
                publication.type().name(),
                "Movimento de @" + profile.handle(),
                publication.summary()
        );
    }

    public List<CrmIntegration> integrations() {
        return repository.integrations(DEFAULT_ACCOUNT_ID);
    }

    public List<CrmObjectMapping> mappings() {
        return repository.mappings(DEFAULT_ACCOUNT_ID);
    }

    public List<CrmTimelineActivity> recentActivities() {
        return repository.recentActivities(DEFAULT_ACCOUNT_ID, 30);
    }

    private List<CrmTimelineActivity> pushEvent(long profileId, Long publicationId, String eventType, String title, String body) {
        return repository.mappingsForProfile(DEFAULT_ACCOUNT_ID, profileId)
                .stream()
                .flatMap(mapping -> repository.activeIntegration(DEFAULT_ACCOUNT_ID, mapping.provider()).stream()
                        .map(integration -> deliver(integration, mapping, publicationId, eventType, title, body)))
                .toList();
    }

    private CrmTimelineActivity deliver(
            CrmIntegration integration,
            CrmObjectMapping mapping,
            Long publicationId,
            String eventType,
            String title,
            String body
    ) {
        CrmConnector connector = connectors.get(mapping.provider());
        if (connector == null) {
            return repository.saveActivity(activity(integration, mapping, publicationId, eventType, title, body, "FAILED", "Conector CRM nao encontrado", "{}"));
        }
        CrmPushPayload payload = connector.timelinePayload(integration, mapping, eventType, title, body);
        try {
            String response = restClient.post()
                    .uri(payload.endpoint())
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", "Bearer " + integration.accessToken())
                    .body(payload.body())
                    .retrieve()
                    .body(String.class);
            return repository.saveActivity(activity(integration, mapping, publicationId, eventType, title, body, "SYNCED", response, payload.body()));
        } catch (RuntimeException exception) {
            return repository.saveActivity(activity(integration, mapping, publicationId, eventType, title, body, "RETRY", exception.getMessage(), payload.body()));
        }
    }

    private CrmTimelineActivity activity(
            CrmIntegration integration,
            CrmObjectMapping mapping,
            Long publicationId,
            String eventType,
            String title,
            String body,
            String status,
            String responseBody,
            String payload
    ) {
        return new CrmTimelineActivity(
                0,
                integration.id(),
                mapping.id(),
                mapping.profileId(),
                publicationId,
                integration.provider(),
                eventType,
                title,
                body,
                payload,
                status,
                null,
                responseBody,
                null
        );
    }

    private String apiBaseUrl(CrmIntegrationRequest request) {
        if (request.apiBaseUrl() != null && !request.apiBaseUrl().isBlank()) {
            return request.apiBaseUrl().trim();
        }
        return switch (request.provider()) {
            case HUBSPOT -> "https://api.hubapi.com";
            case PIPEDRIVE -> "https://api.pipedrive.com";
        };
    }
}
