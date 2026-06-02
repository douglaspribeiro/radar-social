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
class ThreatScoreServiceTest {

    @Autowired
    private PublicationMonitoringService monitoringService;

    @Autowired
    private ThreatScoreService threatScoreService;

    @Test
    void calculatesThreatScoreRankingForProfiles() {
        monitoringService.ingest(new NewPublicationRequest(
                "concorrente-a",
                SocialNetwork.INSTAGRAM,
                "threat-1",
                PublicationType.POST,
                "Chegou o novo produto com #lancamento e checkout",
                null,
                "{\"likes\":120}",
                null
        ));
        monitoringService.ingest(new NewPublicationRequest(
                "concorrente-a",
                SocialNetwork.INSTAGRAM,
                "threat-2",
                PublicationType.REEL,
                "Campanha de expansao para novo mercado #growth",
                null,
                "{\"likes\":90}",
                null
        ));

        var incrementalRanking = threatScoreService.ranking();
        var scores = threatScoreService.recalculateAll();
        var ranking = threatScoreService.ranking();

        assertThat(incrementalRanking).isNotEmpty();
        assertThat(scores).hasSize(1);
        assertThat(ranking.get(0).profileHandle()).isEqualTo("concorrente-a");
        assertThat(ranking.get(0).score()).isGreaterThanOrEqualTo(50);
        assertThat(ranking.get(0).components()).contains("lancamentos=");
    }
}
