package com.radarsocial.services;

import com.radarsocial.models.IntentTag;
import com.radarsocial.models.LaunchDetection;
import com.radarsocial.models.LaunchFeedbackRequest;
import com.radarsocial.models.SocialPublication;
import com.radarsocial.repositories.LaunchDetectionRepository;
import org.springframework.stereotype.Service;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;

@Service
public class LaunchDetectionService {

    private final LaunchDetectionRepository repository;
    private final EmailProvider emailProvider;
    private final SlackIntegrationService slackIntegrationService;

    public LaunchDetectionService(
            LaunchDetectionRepository repository,
            EmailProvider emailProvider,
            SlackIntegrationService slackIntegrationService
    ) {
        this.repository = repository;
        this.emailProvider = emailProvider;
        this.slackIntegrationService = slackIntegrationService;
    }

    public void evaluate(SocialPublication publication) {
        String signal = matchedSignal(publication);
        if (signal == null || repository.findByPublication(publication.id()).isPresent()) {
            return;
        }
        LaunchDetection detection = repository.save(publication.id(), publication.profileId(), signal, urgency(publication, signal));
        emailProvider.send(new EmailMessage(
                "owner@radarsocial.local",
                "Alerta urgente: possivel lancamento detectado",
                "<p>" + publication.summary() + "</p><p>Sinal: " + detection.matchedSignal() + "</p>"
        ));
        slackIntegrationService.sendPublicationAlert(publication);
    }

    public List<LaunchDetection> recent() {
        return repository.recent();
    }

    public void feedback(LaunchFeedbackRequest request) {
        repository.feedback(request.detectionId(), request.feedback());
    }

    String matchedSignal(SocialPublication publication) {
        String normalized = normalize(publication.text() + " " + publication.metadataJson());
        if (publication.intentTag() == IntentTag.LAUNCH) {
            return "intent_tag_launch";
        }
        for (String signal : List.of("chegou", "disponivel", "novidade", "pre venda", "checkout", "estreia")) {
            if (normalized.contains(signal)) {
                return signal;
            }
        }
        return null;
    }

    private int urgency(SocialPublication publication, String signal) {
        int score = 70;
        if ("intent_tag_launch".equals(signal)) {
            score += 15;
        }
        if (publication.metadataJson() != null && publication.metadataJson().contains("checkout")) {
            score += 10;
        }
        return Math.min(100, score);
    }

    private String normalize(String text) {
        return Normalizer.normalize(text == null ? "" : text, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT);
    }
}

