package com.radarsocial.services;

import com.radarsocial.models.OnboardingProgress;
import com.radarsocial.models.OnboardingRequest;
import com.radarsocial.models.OnboardingStep;
import com.radarsocial.models.SuggestedCompetitor;
import com.radarsocial.repositories.OnboardingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static com.radarsocial.services.QuotaService.DEFAULT_ACCOUNT_ID;

@Service
public class OnboardingService {

    private final OnboardingRepository onboardingRepository;

    public OnboardingService(OnboardingRepository onboardingRepository) {
        this.onboardingRepository = onboardingRepository;
    }

    public OnboardingProgress progress() {
        return onboardingRepository.findOrCreate(DEFAULT_ACCOUNT_ID);
    }

    public List<SuggestedCompetitor> suggestions() {
        OnboardingProgress progress = progress();
        String niche = progress.niche() == null || progress.niche().isBlank() ? "beleza" : progress.niche();
        return onboardingRepository.suggestions(niche);
    }

    @Transactional
    public OnboardingProgress save(OnboardingRequest request) {
        OnboardingProgress current = progress();
        OnboardingStep nextStep = nextStep(request.step());
        boolean completed = request.step() == OnboardingStep.COMPLETE;

        OnboardingProgress saved = onboardingRepository.save(new OnboardingProgress(
                DEFAULT_ACCOUNT_ID,
                completed ? OnboardingStep.COMPLETE : nextStep,
                choose(request.niche(), current.niche()),
                choose(request.primaryProduct(), current.primaryProduct()),
                choose(request.selectedHandles(), current.selectedHandles()),
                completed,
                null
        ));

        if (completed) {
            onboardingRepository.queueFirstInsight(DEFAULT_ACCOUNT_ID);
        }
        return saved;
    }

    private OnboardingStep nextStep(OnboardingStep step) {
        return switch (step) {
            case NICHE -> OnboardingStep.PRODUCT;
            case PRODUCT -> OnboardingStep.SUGGESTIONS;
            case SUGGESTIONS -> OnboardingStep.MONITORING;
            case MONITORING, COMPLETE -> OnboardingStep.COMPLETE;
        };
    }

    private String choose(String next, String current) {
        return next == null || next.isBlank() ? current : next;
    }
}

