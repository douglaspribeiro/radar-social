package com.radarsocial.services;

import com.radarsocial.models.MonitoredProfile;
import com.radarsocial.models.ProfileSnapshot;
import com.radarsocial.models.ProfileTimelineItem;
import com.radarsocial.models.SocialPublication;
import com.radarsocial.models.WebhookEventType;
import com.radarsocial.repositories.MonitoredProfileRepository;
import com.radarsocial.repositories.ProfileHistoryRepository;
import com.radarsocial.repositories.SocialPublicationRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;

@Service
public class ProfileHistoryService {

    private final MonitoredProfileRepository profileRepository;
    private final SocialPublicationRepository publicationRepository;
    private final ProfileHistoryRepository historyRepository;
    private final WebhookIntegrationService webhookIntegrationService;

    public ProfileHistoryService(
            MonitoredProfileRepository profileRepository,
            SocialPublicationRepository publicationRepository,
            ProfileHistoryRepository historyRepository,
            WebhookIntegrationService webhookIntegrationService
    ) {
        this.profileRepository = profileRepository;
        this.publicationRepository = publicationRepository;
        this.historyRepository = historyRepository;
        this.webhookIntegrationService = webhookIntegrationService;
    }

    @Scheduled(cron = "${radarsocial.history.snapshot-cron:0 30 * * * *}")
    @Transactional
    public void snapshotAllProfiles() {
        profileRepository.findAllActive().forEach(this::snapshotProfile);
        historyRepository.pruneOlderThan(historyRepository.retentionDays());
    }

    @Transactional
    public ProfileSnapshot snapshotProfile(MonitoredProfile profile) {
        List<SocialPublication> publications = publicationRepository.findRecentForProfile(profile.id(), 50);
        ProfileSnapshot previous = historyRepository.latestSnapshot(profile.id()).orElse(null);
        ProfileSnapshot current = historyRepository.saveSnapshot(
                profile.id(),
                latestMetadata(publications, "bio", profile.displayName()),
                latestMetadata(publications, "avatar", ""),
                publications.size(),
                averageEngagement(publications)
        );
        recordDiffs(profile, previous, current);
        return current;
    }

    public List<ProfileTimelineItem> timeline() {
        return historyRepository.timeline(20);
    }

    private void recordDiffs(MonitoredProfile profile, ProfileSnapshot previous, ProfileSnapshot current) {
        if (previous == null) {
            historyRepository.saveDiff(profile.id(), current.id(), "SNAPSHOT", null, current.bio(), "Primeiro snapshot historico de @" + profile.handle());
            return;
        }
        diff(profile, current, "BIO", previous.bio(), current.bio(), "Bio ou posicionamento atualizado");
        diff(profile, current, "AVATAR", previous.avatarUrl(), current.avatarUrl(), "Avatar do perfil mudou");
        diff(profile, current, "POST_COUNT", String.valueOf(previous.postCount()), String.valueOf(current.postCount()), "Frequencia de posts mudou");
        diff(profile, current, "ENGAGEMENT", previous.averageEngagement().toPlainString(), current.averageEngagement().toPlainString(), "Engajamento medio mudou");
    }

    private void diff(MonitoredProfile profile, ProfileSnapshot snapshot, String type, String before, String after, String annotation) {
        if (!Objects.equals(before, after)) {
            historyRepository.saveDiff(profile.id(), snapshot.id(), type, before, after, annotation);
            webhookIntegrationService.dispatch(WebhookEventType.COMPETITOR_MOVE, java.util.Map.of(
                    "profile", profile.handle(),
                    "changeType", type,
                    "before", before == null ? "" : before,
                    "after", after == null ? "" : after
            ));
        }
    }

    private String latestMetadata(List<SocialPublication> publications, String key, String fallback) {
        for (SocialPublication publication : publications) {
            String value = metadataValue(publication.metadataJson(), key);
            if (value != null && !value.isBlank()) {
                return value;
            }
        }
        return fallback == null ? "" : fallback;
    }

    private BigDecimal averageEngagement(List<SocialPublication> publications) {
        if (publications.isEmpty()) {
            return BigDecimal.ZERO.setScale(2);
        }
        int total = publications.stream()
                .mapToInt(publication -> numberValue(publication.metadataJson(), "likes") + numberValue(publication.metadataJson(), "comments"))
                .sum();
        return BigDecimal.valueOf(total)
                .divide(BigDecimal.valueOf(publications.size()), 2, RoundingMode.HALF_UP);
    }

    private int numberValue(String metadataJson, String key) {
        String value = metadataValue(metadataJson, key);
        if (value == null || value.isBlank()) {
            return 0;
        }
        return Integer.parseInt(value.replaceAll("[^0-9]", ""));
    }

    private String metadataValue(String metadataJson, String key) {
        if (metadataJson == null || metadataJson.isBlank()) {
            return null;
        }
        var matcher = Pattern.compile("\"" + key + "\"\\s*:\\s*\"?([^\",}]+)").matcher(metadataJson);
        return matcher.find() ? matcher.group(1).trim() : null;
    }
}
