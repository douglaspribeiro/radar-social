package com.radarsocial.services;

import com.radarsocial.models.NewPublicationRequest;
import com.radarsocial.models.PublicShareRequest;
import com.radarsocial.models.PublicationType;
import com.radarsocial.models.SocialNetwork;
import com.radarsocial.services.PublicShareService.PublicSharePasswordRequiredException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;

import java.time.OffsetDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@SpringBootTest
class PublicShareServiceTest {

    @Autowired
    private PublicationMonitoringService monitoringService;

    @Autowired
    private PublicShareService publicShareService;

    @Test
    void createsProtectedPublicPanelAndTracksAnalytics() {
        monitoringService.ingest(new NewPublicationRequest(
                "acme",
                SocialNetwork.INSTAGRAM,
                "pub-share-1",
                PublicationType.POST,
                "Nova campanha capturada no concorrente",
                null,
                "{}",
                OffsetDateTime.now()
        ));

        var link = publicShareService.create(new PublicShareRequest(
                "monitoring",
                "Painel compartilhado",
                "segredo",
                OffsetDateTime.now().plusDays(3)
        ));

        assertThat(link.token()).isNotBlank();
        assertThat(link.passwordProtected()).isTrue();
        assertThatThrownBy(() -> publicShareService.open(link.token(), "errada", "visitor-1"))
                .isInstanceOf(PublicSharePasswordRequiredException.class);

        var snapshot = publicShareService.open(link.token(), "segredo", "visitor-1");
        publicShareService.recordConversion(link.token(), "visitor-1");

        assertThat(snapshot.publications()).hasSize(1);
        assertThat(publicShareService.recent().get(0).views()).isEqualTo(1);
        assertThat(publicShareService.recent().get(0).conversions()).isEqualTo(1);
    }
}
