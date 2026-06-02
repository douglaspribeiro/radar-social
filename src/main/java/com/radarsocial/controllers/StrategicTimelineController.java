package com.radarsocial.controllers;

import com.radarsocial.services.StrategicTimelineService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.time.LocalDate;

@Controller
public class StrategicTimelineController {

    private final StrategicTimelineService service;

    public StrategicTimelineController(StrategicTimelineService service) {
        this.service = service;
    }

    @GetMapping("/strategy/timeline")
    public String index(
            @RequestParam(required = false) String profileHandle,
            @RequestParam(required = false) String signalType,
            @RequestParam(defaultValue = "180") Integer periodDays,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate firstStart,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate firstEnd,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate secondStart,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate secondEnd,
            Model model
    ) {
        var report = service.report(profileHandle, signalType, periodDays, firstStart, firstEnd, secondStart, secondEnd);
        model.addAttribute("report", report);
        model.addAttribute("exports", service.recentExports());
        model.addAttribute("signalTypes", com.radarsocial.models.StrategySignalType.values());
        model.addAttribute("selectedSignalType", report.signalType());
        return "strategy/timeline";
    }

    @GetMapping("/api/strategy/timeline")
    @ResponseBody
    public Object api(
            @RequestParam(required = false) String profileHandle,
            @RequestParam(required = false) String signalType,
            @RequestParam(defaultValue = "180") Integer periodDays,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate firstStart,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate firstEnd,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate secondStart,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate secondEnd
    ) {
        return service.report(profileHandle, signalType, periodDays, firstStart, firstEnd, secondStart, secondEnd);
    }

    @PostMapping("/api/strategy/timeline/export")
    @ResponseBody
    public Object export(
            @RequestParam(required = false) String profileHandle,
            @RequestParam(required = false) String signalType,
            @RequestParam(defaultValue = "180") Integer periodDays
    ) {
        return service.export(profileHandle, signalType, periodDays);
    }

    @GetMapping(value = "/strategy/timeline/exports/{id}", produces = MediaType.TEXT_HTML_VALUE)
    @ResponseBody
    public String exportHtml(@PathVariable long id) {
        return service.exportById(id).htmlReport();
    }
}
