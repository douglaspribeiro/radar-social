package com.radarsocial.services;

import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import com.radarsocial.models.PdfExportJob;
import com.radarsocial.models.PdfExportRequest;
import com.radarsocial.repositories.PublicationAlertRepository;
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
    private final PublicationAlertRepository alertRepository;

    public PdfExportService(
            PdfExportRepository pdfExportRepository,
            SocialPublicationRepository publicationRepository,
            PublicationAlertRepository alertRepository
    ) {
        this.pdfExportRepository = pdfExportRepository;
        this.publicationRepository = publicationRepository;
        this.alertRepository = alertRepository;
    }

    public PdfExportJob queue(PdfExportRequest request) {
        PdfExportJob job = pdfExportRepository.create(DEFAULT_ACCOUNT_ID, request);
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
                    .withHtmlContent(renderHtml(new PdfExportJob(
                            0,
                            DEFAULT_ACCOUNT_ID,
                            title,
                            null,
                            "Agencia Norte",
                            "#176b5b",
                            true,
                            true,
                            true,
                            null,
                            null,
                            null,
                            null,
                            null,
                            null,
                            null
                    )), null)
                    .toStream(outputStream)
                    .run();
        }
        return Files.readAllBytes(file);
    }

    private String renderHtml(PdfExportJob job) {
        var publications = publicationRepository.findForExport(
                job.periodStart(),
                job.periodEnd(),
                job.profileHandle(),
                job.contentType(),
                20
        );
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
        String color = sanitizeColor(job.primaryColor());
        String brand = textOrDefault(job.brandName(), "RadarSocial");
        String logo = job.logoUrl() == null || job.logoUrl().isBlank()
                ? ""
                : "<img class=\"logo\" src=\"" + escape(job.logoUrl()) + "\" alt=\"Logo\" />";
        String summary = job.includeSummary()
                ? "<div class=\"box\"><h2>Sumario</h2><p>Monitoramento competitivo com filtros selecionados, periodo e perfis definidos para apresentacao ao cliente.</p></div>"
                : "";
        String insights = job.includeInsights()
                ? "<div class=\"box\"><h2>Insights</h2><ul>" + items + "</ul></div>"
                : "";
        String alerts = "";
        if (job.includeAlerts()) {
            StringBuilder alertItems = new StringBuilder();
            for (var alert : alertRepository.findRecent(5)) {
                alertItems.append("<li><strong>")
                        .append(escape(alert.title()))
                        .append("</strong> - ")
                        .append(escape(alert.message()))
                        .append("</li>");
            }
            if (alertItems.isEmpty()) {
                alertItems.append("<li>Nenhum alerta recente no periodo.</li>");
            }
            alerts = "<div class=\"box\"><h2>Alertas</h2><ul>" + alertItems + "</ul></div>";
        }
        return """
                <html>
                <head>
                  <style>
                    body { font-family: Arial, sans-serif; color: #1f2933; }
                    h1 { color: %s; }
                    .brand { color: %s; font-weight: bold; text-transform: uppercase; font-size: 12px; }
                    .logo { max-height: 56px; max-width: 180px; margin-bottom: 12px; }
                    .box { border: 1px solid #d9dfdc; padding: 16px; margin: 12px 0; }
                  </style>
                </head>
                <body>
                  %s
                  <p class="brand">%s</p>
                  <h1>%s</h1>
                  <p>Relatorio white-label pronto para apresentacao.</p>
                  <div class="box"><h2>Filtros</h2><p>Perfil: %s | Conteudo: %s | Inicio: %s | Fim: %s</p></div>
                  %s
                  <div class="box"><h2>Grafico de evolucao</h2><p>Publicacoes analisadas: %d</p></div>
                  %s
                  %s
                </body>
                </html>
                """.formatted(
                color,
                color,
                logo,
                escape(brand),
                escape(job.title()),
                textOrDefault(job.profileHandle(), "Todos"),
                textOrDefault(job.contentType(), "Todos"),
                textOrDefault(String.valueOf(job.periodStart()), "Sem inicio"),
                textOrDefault(String.valueOf(job.periodEnd()), "Sem fim"),
                summary,
                publications.size(),
                insights,
                alerts
        );
    }

    private String sanitizeColor(String color) {
        if (color != null && color.matches("#[0-9a-fA-F]{6}")) {
            return color;
        }
        return "#176b5b";
    }

    private String textOrDefault(String value, String fallback) {
        return value == null || value.isBlank() || "null".equals(value) ? fallback : escape(value);
    }

    private String escape(String value) {
        if (value == null) {
            return "";
        }
        return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}
