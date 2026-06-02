package com.radarsocial.controllers;

import com.radarsocial.models.ReportPreference;
import com.radarsocial.services.QuotaService;
import com.radarsocial.services.WeeklyReportService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.UUID;

@Controller
public class ReportController {

    private final WeeklyReportService weeklyReportService;

    public ReportController(WeeklyReportService weeklyReportService) {
        this.weeklyReportService = weeklyReportService;
    }

    @GetMapping("/reports")
    public String reports(Model model) {
        model.addAttribute("preference", weeklyReportService.preference(QuotaService.DEFAULT_ACCOUNT_ID));
        return "reports/index";
    }

    @PostMapping("/api/reports/preferences")
    @ResponseBody
    public ReportPreference savePreference(@Valid @RequestBody ReportPreferenceRequest request) {
        ReportPreference current = weeklyReportService.preference(QuotaService.DEFAULT_ACCOUNT_ID);
        return weeklyReportService.savePreference(new ReportPreference(
                QuotaService.DEFAULT_ACCOUNT_ID,
                request.email(),
                request.sendDay(),
                request.sendTime(),
                request.timezone(),
                request.subscribed(),
                current.unsubscribeToken().startsWith("default-") ? UUID.randomUUID().toString() : current.unsubscribeToken()
        ));
    }

    @PostMapping("/api/reports/send-now")
    @ResponseBody
    public Object sendNow() {
        return weeklyReportService.generateAndSend(QuotaService.DEFAULT_ACCOUNT_ID);
    }

    @GetMapping("/reports/unsubscribe/{token}")
    public String unsubscribe(@PathVariable String token, Model model) {
        weeklyReportService.unsubscribe(token);
        model.addAttribute("message", "Recebimento do relatorio semanal cancelado.");
        return "reports/unsubscribed";
    }

    public record ReportPreferenceRequest(
            @Email @NotBlank String email,
            @NotNull DayOfWeek sendDay,
            @NotNull LocalTime sendTime,
            @NotBlank String timezone,
            boolean subscribed
    ) {
    }
}

