package com.radarsocial.services;

import com.radarsocial.models.PaidAdFormat;
import com.radarsocial.models.PaidAdGalleryFilter;
import com.radarsocial.models.PaidAdRequest;
import com.radarsocial.models.PaidAdSource;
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
class PaidAdMonitoringServiceTest {

    @Autowired
    private PaidAdMonitoringService service;

    @Test
    void ingestsPaidAdClassifiesCreativeAndCreatesAlert() {
        var ad = service.ingest(new PaidAdRequest(
                "paid-brand",
                SocialNetwork.FACEBOOK,
                PaidAdSource.META,
                "ad-001",
                "https://example.com/ad.jpg",
                "Oferta premium com 30% de desconto",
                "Conheca a nova campanha enterprise",
                "Comprar agora",
                "https://example.com",
                PaidAdFormat.IMAGE,
                "Brasil, 25-44",
                null
        ));

        assertThat(ad.positioning()).isEqualTo("Posicionamento premium");
        assertThat(ad.offer()).isEqualTo("Desconto");
        assertThat(service.alerts()).extracting("adId").contains(ad.id());
        assertThat(service.gallery(new PaidAdGalleryFilter("paid-brand", PaidAdSource.META, PaidAdFormat.IMAGE)))
                .extracting("externalId")
                .contains("ad-001");
    }

    @Test
    void touchesDuplicatePaidAdInsteadOfCreatingNewAlert() {
        PaidAdRequest request = new PaidAdRequest(
                "paid-brand",
                SocialNetwork.FACEBOOK,
                PaidAdSource.META,
                "ad-dup",
                null,
                "Campanha institucional",
                "Mensagem de awareness",
                null,
                null,
                PaidAdFormat.VIDEO,
                null,
                null
        );

        var first = service.ingest(request);
        var second = service.ingest(request);

        assertThat(second.id()).isEqualTo(first.id());
        assertThat(service.alerts()).hasSize(1);
    }

    @Test
    void syncsMetaAndGoogleCollectors() {
        var meta = service.syncMetaPage("concorrente-meta");
        var google = service.syncGoogleAdvertiser("concorrente-google");

        assertThat(meta.source()).isEqualTo(PaidAdSource.META);
        assertThat(google.source()).isEqualTo(PaidAdSource.GOOGLE);
        assertThat(service.gallery(new PaidAdGalleryFilter(null, null, null))).hasSize(2);
    }
}
