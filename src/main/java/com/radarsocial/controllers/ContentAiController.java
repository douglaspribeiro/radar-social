package com.radarsocial.controllers;

import com.radarsocial.models.ProfileBriefingRequest;
import com.radarsocial.models.AiGenerationRequest;
import com.radarsocial.models.ManualGenerationResultRequest;
import com.radarsocial.services.ContentAiService;
import com.radarsocial.services.CurrentAccount;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Value;

@Controller
public class ContentAiController {
    private final ContentAiService service; private final CurrentAccount account;
    @Value("${radarsocial.ai.real-enabled}") private boolean realEnabled;
    public ContentAiController(ContentAiService service, CurrentAccount account) { this.service=service; this.account=account; }
    @GetMapping("/content-assistant") public String page(Model model, HttpSession session) {
        long id=account.requireId(session); model.addAttribute("balance", service.balance(id));
        try { model.addAttribute("briefing", service.briefing(id)); } catch (Exception ignored) { }
        model.addAttribute("history", service.history(id));
        model.addAttribute("instagramContext", service.instagramContext(id));
        model.addAttribute("realEnabled", realEnabled);
        return "content-assistant/index";
    }
    @PostMapping("/api/content-assistant/briefing") @ResponseBody public Object briefing(@Valid @RequestBody ProfileBriefingRequest request, HttpSession session) {
        service.saveBriefing(account.requireId(session), request); return java.util.Map.of("saved", true);
    }
    @GetMapping("/api/content-assistant/briefing") @ResponseBody public Object savedBriefing(HttpSession session) {
        try { return service.briefing(account.requireId(session)); }
        catch (Exception ignored) { return java.util.Map.of(); }
    }
    @PostMapping("/api/content-assistant/prepare") @ResponseBody public Object prepare(@Valid @RequestBody AiGenerationRequest request,HttpSession session){return service.prepare(account.requireId(session),request);}
    @PostMapping("/api/content-assistant/manual-result") @ResponseBody public Object result(@Valid @RequestBody ManualGenerationResultRequest request,HttpSession session){service.completeManual(account.requireId(session),request);return java.util.Map.of("completed",true);}
}
