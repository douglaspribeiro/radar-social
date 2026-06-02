package com.radarsocial.controllers;

import com.radarsocial.models.AgencyBrandingRequest;
import com.radarsocial.models.SocialNetwork;
import com.radarsocial.models.WhiteLabelClientAccountRequest;
import com.radarsocial.models.WhiteLabelClientMemberRequest;
import com.radarsocial.models.WhiteLabelClientProfileRequest;
import com.radarsocial.models.WhiteLabelPermissionLevel;
import com.radarsocial.services.WhiteLabelAgencyService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class WhiteLabelAgencyController {

    private final WhiteLabelAgencyService service;

    public WhiteLabelAgencyController(WhiteLabelAgencyService service) {
        this.service = service;
    }

    @GetMapping("/agency/white-label")
    public String dashboard(Model model) {
        WhiteLabelAgencyService.AgencyDashboard dashboard = service.dashboard();
        model.addAttribute("agency", dashboard.agency());
        model.addAttribute("clients", dashboard.clients());
        model.addAttribute("members", dashboard.members());
        model.addAttribute("usage", dashboard.usage());
        model.addAttribute("totalMonthlyFeeCents", dashboard.totalMonthlyFeeCents());
        model.addAttribute("permissions", WhiteLabelPermissionLevel.values());
        model.addAttribute("networks", SocialNetwork.values());
        return "agency/white-label";
    }

    @PostMapping("/api/agency/white-label/branding")
    @ResponseBody
    public Object branding(@Valid @RequestBody AgencyBrandingRequest request) {
        return service.saveBranding(request);
    }

    @PostMapping("/api/agency/white-label/clients")
    @ResponseBody
    public Object client(@Valid @RequestBody WhiteLabelClientAccountRequest request) {
        return service.createClient(request);
    }

    @PostMapping("/api/agency/white-label/members")
    @ResponseBody
    public Object member(@Valid @RequestBody WhiteLabelClientMemberRequest request) {
        return service.addMember(request);
    }

    @PostMapping("/api/agency/white-label/profiles")
    @ResponseBody
    public Object profile(@Valid @RequestBody WhiteLabelClientProfileRequest request) {
        return service.connectClientProfile(request);
    }
}
