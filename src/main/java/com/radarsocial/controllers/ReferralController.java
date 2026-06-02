package com.radarsocial.controllers;

import com.radarsocial.models.ReferralPaymentRequest;
import com.radarsocial.models.ReferralSignupRequest;
import com.radarsocial.services.ReferralService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
public class ReferralController {

    private final ReferralService referralService;

    public ReferralController(ReferralService referralService) {
        this.referralService = referralService;
    }

    @GetMapping("/referrals")
    public String dashboard(Model model) {
        model.addAttribute("link", referralService.link());
        model.addAttribute("records", referralService.records());
        model.addAttribute("creditMonths", referralService.creditMonths());
        return "referrals/index";
    }

    @GetMapping("/r/{code}")
    public String landing(@PathVariable String code, Model model) {
        model.addAttribute("code", code);
        return "referrals/landing";
    }

    @PostMapping("/api/referrals/signup")
    @ResponseBody
    public Object signup(@Valid @RequestBody ReferralSignupRequest request) {
        return referralService.signup(request);
    }

    @PostMapping("/api/referrals/payment")
    @ResponseBody
    public Object payment(@Valid @RequestBody ReferralPaymentRequest request) {
        return referralService.confirmPayment(request);
    }
}

