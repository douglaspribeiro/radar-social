package com.radarsocial.services;

import com.radarsocial.models.PublicPanelSnapshot;
import com.radarsocial.models.PublicShareLink;
import com.radarsocial.models.PublicShareRequest;
import com.radarsocial.repositories.PublicShareRepository;
import com.radarsocial.repositories.PublicationAlertRepository;
import com.radarsocial.repositories.SocialPublicationRepository;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.OffsetDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;

import static com.radarsocial.services.QuotaService.DEFAULT_ACCOUNT_ID;

@Service
public class PublicShareService {

    private final PublicShareRepository shareRepository;
    private final SocialPublicationRepository publicationRepository;
    private final PublicationAlertRepository alertRepository;
    private final SecureRandom secureRandom = new SecureRandom();

    public PublicShareService(
            PublicShareRepository shareRepository,
            SocialPublicationRepository publicationRepository,
            PublicationAlertRepository alertRepository
    ) {
        this.shareRepository = shareRepository;
        this.publicationRepository = publicationRepository;
        this.alertRepository = alertRepository;
    }

    public PublicShareLink create(PublicShareRequest request) {
        String passwordHash = request.password() == null || request.password().isBlank()
                ? null
                : hash(request.password());
        OffsetDateTime expiresAt = request.expiresAt() == null
                ? OffsetDateTime.now().plusDays(30)
                : request.expiresAt();
        return shareRepository.create(
                DEFAULT_ACCOUNT_ID,
                request.panel(),
                request.title(),
                token(),
                passwordHash,
                expiresAt
        );
    }

    public List<PublicShareLink> recent() {
        return shareRepository.recent(DEFAULT_ACCOUNT_ID);
    }

    public PublicPanelSnapshot open(String token, String password, String visitorKey) {
        PublicShareLink link = shareRepository.findByToken(token)
                .orElseThrow(() -> new PublicShareAccessException("Link publico nao encontrado"));
        if (!link.active() || link.expired(OffsetDateTime.now())) {
            throw new PublicShareAccessException("Link publico expirado");
        }
        if (link.passwordProtected() && !link.passwordHash().equals(hash(password == null ? "" : password))) {
            throw new PublicSharePasswordRequiredException("Senha obrigatoria para acessar este painel");
        }

        shareRepository.recordEvent(link.id(), "VIEW", visitorKey);
        return new PublicPanelSnapshot(link, publicationRepository.findRecent(8), alertRepository.findRecent(6));
    }

    public void recordConversion(String token, String visitorKey) {
        PublicShareLink link = shareRepository.findByToken(token)
                .orElseThrow(() -> new PublicShareAccessException("Link publico nao encontrado"));
        shareRepository.recordEvent(link.id(), "CONVERSION", visitorKey);
    }

    private String token() {
        byte[] bytes = new byte[24];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String hash(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashed = digest.digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hashed);
        } catch (Exception exception) {
            throw new IllegalStateException("Unable to hash public share password", exception);
        }
    }

    public static class PublicShareAccessException extends RuntimeException {
        public PublicShareAccessException(String message) {
            super(message);
        }
    }

    public static class PublicSharePasswordRequiredException extends RuntimeException {
        public PublicSharePasswordRequiredException(String message) {
            super(message);
        }
    }
}
