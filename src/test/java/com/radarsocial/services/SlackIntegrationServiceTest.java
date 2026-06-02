package com.radarsocial.services;

import com.radarsocial.models.AlertFrequency;
import com.radarsocial.models.IntentTag;
import com.radarsocial.models.PublicationType;
import com.radarsocial.models.SlackInstallRequest;
import com.radarsocial.models.SocialPublication;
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
class SlackIntegrationServiceTest {

    @Autowired
    private SlackIntegrationService service;

    @Autowired
    private SlackBlockKitFormatter formatter;

    @Test
    void storesInstallAndFormatsBlockKit() {
        var installation = service.install(new SlackInstallRequest(
                "T1",
                "Radar Team",
                "C1",
                "competitors",
                "local://slack",
                AlertFrequency.DIGEST
        ));

        var message = formatter.format(new SocialPublication(
                1,
                1,
                "ext",
                PublicationType.POST,
                "Lancamento",
                null,
                null,
                "Novo lancamento monitorado",
                IntentTag.LAUNCH,
                OffsetDateTime.now(),
                OffsetDateTime.now()
        ));

        assertThat(installation.channelName()).isEqualTo("competitors");
        assertThat(installation.alertFrequency()).isEqualTo(AlertFrequency.DIGEST);
        assertThat(message).contains("blocks").contains("Abrir contexto");
    }
}
