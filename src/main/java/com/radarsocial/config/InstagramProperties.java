package com.radarsocial.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class InstagramProperties {

    @Value("${radarsocial.instagram.app-id:${INSTAGRAM_APP_ID:}}")
    private String appId;

    @Value("${radarsocial.instagram.app-secret:${INSTAGRAM_APP_SECRET:}}")
    private String appSecret;

    @Value("${radarsocial.instagram.redirect-uri:${INSTAGRAM_REDIRECT_URI:}}")
    private String redirectUri;

    @Value("${radarsocial.instagram.token-encryption-key:${INSTAGRAM_TOKEN_ENCRYPTION_KEY:}}")
    private String tokenEncryptionKey;

    public String appId() { return appId; }
    public String appSecret() { return appSecret; }
    public String redirectUri() { return redirectUri; }
    public String tokenEncryptionKey() { return tokenEncryptionKey; }

    public boolean configured() {
        return !appId.isBlank() && !appSecret.isBlank() && !redirectUri.isBlank() && !tokenEncryptionKey.isBlank();
    }
}
