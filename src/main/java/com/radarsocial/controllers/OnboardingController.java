package com.radarsocial.controllers;

import com.radarsocial.models.OnboardingRequest;
import com.radarsocial.services.OnboardingService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class OnboardingController {

    private final OnboardingService onboardingService;

    public OnboardingController(OnboardingService onboardingService) {
        this.onboardingService = onboardingService;
    }

    @GetMapping("/onboarding")
    public String onboarding(Model model) {
        model.addAttribute("progress", onboardingService.progress());
        model.addAttribute("suggestions", onboardingService.suggestions());
        return "onboarding/index";
    }

    @PostMapping("/api/onboarding")
    @ResponseBody
    public Object save(@Valid @RequestBody OnboardingRequest request) {
        return onboardingService.save(request);
    }
}

