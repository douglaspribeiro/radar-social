package com.radarsocial.services;

import com.radarsocial.models.NewPublicationRequest;
import com.radarsocial.models.NicheProfileCategoryRequest;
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
class NicheComparisonServiceTest {

    @Autowired
    private PublicationMonitoringService monitoringService;

    @Autowired
    private NicheComparisonService service;

    @Test
    void comparesProfilesByNicheAndIdentifiesLeader() {
        assign("brand-a", "fintech");
        assign("brand-b", "fintech");
        assign("brand-c", "saude");
        ingest("brand-a", "a1", "Lançamento novo produto para bancos", "{\"likes\":500,\"comments\":50,\"followers\":10000}");
        ingest("brand-a", "a2", "Campanha com cupom e oferta", "{\"likes\":400,\"comments\":40,\"followers\":10000}");
        ingest("brand-b", "b1", "Post institucional", "{\"likes\":20,\"comments\":5,\"followers\":10000}");
        ingest("brand-c", "c1", "Campanha fora do nicho", "{\"likes\":900,\"comments\":100,\"followers\":10000}");

        var report = service.report("fintech", 30);

        assertThat(report.profiles()).extracting("profileHandle").containsExactly("brand-a", "brand-b");
        assertThat(report.leaderHandle()).isEqualTo("brand-a");
        assertThat(report.marketThemes()).extracting("theme").contains("Lancamento", "Campanha");
        assertThat(report.profiles().get(0).leader()).isTrue();
    }

    @Test
    void defaultsProfilesWithoutCategoryToGeneralNiche() {
        ingest("uncategorized", "u1", "Campanha geral", "{\"likes\":50,\"comments\":10,\"reach\":1000}");

        var report = service.report("geral", 7);

        assertThat(report.profiles()).extracting("profileHandle").contains("uncategorized");
        assertThat(report.profiles()).first().satisfies(item -> {
            assertThat(item.nicheCategory()).isEqualTo("geral");
            assertThat(item.averageEngagementRate()).isEqualTo(0.06);
        });
    }

    @Test
    void exportsComparisonAsPdf() {
        assign("pdf-brand", "varejo");
        ingest("pdf-brand", "pdf-1", "Campanha com desconto", "{\"likes\":100,\"comments\":20,\"followers\":2000}");

        byte[] pdf = service.exportPdf("varejo", 30);

        assertThat(pdf).isNotEmpty();
        assertThat(new String(pdf, 0, 4)).isEqualTo("%PDF");
    }

    private void assign(String handle, String niche) {
        service.assignCategory(new NicheProfileCategoryRequest(handle, SocialNetwork.INSTAGRAM, niche));
    }

    private void ingest(String handle, String externalId, String text, String metadataJson) {
        monitoringService.ingest(new NewPublicationRequest(
                handle,
                SocialNetwork.INSTAGRAM,
                externalId,
                PublicationType.POST,
                text,
                null,
                metadataJson,
                OffsetDateTime.now()
        ));
    }
}
