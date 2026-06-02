package com.radarsocial.services;

import com.radarsocial.models.AgencyBrandingRequest;
import com.radarsocial.models.NewPublicationRequest;
import com.radarsocial.models.PublicationType;
import com.radarsocial.models.SocialNetwork;
import com.radarsocial.models.WhiteLabelClientAccountRequest;
import com.radarsocial.models.WhiteLabelClientMemberRequest;
import com.radarsocial.models.WhiteLabelClientProfileRequest;
import com.radarsocial.models.WhiteLabelPermissionLevel;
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
class WhiteLabelAgencyServiceTest {

    @Autowired
    private WhiteLabelAgencyService whiteLabelService;

    @Autowired
    private PublicationMonitoringService monitoringService;

    @Test
    void configuresBrandingSubAccountsMembersAndConsolidatedUsage() {
        var agency = whiteLabelService.saveBranding(new AgencyBrandingRequest(
                "Growth Ops",
                "Growth Ops",
                "https://cdn.example.com/logo.png",
                "#2255aa",
                "insights.growthops.com"
        ));
        var client = whiteLabelService.createClient(new WhiteLabelClientAccountRequest(
                "Cliente A",
                "financeiro@clientea.com",
                WhiteLabelPermissionLevel.CLIENT_ADMIN,
                29900
        ));
        var member = whiteLabelService.addMember(new WhiteLabelClientMemberRequest(
                client.id(),
                "ana@clientea.com",
                "Ana Cliente",
                WhiteLabelPermissionLevel.ANALYST,
                true,
                true
        ));

        var profile = whiteLabelService.connectClientProfile(new WhiteLabelClientProfileRequest(
                client.id(),
                "Cliente A Instagram",
                "clientea",
                SocialNetwork.INSTAGRAM
        ));
        monitoringService.ingest(new NewPublicationRequest(
                "clientea",
                SocialNetwork.INSTAGRAM,
                "wl-post-1",
                PublicationType.POST,
                "Lançamento premium para a nova campanha",
                null,
                "{}",
                OffsetDateTime.now()
        ));

        var dashboard = whiteLabelService.dashboard();

        assertThat(agency.slug()).isEqualTo("growth-ops");
        assertThat(member.canManageProfiles()).isTrue();
        assertThat(profile.handle()).isEqualTo("clientea");
        assertThat(dashboard.clients()).hasSize(1);
        assertThat(dashboard.totalMonthlyFeeCents()).isEqualTo(29900);
        assertThat(dashboard.usage()).hasSize(1)
                .first()
                .satisfies(item -> {
                    assertThat(item.client().accountId()).isGreaterThanOrEqualTo(1000);
                    assertThat(item.profileCount()).isEqualTo(1);
                    assertThat(item.publicationCount()).isEqualTo(1);
                    assertThat(item.alertCount()).isEqualTo(1);
                    assertThat(item.monthlyFeeCents()).isEqualTo(29900);
                });
    }

    @Test
    void createsDefaultAgencyWhenDashboardIsOpenedFirst() {
        var dashboard = whiteLabelService.dashboard();

        assertThat(dashboard.agency().agencyName()).isEqualTo("RadarSocial Agency");
        assertThat(dashboard.clients()).isEmpty();
        assertThat(dashboard.totalMonthlyFeeCents()).isZero();
    }
}
