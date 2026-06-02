package com.radarsocial.services;

import com.radarsocial.models.AlertChannel;
import com.radarsocial.models.MonitoredProfile;
import com.radarsocial.models.PricingChangeEvent;
import com.radarsocial.models.PricingSeverity;
import com.radarsocial.models.PricingSignalType;
import com.radarsocial.models.SocialPublication;
import com.radarsocial.repositories.PricingChangeEventRepository;
import com.radarsocial.repositories.PublicationAlertRepository;
import org.springframework.stereotype.Service;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
public class PricingChangeDetectionService {

    private final PricingChangeEventRepository eventRepository;
    private final PublicationAlertRepository alertRepository;
    private final WhatsAppIntegrationService whatsAppIntegrationService;

    public PricingChangeDetectionService(
            PricingChangeEventRepository eventRepository,
            PublicationAlertRepository alertRepository,
            WhatsAppIntegrationService whatsAppIntegrationService
    ) {
        this.eventRepository = eventRepository;
        this.alertRepository = alertRepository;
        this.whatsAppIntegrationService = whatsAppIntegrationService;
    }

    public Optional<PricingChangeEvent> evaluate(SocialPublication publication, MonitoredProfile profile) {
        String source = publication.text() + " " + (publication.metadataJson() == null ? "" : publication.metadataJson());
        return detect(source).map(signal -> {
            PricingChangeEvent event = eventRepository.save(
                    publication.id(),
                    profile.id(),
                    signal.signalType(),
                    signal.severity(),
                    signal.matchedTerm(),
                    context(publication.text())
            );
            alertRepository.save(
                    publication.id(),
                    AlertChannel.IN_APP,
                    "Alerta de pricing: @" + profile.handle(),
                    alertMessage(event, publication)
            );
            alertRepository.save(
                    publication.id(),
                    AlertChannel.WHATSAPP,
                    "Pricing critico: @" + profile.handle(),
                    alertMessage(event, publication)
            );
            whatsAppIntegrationService.sendPricingAlert(publication, event);
            return event;
        });
    }

    Optional<PricingSignal> detect(String text) {
        String normalized = normalize(text);
        for (String term : List.of("novo plano", "new plan", "nova assinatura", "pricing plan")) {
            if (normalized.contains(term)) {
                return Optional.of(new PricingSignal(PricingSignalType.NEW_PLAN, PricingSeverity.CRITICAL, term));
            }
        }
        for (String term : List.of("de r$", "por r$", "preco novo", "mudanca de preco", "price change", "new price")) {
            if (normalized.contains(term)) {
                return Optional.of(new PricingSignal(PricingSignalType.PRICE_CHANGE, PricingSeverity.CRITICAL, term));
            }
        }
        for (String term : List.of("% off", "% de desconto", "desconto", "discount", "coupon", "cupom")) {
            if (normalized.contains(term)) {
                PricingSeverity severity = normalized.contains("%") ? PricingSeverity.HIGH : PricingSeverity.MEDIUM;
                return Optional.of(new PricingSignal(PricingSignalType.DISCOUNT, severity, term));
            }
        }
        for (String term : List.of("promocao", "oferta", "liquidacao", "sale", "deal", "special offer")) {
            if (normalized.contains(term)) {
                return Optional.of(new PricingSignal(PricingSignalType.PROMOTION, PricingSeverity.HIGH, term));
            }
        }
        return Optional.empty();
    }

    private String alertMessage(PricingChangeEvent event, SocialPublication publication) {
        return "Evento " + event.signalType()
                + " (" + event.severity() + ") detectado por '" + event.matchedTerm()
                + "'. Contexto: " + event.context()
                + " Link: http://localhost:8080/monitoring#publication-" + publication.id();
    }

    private String context(String text) {
        String cleanText = text.trim().replaceAll("\\s+", " ");
        if (cleanText.length() <= 220) {
            return cleanText;
        }
        return cleanText.substring(0, 217).trim() + "...";
    }

    private String normalize(String text) {
        return Normalizer.normalize(text, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT);
    }

    record PricingSignal(PricingSignalType signalType, PricingSeverity severity, String matchedTerm) {
    }
}
