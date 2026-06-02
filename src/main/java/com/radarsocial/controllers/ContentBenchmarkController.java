package com.radarsocial.controllers;

import com.radarsocial.models.OwnPublicationRequest;
import com.radarsocial.models.OwnSocialAccountRequest;
import com.radarsocial.models.PublicationType;
import com.radarsocial.models.SocialNetwork;
import com.radarsocial.services.ContentBenchmarkService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class ContentBenchmarkController {

    private final ContentBenchmarkService service;

    public ContentBenchmarkController(ContentBenchmarkService service) {
        this.service = service;
    }

    @GetMapping("/benchmarks/formats")
    public String index(@RequestParam(defaultValue = "30") Integer periodDays, Model model) {
        model.addAttribute("report", service.report(periodDays));
        model.addAttribute("periodDays", periodDays);
        model.addAttribute("networks", SocialNetwork.values());
        model.addAttribute("types", PublicationType.values());
        return "benchmarks/formats";
    }

    @GetMapping("/api/benchmarks/formats")
    @ResponseBody
    public Object api(@RequestParam(defaultValue = "30") Integer periodDays) {
        return service.report(periodDays);
    }

    @PostMapping("/api/benchmarks/formats/own-account")
    @ResponseBody
    public Object connectOwnAccount(@Valid @RequestBody OwnSocialAccountRequest request) {
        return service.connectOwnAccount(request);
    }

    @PostMapping("/api/benchmarks/formats/own-publications")
    @ResponseBody
    public Object ownPublication(@Valid @RequestBody OwnPublicationRequest request) {
        service.ingestOwnPublication(request);
        return service.report(30);
    }
}
