package com.radarsocial.services;

import com.radarsocial.models.CommentCategory;
import com.radarsocial.models.DemandRankingItem;
import com.radarsocial.models.NewCommentRequest;
import com.radarsocial.models.NegativeThemeInsight;
import com.radarsocial.models.SentimentAlert;
import com.radarsocial.models.SentimentAlertPreference;
import com.radarsocial.models.SentimentAlertPreferenceRequest;
import com.radarsocial.models.SentimentDistributionItem;
import com.radarsocial.models.SentimentHighlight;
import com.radarsocial.models.SentimentTrendPoint;
import com.radarsocial.models.SocialComment;
import com.radarsocial.repositories.SocialCommentRepository;
import org.springframework.stereotype.Service;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;

@Service
public class CommentDemandService {

    private final SocialCommentRepository repository;
    private final CommentSentimentPipeline sentimentPipeline;

    public CommentDemandService(SocialCommentRepository repository, CommentSentimentPipeline sentimentPipeline) {
        this.repository = repository;
        this.sentimentPipeline = sentimentPipeline;
    }

    public SocialComment ingest(NewCommentRequest request) {
        String normalized = normalize(request.text());
        CommentCategory category = classify(normalized);
        String demandTerm = extractDemandTerm(normalized, category);
        SocialComment comment = repository.save(request.publicationId(), request.authorHandle(), request.text(), category, demandTerm);
        sentimentPipeline.processAsync(comment.id());
        return comment;
    }

    public List<SocialComment> recent() {
        return repository.recent(30);
    }

    public List<DemandRankingItem> ranking() {
        return repository.demandRanking(20);
    }

    public List<SentimentDistributionItem> sentimentDistribution() {
        return repository.sentimentDistribution(30);
    }

    public List<NegativeThemeInsight> negativeThemes() {
        return repository.negativeThemes(30, 12);
    }

    public List<SentimentTrendPoint> sentimentTrend() {
        return repository.sentimentTrend(30);
    }

    public List<SentimentHighlight> weeklyHighlights() {
        return repository.weeklyHighlights(12);
    }

    public List<SentimentAlert> sentimentAlerts() {
        return repository.recentSentimentAlerts(20);
    }

    public SentimentAlertPreference sentimentPreference() {
        return repository.preference(QuotaService.DEFAULT_ACCOUNT_ID);
    }

    public SentimentAlertPreference updateSentimentPreference(SentimentAlertPreferenceRequest request) {
        return repository.savePreference(
                QuotaService.DEFAULT_ACCOUNT_ID,
                request.negativeThresholdPercent(),
                request.enabled()
        );
    }

    CommentCategory classify(String normalized) {
        if (contains(normalized, "preco", "quanto custa", "comprar", "link", "tem estoque")) {
            return CommentCategory.PURCHASE;
        }
        if (contains(normalized, "queria", "preciso", "faz", "vende", "procuro")) {
            return CommentCategory.DEMAND;
        }
        if (contains(normalized, "ruim", "demora", "problema", "reclamar", "caro")) {
            return CommentCategory.COMPLAINT;
        }
        if (contains(normalized, "?", "como", "quando", "onde")) {
            return CommentCategory.QUESTION;
        }
        return CommentCategory.PRAISE;
    }

    private String extractDemandTerm(String normalized, CommentCategory category) {
        if (category != CommentCategory.DEMAND && category != CommentCategory.PURCHASE) {
            return null;
        }
        for (String term : List.of("preco", "combo", "frete", "curso", "skincare", "consultoria", "desconto")) {
            if (normalized.contains(term)) {
                return term;
            }
        }
        return "produto";
    }

    private boolean contains(String text, String... terms) {
        for (String term : terms) {
            if (text.contains(term)) {
                return true;
            }
        }
        return false;
    }

    private String normalize(String text) {
        return Normalizer.normalize(text, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT);
    }
}
