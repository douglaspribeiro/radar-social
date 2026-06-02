package com.radarsocial.services;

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
class InfluencerPartnerServiceTest {

    @Autowired
    private PublicationMonitoringService monitoringService;

    @Autowired
    private InfluencerPartnerService influencerPartnerService;

    @Test
    void detectsMentionsAndMetadataTagsWithInfluencerMetrics() {
        monitoringService.ingest(new NewPublicationRequest(
                "concorrente-a",
                SocialNetwork.INSTAGRAM,
                "partner-001",
                PublicationType.REEL,
                "Campanha com @CreatorAlpha e cupom exclusivo",
                null,
                """
                        {
                          "likes": 900,
                          "comments": 80,
                          "shares": 20,
                          "taggedProfiles": [
                            {"handle":"CreatorBeta","displayName":"Creator Beta","followers":85000,"engagementRate":0.062,"reach":43000}
                          ]
                        }
                        """,
                OffsetDateTime.now().minusDays(2)
        ));

        var report = influencerPartnerService.report("concorrente-a", 30);

        assertThat(report.items()).extracting("influencerHandle")
                .contains("creatoralpha", "creatorbeta");
        assertThat(report.items())
                .filteredOn(item -> item.influencerHandle().equals("creatorbeta"))
                .first()
                .satisfies(item -> {
                    assertThat(item.followerCount()).isEqualTo(85000);
                    assertThat(item.averageEngagementRate()).isEqualTo(0.062);
                    assertThat(item.taggedPosts()).isEqualTo(1);
                    assertThat(item.estimatedReach()).isEqualTo(43000);
                });
        assertThat(report.nodes()).extracting("id")
                .contains("competitor:concorrente-a", "influencer:creatoralpha", "influencer:creatorbeta");
        assertThat(report.edges()).hasSize(2);
    }

    @Test
    void ignoresSelfMentionsAndDeduplicatesRepeatedHandlesInSamePublication() {
        monitoringService.ingest(new NewPublicationRequest(
                "brand-self",
                SocialNetwork.TIKTOK,
                "partner-002",
                PublicationType.POST,
                "@brand-self collab com @CreatorOne @creatorone @CreatorOne",
                null,
                "{\"views\":10000,\"likes\":500,\"comments\":50}",
                OffsetDateTime.now()
        ));

        var report = influencerPartnerService.report("brand-self", 7);

        assertThat(report.items()).hasSize(1)
                .first()
                .satisfies(item -> {
                    assertThat(item.influencerHandle()).isEqualTo("creatorone");
                    assertThat(item.mentions()).isEqualTo(1);
                    assertThat(item.estimatedReach()).isEqualTo(10000);
                    assertThat(item.averageEngagementRate()).isEqualTo(0.055);
                });
    }

    @Test
    void filtersReportByCompetitorHandle() {
        ingest("competitor-x", "post-x", "@creator-x");
        ingest("competitor-y", "post-y", "@creator-y");

        var report = influencerPartnerService.report("competitor-x", 30);

        assertThat(report.items()).extracting("competitorHandle").containsExactly("competitor-x");
        assertThat(report.items()).extracting("influencerHandle").containsExactly("creator-x");
    }

    private void ingest(String profileHandle, String externalId, String text) {
        monitoringService.ingest(new NewPublicationRequest(
                profileHandle,
                SocialNetwork.LINKEDIN,
                externalId,
                PublicationType.POST,
                text,
                null,
                "{}",
                OffsetDateTime.now()
        ));
    }
}
