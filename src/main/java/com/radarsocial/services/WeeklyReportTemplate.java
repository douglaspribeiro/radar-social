package com.radarsocial.services;

import com.radarsocial.models.ReportPreference;
import com.radarsocial.models.SocialPublication;
import org.springframework.stereotype.Component;
import org.springframework.web.util.HtmlUtils;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class WeeklyReportTemplate {

    public String render(ReportPreference preference, List<SocialPublication> publications, int alertCount) {
        String highlights = publications.stream()
                .limit(5)
                .map(publication -> "<li><strong>" + publication.intentTag() + "</strong>: "
                        + HtmlUtils.htmlEscape(publication.summary()) + "</li>")
                .collect(Collectors.joining());

        if (highlights.isBlank()) {
            highlights = "<li>Nenhum movimento competitivo relevante capturado no periodo.</li>";
        }

        return """
                <!doctype html>
                <html lang="pt-BR">
                <head>
                  <meta charset="UTF-8">
                  <meta name="viewport" content="width=device-width, initial-scale=1">
                </head>
                <body style="margin:0;background:#f7f7f4;color:#1f2933;font-family:Arial,Helvetica,sans-serif;">
                  <main style="max-width:680px;margin:0 auto;padding:24px 16px;">
                    <h1 style="font-size:28px;line-height:1.15;margin:0 0 12px;">Relatorio executivo semanal</h1>
                    <p style="color:#59636f;line-height:1.6;margin:0 0 20px;">
                      Resumo dos movimentos competitivos capturados pelo RadarSocial nesta semana.
                    </p>
                    <section style="background:#fff;border:1px solid #d9dfdc;border-radius:8px;padding:16px;margin-bottom:14px;">
                      <h2 style="font-size:18px;margin:0 0 10px;">Destaques executivos</h2>
                      <ul style="padding-left:20px;line-height:1.6;margin:0;">%s</ul>
                    </section>
                    <section style="background:#fff;border:1px solid #d9dfdc;border-radius:8px;padding:16px;margin-bottom:14px;">
                      <h2 style="font-size:18px;margin:0 0 10px;">Tendencias do periodo</h2>
                      <p style="line-height:1.6;margin:0;">%d publicacoes analisadas e %d alertas gerados.</p>
                    </section>
                    <p style="font-size:13px;color:#59636f;line-height:1.5;">
                      <a href="http://localhost:8080/reports/unsubscribe/%s">Cancelar recebimento</a>
                    </p>
                  </main>
                </body>
                </html>
                """.formatted(highlights, publications.size(), alertCount, preference.unsubscribeToken());
    }
}

