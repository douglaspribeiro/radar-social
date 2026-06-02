package com.radarsocial.services;

import com.radarsocial.models.CrmIntegration;
import com.radarsocial.models.CrmObjectMapping;
import com.radarsocial.models.CrmObjectType;
import com.radarsocial.models.CrmProvider;
import org.springframework.stereotype.Component;

@Component
public class PipedriveCrmConnector implements CrmConnector {

    @Override
    public CrmProvider provider() {
        return CrmProvider.PIPEDRIVE;
    }

    @Override
    public CrmPushPayload timelinePayload(
            CrmIntegration integration,
            CrmObjectMapping mapping,
            String eventType,
            String title,
            String body
    ) {
        String endpoint = stripTrailingSlash(integration.apiBaseUrl()) + "/v1/notes";
        String ownerField = ownerField(mapping.objectType());
        String payload = "{"
                + "\"content\":\"" + escape("<strong>" + title + "</strong><br>" + body + "<br>Evento: " + eventType) + "\","
                + "\"" + ownerField + "\":" + escapeNumber(mapping.externalObjectId())
                + "}";
        return new CrmPushPayload(endpoint, payload);
    }

    private String ownerField(CrmObjectType objectType) {
        return switch (objectType) {
            case DEAL -> "deal_id";
            case ORGANIZATION, COMPANY -> "org_id";
            case PERSON, CONTACT -> "person_id";
        };
    }

    private String escapeNumber(String value) {
        return value.replaceAll("[^0-9]", "").isBlank() ? "0" : value.replaceAll("[^0-9]", "");
    }

    private String stripTrailingSlash(String value) {
        return value.replaceFirst("/+$", "");
    }

    private String escape(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
