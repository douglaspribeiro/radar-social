package com.radarsocial.services;

import com.radarsocial.models.PlatformStatus;
import org.springframework.stereotype.Service;

@Service
public class PlatformStatusService {

    public PlatformStatus currentStatus() {
        return new PlatformStatus(
                "RadarSocial",
                "Base pronta para monitorar concorrentes, posts e sinais de mercado.",
                0,
                0
        );
    }
}

