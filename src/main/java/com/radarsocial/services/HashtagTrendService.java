package com.radarsocial.services;

import com.radarsocial.models.HashtagObservation;
import com.radarsocial.models.HashtagTrendFilter;
import com.radarsocial.models.HashtagTrendItem;
import com.radarsocial.models.HashtagTrendReport;
import com.radarsocial.models.MonitoredProfile;
import com.radarsocial.models.SocialNetwork;
import com.radarsocial.models.SocialPublication;
import com.radarsocial.repositories.HashtagTrendRepository;
import org.springframework.stereotype.Service;

import java.text.Normalizer;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class HashtagTrendService {

    private static final Pattern HASHTAG_PATTERN = Pattern.compile("#([\\p{L}\\p{N}_]{2,80})");

    private final HashtagTrendRepository repository;

    public HashtagTrendService(HashtagTrendRepository repository) {
        this.repository = repository;
    }

    public void indexPublication(SocialPublication publication, MonitoredProfile profile) {
        Map<String, Integer> hashtags = extract(publication.text());
        if (hashtags.isEmpty()) {
            return;
        }
        LocalDate observedDate = publication.publishedAt().toLocalDate();
        hashtags.forEach((hashtag, occurrences) -> repository.saveObservation(
                profile.id(),
                publication.id(),
                profile.network(),
                hashtag,
                observedDate,
                occurrences
        ));
    }

    public HashtagTrendReport report(HashtagTrendFilter filter) {
        int periodDays = normalizePeriod(filter == null ? null : filter.periodDays());
        SocialNetwork network = filter == null ? null : filter.network();
        LocalDate today = LocalDate.now();
        LocalDate currentStart = today.minusDays(periodDays - 1L);
        LocalDate previousStart = currentStart.minusDays(periodDays);
        List<HashtagObservation> observations = repository.observationsSince(previousStart, network);

        Map<String, Integer> current = new HashMap<>();
        Map<String, Integer> previous = new HashMap<>();
        Map<String, Map<LocalDate, Integer>> daily = new HashMap<>();

        for (HashtagObservation observation : observations) {
            if (!observation.observedDate().isBefore(currentStart)) {
                current.merge(observation.hashtag(), observation.occurrences(), Integer::sum);
                daily.computeIfAbsent(observation.hashtag(), key -> new HashMap<>())
                        .merge(observation.observedDate(), observation.occurrences(), Integer::sum);
            } else {
                previous.merge(observation.hashtag(), observation.occurrences(), Integer::sum);
            }
        }

        List<HashtagTrendItem> items = current.entrySet().stream()
                .map(entry -> trendItem(entry.getKey(), entry.getValue(), previous.getOrDefault(entry.getKey(), 0), daily, currentStart, periodDays))
                .sorted(Comparator.comparingDouble(HashtagTrendItem::growthVelocity).reversed()
                        .thenComparing(Comparator.comparingInt(HashtagTrendItem::currentVolume).reversed())
                        .thenComparing(HashtagTrendItem::hashtag))
                .limit(20)
                .toList();
        return new HashtagTrendReport(network, periodDays, items);
    }

    public List<HashtagObservation> recentObservations() {
        return repository.recent(30);
    }

    Map<String, Integer> extract(String text) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        Matcher matcher = HASHTAG_PATTERN.matcher(text == null ? "" : text);
        while (matcher.find()) {
            String hashtag = normalize(matcher.group(1));
            if (!hashtag.isBlank()) {
                counts.merge(hashtag, 1, Integer::sum);
            }
        }
        return counts;
    }

    private HashtagTrendItem trendItem(String hashtag, int currentVolume, int previousVolume,
                                       Map<String, Map<LocalDate, Integer>> daily, LocalDate currentStart,
                                       int periodDays) {
        List<Integer> sparkline = new ArrayList<>();
        for (int day = 0; day < periodDays; day++) {
            LocalDate date = currentStart.plusDays(day);
            sparkline.add(daily.getOrDefault(hashtag, Map.of()).getOrDefault(date, 0));
        }
        double velocity = previousVolume == 0
                ? currentVolume
                : (currentVolume - previousVolume) / (double) previousVolume;
        return new HashtagTrendItem(hashtag, currentVolume, previousVolume, velocity, sparkline);
    }

    private int normalizePeriod(Integer periodDays) {
        if (periodDays == null) {
            return 30;
        }
        return Math.max(7, Math.min(30, periodDays));
    }

    private String normalize(String hashtag) {
        return Normalizer.normalize(hashtag, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT);
    }
}
