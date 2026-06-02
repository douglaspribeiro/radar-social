package com.radarsocial.controllers;

import com.radarsocial.models.NicheProfileCategoryRequest;
import com.radarsocial.services.NicheComparisonService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class NicheComparisonController {

    private final NicheComparisonService service;

    public NicheComparisonController(NicheComparisonService service) {
        this.service = service;
    }

    @GetMapping("/benchmarks/niches")
    public String index(
            @RequestParam(defaultValue = "geral") String nicheCategory,
            @RequestParam(defaultValue = "30") Integer periodDays,
            Model model
    ) {
        model.addAttribute("report", service.report(nicheCategory, periodDays));
        model.addAttribute("networks", com.radarsocial.models.SocialNetwork.values());
        return "benchmarks/niches";
    }

    @GetMapping("/api/benchmarks/niches")
    @ResponseBody
    public Object api(
            @RequestParam(defaultValue = "geral") String nicheCategory,
            @RequestParam(defaultValue = "30") Integer periodDays
    ) {
        return service.report(nicheCategory, periodDays);
    }

    @PostMapping("/api/benchmarks/niches/profile-category")
    @ResponseBody
    public Object category(@Valid @RequestBody NicheProfileCategoryRequest request) {
        service.assignCategory(request);
        return java.util.Map.of("status", "ok");
    }

    @GetMapping("/benchmarks/niches/export.pdf")
    public ResponseEntity<byte[]> exportPdf(
            @RequestParam(defaultValue = "geral") String nicheCategory,
            @RequestParam(defaultValue = "30") Integer periodDays
    ) {
        byte[] pdf = service.exportPdf(nicheCategory, periodDays);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=niche-benchmark.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}
