package com.radarsocial.services;

import com.radarsocial.models.MonitoredTerm;
import com.radarsocial.models.MonitoredTermRequest;
import com.radarsocial.models.QuotaStatus;
import com.radarsocial.models.TermSignal;
import com.radarsocial.models.TermSignalFeedItem;
import com.radarsocial.models.TermSignalIngestionResult;
import com.radarsocial.models.TermSignalRequest;
import com.radarsocial.models.TermSpikeAlert;
import com.radarsocial.models.TermType;
import com.radarsocial.models.WebhookEventType;
import com.radarsocial.repositories.MonitoredTermRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class KeywordHashtagMonitoringService {

    private static final long DEFAULT_ACCOUNT_ID = QuotaService.DEFAULT_ACCOUNT_ID;
    private static final String ALERT_RECIPIENT = "owner@radarsocial.local";

    private final MonitoredTermRepository repository;
    private final QuotaService quotaService;
    private final EmailProvider emailProvider;
    private final WebhookIntegrationService webhookIntegrationService;

    public KeywordHashtagMonitoringService(
            MonitoredTermRepository repository,
            QuotaService quotaService,
            EmailProvider emailProvider,
            WebhookIntegrationService webhookIntegrationService
    ) {
        this.repository = repository;
        this.quotaService = quotaService;
        this.emailProvider = emailProvider;
        this.webhookIntegrationService = webhookIntegrationService;
    }

    @Transactional
    public MonitoredTerm createTerm(MonitoredTermRequest request) {
        String normalized = normalizeTerm(request.term(), request.termType());
        return repository.findByNormalized(DEFAULT_ACCOUNT_ID, normalized, request.termType())
                .orElseGet(() -> {
                    quotaService.ensureTermQuotaAvailable(repository.countActive(DEFAULT_ACCOUNT_ID));
                    return repository.save(new MonitoredTerm(
                            0,
                            DEFAULT_ACCOUNT_ID,
                            displayTerm(request.term(), request.termType()),
                            normalized,
                            request.termType(),
                            true,
                            spikeThreshold(request.spikeThreshold()),
                            null
                    ));
                });
    }

    public List<MonitoredTerm> activeTerms() {
        return repository.findActive(DEFAULT_ACCOUNT_ID);
    }

    public QuotaStatus termQuota() {
        return quotaService.termQuota(repository.countActive(DEFAULT_ACCOUNT_ID));
    }

    public List<TermSignalFeedItem> feed() {
        return repository.feed(DEFAULT_ACCOUNT_ID, OffsetDateTime.now().minusDays(7), 20);
    }

    public List<TermSpikeAlert> recentAlerts() {
        return repository.recentSpikeAlerts(20);
    }

    @Transactional
    public TermSignalIngestionResult ingestSignal(TermSignalRequest request) {
        OffsetDateTime publishedAt = request.publishedAt() == null ? OffsetDateTime.now() : request.publishedAt();
        String normalizedText = normalizeText(request.text());
        List<TermSignal> signals = new ArrayList<>();
        List<TermSpikeAlert> alerts = new ArrayList<>();

        for (MonitoredTerm term : repository.findActive(DEFAULT_ACCOUNT_ID)) {
            if (!matches(term, normalizedText) || repository.findSignal(term.id(), request.externalId()).isPresent()) {
                continue;
            }

            TermSignal signal = repository.saveSignal(
                    term,
                    request.externalId(),
                    request.originHandle(),
                    request.network(),
                    request.text(),
                    request.sourceUrl(),
                    publishedAt
            );
            signals.add(signal);
            createSpikeAlertIfNeeded(term, alerts);
        }

        return new TermSignalIngestionResult(signals.size(), signals, alerts);
    }

    private void createSpikeAlertIfNeeded(MonitoredTerm term, List<TermSpikeAlert> alerts) {
        OffsetDateTime periodStart = OffsetDateTime.now().minusHours(24);
        OffsetDateTime periodEnd = OffsetDateTime.now();
        int volume = repository.countSignalsSince(term.id(), periodStart);
        if (volume < term.spikeThreshold() || repository.hasSpikeAlertSince(term.id(), periodStart)) {
            return;
        }

        String title = "Pico de mencoes para " + term.term();
        String message = term.term() + " recebeu " + volume + " mencoes nas ultimas 24h.";
        EmailSendResult sendResult = emailProvider.send(new EmailMessage(
                ALERT_RECIPIENT,
                title,
                "<p>" + message + "</p><p>Acesse /monitoring para revisar as origens.</p>"
        ));
        TermSpikeAlert alert = repository.saveSpikeAlert(
                term,
                volume,
                periodStart,
                periodEnd,
                title,
                message + " E-mail: " + sendResult.status(),
                true
        );
        alerts.add(alert);
        webhookIntegrationService.dispatch(WebhookEventType.KEYWORD_ALERT, java.util.Map.of(
                "term", term.term(),
                "volume", volume,
                "message", alert.message()
        ));
    }

    private boolean matches(MonitoredTerm term, String normalizedText) {
        if (term.termType() == TermType.HASHTAG) {
            return normalizedText.contains("#" + term.normalizedTerm());
        }
        return normalizedText.contains(term.normalizedTerm());
    }

    private int spikeThreshold(Integer threshold) {
        if (threshold == null || threshold < 2) {
            return 3;
        }
        return threshold;
    }

    private String displayTerm(String term, TermType type) {
        String cleaned = term == null ? "" : term.trim();
        if (type == TermType.HASHTAG && !cleaned.startsWith("#")) {
            return "#" + cleaned;
        }
        return cleaned;
    }

    private String normalizeTerm(String term, TermType type) {
        String normalized = normalizeText(term);
        if (type == TermType.HASHTAG && normalized.startsWith("#")) {
            return normalized.substring(1);
        }
        return normalized;
    }

    private String normalizeText(String value) {
        String safeValue = value == null ? "" : value;
        String withoutAccents = Normalizer.normalize(safeValue, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return withoutAccents.trim().toLowerCase(Locale.ROOT);
    }
}
