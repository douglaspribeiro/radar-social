package com.radarsocial.services;

import com.radarsocial.models.CrmEventPushRequest;
import com.radarsocial.models.CrmIntegrationRequest;
import com.radarsocial.models.CrmObjectMappingRequest;
import com.radarsocial.models.CrmObjectType;
import com.radarsocial.models.CrmProvider;
import com.radarsocial.models.MonitoredProfileRequest;
import com.radarsocial.models.NewPublicationRequest;
import com.radarsocial.models.PublicationType;
import com.radarsocial.models.SocialNetwork;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;

import java.time.OffsetDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@SpringBootTest
class CrmIntegrationServiceTest {

    @Autowired
    private CrmIntegrationService crmService;

    @Autowired
    private PublicationMonitoringService monitoringService;

    @Test
    void connectsHubSpotAndPipedriveMapsObjectsAndLogsTimelinePushes() {
        var profile = monitoringService.connectProfile(new MonitoredProfileRequest(
                "Acme",
                "acme",
                SocialNetwork.INSTAGRAM
        ));

        crmService.connect(new CrmIntegrationRequest(
                CrmProvider.HUBSPOT,
                "HubSpot",
                "test-token",
                "http://localhost:9"
        ));
        crmService.connect(new CrmIntegrationRequest(
                CrmProvider.PIPEDRIVE,
                "Pipedrive",
                "test-token",
                "http://localhost:9"
        ));
        crmService.mapObject(new CrmObjectMappingRequest(
                profile.id(),
                CrmProvider.HUBSPOT,
                CrmObjectType.COMPANY,
                "123",
                "Acme Company"
        ));
        crmService.mapObject(new CrmObjectMappingRequest(
                profile.id(),
                CrmProvider.PIPEDRIVE,
                CrmObjectType.DEAL,
                "456",
                "Acme Deal"
        ));

        var activities = crmService.push(new CrmEventPushRequest(
                profile.id(),
                null,
                "COMPETITOR_MOVE",
                "Concorrente em campanha",
                "Novo lancamento capturado pelo RadarSocial."
        ));

        assertThat(activities).hasSize(2);
        assertThat(activities).extracting("provider").containsExactlyInAnyOrder(CrmProvider.HUBSPOT, CrmProvider.PIPEDRIVE);
        assertThat(activities).extracting("status").containsOnly("RETRY");
        assertThat(activities.stream().map(activity -> activity.payload()).toList())
                .anySatisfy(payload -> assertThat(payload).contains("hs_note_body").doesNotContain("api_token"))
                .anySatisfy(payload -> assertThat(payload).contains("deal_id"));
        assertThat(crmService.integrations()).hasSize(2);
        assertThat(crmService.mappings()).hasSize(2);
    }

    @Test
    void pushesPublicationEventsAutomaticallyForMappedProfiles() {
        var profile = monitoringService.connectProfile(new MonitoredProfileRequest(
                "Beta",
                "beta",
                SocialNetwork.INSTAGRAM
        ));
        crmService.connect(new CrmIntegrationRequest(
                CrmProvider.HUBSPOT,
                "HubSpot",
                "test-token",
                "http://localhost:9"
        ));
        crmService.mapObject(new CrmObjectMappingRequest(
                profile.id(),
                CrmProvider.HUBSPOT,
                CrmObjectType.CONTACT,
                "789",
                "Beta Buyer"
        ));

        monitoringService.ingest(new NewPublicationRequest(
                "beta",
                SocialNetwork.INSTAGRAM,
                "post-crm-1",
                PublicationType.POST,
                "Novo produto premium para clientes enterprise",
                null,
                "{\"likes\":180}",
                OffsetDateTime.now()
        ));

        assertThat(crmService.recentActivities())
                .hasSize(1)
                .first()
                .satisfies(activity -> {
                    assertThat(activity.profileId()).isEqualTo(profile.id());
                    assertThat(activity.eventType()).isEqualTo("POST");
                    assertThat(activity.title()).contains("@beta");
                    assertThat(activity.status()).isEqualTo("RETRY");
                });
    }
}
