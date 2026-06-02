package com.radarsocial.services;

import com.radarsocial.models.IntentTag;
import org.springframework.stereotype.Service;

import java.text.Normalizer;
import java.util.Locale;

@Service
public class PublicationSummaryService {

    public String summarize(String text) {
        String cleanText = text.trim().replaceAll("\\s+", " ");
        if (cleanText.length() <= 140) {
            return cleanText;
        }
        return cleanText.substring(0, 137).trim() + "...";
    }

    public IntentTag classifyIntent(String text) {
        String normalized = normalize(text);
        if (containsAny(normalized, "lancamento", "pre venda", "novidade", "novo produto", "chegou")) {
            return IntentTag.LAUNCH;
        }
        if (containsAny(normalized, "desconto", "promocao", "oferta", "cupom", "liquidacao")) {
            return IntentTag.PROMOTION;
        }
        if (containsAny(normalized, "reposicionamento", "nova fase", "novo posicionamento", "mudamos", "evoluimos")) {
            return IntentTag.REPOSITIONING;
        }
        if (containsAny(normalized, "campanha", "temporada", "manifesto", "posicionamento")) {
            return IntentTag.CAMPAIGN;
        }
        if (containsAny(normalized, "vaga", "contratando", "hiring", "time crescendo")) {
            return IntentTag.HIRING;
        }
        if (containsAny(normalized, "expansao", "nova unidade", "novo mercado", "chegamos em", "internacional")) {
            return IntentTag.EXPANSION;
        }
        if (containsAny(normalized, "parceria", "juntos com", "colaboracao", "co criacao", "alianca")) {
            return IntentTag.PARTNERSHIP;
        }
        if (containsAny(normalized, "instabilidade", "desculpas", "problema", "reembolso", "comunicado")) {
            return IntentTag.CRISIS;
        }
        return IntentTag.GENERAL;
    }

    private boolean containsAny(String text, String... terms) {
        for (String term : terms) {
            if (text.contains(term)) {
                return true;
            }
        }
        return false;
    }

    private String normalize(String text) {
        String withoutAccent = Normalizer.normalize(text, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return withoutAccent.toLowerCase(Locale.ROOT);
    }
}
