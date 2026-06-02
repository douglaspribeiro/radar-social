package com.radarsocial.services;

import com.radarsocial.models.CommentCategory;
import com.radarsocial.models.NewCommentRequest;
import com.radarsocial.models.NewPublicationRequest;
import com.radarsocial.models.PublicationType;
import com.radarsocial.models.SentimentAlertPreferenceRequest;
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
class CommentDemandServiceTest {

    @Autowired
    private PublicationMonitoringService publicationMonitoringService;

    @Autowired
    private CommentDemandService commentDemandService;

    @Test
    void classifiesCommentsAndBuildsDemandRanking() {
        var publication = publicationMonitoringService.ingest(new NewPublicationRequest(
                "comments-brand",
                SocialNetwork.INSTAGRAM,
                "comments-post",
                PublicationType.POST,
                "Post de campanha",
                null,
                null,
                null
        )).publication();

        var comment = commentDemandService.ingest(new NewCommentRequest(
                publication.id(),
                "buyer",
                "Queria um combo com desconto"
        ));

        assertThat(comment.category()).isEqualTo(CommentCategory.DEMAND);
        assertThat(comment.demandTerm()).isEqualTo("combo");
        assertThat(commentDemandService.ranking()).extracting("demandTerm").contains("combo");
    }

    @Test
    void processesSentimentThemesAndDistribution() throws InterruptedException {
        var publication = publicationMonitoringService.ingest(new NewPublicationRequest(
                "sentiment-brand",
                SocialNetwork.INSTAGRAM,
                "sentiment-post",
                PublicationType.POST,
                "Post de oferta",
                null,
                null,
                null
        )).publication();

        commentDemandService.ingest(new NewCommentRequest(
                publication.id(),
                "critic",
                "Entrega com atraso e suporte ruim"
        ));
        commentDemandService.ingest(new NewCommentRequest(
                publication.id(),
                "customer",
                "Great product, perfect quality"
        ));

        awaitSentimentProcessing();

        assertThat(commentDemandService.negativeThemes()).extracting("theme").contains("entrega");
        assertThat(commentDemandService.sentimentDistribution()).extracting("profileHandle").contains("sentiment-brand");
        assertThat(commentDemandService.sentimentTrend()).extracting("profileHandle").contains("sentiment-brand");
        assertThat(commentDemandService.weeklyHighlights()).extracting("authorHandle").contains("critic", "customer");
    }

    @Test
    void createsAlertWhenNegativeSentimentPassesConfiguredThreshold() throws InterruptedException {
        var publication = publicationMonitoringService.ingest(new NewPublicationRequest(
                "negative-brand",
                SocialNetwork.INSTAGRAM,
                "negative-post",
                PublicationType.POST,
                "Post com comentarios",
                null,
                null,
                null
        )).publication();
        commentDemandService.updateSentimentPreference(new SentimentAlertPreferenceRequest(50, true));

        commentDemandService.ingest(new NewCommentRequest(
                publication.id(),
                "critic-one",
                "Produto com defeito e suporte ruim"
        ));
        commentDemandService.ingest(new NewCommentRequest(
                publication.id(),
                "critic-two",
                "Entrega com atraso e atendimento pessimo"
        ));

        awaitSentimentAlert();

        assertThat(commentDemandService.sentimentAlerts())
                .anyMatch(alert -> alert.negativePercent() >= 50
                        && alert.thresholdPercent() == 50
                        && alert.totalComments() >= 2);
    }

    private void awaitSentimentProcessing() throws InterruptedException {
        for (int attempt = 0; attempt < 20; attempt++) {
            if (!commentDemandService.negativeThemes().isEmpty()) {
                return;
            }
            Thread.sleep(100);
        }
    }

    private void awaitSentimentAlert() throws InterruptedException {
        for (int attempt = 0; attempt < 20; attempt++) {
            if (!commentDemandService.sentimentAlerts().isEmpty()) {
                return;
            }
            Thread.sleep(100);
        }
    }
}
