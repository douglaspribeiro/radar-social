package com.radarsocial.controllers;

import com.radarsocial.models.AlertFrequency;
import com.radarsocial.models.SlackInstallRequest;
import com.radarsocial.models.WhatsAppConfigRequest;
import com.radarsocial.models.WhatsAppVerificationRequest;
import com.radarsocial.services.SlackIntegrationService;
import com.radarsocial.services.WhatsAppIntegrationService;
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
    private final WhatsAppIntegrationService whatsAppIntegrationService;

    public SlackIntegrationController(
            SlackIntegrationService slackIntegrationService,
            WhatsAppIntegrationService whatsAppIntegrationService
    ) {
        this.slackIntegrationService = slackIntegrationService;
        this.whatsAppIntegrationService = whatsAppIntegrationService;
    }

    @GetMapping("/integrations/slack")
    public String slack(Model model) {
        model.addAttribute("installation", slackIntegrationService.installation());
        model.addAttribute("whatsapp", whatsAppIntegrationService.configuration());
        model.addAttribute("frequencies", AlertFrequency.values());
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

    @PostMapping("/api/integrations/whatsapp")
    @ResponseBody
    public Object whatsapp(@Valid @RequestBody WhatsAppConfigRequest request) {
        return whatsAppIntegrationService.configure(request);
    }

    @PostMapping("/api/integrations/whatsapp/verify")
    @ResponseBody
    public Object verifyWhatsapp(@Valid @RequestBody WhatsAppVerificationRequest request) {
        return whatsAppIntegrationService.verifyOptIn(request.code());
    }
}
