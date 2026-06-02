package com.radarsocial.controllers;

import com.radarsocial.models.PaidAdFormat;
import com.radarsocial.models.PaidAdGalleryFilter;
import com.radarsocial.models.PaidAdRequest;
import com.radarsocial.models.PaidAdSource;
import com.radarsocial.services.PaidAdMonitoringService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class PaidAdController {

    private final PaidAdMonitoringService service;

    public PaidAdController(PaidAdMonitoringService service) {
        this.service = service;
    }

    @GetMapping("/ads")
    public String ads(
            @RequestParam(required = false) String profileHandle,
            @RequestParam(required = false) PaidAdSource source,
            @RequestParam(required = false) PaidAdFormat format,
            Model model
    ) {
        model.addAttribute("ads", service.gallery(new PaidAdGalleryFilter(profileHandle, source, format)));
        model.addAttribute("alerts", service.alerts());
        model.addAttribute("sources", PaidAdSource.values());
        model.addAttribute("formats", PaidAdFormat.values());
        return "ads/index";
    }

    @PostMapping("/api/ads")
    @ResponseBody
    public Object ingest(@Valid @RequestBody PaidAdRequest request) {
        return service.ingest(request);
    }

    @PostMapping("/api/ads/meta/sync")
    @ResponseBody
    public Object syncMeta(@RequestParam String pageHandle) {
        return service.syncMetaPage(pageHandle);
    }

    @PostMapping("/api/ads/google/sync")
    @ResponseBody
    public Object syncGoogle(@RequestParam String advertiserHandle) {
        return service.syncGoogleAdvertiser(advertiserHandle);
    }
}
