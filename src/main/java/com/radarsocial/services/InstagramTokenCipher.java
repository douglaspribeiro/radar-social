package com.radarsocial.services;

import com.radarsocial.config.InstagramProperties;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.security.SecureRandom;
import java.util.Base64;

import static org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE;

@Service
public class InstagramTokenCipher {
    private static final SecureRandom RANDOM = new SecureRandom();
    private final InstagramProperties properties;

    public InstagramTokenCipher(InstagramProperties properties) {
        this.properties = properties;
    }

    public String encrypt(String token) {
        try {
            byte[] iv = new byte[12];
            RANDOM.nextBytes(iv);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, key(), new GCMParameterSpec(128, iv));
            byte[] encrypted = cipher.doFinal(token.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            return "enc:v1:" + Base64.getUrlEncoder().withoutPadding().encodeToString(iv) + ":"
                    + Base64.getUrlEncoder().withoutPadding().encodeToString(encrypted);
        } catch (Exception exception) {
            throw unavailable(exception);
        }
    }

    public String decrypt(String value) {
        try {
            String[] parts = value.split(":", 4);
            if (parts.length != 4 || !"enc".equals(parts[0]) || !"v1".equals(parts[1])) {
                throw unavailable(null);
            }
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, key(), new GCMParameterSpec(128,
                    Base64.getUrlDecoder().decode(parts[2])));
            return new String(cipher.doFinal(Base64.getUrlDecoder().decode(parts[3])), java.nio.charset.StandardCharsets.UTF_8);
        } catch (ResponseStatusException exception) {
            throw exception;
        } catch (Exception exception) {
            throw unavailable(exception);
        }
    }

    private SecretKeySpec key() {
        try {
            byte[] decoded = Base64.getDecoder().decode(properties.tokenEncryptionKey());
            if (decoded.length != 32) throw new IllegalArgumentException("expected 32 bytes");
            return new SecretKeySpec(decoded, "AES");
        } catch (Exception exception) {
            throw unavailable(exception);
        }
    }

    private ResponseStatusException unavailable(Exception cause) {
        return new ResponseStatusException(SERVICE_UNAVAILABLE,
                "Instagram nao configurado: defina INSTAGRAM_TOKEN_ENCRYPTION_KEY com uma chave Base64 de 32 bytes", cause);
    }
}
