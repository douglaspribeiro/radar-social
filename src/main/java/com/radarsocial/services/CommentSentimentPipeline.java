package com.radarsocial.services;

import com.radarsocial.models.SentimentLabel;
import com.radarsocial.models.SocialComment;
import com.radarsocial.repositories.SocialCommentRepository;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;

@Service
public class CommentSentimentPipeline {

    private final SocialCommentRepository repository;
    private final SentimentAlertService sentimentAlertService;

    public CommentSentimentPipeline(SocialCommentRepository repository, SentimentAlertService sentimentAlertService) {
        this.repository = repository;
        this.sentimentAlertService = sentimentAlertService;
    }

    @Async
    public void processAsync(long commentId) {
        process(commentId);
    }

    public SocialComment process(long commentId) {
        SocialComment comment = repository.findById(commentId)
                .orElseThrow(() -> new IllegalArgumentException("Comentario nao encontrado"));
        SentimentResult result = classify(comment.text());
        SocialComment updated = repository.updateSentiment(
                comment.id(),
                result.sentiment(),
                result.score(),
                result.language(),
                result.negativeTheme()
        );
        sentimentAlertService.evaluateComment(updated.id());
        return updated;
    }

    SentimentResult classify(String text) {
        String normalized = normalize(text);
        String language = detectLanguage(normalized);
        int positive = count(normalized, positiveTerms());
        int negative = count(normalized, negativeTerms());
        int score = Math.max(-100, Math.min(100, (positive - negative) * 25));
        SentimentLabel sentiment = SentimentLabel.NEUTRAL;
        if (score >= 25) {
            sentiment = SentimentLabel.POSITIVE;
        } else if (score <= -25) {
            sentiment = SentimentLabel.NEGATIVE;
        }
        return new SentimentResult(sentiment, score, language, extractNegativeTheme(normalized, sentiment));
    }

    private String extractNegativeTheme(String normalized, SentimentLabel sentiment) {
        if (sentiment != SentimentLabel.NEGATIVE) {
            return null;
        }
        if (contains(normalized, "entrega", "delivery", "shipping", "atraso", "late")) {
            return "entrega";
        }
        if (contains(normalized, "preco", "caro", "expensive", "price")) {
            return "preco";
        }
        if (contains(normalized, "qualidade", "defeito", "quebrou", "quality", "broken")) {
            return "qualidade";
        }
        if (contains(normalized, "suporte", "atendimento", "support", "service")) {
            return "atendimento";
        }
        return "reclamacao geral";
    }

    private String detectLanguage(String normalized) {
        if (contains(normalized, "the ", "and ", "not ", "bad", "good", "delivery", "support", "price")) {
            return "en";
        }
        return "pt";
    }

    private int count(String normalized, List<String> terms) {
        int total = 0;
        for (String term : terms) {
            if (normalized.contains(term)) {
                total++;
            }
        }
        return total;
    }

    private boolean contains(String text, String... terms) {
        for (String term : terms) {
            if (text.contains(term)) {
                return true;
            }
        }
        return false;
    }

    private List<String> positiveTerms() {
        return List.of("bom", "otimo", "excelente", "amei", "perfeito", "recomendo", "good", "great", "excellent", "love", "perfect", "recommend");
    }

    private List<String> negativeTerms() {
        return List.of("ruim", "pessimo", "demora", "atraso", "caro", "problema", "defeito", "reclamar", "horrivel", "bad", "terrible", "late", "expensive", "problem", "broken", "complaint", "awful");
    }

    private String normalize(String text) {
        return Normalizer.normalize(text, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT);
    }

    record SentimentResult(SentimentLabel sentiment, int score, String language, String negativeTheme) {
    }
}
