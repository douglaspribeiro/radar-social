package com.radarsocial.controllers;

import com.radarsocial.models.HealthStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {

    @GetMapping("/health")
    public HealthStatus health() {
        return new HealthStatus("ok", "RadarSocial");
    }
}

