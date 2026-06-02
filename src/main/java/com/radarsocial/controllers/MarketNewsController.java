package com.radarsocial.controllers;

import com.radarsocial.models.MarketNewsEventType;
import com.radarsocial.models.MarketNewsItemRequest;
import com.radarsocial.models.MarketNewsSourceRequest;
import com.radarsocial.services.MarketNewsService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class MarketNewsController {

    private final MarketNewsService service;

    public MarketNewsController(MarketNewsService service) {
        this.service = service;
    }

    @GetMapping("/market/news")
    public String index(@RequestParam(required = false) MarketNewsEventType eventType, Model model) {
        model.addAttribute("items", service.feed(eventType));
        model.addAttribute("sources", service.sources());
        model.addAttribute("eventTypes", MarketNewsEventType.values());
        model.addAttribute("selectedEventType", eventType == null ? "" : eventType.name());
        return "market/news";
    }

    @PostMapping("/api/market/news/sources")
    @ResponseBody
    public Object source(@Valid @RequestBody MarketNewsSourceRequest request) {
        return service.addSource(request);
    }

    @PostMapping("/api/market/news/items")
    @ResponseBody
    public Object item(@Valid @RequestBody MarketNewsItemRequest request) {
        return service.ingest(request);
    }

    @PostMapping("/api/market/news/sync")
    @ResponseBody
    public Object sync(@RequestParam long sourceId) {
        return service.syncSource(sourceId);
    }
}
