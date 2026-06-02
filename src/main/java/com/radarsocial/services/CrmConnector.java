package com.radarsocial.services;

import com.radarsocial.models.CrmIntegration;
import com.radarsocial.models.CrmObjectMapping;
import com.radarsocial.models.CrmProvider;

public interface CrmConnector {

    CrmProvider provider();

    CrmPushPayload timelinePayload(
            CrmIntegration integration,
            CrmObjectMapping mapping,
            String eventType,
            String title,
            String body
    );
}
