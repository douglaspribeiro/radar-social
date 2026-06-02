package com.radarsocial.services;

import com.radarsocial.models.SocialPublication;
import org.springframework.stereotype.Component;

@Component
public class SlackBlockKitFormatter {

    public String format(SocialPublication publication) {
        String summary = escape(publication.summary());
        String intent = publication.intentTag().name();
        return """
                {
                  "text": "Novo alerta competitivo",
                  "blocks": [
                    {"type":"header","text":{"type":"plain_text","text":"RadarSocial: novo sinal"}},
                    {"type":"section","text":{"type":"mrkdwn","text":"*%s*\\n%s"}},
                    {"type":"actions","elements":[
                      {"type":"button","text":{"type":"plain_text","text":"Abrir contexto"},"url":"http://localhost:8080/monitoring"}
                    ]}
                  ]
                }
                """.formatted(intent, summary);
    }

    private String escape(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}

