package com.radarsocial.services;

import com.radarsocial.models.AlertChannel;
import com.radarsocial.models.IntentTag;
import com.radarsocial.models.MonitoredProfile;
import com.radarsocial.models.MonitoredProfileRequest;
import com.radarsocial.models.NewPublicationRequest;
import com.radarsocial.models.PublicationAlert;
import com.radarsocial.models.PublicationIngestionResult;
import com.radarsocial.models.WebhookEventType;
import com.radarsocial.models.SocialPublication;
import com.radarsocial.repositories.MonitoredProfileRepository;
import com.radarsocial.repositories.PublicationAlertRepository;
import com.radarsocial.repositories.SocialPublicationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

@Service
public class PublicationMonitoringService {

    private final MonitoredProfileRepository profileRepository;
    private final SocialPublicationRepository publicationRepository;
    private final PublicationAlertRepository alertRepository;
    private final PublicationSummaryService summaryService;
    private final QuotaService quotaService;
    private final SlackIntegrationService slackIntegrationService;
    private final LaunchDetectionService launchDetectionService;
    private final BusinessDirectionService businessDirectionService;
    private final WhatsAppIntegrationService whatsAppIntegrationService;
    private final ThreatScoreService threatScoreService;
    private final PricingChangeDetectionService pricingChangeDetectionService;
    private final ProfileHistoryService profileHistoryService;
    private final WebhookIntegrationService webhookIntegrationService;
    private final CrmIntegrationService crmIntegrationService;
    private final HashtagTrendService hashtagTrendService;
    private final InfluencerPartnerService influencerPartnerService;

    public PublicationMonitoringService(
            MonitoredProfileRepository profileRepository,
            SocialPublicationRepository publicationRepository,
            PublicationAlertRepository alertRepository,
            PublicationSummaryService summaryService,
            QuotaService quotaService,
            SlackIntegrationService slackIntegrationService,
            LaunchDetectionService launchDetectionService,
            BusinessDirectionService businessDirectionService,
            WhatsAppIntegrationService whatsAppIntegrationService,
            ThreatScoreService threatScoreService,
            PricingChangeDetectionService pricingChangeDetectionService,
            ProfileHistoryService profileHistoryService,
            WebhookIntegrationService webhookIntegrationService,
            CrmIntegrationService crmIntegrationService,
            HashtagTrendService hashtagTrendService,
            InfluencerPartnerService influencerPartnerService
    ) {
        this.profileRepository = profileRepository;
        this.publicationRepository = publicationRepository;
        this.alertRepository = alertRepository;
        this.summaryService = summaryService;
        this.quotaService = quotaService;
        this.slackIntegrationService = slackIntegrationService;
        this.launchDetectionService = launchDetectionService;
        this.businessDirectionService = businessDirectionService;
        this.whatsAppIntegrationService = whatsAppIntegrationService;
        this.threatScoreService = threatScoreService;
        this.pricingChangeDetectionService = pricingChangeDetectionService;
        this.profileHistoryService = profileHistoryService;
        this.webhookIntegrationService = webhookIntegrationService;
        this.crmIntegrationService = crmIntegrationService;
        this.hashtagTrendService = hashtagTrendService;
        this.influencerPartnerService = influencerPartnerService;
    }

    @Transactional
    public MonitoredProfile connectProfile(MonitoredProfileRequest request) {
        return profileRepository.findByHandleAndNetwork(request.handle(), request.network())
                .orElseGet(() -> {
                    quotaService.ensureProfileQuotaAvailable();
                    return profileRepository.save(request.displayName(), request.handle(), request.network());
                });
    }

    @Transactional
    public PublicationIngestionResult ingest(NewPublicationRequest request) {
        MonitoredProfile profile = profileRepository.findByHandleAndNetwork(request.profileHandle(), request.network())
                .orElseGet(() -> profileRepository.save(request.profileHandle(), request.profileHandle(), request.network()));

        return publicationRepository.findByProfileAndExternalId(profile.id(), request.externalId())
                .map(existing -> new PublicationIngestionResult(false, existing, null))
                .orElseGet(() -> createPublicationAndAlert(profile, request));
    }

    public List<MonitoredProfile> activeProfiles() {
        return profileRepository.findAllActive();
    }

    public List<SocialPublication> recentPublications() {
        return publicationRepository.findRecent(20);
    }

    public List<PublicationAlert> recentAlerts() {
        return alertRepository.findRecent(20);
    }

    private PublicationIngestionResult createPublicationAndAlert(MonitoredProfile profile, NewPublicationRequest request) {
        String summary = summaryService.summarize(request.text());
        IntentTag intentTag = summaryService.classifyIntent(request.text());
        OffsetDateTime publishedAt = request.publishedAt() == null ? OffsetDateTime.now() : request.publishedAt();

        SocialPublication publication = publicationRepository.save(new SocialPublication(
                0,
                profile.id(),
                request.externalId(),
                request.type(),
                request.text(),
                request.imageUrl(),
                request.metadataJson(),
                summary,
                intentTag,
                publishedAt,
                null
        ));

        PublicationAlert alert = alertRepository.save(
                publication.id(),
                AlertChannel.IN_APP,
                "Novo " + request.type().name().toLowerCase() + " de @" + profile.handle(),
                summary
        );
        WebhookEventType webhookEvent = request.type().name().equals("STORY") ? WebhookEventType.STORY : WebhookEventType.POST;
        webhookIntegrationService.dispatch(webhookEvent, java.util.Map.of(
                "publicationId", publication.id(),
                "profile", profile.handle(),
                "summary", summary
        ));
        webhookIntegrationService.dispatch(WebhookEventType.ALERT, java.util.Map.of(
                "alertId", alert.id(),
                "title", alert.title(),
                "message", alert.message()
        ));
        hashtagTrendService.indexPublication(publication, profile);
        influencerPartnerService.detect(publication, profile);
        crmIntegrationService.pushPublication(profile, publication);
        slackIntegrationService.sendPublicationAlert(publication);
        whatsAppIntegrationService.sendPublicationAlert(publication);
        launchDetectionService.evaluate(publication);
        businessDirectionService.evaluate(publication);
        threatScoreService.recalculateProfile(profile.id());
        pricingChangeDetectionService.evaluate(publication, profile);
        profileHistoryService.snapshotProfile(profile);
        return new PublicationIngestionResult(true, publication, alert);
    }
}
