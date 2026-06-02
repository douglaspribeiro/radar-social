package com.radarsocial.controllers;

import com.radarsocial.services.InfluencerPartnerService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class InfluencerPartnerController {

    private final InfluencerPartnerService service;

    public InfluencerPartnerController(InfluencerPartnerService service) {
        this.service = service;
    }

    @GetMapping("/influencers/partners")
    public String index(
            @RequestParam(required = false) String competitorHandle,
            @RequestParam(defaultValue = "30") Integer periodDays,
            Model model
    ) {
        var report = service.report(competitorHandle, periodDays);
        model.addAttribute("report", report);
        model.addAttribute("recentMentions", service.recentMentions());
        model.addAttribute("competitorHandle", report.competitorHandle());
        model.addAttribute("periodDays", report.periodDays());
        return "influencers/partners";
    }

    @GetMapping("/api/influencers/partners")
    @ResponseBody
    public Object api(
            @RequestParam(required = false) String competitorHandle,
            @RequestParam(defaultValue = "30") Integer periodDays
    ) {
        return service.report(competitorHandle, periodDays);
    }
}
