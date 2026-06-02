package com.radarsocial.controllers;

import com.radarsocial.services.PlatformStatusService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final PlatformStatusService platformStatusService;

    public HomeController(PlatformStatusService platformStatusService) {
        this.platformStatusService = platformStatusService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("status", platformStatusService.currentStatus());
        return "home/index";
    }
}

