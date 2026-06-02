package com.radarsocial.services;

import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import com.radarsocial.models.PdfExportJob;
import com.radarsocial.repositories.PdfExportRepository;
import com.radarsocial.repositories.SocialPublicationRepository;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static com.radarsocial.services.QuotaService.DEFAULT_ACCOUNT_ID;

@Service
public class PdfExportService {

    private final PdfExportRepository pdfExportRepository;
    private final SocialPublicationRepository publicationRepository;

    public PdfExportService(PdfExportRepository pdfExportRepository, SocialPublicationRepository publicationRepository) {
        this.pdfExportRepository = pdfExportRepository;
        this.publicationRepository = publicationRepository;
    }

    public PdfExportJob queue(String title, String logoUrl) {
        PdfExportJob job = pdfExportRepository.create(DEFAULT_ACCOUNT_ID, title, logoUrl);
        generateAsync(job);
        return job;
    }

    public List<PdfExportJob> recent() {
        return pdfExportRepository.recent(DEFAULT_ACCOUNT_ID);
    }

    @Async
    public void generateAsync(PdfExportJob job) {
        try {
            Path directory = Path.of("data", "exports");
            Files.createDirectories(directory);
            Path file = directory.resolve("radarsocial-report-" + job.id() + ".pdf");
            try (OutputStream outputStream = Files.newOutputStream(file)) {
                new PdfRendererBuilder()
                        .withHtmlContent(renderHtml(job), null)
                        .toStream(outputStream)
                        .run();
            }
            pdfExportRepository.markReady(job.id(), file.toString());
        } catch (Exception exception) {
            pdfExportRepository.markFailed(job.id());
        }
    }

    public byte[] renderPdfForTest(String title) throws Exception {
        Path file = Files.createTempFile("radarsocial-test", ".pdf");
        try (OutputStream outputStream = Files.newOutputStream(file)) {
            new PdfRendererBuilder()
                    .withHtmlContent(renderHtml(new PdfExportJob(0, DEFAULT_ACCOUNT_ID, title, null, null, null, null)), null)
                    .toStream(outputStream)
                    .run();
        }
        return Files.readAllBytes(file);
    }

    private String renderHtml(PdfExportJob job) {
        var publications = publicationRepository.findRecent(10);
        StringBuilder items = new StringBuilder();
        for (var publication : publications) {
            items.append("<li><strong>")
                    .append(publication.intentTag())
                    .append("</strong> - ")
                    .append(publication.summary())
                    .append("</li>");
        }
        if (items.isEmpty()) {
            items.append("<li>Nenhum insight capturado no periodo.</li>");
        }
        return """
                <html>
                <head>
                  <style>
                    body { font-family: Arial, sans-serif; color: #1f2933; }
                    h1 { color: #176b5b; }
                    .box { border: 1px solid #d9dfdc; padding: 16px; margin: 12px 0; }
                  </style>
                </head>
                <body>
                  <h1>%s</h1>
                  <p>Relatorio executivo RadarSocial pronto para apresentacao.</p>
                  <div class="box"><h2>Sumario</h2><p>Monitoramento competitivo com insights textuais e evolucao recente.</p></div>
                  <div class="box"><h2>Grafico de evolucao</h2><p>Publicacoes analisadas: %d</p></div>
                  <div class="box"><h2>Insights</h2><ul>%s</ul></div>
                </body>
                </html>
                """.formatted(job.title(), publications.size(), items);
    }
}

