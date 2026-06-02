package com.radarsocial.services;

import com.radarsocial.models.ContentFormat;
import com.radarsocial.models.NewPublicationRequest;
import com.radarsocial.models.OwnPublicationRequest;
import com.radarsocial.models.OwnSocialAccountRequest;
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
class ContentBenchmarkServiceTest {

    @Autowired
    private PublicationMonitoringService monitoringService;

    @Autowired
    private ContentBenchmarkService benchmarkService;

    @Test
    void detectsFormatsAndCalculatesCompetitorEngagementByFormat() {
        ingestCompetitor("brand-a", "post-1", PublicationType.POST,
                "{\"format\":\"carousel\",\"likes\":120,\"comments\":20,\"shares\":10,\"saves\":5,\"followers\":1000}");
        ingestCompetitor("brand-b", "post-2", PublicationType.REEL,
                "{\"likes\":200,\"comments\":40,\"shares\":20,\"saves\":10,\"views\":2000}");

        var report = benchmarkService.report(30);

        assertThat(report.formatItems()).extracting("format")
                .contains(ContentFormat.CAROUSEL, ContentFormat.REEL);
        assertThat(report.formatItems())
                .filteredOn(item -> item.format() == ContentFormat.CAROUSEL)
                .first()
                .satisfies(item -> {
                    assertThat(item.competitorPosts()).isEqualTo(1);
                    assertThat(item.competitorAverageRate()).isEqualTo(0.155);
                });
        assertThat(report.profileItems()).extracting("profileHandle")
                .contains("brand-a", "brand-b");
    }

    @Test
    void connectsOwnAccountAndIncludesOwnPublicationsInBenchmark() {
        benchmarkService.connectOwnAccount(new OwnSocialAccountRequest(
                SocialNetwork.INSTAGRAM,
                "minha-marca",
                "oauth-token"
        ));
        benchmarkService.ingestOwnPublication(new OwnPublicationRequest(
                "minha-marca",
                SocialNetwork.INSTAGRAM,
                "own-1",
                PublicationType.POST,
                "Meu post",
                "{\"media_type\":\"video\",\"likes\":300,\"comments\":50,\"shares\":25,\"saves\":25,\"followers\":2000}",
                OffsetDateTime.now()
        ));

        var report = benchmarkService.report(30);

        assertThat(report.ownAccounts()).hasSize(1);
        assertThat(report.formatItems())
                .filteredOn(item -> item.format() == ContentFormat.VIDEO)
                .first()
                .satisfies(item -> {
                    assertThat(item.ownPosts()).isEqualTo(1);
                    assertThat(item.ownAverageRate()).isEqualTo(0.2);
                    assertThat(item.competitorPosts()).isZero();
                });
    }

    @Test
    void fallsBackToPublicationTypeWhenMetadataHasNoFormat() {
        ingestCompetitor("brand-c", "story-1", PublicationType.STORY,
                "{\"likes\":10,\"comments\":5,\"followers\":500}");

        var report = benchmarkService.report(30);

        assertThat(report.formatItems())
                .filteredOn(item -> item.format() == ContentFormat.STORY)
                .first()
                .satisfies(item -> assertThat(item.competitorAverageRate()).isEqualTo(0.03));
    }

    private void ingestCompetitor(String handle, String externalId, PublicationType type, String metadataJson) {
        monitoringService.ingest(new NewPublicationRequest(
                handle,
                SocialNetwork.INSTAGRAM,
                externalId,
                type,
                "Benchmark " + externalId,
                null,
                metadataJson,
                OffsetDateTime.now()
        ));
    }
}
