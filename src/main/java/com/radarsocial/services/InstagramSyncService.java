package com.radarsocial.services;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.radarsocial.models.OwnSocialAccount;
import com.radarsocial.models.PublicationType;
import com.radarsocial.models.SocialNetwork;
import com.radarsocial.repositories.ContentBenchmarkRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class InstagramSyncService {
    private static final Logger log = LoggerFactory.getLogger(InstagramSyncService.class);
    private static final long DEFAULT_ACCOUNT_ID = QuotaService.DEFAULT_ACCOUNT_ID;
    private static final String GRAPH = "https://graph.instagram.com/v25.0";
    private static final String MEDIA_FIELDS = "id,caption,media_type,media_product_type,media_url,permalink,timestamp,like_count,comments_count";
    private final ContentBenchmarkRepository repository;
    private final InstagramTokenCipher cipher;
    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    public InstagramSyncService(ContentBenchmarkRepository repository, InstagramTokenCipher cipher,
                                RestClient.Builder restClientBuilder, ObjectMapper objectMapper) {
        this.repository = repository;
        this.cipher = cipher;
        this.restClient = restClientBuilder.build();
        this.objectMapper = objectMapper;
    }

    public InstagramSyncResult syncAll() {
        int publications = 0;
        int stories = 0;
        List<String> failures = new ArrayList<>();
        for (OwnSocialAccount account : repository.ownAccounts(DEFAULT_ACCOUNT_ID)) {
            if (account.network() != SocialNetwork.INSTAGRAM || !account.active()) continue;
            try {
                InstagramSyncResult result = sync(account);
                publications += result.publications();
                stories += result.stories();
            } catch (RuntimeException exception) {
                failures.add("@" + account.profileHandle());
                repository.updateInstagramSync(account.id(), null, conciseMessage(exception));
                log.warn("Falha ao sincronizar Instagram para @{}: {}", account.profileHandle(), conciseMessage(exception));
            }
        }
        log.info("Sincronizacao Instagram finalizada: posts={}, stories={}, falhas={}",
                publications, stories, failures.size());
        return new InstagramSyncResult(publications, stories, failures);
    }

    public InstagramSyncResult sync(OwnSocialAccount account) {
        String token = cipher.decrypt(account.accessToken());
        if (account.instagramUserId() == null || account.instagramUserId().isBlank()) {
            throw new IllegalStateException("Reconecte a conta Instagram para concluir a sincronizacao");
        }
        String basePath = "/" + account.instagramUserId();
        int publications = ingest(account, token, basePath + "/media?fields=" + MEDIA_FIELDS + "&limit=100&access_token=" + token, false);
        int stories = ingest(account, token, basePath + "/stories?fields=" + MEDIA_FIELDS + "&limit=100&access_token=" + token, true);
        repository.updateInstagramSync(account.id(), account.instagramUserId(), null);
        return new InstagramSyncResult(publications, stories, List.of());
    }

    @Scheduled(cron = "${radarsocial.instagram.sync-cron:0 0 */6 * * *}")
    public void scheduledSync() {
        syncAll();
    }

    private int ingest(OwnSocialAccount account, String token, String path, boolean story) {
        JsonNode response = get(path);
        int count = 0;
        for (JsonNode media : response.path("data")) {
            String id = media.path("id").asText();
            if (id.isBlank()) continue;
            ObjectNode metadata = objectMapper.createObjectNode();
            metadata.put("media_type", media.path("media_type").asText());
            metadata.put("media_product_type", media.path("media_product_type").asText());
            metadata.put("format", story ? "story" : media.path("media_product_type").asText());
            copyNumber(media, metadata, "like_count", "likes");
            copyNumber(media, metadata, "comments_count", "comments");
            enrichInsights(id, token, metadata);
            metadata.put("permalink", media.path("permalink").asText());
            metadata.put("media_url", media.path("media_url").asText());
            repository.saveOwnPublication(account.id(), id, publicationType(media, story),
                    media.path("caption").asText(""), objectMapper.valueToTree(metadata).toString(), timestamp(media));
            count++;
        }
        return count;
    }

    private JsonNode get(String path) {
        return restClient.get().uri(GRAPH + path).retrieve().body(JsonNode.class);
    }

    private void enrichInsights(String mediaId, String token, ObjectNode metadata) {
        try {
            JsonNode response = get("/" + mediaId
                    + "/insights?metric=impressions,reach,saved,shares,views&access_token=" + token);
            for (JsonNode metric : response.path("data")) {
                String name = metric.path("name").asText();
                JsonNode value = metric.path("values").path(0).path("value");
                if (name.isBlank() || value.isMissingNode()) value = metric.path("value");
                if (!name.isBlank() && value.isNumber()) metadata.put(name, value.asDouble());
            }
        } catch (RuntimeException ignored) {
            // A Meta libera métricas diferentes por tipo de mídia e permissões concedidas.
        }
    }

    private PublicationType publicationType(JsonNode media, boolean story) {
        if (story) return PublicationType.STORY;
        String product = media.path("media_product_type").asText("");
        if ("REELS".equalsIgnoreCase(product)) return PublicationType.REEL;
        if ("CAROUSEL_ALBUM".equalsIgnoreCase(media.path("media_type").asText())) return PublicationType.CAROUSEL;
        return PublicationType.POST;
    }

    private OffsetDateTime timestamp(JsonNode media) {
        try { return OffsetDateTime.parse(media.path("timestamp").asText()); }
        catch (Exception ignored) { return OffsetDateTime.now(); }
    }

    private void copyNumber(JsonNode source, ObjectNode target, String input, String output) {
        if (source.has(input)) target.put(output, source.path(input).asDouble());
    }

    private String conciseMessage(RuntimeException exception) {
        String message = exception.getMessage();
        return message == null ? "Falha ao sincronizar Instagram" : message.substring(0, Math.min(480, message.length()));
    }

    public record InstagramSyncResult(int publications, int stories, List<String> failedProfiles) { }
}
