package com.radarsocial.services;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import com.radarsocial.models.NicheComparisonProfileItem;
import com.radarsocial.models.NicheComparisonReport;
import com.radarsocial.models.NicheProfileCategoryRequest;
import com.radarsocial.models.NichePublicationSignal;
import com.radarsocial.models.NicheThemeItem;
import com.radarsocial.repositories.MonitoredProfileRepository;
import com.radarsocial.repositories.NicheComparisonRepository;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class NicheComparisonService {

    private final NicheComparisonRepository repository;
    private final MonitoredProfileRepository profileRepository;
    private final ObjectMapper objectMapper;

    public NicheComparisonService(NicheComparisonRepository repository,
                                  MonitoredProfileRepository profileRepository,
                                  ObjectMapper objectMapper) {
        this.repository = repository;
        this.profileRepository = profileRepository;
        this.objectMapper = objectMapper;
    }

    public void assignCategory(NicheProfileCategoryRequest request) {
        var profile = profileRepository.findByHandleAndNetwork(request.profileHandle(), request.network())
                .orElseGet(() -> profileRepository.save(request.profileHandle(), request.profileHandle(), request.network()));
        repository.upsertCategory(profile.id(), request.nicheCategory());
    }

    public NicheComparisonReport report(String nicheCategory, Integer periodDays) {
        String category = normalizeCategory(nicheCategory);
        int days = normalizePeriod(periodDays);
        OffsetDateTime since = OffsetDateTime.now().minusDays(days);
        var profiles = repository.profiles(category);
        var publications = repository.publicationsSince(since, category);
        Map<Long, List<NichePublicationSignal>> byProfile = new HashMap<>();
        for (NichePublicationSignal publication : publications) {
            byProfile.computeIfAbsent(publication.profileId(), key -> new ArrayList<>()).add(publication);
        }

        List<Stats> stats = profiles.stream()
                .map(profile -> stats(profile, byProfile.getOrDefault(profile.profileId(), List.of()), days))
                .toList();
        int maxPosts = stats.stream().mapToInt(Stats::postCount).max().orElse(0);
        double maxEngagement = stats.stream().mapToDouble(Stats::averageEngagementRate).max().orElse(0);
        int maxSignals = stats.stream().mapToInt(Stats::strategicSignalCount).max().orElse(0);

        List<NicheComparisonProfileItem> items = stats.stream()
                .map(stat -> item(stat, maxPosts, maxEngagement, maxSignals, false))
                .sorted(Comparator.comparingDouble(NicheComparisonProfileItem::aggregateScore).reversed()
                        .thenComparing(NicheComparisonProfileItem::profileHandle))
                .toList();
        String leader = items.isEmpty() ? "" : items.get(0).profileHandle();
        items = items.stream()
                .map(item -> item.profileHandle().equals(leader)
                        ? new NicheComparisonProfileItem(
                        item.profileHandle(), item.displayName(), item.network(), item.nicheCategory(), item.postCount(),
                        item.postsPerWeek(), item.averageEngagementRate(), item.dominantTheme(), item.strategicSignalCount(),
                        item.activityScore(), item.engagementScore(), item.themeScore(), item.aggregateScore(), true)
                        : item)
                .toList();
        return new NicheComparisonReport(category, days, leader, items, marketThemes(publications));
    }

    public byte[] exportPdf(String nicheCategory, Integer periodDays) {
        NicheComparisonReport report = report(nicheCategory, periodDays);
        try (ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.withHtmlContent(renderHtml(report), null);
            builder.toStream(output);
            builder.run();
            return output.toByteArray();
        } catch (Exception exception) {
            throw new IllegalStateException("Could not render niche comparison PDF", exception);
        }
    }

    private Stats stats(com.radarsocial.models.NicheProfileCategory profile, List<NichePublicationSignal> publications, int days) {
        Map<String, Integer> themes = new HashMap<>();
        double engagement = 0;
        int strategicSignals = 0;
        for (NichePublicationSignal publication : publications) {
            String theme = theme(publication.text());
            themes.merge(theme, 1, Integer::sum);
            engagement += engagementRate(publication.metadataJson());
            if (!"Conteudo institucional".equals(theme)) {
                strategicSignals++;
            }
        }
        String dominantTheme = themes.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("Sem dados");
        double avgEngagement = publications.isEmpty() ? 0 : round(engagement / publications.size());
        double postsPerWeek = round(publications.size() / (days / 7.0));
        return new Stats(profile.profileId(), profile.handle(), profile.displayName(), profile.network(), profile.nicheCategory(),
                publications.size(), postsPerWeek, avgEngagement, dominantTheme, strategicSignals);
    }

    private NicheComparisonProfileItem item(Stats stat, int maxPosts, double maxEngagement, int maxSignals, boolean leader) {
        double activityScore = maxPosts == 0 ? 0 : round((stat.postCount() / (double) maxPosts) * 100);
        double engagementScore = maxEngagement == 0 ? 0 : round((stat.averageEngagementRate() / maxEngagement) * 100);
        double themeScore = maxSignals == 0 ? 0 : round((stat.strategicSignalCount() / (double) maxSignals) * 100);
        double aggregate = round(activityScore * 0.35 + engagementScore * 0.45 + themeScore * 0.20);
        return new NicheComparisonProfileItem(
                stat.profileHandle(),
                stat.displayName(),
                stat.network(),
                stat.nicheCategory(),
                stat.postCount(),
                stat.postsPerWeek(),
                stat.averageEngagementRate(),
                stat.dominantTheme(),
                stat.strategicSignalCount(),
                activityScore,
                engagementScore,
                themeScore,
                aggregate,
                leader
        );
    }

    private List<NicheThemeItem> marketThemes(List<NichePublicationSignal> publications) {
        Map<String, Integer> themes = new LinkedHashMap<>();
        for (NichePublicationSignal publication : publications) {
            themes.merge(theme(publication.text()), 1, Integer::sum);
        }
        return themes.entrySet().stream()
                .map(entry -> new NicheThemeItem(entry.getKey(), entry.getValue()))
                .sorted(Comparator.comparingInt(NicheThemeItem::mentions).reversed().thenComparing(NicheThemeItem::theme))
                .limit(8)
                .toList();
    }

    private String theme(String text) {
        String normalized = text == null ? "" : text.toLowerCase(Locale.ROOT);
        if (containsAny(normalized, "lancamento", "lançamento", "novo produto", "beta")) {
            return "Lancamento";
        }
        if (containsAny(normalized, "campanha", "cupom", "desconto", "oferta", "promo")) {
            return "Campanha";
        }
        if (containsAny(normalized, "parceria", "collab", "creator", "influencer") || normalized.contains("@")) {
            return "Parceria";
        }
        if (containsAny(normalized, "preco", "preço", "plano", "assinatura")) {
            return "Pricing";
        }
        if (containsAny(normalized, "crise", "reclamacao", "reclamação", "problema", "instabilidade")) {
            return "Crise";
        }
        return "Conteudo institucional";
    }

    private double engagementRate(String metadataJson) {
        JsonNode metadata = parse(metadataJson);
        long engagement = metric(metadata, "likes") + metric(metadata, "comments") + metric(metadata, "shares") + metric(metadata, "saves");
        long denominator = firstMetric(metadata, "followers", "reach", "impressions", "views");
        if (denominator <= 0) {
            denominator = 1000;
        }
        return round(engagement / (double) denominator);
    }

    private JsonNode parse(String metadataJson) {
        if (metadataJson == null || metadataJson.isBlank()) {
            return null;
        }
        try {
            return objectMapper.readTree(metadataJson);
        } catch (Exception ignored) {
            return null;
        }
    }

    private long firstMetric(JsonNode metadata, String... keys) {
        for (String key : keys) {
            long value = metric(metadata, key);
            if (value > 0) {
                return value;
            }
        }
        return 0;
    }

    private long metric(JsonNode metadata, String key) {
        if (metadata == null || !metadata.has(key)) {
            return 0;
        }
        JsonNode value = metadata.get(key);
        if (value.isNumber()) {
            return value.asLong();
        }
        if (value.isTextual()) {
            try {
                return Long.parseLong(value.asText().replaceAll("[^0-9]", ""));
            } catch (NumberFormatException ignored) {
                return 0;
            }
        }
        return 0;
    }

    private String renderHtml(NicheComparisonReport report) {
        StringBuilder html = new StringBuilder("""
                <html><head><meta charset="UTF-8" /><style>
                body{font-family:Arial,sans-serif;color:#1f2933} table{width:100%;border-collapse:collapse}
                th,td{border:1px solid #d9dfdc;padding:8px;text-align:left} h1{font-size:24px}
                </style></head><body>
                """);
        html.append("<h1>Benchmark por nicho: ").append(escape(report.nicheCategory())).append("</h1>");
        html.append("<p>Lider automatico: @").append(escape(report.leaderHandle())).append("</p><table><thead><tr>")
                .append("<th>Perfil</th><th>Posts</th><th>Engajamento</th><th>Tema</th><th>Score</th></tr></thead><tbody>");
        for (NicheComparisonProfileItem item : report.profiles()) {
            html.append("<tr><td>@").append(escape(item.profileHandle())).append("</td><td>").append(item.postCount())
                    .append("</td><td>").append(item.averageEngagementRate()).append("</td><td>")
                    .append(escape(item.dominantTheme())).append("</td><td>").append(item.aggregateScore()).append("</td></tr>");
        }
        html.append("</tbody></table></body></html>");
        return html.toString();
    }

    private boolean containsAny(String text, String... terms) {
        for (String term : terms) {
            if (text.contains(term)) {
                return true;
            }
        }
        return false;
    }

    private int normalizePeriod(Integer periodDays) {
        if (periodDays == null) {
            return 30;
        }
        return Math.max(7, Math.min(90, periodDays));
    }

    private String normalizeCategory(String nicheCategory) {
        return nicheCategory == null || nicheCategory.isBlank() ? "geral" : nicheCategory.trim().toLowerCase();
    }

    private double round(double value) {
        return Math.round(value * 10000.0) / 10000.0;
    }

    private String escape(String value) {
        return value == null ? "" : value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private record Stats(
            long profileId,
            String profileHandle,
            String displayName,
            com.radarsocial.models.SocialNetwork network,
            String nicheCategory,
            int postCount,
            double postsPerWeek,
            double averageEngagementRate,
            String dominantTheme,
            int strategicSignalCount
    ) {
    }
}
