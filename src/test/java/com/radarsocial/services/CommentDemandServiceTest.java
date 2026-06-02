package com.radarsocial.services;

import com.radarsocial.models.CommentCategory;
import com.radarsocial.models.NewCommentRequest;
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
    }

    private void awaitSentimentProcessing() throws InterruptedException {
        for (int attempt = 0; attempt < 20; attempt++) {
            if (!commentDemandService.negativeThemes().isEmpty()) {
                return;
            }
            Thread.sleep(100);
        }
    }
}
