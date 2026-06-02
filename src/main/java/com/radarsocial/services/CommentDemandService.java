package com.radarsocial.services;

import com.radarsocial.models.CommentCategory;
import com.radarsocial.models.DemandRankingItem;
import com.radarsocial.models.NewCommentRequest;
import com.radarsocial.models.SocialComment;
import com.radarsocial.repositories.SocialCommentRepository;
import org.springframework.stereotype.Service;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;

@Service
public class CommentDemandService {

    private final SocialCommentRepository repository;

    public CommentDemandService(SocialCommentRepository repository) {
        this.repository = repository;
    }

    public SocialComment ingest(NewCommentRequest request) {
        String normalized = normalize(request.text());
        CommentCategory category = classify(normalized);
        String demandTerm = extractDemandTerm(normalized, category);
        return repository.save(request.publicationId(), request.authorHandle(), request.text(), category, demandTerm);
    }

    public List<SocialComment> recent() {
        return repository.recent(30);
    }

    public List<DemandRankingItem> ranking() {
        return repository.demandRanking(20);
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

