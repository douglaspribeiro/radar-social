package com.radarsocial.controllers;

import com.radarsocial.models.CrmEventPushRequest;
import com.radarsocial.models.CrmIntegrationRequest;
import com.radarsocial.models.CrmObjectMappingRequest;
import com.radarsocial.models.CrmObjectType;
import com.radarsocial.models.CrmProvider;
import com.radarsocial.services.CrmIntegrationService;
import com.radarsocial.services.PublicationMonitoringService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class CrmIntegrationController {

    private final CrmIntegrationService crmIntegrationService;
    private final PublicationMonitoringService monitoringService;

    public CrmIntegrationController(CrmIntegrationService crmIntegrationService, PublicationMonitoringService monitoringService) {
        this.crmIntegrationService = crmIntegrationService;
        this.monitoringService = monitoringService;
    }

    @GetMapping("/integrations/crm")
    public String crm(Model model) {
        model.addAttribute("integrations", crmIntegrationService.integrations());
        model.addAttribute("mappings", crmIntegrationService.mappings());
        model.addAttribute("activities", crmIntegrationService.recentActivities());
        model.addAttribute("profiles", monitoringService.activeProfiles());
        model.addAttribute("providers", CrmProvider.values());
        model.addAttribute("objectTypes", CrmObjectType.values());
        return "integrations/crm";
    }

    @PostMapping("/api/integrations/crm")
    @ResponseBody
    public Object connect(@Valid @RequestBody CrmIntegrationRequest request) {
        return crmIntegrationService.connect(request);
    }

    @PostMapping("/api/integrations/crm/mappings")
    @ResponseBody
    public Object mapObject(@Valid @RequestBody CrmObjectMappingRequest request) {
        return crmIntegrationService.mapObject(request);
    }

    @PostMapping("/api/integrations/crm/push")
    @ResponseBody
    public Object push(@Valid @RequestBody CrmEventPushRequest request) {
        return crmIntegrationService.push(request);
    }
}
