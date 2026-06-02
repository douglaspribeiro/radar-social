package com.radarsocial.services;

import com.radarsocial.models.OnboardingRequest;
import com.radarsocial.models.OnboardingStep;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.BEFORE_EACH_TEST_METHOD)
@SpringBootTest
class OnboardingServiceTest {

    @Autowired
    private OnboardingService onboardingService;

    @Test
    void savesFiveStepProgressAndReturnsSuggestions() {
        assertThat(onboardingService.progress().step()).isEqualTo(OnboardingStep.NICHE);

        onboardingService.save(new OnboardingRequest(OnboardingStep.NICHE, "beleza", null, null));
        onboardingService.save(new OnboardingRequest(OnboardingStep.PRODUCT, null, "serum facial", null));
        onboardingService.save(new OnboardingRequest(OnboardingStep.SUGGESTIONS, null, null, "beautymarketlab"));
        onboardingService.save(new OnboardingRequest(OnboardingStep.MONITORING, null, null, null));
        var complete = onboardingService.save(new OnboardingRequest(OnboardingStep.COMPLETE, null, null, null));

        assertThat(complete.completed()).isTrue();
        assertThat(complete.step()).isEqualTo(OnboardingStep.COMPLETE);
        assertThat(onboardingService.suggestions()).extracting("handle").contains("beautymarketlab");
    }
}

