package com.radarsocial.services;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;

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
}

