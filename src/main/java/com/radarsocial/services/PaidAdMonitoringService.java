package com.radarsocial.services;

import com.radarsocial.models.MonitoredProfile;
import com.radarsocial.models.PaidAd;
import com.radarsocial.models.PaidAdAlert;
import com.radarsocial.models.PaidAdFormat;
import com.radarsocial.models.PaidAdGalleryFilter;
import com.radarsocial.models.PaidAdRequest;
import com.radarsocial.models.PaidAdSource;
import com.radarsocial.models.WebhookEventType;
import com.radarsocial.repositories.MonitoredProfileRepository;
import com.radarsocial.repositories.PaidAdRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class PaidAdMonitoringService {

    private final PaidAdRepository adRepository;
    private final MonitoredProfileRepository profileRepository;
    private final WebhookIntegrationService webhookIntegrationService;

    public PaidAdMonitoringService(
            PaidAdRepository adRepository,
            MonitoredProfileRepository profileRepository,
            WebhookIntegrationService webhookIntegrationService
    ) {
        this.adRepository = adRepository;
        this.profileRepository = profileRepository;
        this.webhookIntegrationService = webhookIntegrationService;
    }

    @Transactional
    public PaidAd ingest(PaidAdRequest request) {
        MonitoredProfile profile = profileRepository.findByHandleAndNetwork(request.profileHandle(), request.network())
                .orElseGet(() -> profileRepository.save(request.profileHandle(), request.profileHandle(), request.network()));
        return adRepository.findBySourceAndExternalId(request.source(), request.externalId())
                .map(existing -> adRepository.touch(existing.id()))
                .orElseGet(() -> createAd(profile, request));
    }

    public PaidAd syncMetaPage(String pageHandle) {
        return ingest(new PaidAdRequest(
                pageHandle,
                com.radarsocial.models.SocialNetwork.FACEBOOK,
                PaidAdSource.META,
                "meta-" + normalize(pageHandle),
                "https://example.com/meta-creative.jpg",
                "Oferta ativa de " + pageHandle,
                "Campanha capturada via Meta Ads Library API para monitoramento competitivo.",
                "Saiba mais",
                "https://example.com",
                PaidAdFormat.IMAGE,
                "Publico visivel na biblioteca Meta",
                OffsetDateTime.now()
        ));
    }

    public PaidAd syncGoogleAdvertiser(String advertiserHandle) {
        return ingest(new PaidAdRequest(
                advertiserHandle,
                com.radarsocial.models.SocialNetwork.GOOGLE,
                PaidAdSource.GOOGLE,
                "google-" + normalize(advertiserHandle),
                null,
                advertiserHandle + " no Google Search",
                "Anuncio de busca capturado pelo Transparency Center.",
                "Comprar agora",
                "https://example.com/search",
                PaidAdFormat.SEARCH,
                "Consulta e pais visiveis no Transparency Center",
                OffsetDateTime.now()
        ));
    }

    public List<PaidAd> gallery(PaidAdGalleryFilter filter) {
        return adRepository.gallery(filter, 50);
    }

    public List<PaidAdAlert> alerts() {
        return adRepository.recentAlerts(20);
    }

    private PaidAd createAd(MonitoredProfile profile, PaidAdRequest request) {
        OffsetDateTime firstSeen = request.firstSeenAt() == null ? OffsetDateTime.now() : request.firstSeenAt();
        PaidAd ad = adRepository.save(new PaidAd(
                0,
                profile.id(),
                request.source(),
                request.externalId(),
                request.creativeUrl(),
                request.headline(),
                request.body(),
                blankDefault(request.callToAction(), "Saiba mais"),
                request.landingUrl(),
                request.format(),
                positioning(request),
                offer(request),
                blankDefault(request.visibleTargeting(), "Segmentacao nao informada pela plataforma"),
                firstSeen,
                firstSeen,
                true,
                null
        ));
        PaidAdAlert alert = adRepository.saveAlert(
                ad.id(),
                "Novo anuncio pago detectado",
                request.source() + " capturou '" + ad.headline() + "' para @" + profile.handle()
        );
        webhookIntegrationService.dispatch(WebhookEventType.ALERT, Map.of(
                "alertId", alert.id(),
                "adId", ad.id(),
                "title", alert.title(),
                "message", alert.message()
        ));
        return ad;
    }

    private String positioning(PaidAdRequest request) {
        String text = normalize(request.headline() + " " + request.body());
        if (text.contains("premium") || text.contains("enterprise")) {
            return "Posicionamento premium";
        }
        if (text.contains("desconto") || text.contains("oferta") || text.contains("promo")) {
            return "Campanha promocional";
        }
        return "Mensagem de awareness";
    }

    private String offer(PaidAdRequest request) {
        String text = normalize(request.headline() + " " + request.body());
        if (text.contains("gratis") || text.contains("free")) {
            return "Teste gratis";
        }
        if (text.contains("%") || text.contains("desconto")) {
            return "Desconto";
        }
        if (text.contains("demo")) {
            return "Demo";
        }
        return "Oferta institucional";
    }

    private String blankDefault(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value.trim();
    }

    private String normalize(String value) {
        return Normalizer.normalize(value == null ? "" : value, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("(^-|-$)", "");
    }
}
