package com.radarsocial.controllers;

import com.radarsocial.models.LaunchFeedbackRequest;
import com.radarsocial.services.LaunchDetectionService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class LaunchDetectionController {

    private final LaunchDetectionService launchDetectionService;

    public LaunchDetectionController(LaunchDetectionService launchDetectionService) {
        this.launchDetectionService = launchDetectionService;
    }

    @GetMapping("/launches")
    public String launches(Model model) {
        model.addAttribute("launches", launchDetectionService.recent());
        return "launches/index";
    }

    @PostMapping("/api/launches/feedback")
    @ResponseBody
    public Object feedback(@Valid @RequestBody LaunchFeedbackRequest request) {
        launchDetectionService.feedback(request);
        return java.util.Map.of("status", "ok");
    }
}

