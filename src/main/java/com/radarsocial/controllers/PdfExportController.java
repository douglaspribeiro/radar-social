package com.radarsocial.controllers;

import com.radarsocial.services.PdfExportService;
import jakarta.validation.constraints.NotBlank;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class PdfExportController {

    private final PdfExportService pdfExportService;

    public PdfExportController(PdfExportService pdfExportService) {
        this.pdfExportService = pdfExportService;
    }

    @GetMapping("/exports/pdf")
    public String page(Model model) {
        model.addAttribute("jobs", pdfExportService.recent());
        return "exports/pdf";
    }

    @PostMapping("/api/exports/pdf")
    @ResponseBody
    public Object queue(@RequestBody PdfExportRequest request) {
        return pdfExportService.queue(request.title(), request.logoUrl());
    }

    public record PdfExportRequest(@NotBlank String title, String logoUrl) {
    }
}

