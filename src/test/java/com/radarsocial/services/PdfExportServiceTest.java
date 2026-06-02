package com.radarsocial.services;

import com.radarsocial.models.PdfExportRequest;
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
class PdfExportServiceTest {

    @Autowired
    private PdfExportService pdfExportService;

    @Test
    void rendersPdfBytes() throws Exception {
        byte[] pdf = pdfExportService.renderPdfForTest("Relatorio RadarSocial");

        assertThat(new String(pdf, 0, 4)).isEqualTo("%PDF");
        assertThat(pdf.length).isGreaterThan(1000);
    }

    @Test
    void queuesWhiteLabelPdfOptions() {
        pdfExportService.queue(new PdfExportRequest(
                "Relatorio white-label",
                "https://example.com/logo.png",
                "Agencia Norte",
                "#224466",
                true,
                true,
                false,
                OffsetDateTime.now().minusDays(7),
                OffsetDateTime.now(),
                "acme",
                "POST"
        ));

        var job = pdfExportService.recent().get(0);

        assertThat(job.brandName()).isEqualTo("Agencia Norte");
        assertThat(job.primaryColor()).isEqualTo("#224466");
        assertThat(job.includeAlerts()).isFalse();
        assertThat(job.profileHandle()).isEqualTo("acme");
        assertThat(job.contentType()).isEqualTo("POST");
    }
}
