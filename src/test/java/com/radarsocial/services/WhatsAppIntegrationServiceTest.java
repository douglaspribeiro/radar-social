package com.radarsocial.services;

import com.radarsocial.models.AlertFrequency;
import com.radarsocial.models.IntentTag;
import com.radarsocial.models.PublicationType;
import com.radarsocial.models.SocialPublication;
import com.radarsocial.models.WhatsAppConfigRequest;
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
class WhatsAppIntegrationServiceTest {

    @Autowired
    private WhatsAppIntegrationService service;

    @Test
    void storesConfigAndFormatsCloudApiPayload() {
        var config = service.configure(new WhatsAppConfigRequest(
                "12345",
                "5511999999999",
                "test-token",
                AlertFrequency.DIGEST,
                "PROMOTION,PRICING",
                8,
                20
        ));

        String payload = service.payload(config, new SocialPublication(
                1,
                1,
                "ext",
                PublicationType.POST,
                "Oferta nova",
                null,
                null,
                "Oferta nova detectada",
                IntentTag.PROMOTION,
                OffsetDateTime.now(),
                OffsetDateTime.now()
        ));

        assertThat(config.alertFrequency()).isEqualTo(AlertFrequency.DIGEST);
        assertThat(config.optedIn()).isFalse();
        assertThat(config.enabledEvents()).contains("PROMOTION");
        assertThat(payload).contains("whatsapp").contains("Oferta nova detectada").contains("5511999999999");
        assertThat(service.verifyOptIn("123456").optedIn()).isTrue();
    }
}
