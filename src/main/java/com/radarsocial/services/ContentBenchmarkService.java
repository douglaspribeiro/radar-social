package com.radarsocial.services;

import com.radarsocial.models.BenchmarkPublication;
import com.radarsocial.models.ContentFormat;
import com.radarsocial.models.ContentFormatBenchmarkItem;
import com.radarsocial.models.ContentFormatBenchmarkReport;
import com.radarsocial.models.OwnPublicationRequest;
import com.radarsocial.models.OwnSocialAccount;
import com.radarsocial.models.OwnSocialAccountRequest;
import com.radarsocial.models.ProfileFormatBenchmarkItem;
import com.radarsocial.models.PublicationType;
import com.radarsocial.models.SocialNetwork;
import com.radarsocial.repositories.ContentBenchmarkRepository;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class ContentBenchmarkService {

    private static final long DEFAULT_ACCOUNT_ID = QuotaService.DEFAULT_ACCOUNT_ID;
    private static final Pattern JSON_NUMBER = Pattern.compile("\"%s\"\\s*:\\s*([0-9]+(?:\\.[0-9]+)?)");
    private static final Pattern JSON_TEXT = Pattern.compile("\"%s\"\\s*:\\s*\"([^\"]+)\"");

    private final ContentBenchmarkRepository repository;

    public ContentBenchmarkService(ContentBenchmarkRepository repository) {
        this.repository = repository;
    }

    public OwnSocialAccount connectOwnAccount(OwnSocialAccountRequest request) {
        return connectOwnAccount(request.network(), request.profileHandle(), request.accessToken().trim());
    }

    public OwnSocialAccount connectOwnAccount(SocialNetwork network, String profileHandle, String encryptedAccessToken) {
        return repository.upsertOwnAccount(DEFAULT_ACCOUNT_ID, network, profileHandle, encryptedAccessToken);
    }

    public void updateInstagramUserId(long ownAccountId, String instagramUserId) {
        repository.updateInstagramSync(ownAccountId, instagramUserId, null);
    }

    public void ingestOwnPublication(OwnPublicationRequest request) {
        OwnSocialAccount account = repository.findOwnAccount(DEFAULT_ACCOUNT_ID, request.network(), request.profileHandle())
                .orElseGet(() -> repository.upsertOwnAccount(DEFAULT_ACCOUNT_ID, request.network(), request.profileHandle(), "manual-token"));
        repository.saveOwnPublication(
                account.id(),
                request.externalId().trim(),
                request.type(),
                request.text().trim(),
                request.metadataJson(),
                request.publishedAt() == null ? OffsetDateTime.now() : request.publishedAt()
        );
    }

    public ContentFormatBenchmarkReport report(Integer periodDays) {
        int days = normalizePeriod(periodDays);
        OffsetDateTime since = OffsetDateTime.now().minusDays(days);
        List<BenchmarkPublication> competitors = repository.competitorPublications(since);
        List<BenchmarkPublication> own = repository.ownPublications(DEFAULT_ACCOUNT_ID, since);
        return new ContentFormatBenchmarkReport(
                days,
                formatItems(competitors, own),
                profileItems(competitors),
                repository.ownAccounts(DEFAULT_ACCOUNT_ID)
        );
    }

    ContentFormat detectFormat(PublicationType type, String metadataJson) {
        String format = textValue(metadataJson, "format");
        String mediaType = textValue(metadataJson, "media_type");
        String source = (format + " " + mediaType).toLowerCase(Locale.ROOT);
        if (source.contains("reel") || source.contains("short")) {
            return ContentFormat.REEL;
        }
        if (source.contains("carousel") || source.contains("album")) {
            return ContentFormat.CAROUSEL;
        }
        if (source.contains("story")) {
            return ContentFormat.STORY;
        }
        if (source.contains("video")) {
            return ContentFormat.VIDEO;
        }
        return switch (type) {
            case REEL -> ContentFormat.REEL;
            case CAROUSEL -> ContentFormat.CAROUSEL;
            case STORY -> ContentFormat.STORY;
            case POST -> ContentFormat.STATIC_POST;
        };
    }

    double engagementRate(String metadataJson) {
        double engagement = number(metadataJson, "likes")
                + number(metadataJson, "comments")
                + number(metadataJson, "shares")
                + number(metadataJson, "saves");
        double denominator = firstPositive(
                number(metadataJson, "followers"),
                number(metadataJson, "impressions"),
                number(metadataJson, "reach"),
                number(metadataJson, "views"),
                1000
        );
        return engagement / denominator;
    }

    private List<ContentFormatBenchmarkItem> formatItems(List<BenchmarkPublication> competitors, List<BenchmarkPublication> own) {
        Map<ContentFormat, Stats> competitorStats = aggregateByFormat(competitors);
        Map<ContentFormat, Stats> ownStats = aggregateByFormat(own);
        List<ContentFormatBenchmarkItem> items = new ArrayList<>();
        for (ContentFormat format : ContentFormat.values()) {
            Stats competitor = competitorStats.getOrDefault(format, new Stats());
            Stats ownStat = ownStats.getOrDefault(format, new Stats());
            if (competitor.count == 0 && ownStat.count == 0) {
                continue;
            }
            items.add(new ContentFormatBenchmarkItem(
                    format,
                    competitor.average(),
                    ownStat.average(),
                    competitor.count,
                    ownStat.count
            ));
        }
        items.sort(Comparator.comparingDouble(ContentFormatBenchmarkItem::competitorAverageRate).reversed()
                .thenComparing(ContentFormatBenchmarkItem::format));
        return items;
    }

    private List<ProfileFormatBenchmarkItem> profileItems(List<BenchmarkPublication> competitors) {
        Map<String, Stats> stats = new HashMap<>();
        Map<String, BenchmarkPublication> sample = new HashMap<>();
        for (BenchmarkPublication publication : competitors) {
            ContentFormat format = detectFormat(publication.type(), publication.metadataJson());
            String key = publication.profileHandle() + "|" + publication.network() + "|" + format;
            stats.computeIfAbsent(key, ignored -> new Stats()).add(engagementRate(publication.metadataJson()));
            sample.putIfAbsent(key, publication);
        }
        return stats.entrySet().stream()
                .map(entry -> {
                    String[] parts = entry.getKey().split("\\|");
                    return new ProfileFormatBenchmarkItem(
                            parts[0],
                            sample.get(entry.getKey()).network(),
                            ContentFormat.valueOf(parts[2]),
                            entry.getValue().average(),
                            entry.getValue().count
                    );
                })
                .sorted(Comparator.comparingDouble(ProfileFormatBenchmarkItem::averageEngagementRate).reversed())
                .limit(30)
                .toList();
    }

    private Map<ContentFormat, Stats> aggregateByFormat(List<BenchmarkPublication> publications) {
        Map<ContentFormat, Stats> stats = new EnumMap<>(ContentFormat.class);
        for (BenchmarkPublication publication : publications) {
            ContentFormat format = detectFormat(publication.type(), publication.metadataJson());
            stats.computeIfAbsent(format, ignored -> new Stats())
                    .add(engagementRate(publication.metadataJson()));
        }
        return stats;
    }

    private double number(String metadataJson, String key) {
        Matcher matcher = Pattern.compile(JSON_NUMBER.pattern().formatted(Pattern.quote(key))).matcher(metadataJson == null ? "" : metadataJson);
        return matcher.find() ? Double.parseDouble(matcher.group(1)) : 0;
    }

    private String textValue(String metadataJson, String key) {
        Matcher matcher = Pattern.compile(JSON_TEXT.pattern().formatted(Pattern.quote(key))).matcher(metadataJson == null ? "" : metadataJson);
        return matcher.find() ? matcher.group(1) : "";
    }

    private double firstPositive(double... values) {
        for (double value : values) {
            if (value > 0) {
                return value;
            }
        }
        return 1000;
    }

    private int normalizePeriod(Integer periodDays) {
        if (periodDays == null) {
            return 30;
        }
        return Math.max(7, Math.min(90, periodDays));
    }

    private static final class Stats {
        private double sum;
        private int count;

        private void add(double value) {
            sum += value;
            count++;
        }

        private double average() {
            return count == 0 ? 0 : sum / count;
        }
    }
}
