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
class LaunchDetectionServiceTest {

    @Autowired
    private PublicationMonitoringService publicationMonitoringService;

    @Autowired
    private LaunchDetectionService launchDetectionService;

    @Test
    void detectsLaunchSignalDuringPublicationIngestion() {
        publicationMonitoringService.ingest(new NewPublicationRequest(
                "launch-brand",
                SocialNetwork.INSTAGRAM,
                "launch-post",
                PublicationType.POST,
                "Chegou a novidade com link de checkout",
                null,
                "{\"checkout\":true}",
                null
        ));

        assertThat(launchDetectionService.recent())
                .hasSize(1)
                .first()
                .extracting("matchedSignal")
                .isEqualTo("intent_tag_launch");
    }
}

