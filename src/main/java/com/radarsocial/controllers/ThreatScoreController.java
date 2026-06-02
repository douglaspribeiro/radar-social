package com.radarsocial.controllers;

import com.radarsocial.services.ThreatScoreService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class ThreatScoreController {

    private final ThreatScoreService threatScoreService;

    public ThreatScoreController(ThreatScoreService threatScoreService) {
        this.threatScoreService = threatScoreService;
    }

    @GetMapping("/threats")
    public String threats(Model model) {
        model.addAttribute("scores", threatScoreService.ranking());
        return "threats/index";
    }

    @PostMapping("/api/threats/recalculate")
    @ResponseBody
    public Object recalculate() {
        return threatScoreService.recalculateAll();
    }
}
