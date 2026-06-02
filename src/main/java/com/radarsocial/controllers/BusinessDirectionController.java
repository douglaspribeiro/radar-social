package com.radarsocial.controllers;

import com.radarsocial.services.BusinessDirectionService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class BusinessDirectionController {

    private final BusinessDirectionService businessDirectionService;

    public BusinessDirectionController(BusinessDirectionService businessDirectionService) {
        this.businessDirectionService = businessDirectionService;
    }

    @GetMapping("/strategy/direction")
    public String direction(Model model) {
        model.addAttribute("summary", businessDirectionService.summary());
        model.addAttribute("signals", businessDirectionService.recent());
        return "strategy/direction";
    }
}
