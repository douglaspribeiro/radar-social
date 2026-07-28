package com.radarsocial.controllers;

import com.radarsocial.models.OwnPublicationRequest;
import com.radarsocial.models.PublicationType;
import com.radarsocial.services.InstagramOAuthService;
import com.radarsocial.services.InstagramSyncService;
import jakarta.servlet.http.HttpSession;
import com.radarsocial.models.SocialNetwork;
import com.radarsocial.services.ContentBenchmarkService;
import com.radarsocial.services.CurrentAccount;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Controller
public class ContentBenchmarkController {

    private static final Logger log = LoggerFactory.getLogger(ContentBenchmarkController.class);

    private final ContentBenchmarkService service;
    private final InstagramOAuthService instagramOAuthService;
    private final InstagramSyncService instagramSyncService;
    private final CurrentAccount currentAccount;

    public ContentBenchmarkController(ContentBenchmarkService service, InstagramOAuthService instagramOAuthService,
                                      InstagramSyncService instagramSyncService, CurrentAccount currentAccount) {
        this.service = service;
        this.instagramOAuthService = instagramOAuthService;
        this.instagramSyncService = instagramSyncService;
        this.currentAccount = currentAccount;
    }

    @GetMapping("/benchmarks/formats")
    public String index(@RequestParam(defaultValue = "30") Integer periodDays, Model model, HttpSession session) {
        model.addAttribute("report", service.report(currentAccount.requireId(session), periodDays));
        model.addAttribute("periodDays", periodDays);
        model.addAttribute("networks", SocialNetwork.values());
        model.addAttribute("types", PublicationType.values());
        model.addAttribute("instagramConfigured", instagramOAuthService.configured());
        return "benchmarks/formats";
    }

    @GetMapping("/api/benchmarks/formats")
    @ResponseBody
    public Object api(@RequestParam(defaultValue = "30") Integer periodDays, HttpSession session) {
        return service.report(currentAccount.requireId(session), periodDays);
    }

    @GetMapping("/instagram/connect")
    public String connectInstagram(HttpSession session) {
        return "redirect:" + instagramOAuthService.authorizationUrl(session);
    }

    @GetMapping("/oauth/instagram/callback")
    public String instagramCallback(
            @RequestParam(required = false) String code,
            @RequestParam(required = false) String state,
            @RequestParam(required = false, name = "error_description") String error,
            HttpSession session
    ) {
        if (error != null || code == null) return "redirect:/benchmarks/formats?instagram=cancelled";
        try {
            instagramOAuthService.complete(code, state, session);
            log.info("Instagram OAuth concluido e sincronizacao inicial solicitada");
            return "redirect:/benchmarks/formats?instagram=connected";
        } catch (RuntimeException exception) {
            log.warn("Falha ao concluir OAuth do Instagram: {}", exception.getMessage());
            return "redirect:/benchmarks/formats?instagram=error";
        }
    }

    @PostMapping("/api/benchmarks/formats/sync")
    @ResponseBody
    public Object syncInstagram(HttpSession session) {
        var result = instagramSyncService.syncAll(currentAccount.requireId(session));
        log.info("Sincronizacao manual do Instagram concluida: posts={}, stories={}, falhas={}",
                result.publications(), result.stories(), result.failedProfiles().size());
        return result;
    }

    @PostMapping("/api/benchmarks/formats/own-publications")
    @ResponseBody
    public Object ownPublication(@Valid @RequestBody OwnPublicationRequest request, HttpSession session) {
        long accountId = currentAccount.requireId(session);
        service.ingestOwnPublication(accountId, request);
        return service.report(accountId, 30);
    }
}
