package com.radarsocial.services;

import com.radarsocial.models.NewPublicationRequest;
import com.radarsocial.models.PublicationType;
import com.radarsocial.models.SocialNetwork;
import com.radarsocial.models.StrategySignalType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.time.OffsetDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@SpringBootTest
class StrategicTimelineServiceTest {

    @Autowired
    private PublicationMonitoringService monitoringService;

    @Autowired
    private StrategicTimelineService strategicTimelineService;

    @Test
    void buildsMonthlyTimelineWithSignalFiltersAndHighlights() {
        ingest("timeline-brand", "tl-1", "Lançamento do novo produto beta com campanha exclusiva", OffsetDateTime.now().minusDays(20));
        ingest("timeline-brand", "tl-2", "Parceria collab com @creator-one para nova campanha", OffsetDateTime.now().minusDays(2));
        ingest("timeline-brand", "tl-3", "Crise de instabilidade e reclamação urgente", OffsetDateTime.now().minusDays(1));

        var full = strategicTimelineService.report("timeline-brand", null, 30, null, null, null, null);
        var partnerships = strategicTimelineService.report("timeline-brand", "PARTNERSHIP", 30, null, null, null, null);

        assertThat(full.months()).isNotEmpty();
        assertThat(full.highlights()).extracting("signalType")
                .contains(StrategySignalType.LAUNCH, StrategySignalType.CRISIS);
        assertThat(partnerships.months())
                .flatExtracting("items")
                .extracting("signalType")
                .containsOnly(StrategySignalType.PARTNERSHIP);
    }

    @Test
    void comparesSelectedPeriodsAndAppliesPlanRetention() {
        ingest("compare-brand", "old", "Campanha antiga com cupom", OffsetDateTime.now().minusDays(45));
        ingest("compare-brand", "new", "Campanha nova com desconto", OffsetDateTime.now().minusDays(2));

        var report = strategicTimelineService.report(
                "compare-brand",
                "CAMPAIGN",
                365,
                LocalDate.now().minusDays(7),
                LocalDate.now(),
                LocalDate.now().minusDays(60),
                LocalDate.now().minusDays(31)
        );

        assertThat(report.periodDays()).isEqualTo(30);
        assertThat(report.retentionDays()).isEqualTo(30);
        assertThat(report.comparison().firstTotal()).isEqualTo(1);
        assertThat(report.comparison().secondStart()).isEqualTo(LocalDate.now().minusDays(29));
    }

    @Test
    void exportsTimelineAsHtmlReport() {
        ingest("export-brand", "export-1", "Novo lançamento com oferta exclusiva", OffsetDateTime.now());

        var export = strategicTimelineService.export("export-brand", null, 30);

        assertThat(export.id()).isPositive();
        assertThat(export.title()).contains("@export-brand");
        assertThat(export.htmlReport()).contains("Evolucao estrategica", "Lancamento");
        assertThat(strategicTimelineService.recentExports()).extracting("id").contains(export.id());
    }

    private void ingest(String profileHandle, String externalId, String text, OffsetDateTime publishedAt) {
        monitoringService.ingest(new NewPublicationRequest(
                profileHandle,
                SocialNetwork.INSTAGRAM,
                externalId,
                PublicationType.POST,
                text,
                null,
                "{\"likes\":100,\"comments\":20}",
                publishedAt
        ));
    }
}
