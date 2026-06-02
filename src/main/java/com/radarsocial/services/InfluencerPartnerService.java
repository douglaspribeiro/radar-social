package com.radarsocial.services;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.radarsocial.models.CompetitorInfluencerMention;
import com.radarsocial.models.InfluencerNetworkEdge;
import com.radarsocial.models.InfluencerNetworkNode;
import com.radarsocial.models.InfluencerPartnerReport;
import com.radarsocial.models.InfluencerPartnerReportItem;
import com.radarsocial.models.MonitoredProfile;
import com.radarsocial.models.SocialPublication;
import com.radarsocial.repositories.InfluencerPartnerRepository;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class InfluencerPartnerService {

    private static final Pattern MENTION_PATTERN = Pattern.compile("(^|[^\\w.-])@([A-Za-z0-9._-]{2,80})");
    private static final List<String> TAG_ARRAYS = List.of("tagged_profiles", "taggedProfiles", "tags", "collaborators", "mentions");

    private final InfluencerPartnerRepository repository;
    private final ObjectMapper objectMapper;

    public InfluencerPartnerService(InfluencerPartnerRepository repository, ObjectMapper objectMapper) {
        this.repository = repository;
        this.objectMapper = objectMapper;
    }

    public void detect(SocialPublication publication, MonitoredProfile competitor) {
        Map<String, Candidate> candidates = new LinkedHashMap<>();
        extractTextMentions(publication.text(), competitor.handle(), candidates);
        JsonNode metadata = parseMetadata(publication.metadataJson());
        extractMetadataTags(metadata, competitor.handle(), candidates);

        if (candidates.isEmpty()) {
            return;
        }

        long publicationReach = longMetric(metadata, "reach", "impressions", "views");
        long publicationEngagement = longMetric(metadata, "likes", "comments", "shares", "saves", "reactions");
        OffsetDateTime mentionedAt = publication.publishedAt() == null ? OffsetDateTime.now() : publication.publishedAt();

        for (Candidate candidate : candidates.values()) {
            long followers = candidate.followers() > 0 ? candidate.followers() : longMetric(metadata, candidate.handle() + "_followers");
            double engagementRate = candidate.engagementRate() > 0
                    ? candidate.engagementRate()
                    : engagementRate(publicationEngagement, followers, publicationReach);
            long reach = candidate.estimatedReach() > 0 ? candidate.estimatedReach() : Math.max(publicationReach, followers);
            var influencer = repository.upsertInfluencer(
                    candidate.handle(),
                    competitor.network(),
                    candidate.displayName(),
                    followers,
                    engagementRate,
                    candidate.type()
            );
            repository.saveMention(
                    competitor.id(),
                    influencer.id(),
                    publication.id(),
                    competitor.network(),
                    candidate.type(),
                    candidate.rawText(),
                    reach,
                    engagementRate,
                    mentionedAt
            );
        }
    }

    public InfluencerPartnerReport report(String competitorHandle, Integer periodDays) {
        int normalizedPeriod = normalizePeriod(periodDays);
        OffsetDateTime since = OffsetDateTime.now().minusDays(normalizedPeriod);
        List<InfluencerPartnerReportItem> items = repository.reportItems(since, competitorHandle);
        return new InfluencerPartnerReport(
                competitorHandle == null ? "" : competitorHandle.trim(),
                normalizedPeriod,
                items,
                nodes(items),
                edges(items)
        );
    }

    public List<CompetitorInfluencerMention> recentMentions() {
        return repository.recentMentions(30);
    }

    List<String> extractHandles(String text) {
        Map<String, Candidate> candidates = new LinkedHashMap<>();
        extractTextMentions(text, "", candidates);
        return new ArrayList<>(candidates.keySet());
    }

    private void extractTextMentions(String text, String competitorHandle, Map<String, Candidate> candidates) {
        Matcher matcher = MENTION_PATTERN.matcher(text == null ? "" : text);
        while (matcher.find()) {
            String handle = normalizeHandle(matcher.group(2));
            if (handle.isBlank() || handle.equals(normalizeHandle(competitorHandle))) {
                continue;
            }
            candidates.putIfAbsent(handle, new Candidate(handle, null, 0, 0, 0, "MENTION", "@" + handle));
        }
    }

    private void extractMetadataTags(JsonNode metadata, String competitorHandle, Map<String, Candidate> candidates) {
        if (metadata == null || !metadata.isObject()) {
            return;
        }
        for (String arrayName : TAG_ARRAYS) {
            JsonNode array = metadata.get(arrayName);
            if (array == null || !array.isArray()) {
                continue;
            }
            for (JsonNode node : array) {
                Candidate candidate = candidateFromJson(node, competitorHandle);
                if (candidate != null) {
                    candidates.put(candidate.handle(), candidate);
                }
            }
        }
    }

    private Candidate candidateFromJson(JsonNode node, String competitorHandle) {
        if (node == null || node.isNull()) {
            return null;
        }
        String handle = node.isTextual() ? node.asText() : textValue(node, "handle", "username", "profile");
        handle = normalizeHandle(handle);
        if (handle.isBlank() || handle.equals(normalizeHandle(competitorHandle))) {
            return null;
        }
        String displayName = node.isObject() ? textValue(node, "displayName", "display_name", "name") : null;
        long followers = node.isObject() ? longValue(node, "followers", "followerCount", "follower_count") : 0;
        long reach = node.isObject() ? longValue(node, "reach", "estimatedReach", "estimated_reach", "impressions") : 0;
        double engagementRate = node.isObject() ? doubleValue(node, "engagementRate", "engagement_rate") : 0;
        return new Candidate(handle, displayName, followers, engagementRate, reach, "TAG", "@" + handle);
    }

    private List<InfluencerNetworkNode> nodes(List<InfluencerPartnerReportItem> items) {
        Map<String, InfluencerNetworkNode> nodes = new LinkedHashMap<>();
        for (InfluencerPartnerReportItem item : items) {
            nodes.putIfAbsent("competitor:" + item.competitorHandle(),
                    new InfluencerNetworkNode("competitor:" + item.competitorHandle(), "@" + item.competitorHandle(), "COMPETITOR", item.mentions()));
            nodes.putIfAbsent("influencer:" + item.influencerHandle(),
                    new InfluencerNetworkNode("influencer:" + item.influencerHandle(), "@" + item.influencerHandle(), "INFLUENCER", item.followerCount()));
        }
        return nodes.values().stream()
                .sorted(Comparator.comparing(InfluencerNetworkNode::type).thenComparing(InfluencerNetworkNode::label))
                .toList();
    }

    private List<InfluencerNetworkEdge> edges(List<InfluencerPartnerReportItem> items) {
        return items.stream()
                .map(item -> new InfluencerNetworkEdge(
                        "competitor:" + item.competitorHandle(),
                        "influencer:" + item.influencerHandle(),
                        item.mentions(),
                        item.estimatedReach(),
                        item.averageEngagementRate()
                ))
                .toList();
    }

    private JsonNode parseMetadata(String metadataJson) {
        if (metadataJson == null || metadataJson.isBlank()) {
            return null;
        }
        try {
            return objectMapper.readTree(metadataJson);
        } catch (Exception ignored) {
            return null;
        }
    }

    private long longMetric(JsonNode metadata, String... names) {
        if (metadata == null || !metadata.isObject()) {
            return 0;
        }
        long total = 0;
        for (String name : names) {
            total += longValue(metadata, name);
        }
        return total;
    }

    private long longValue(JsonNode node, String... names) {
        for (String name : names) {
            JsonNode value = node.get(name);
            if (value != null && value.isNumber()) {
                return Math.max(0, value.asLong());
            }
            if (value != null && value.isTextual()) {
                try {
                    return Math.max(0, Long.parseLong(value.asText().replaceAll("[^0-9]", "")));
                } catch (NumberFormatException ignored) {
                    return 0;
                }
            }
        }
        return 0;
    }

    private double doubleValue(JsonNode node, String... names) {
        for (String name : names) {
            JsonNode value = node.get(name);
            if (value != null && value.isNumber()) {
                return Math.max(0, value.asDouble());
            }
            if (value != null && value.isTextual()) {
                try {
                    return Math.max(0, Double.parseDouble(value.asText().replace("%", "")));
                } catch (NumberFormatException ignored) {
                    return 0;
                }
            }
        }
        return 0;
    }

    private String textValue(JsonNode node, String... names) {
        for (String name : names) {
            JsonNode value = node.get(name);
            if (value != null && value.isTextual()) {
                return value.asText();
            }
        }
        return null;
    }

    private double engagementRate(long engagement, long followers, long reach) {
        long denominator = followers > 0 ? followers : reach;
        if (denominator <= 0 || engagement <= 0) {
            return 0;
        }
        return Math.round((engagement / (double) denominator) * 10000.0) / 10000.0;
    }

    private int normalizePeriod(Integer periodDays) {
        if (periodDays == null) {
            return 30;
        }
        return Math.max(7, Math.min(90, periodDays));
    }

    private String normalizeHandle(String handle) {
        return handle == null ? "" : handle.trim().replaceFirst("^@", "").toLowerCase(Locale.ROOT);
    }

    private record Candidate(
            String handle,
            String displayName,
            long followers,
            double engagementRate,
            long estimatedReach,
            String type,
            String rawText
    ) {
    }
}
