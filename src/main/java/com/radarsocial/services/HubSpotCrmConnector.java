package com.radarsocial.services;

import com.radarsocial.models.CrmIntegration;
import com.radarsocial.models.CrmObjectMapping;
import com.radarsocial.models.CrmProvider;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;

@Component
public class HubSpotCrmConnector implements CrmConnector {

    @Override
    public CrmProvider provider() {
        return CrmProvider.HUBSPOT;
    }

    @Override
    public CrmPushPayload timelinePayload(
            CrmIntegration integration,
            CrmObjectMapping mapping,
            String eventType,
            String title,
            String body
    ) {
        String endpoint = stripTrailingSlash(integration.apiBaseUrl()) + "/crm/v3/objects/notes";
        String payload = "{"
                + "\"properties\":{"
                + "\"hs_timestamp\":\"" + OffsetDateTime.now() + "\","
                + "\"hs_note_body\":\"" + escape(title + "\\n\\n" + body) + "\","
                + "\"radarsocial_event_type\":\"" + escape(eventType) + "\""
                + "},"
                + "\"associations\":[{"
                + "\"to\":{\"id\":\"" + escape(mapping.externalObjectId()) + "\"},"
                + "\"types\":[{\"associationCategory\":\"HUBSPOT_DEFINED\",\"associationTypeId\":202}]"
                + "}]"
                + "}";
        return new CrmPushPayload(endpoint, payload);
    }

    private String stripTrailingSlash(String value) {
        return value.replaceFirst("/+$", "");
    }

    private String escape(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
