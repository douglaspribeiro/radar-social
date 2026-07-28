package com.radarsocial.services;

import com.fasterxml.jackson.databind.JsonNode;
import com.radarsocial.config.InstagramProperties;
import com.radarsocial.models.SocialNetwork;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.UUID;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE;

@Service
public class InstagramOAuthService {
    private static final String STATE_ATTRIBUTE = "instagram.oauth.state";
    private final InstagramProperties properties;
    private final InstagramTokenCipher cipher;
    private final ContentBenchmarkService benchmarkService;
    private final InstagramSyncService syncService;
    private final RestClient restClient;
    private final CurrentAccount currentAccount;

    public InstagramOAuthService(InstagramProperties properties, InstagramTokenCipher cipher,
                                 ContentBenchmarkService benchmarkService, InstagramSyncService syncService,
                                 RestClient.Builder restClientBuilder, CurrentAccount currentAccount) {
        this.properties = properties;
        this.cipher = cipher;
        this.benchmarkService = benchmarkService;
        this.syncService = syncService;
        this.restClient = restClientBuilder.build();
        this.currentAccount = currentAccount;
    }

    public boolean configured() { return properties.configured(); }

    public String authorizationUrl(HttpSession session) {
        requireConfiguration();
        String state = UUID.randomUUID().toString();
        session.setAttribute(STATE_ATTRIBUTE, state);
        return UriComponentsBuilder.fromHttpUrl("https://www.instagram.com/oauth/authorize")
                .queryParam("client_id", properties.appId())
                .queryParam("redirect_uri", properties.redirectUri())
                .queryParam("response_type", "code")
                .queryParam("scope", "instagram_business_basic,instagram_business_manage_insights")
                .queryParam("state", state)
                .build().encode().toUriString();
    }

    public void complete(String code, String state, HttpSession session) {
        requireConfiguration();
        Object expected = session.getAttribute(STATE_ATTRIBUTE);
        session.removeAttribute(STATE_ATTRIBUTE);
        if (expected == null || !expected.equals(state)) {
            throw new ResponseStatusException(BAD_REQUEST, "Estado OAuth invalido ou expirado");
        }
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("client_id", properties.appId());
        form.add("client_secret", properties.appSecret());
        form.add("grant_type", "authorization_code");
        form.add("redirect_uri", properties.redirectUri());
        form.add("code", code);
        JsonNode tokenResponse = restClient.post().uri("https://api.instagram.com/oauth/access_token")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED).body(form).retrieve().body(JsonNode.class);
        String token = tokenResponse == null ? "" : tokenResponse.path("access_token").asText();
        String instagramUserId = tokenResponse == null ? "" : tokenResponse.path("user_id").asText();
        if (token.isBlank()) throw new ResponseStatusException(BAD_REQUEST, "A Meta nao retornou um access token");
        if (instagramUserId.isBlank()) throw new ResponseStatusException(BAD_REQUEST, "A Meta nao retornou o identificador do perfil Instagram");
        JsonNode profile = restClient.get().uri("https://graph.instagram.com/v25.0/{userId}?fields=id,username&access_token={token}", instagramUserId, token)
                .retrieve().body(JsonNode.class);
        String username = profile == null ? "" : profile.path("username").asText();
        if (username.isBlank()) throw new ResponseStatusException(BAD_REQUEST, "A Meta nao retornou o perfil Instagram");
        var account = benchmarkService.connectOwnAccount(currentAccount.requireId(session), SocialNetwork.INSTAGRAM, username, cipher.encrypt(token));
        benchmarkService.updateInstagramUserId(account.id(), instagramUserId);
        account = new com.radarsocial.models.OwnSocialAccount(account.id(), account.accountId(), account.network(),
                account.profileHandle(), account.accessToken(), instagramUserId, account.active(), account.connectedAt());
        syncService.sync(account);
    }

    private void requireConfiguration() {
        if (!configured()) throw new ResponseStatusException(SERVICE_UNAVAILABLE,
                "Instagram nao configurado: defina INSTAGRAM_APP_ID, INSTAGRAM_APP_SECRET, INSTAGRAM_REDIRECT_URI e INSTAGRAM_TOKEN_ENCRYPTION_KEY");
    }
}
