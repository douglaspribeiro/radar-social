package com.radarsocial.controllers;

import com.radarsocial.models.HashtagTrendFilter;
import com.radarsocial.models.SocialNetwork;
import com.radarsocial.services.HashtagTrendService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class HashtagTrendController {

    private final HashtagTrendService service;

    public HashtagTrendController(HashtagTrendService service) {
        this.service = service;
    }

    @GetMapping("/trends/hashtags")
    public String index(
            @RequestParam(required = false) SocialNetwork network,
            @RequestParam(defaultValue = "30") Integer periodDays,
            Model model
    ) {
        var report = service.report(new HashtagTrendFilter(network, periodDays));
        model.addAttribute("report", report);
        model.addAttribute("observations", service.recentObservations());
        model.addAttribute("networks", SocialNetwork.values());
        model.addAttribute("selectedNetwork", network == null ? "" : network.name());
        model.addAttribute("periodDays", report.periodDays());
        return "trends/hashtags";
    }

    @GetMapping("/api/trends/hashtags")
    @ResponseBody
    public Object api(@RequestParam(required = false) SocialNetwork network,
                      @RequestParam(defaultValue = "30") Integer periodDays) {
        return service.report(new HashtagTrendFilter(network, periodDays));
    }
}
