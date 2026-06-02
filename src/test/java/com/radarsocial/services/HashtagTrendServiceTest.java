package com.radarsocial.services;

import com.radarsocial.models.HashtagTrendFilter;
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
class HashtagTrendServiceTest {

    @Autowired
    private PublicationMonitoringService monitoringService;

    @Autowired
    private HashtagTrendService hashtagTrendService;

    @Test
    void indexesHashtagsFromNewPublicationsAndCalculatesGrowthVelocity() {
        ingest("brand", SocialNetwork.INSTAGRAM, "old-1", "Campanha #SaaS #Growth", OffsetDateTime.now().minusDays(12));
        ingest("brand", SocialNetwork.INSTAGRAM, "new-1", "Novo post #SaaS #Growth #Growth", OffsetDateTime.now().minusDays(2));
        ingest("brand", SocialNetwork.INSTAGRAM, "new-2", "Oferta #Growth #AI", OffsetDateTime.now().minusDays(1));

        var report = hashtagTrendService.report(new HashtagTrendFilter(SocialNetwork.INSTAGRAM, 7));

        assertThat(report.items()).extracting("hashtag").contains("growth", "saas", "ai");
        assertThat(report.items())
                .filteredOn(item -> item.hashtag().equals("growth"))
                .first()
                .satisfies(item -> {
                    assertThat(item.currentVolume()).isEqualTo(3);
                    assertThat(item.previousVolume()).isEqualTo(1);
                    assertThat(item.growthVelocity()).isEqualTo(2.0);
                    assertThat(item.sparkline()).hasSize(7);
                });
    }

    @Test
    void filtersTrendRankingByNetwork() {
        ingest("insta", SocialNetwork.INSTAGRAM, "ig-1", "Post #Retail", OffsetDateTime.now());
        ingest("linkedin", SocialNetwork.LINKEDIN, "li-1", "Post #B2B", OffsetDateTime.now());

        var instagram = hashtagTrendService.report(new HashtagTrendFilter(SocialNetwork.INSTAGRAM, 30));
        var linkedIn = hashtagTrendService.report(new HashtagTrendFilter(SocialNetwork.LINKEDIN, 30));

        assertThat(instagram.items()).extracting("hashtag").containsExactly("retail");
        assertThat(linkedIn.items()).extracting("hashtag").containsExactly("b2b");
    }

    @Test
    void normalizesAccentedHashtagsAndIgnoresDuplicatesPerPublicationInCountingRows() {
        ingest("cafe", SocialNetwork.TIKTOK, "tt-1", "Trend #Café #Cafe #Café", OffsetDateTime.now());

        var report = hashtagTrendService.report(new HashtagTrendFilter(SocialNetwork.TIKTOK, 7));

        assertThat(report.items()).hasSize(1)
                .first()
                .satisfies(item -> {
                    assertThat(item.hashtag()).isEqualTo("cafe");
                    assertThat(item.currentVolume()).isEqualTo(3);
                });
        assertThat(hashtagTrendService.recentObservations()).hasSize(1);
    }

    private void ingest(String handle, SocialNetwork network, String externalId, String text, OffsetDateTime publishedAt) {
        monitoringService.ingest(new NewPublicationRequest(
                handle,
                network,
                externalId,
                PublicationType.POST,
                text,
                null,
                "{}",
                publishedAt
        ));
    }
}
