package com.radarsocial.services;

import com.radarsocial.models.SentimentAlert;
import com.radarsocial.models.SentimentAlertPreference;
import com.radarsocial.repositories.SocialCommentRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class SentimentAlertService {

    private static final long DEFAULT_ACCOUNT_ID = QuotaService.DEFAULT_ACCOUNT_ID;

    private final SocialCommentRepository repository;

    public SentimentAlertService(SocialCommentRepository repository) {
        this.repository = repository;
    }

    public Optional<SentimentAlert> evaluateComment(long commentId) {
        return repository.profileIdForComment(commentId)
                .flatMap(this::evaluateProfile);
    }

    public Optional<SentimentAlert> evaluateProfile(long profileId) {
        SentimentAlertPreference preference = repository.preference(DEFAULT_ACCOUNT_ID);
        if (!preference.enabled() || repository.hasRecentSentimentAlert(profileId, 1)) {
            return Optional.empty();
        }

        SocialCommentRepository.SentimentWindowStats stats = repository.sentimentWindowStats(profileId, 7);
        if (stats.total() < 2) {
            return Optional.empty();
        }

        int negativePercent = (int) Math.round((stats.negative() * 100.0) / stats.total());
        if (negativePercent < preference.negativeThresholdPercent()) {
            return Optional.empty();
        }

        return Optional.of(repository.saveSentimentAlert(
                profileId,
                negativePercent,
                preference.negativeThresholdPercent(),
                stats.total(),
                "Sentimento negativo acima do limiar",
                negativePercent + "% dos comentarios recentes estao negativos, acima do limiar de "
                        + preference.negativeThresholdPercent() + "%."
        ));
    }
}
