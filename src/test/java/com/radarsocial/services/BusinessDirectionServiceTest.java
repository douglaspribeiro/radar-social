package com.radarsocial.services;

import com.radarsocial.models.IntentTag;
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
class BusinessDirectionServiceTest {

    @Autowired
    private PublicationMonitoringService monitoringService;

    @Autowired
    private BusinessDirectionService businessDirectionService;

    @Test
    void createsStrategicSignalFromPublicationIngestion() {
        var result = monitoringService.ingest(new NewPublicationRequest(
                "marca",
                SocialNetwork.LINKEDIN,
                "direction-1",
                PublicationType.POST,
                "Entramos em uma nova fase com novo posicionamento para o mercado",
                null,
                "{}",
                null
        ));

        var signals = businessDirectionService.recent();
        var summary = businessDirectionService.summary();

        assertThat(result.publication().intentTag()).isEqualTo(IntentTag.REPOSITIONING);
        assertThat(signals).hasSize(1);
        assertThat(signals.get(0).narrative()).contains("posicionamento");
        assertThat(summary.periodNarrative()).contains("repositioning");
    }
}
