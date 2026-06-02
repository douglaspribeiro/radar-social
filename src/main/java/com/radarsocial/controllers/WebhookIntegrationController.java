package com.radarsocial.controllers;

import com.radarsocial.models.WebhookEventType;
import com.radarsocial.models.WebhookSubscriptionRequest;
import com.radarsocial.models.WebhookTestRequest;
import com.radarsocial.services.WebhookIntegrationService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class WebhookIntegrationController {

    private final WebhookIntegrationService service;

    public WebhookIntegrationController(WebhookIntegrationService service) {
        this.service = service;
    }

    @GetMapping("/integrations/webhooks")
    public String webhooks(Model model) {
        model.addAttribute("subscriptions", service.subscriptions());
        model.addAttribute("deliveries", service.deliveries());
        model.addAttribute("events", WebhookEventType.values());
        return "integrations/webhooks";
    }

    @PostMapping("/api/webhooks")
    @ResponseBody
    public Object create(@Valid @RequestBody WebhookSubscriptionRequest request) {
        return service.create(request);
    }

    @PostMapping("/api/webhooks/test")
    @ResponseBody
    public Object test(@Valid @RequestBody WebhookTestRequest request) {
        WebhookEventType eventType = request.eventType() == null ? WebhookEventType.ALERT : request.eventType();
        return service.test(request.subscriptionId(), eventType);
    }

    @GetMapping("/api/zapier/events")
    @ResponseBody
    public Object zapierEvents() {
        return service.eventCatalog();
    }

    @GetMapping("/api/zapier/triggers/{eventType}/sample")
    @ResponseBody
    public Object zapierSample(@PathVariable WebhookEventType eventType) {
        return service.zapierSample(eventType);
    }
}
