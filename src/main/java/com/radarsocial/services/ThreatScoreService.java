package com.radarsocial.services;

import com.radarsocial.models.MonitoredProfile;
import com.radarsocial.models.ThreatScore;
import com.radarsocial.repositories.MonitoredProfileRepository;
import com.radarsocial.repositories.ThreatScoreRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ThreatScoreService {

    private static final int ALERT_THRESHOLD = 75;

    private final MonitoredProfileRepository profileRepository;
    private final ThreatScoreRepository threatScoreRepository;

    public ThreatScoreService(MonitoredProfileRepository profileRepository, ThreatScoreRepository threatScoreRepository) {
        this.profileRepository = profileRepository;
        this.threatScoreRepository = threatScoreRepository;
    }

    @Scheduled(cron = "0 20 6 * * *")
    public void recalculateDaily() {
        recalculateAll();
    }

    public List<ThreatScore> recalculateAll() {
        return profileRepository.findAllActive().stream()
                .map(this::calculate)
                .toList();
    }

    public ThreatScore calculate(MonitoredProfile profile) {
        int volume = threatScoreRepository.publicationsLastDays(profile.id(), 7);
        int strategic = threatScoreRepository.strategicSignalsLastDays(profile.id(), 7);
        int launches = threatScoreRepository.launchSignalsLastDays(profile.id(), 7);
        int hashtags = threatScoreRepository.hashtagSignalsLastDays(profile.id(), 7);
        int comments = threatScoreRepository.commentSignalsLastDays(profile.id(), 7);

        int score = Math.min(100,
                Math.min(30, volume * 8)
                        + Math.min(20, strategic * 7)
                        + Math.min(25, launches * 20)
                        + Math.min(15, hashtags * 5)
                        + Math.min(10, comments * 2)
        );
        int previous = threatScoreRepository.latestForProfile(profile.id())
                .map(ThreatScore::score)
                .orElse(0);
        int delta = score - previous;
        String riskLevel = score >= 75 ? "alto" : score >= 45 ? "medio" : "baixo";
        String components = "volume=%d;estrategicos=%d;lancamentos=%d;hashtags=%d;comentarios=%d"
                .formatted(volume, strategic, launches, hashtags, comments);

        ThreatScore saved = threatScoreRepository.save(profile.id(), score, previous, delta, riskLevel, components);
        if (score >= ALERT_THRESHOLD && delta >= 10) {
            threatScoreRepository.recordAlert(
                    profile.id(),
                    score,
                    delta,
                    "Score de ameaca de @" + profile.handle() + " subiu para " + score
            );
        }
        return saved;
    }

    public ThreatScore recalculateProfile(long profileId) {
        MonitoredProfile profile = profileRepository.findById(profileId)
                .orElseThrow(() -> new IllegalArgumentException("Perfil monitorado nao encontrado"));
        return calculate(profile);
    }

    public List<ThreatScore> ranking() {
        List<ThreatScore> ranking = threatScoreRepository.ranking();
        if (ranking.isEmpty()) {
            return recalculateAll();
        }
        return ranking;
    }
}
