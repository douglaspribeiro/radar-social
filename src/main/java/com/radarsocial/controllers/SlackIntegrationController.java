package com.radarsocial.controllers;

import com.radarsocial.models.SlackInstallRequest;
import com.radarsocial.services.SlackIntegrationService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class SlackIntegrationController {

    private final SlackIntegrationService slackIntegrationService;

    public SlackIntegrationController(SlackIntegrationService slackIntegrationService) {
        this.slackIntegrationService = slackIntegrationService;
    }

    @GetMapping("/integrations/slack")
    public String slack(Model model) {
        model.addAttribute("installation", slackIntegrationService.installation());
        model.addAttribute("oauthUrl", slackIntegrationService.oauthUrl());
        return "integrations/slack";
    }

    @GetMapping("/slack/oauth/callback")
    public String callback() {
        return "redirect:/integrations/slack";
    }

    @PostMapping("/api/integrations/slack")
    @ResponseBody
    public Object install(@Valid @RequestBody SlackInstallRequest request) {
        return slackIntegrationService.install(request);
    }
}

