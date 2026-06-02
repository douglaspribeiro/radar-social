package com.radarsocial.services;

import com.radarsocial.models.NewPublicationRequest;
import com.radarsocial.models.PublicationType;
import com.radarsocial.models.SocialNetwork;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@SpringBootTest
class WeeklyReportServiceTest {

    @Autowired
    private PublicationMonitoringService monitoringService;

    @Autowired
    private WeeklyReportService weeklyReportService;

    @Test
    void generatesExecutiveReportAndQueuesEmailDelivery() {
        monitoringService.ingest(new NewPublicationRequest(
                "digest-brand",
                SocialNetwork.INSTAGRAM,
                "digest-post-1",
                PublicationType.POST,
                "Campanha de lancamento com desconto progressivo",
                null,
                null,
                null
        ));

        var report = weeklyReportService.generateAndSend(QuotaService.DEFAULT_ACCOUNT_ID);

        assertThat(report.subject()).contains("RadarSocial");
        assertThat(report.htmlBody()).contains("Destaques executivos");
        assertThat(report.publicationCount()).isEqualTo(1);
        assertThat(report.alertCount()).isEqualTo(1);
    }
}

