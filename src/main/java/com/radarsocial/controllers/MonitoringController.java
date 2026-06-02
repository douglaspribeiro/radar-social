package com.radarsocial.controllers;

import com.radarsocial.models.MonitoredProfileRequest;
import com.radarsocial.models.MonitoredTermRequest;
import com.radarsocial.models.NewPublicationRequest;
import com.radarsocial.models.PublicationIngestionResult;
import com.radarsocial.models.TermSignalIngestionResult;
import com.radarsocial.models.TermSignalRequest;
import com.radarsocial.services.KeywordHashtagMonitoringService;
import com.radarsocial.services.PublicationMonitoringService;
import com.radarsocial.services.ProfileHistoryService;
import com.radarsocial.services.QuotaService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class MonitoringController {

    private final PublicationMonitoringService monitoringService;
    private final ProfileHistoryService profileHistoryService;
    private final QuotaService quotaService;
    private final KeywordHashtagMonitoringService keywordHashtagMonitoringService;

    public MonitoringController(
            PublicationMonitoringService monitoringService,
            ProfileHistoryService profileHistoryService,
            QuotaService quotaService,
            KeywordHashtagMonitoringService keywordHashtagMonitoringService
    ) {
        this.monitoringService = monitoringService;
        this.profileHistoryService = profileHistoryService;
        this.quotaService = quotaService;
        this.keywordHashtagMonitoringService = keywordHashtagMonitoringService;
    }

    @GetMapping("/monitoring")
    public String monitoring(Model model) {
        model.addAttribute("profiles", monitoringService.activeProfiles());
        model.addAttribute("publications", monitoringService.recentPublications());
        model.addAttribute("alerts", monitoringService.recentAlerts());
        model.addAttribute("timeline", profileHistoryService.timeline());
        model.addAttribute("profileQuota", quotaService.profileQuota());
        model.addAttribute("terms", keywordHashtagMonitoringService.activeTerms());
        model.addAttribute("termQuota", keywordHashtagMonitoringService.termQuota());
        model.addAttribute("termFeed", keywordHashtagMonitoringService.feed());
        model.addAttribute("termAlerts", keywordHashtagMonitoringService.recentAlerts());
        return "monitoring/index";
    }

    @PostMapping("/api/profiles")
    @ResponseBody
    public Object connectProfile(@Valid @RequestBody MonitoredProfileRequest request) {
        return monitoringService.connectProfile(request);
    }

    @PostMapping("/api/publications")
    @ResponseBody
    public PublicationIngestionResult ingestPublication(@Valid @RequestBody NewPublicationRequest request) {
        PublicationIngestionResult result = monitoringService.ingest(request);
        if (!result.created()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Publication already captured");
        }
        return result;
    }

    @PostMapping("/api/terms")
    @ResponseBody
    public Object createTerm(@Valid @RequestBody MonitoredTermRequest request) {
        return keywordHashtagMonitoringService.createTerm(request);
    }

    @PostMapping("/api/term-signals")
    @ResponseBody
    public TermSignalIngestionResult ingestTermSignal(@Valid @RequestBody TermSignalRequest request) {
        return keywordHashtagMonitoringService.ingestSignal(request);
    }
}
