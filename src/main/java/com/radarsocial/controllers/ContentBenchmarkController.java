package com.radarsocial.controllers;

import com.radarsocial.models.OwnPublicationRequest;
import com.radarsocial.models.PublicationType;
import com.radarsocial.services.InstagramOAuthService;
import com.radarsocial.services.InstagramSyncService;
import jakarta.servlet.http.HttpSession;
import com.radarsocial.models.SocialNetwork;
import com.radarsocial.services.ContentBenchmarkService;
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

    public ContentBenchmarkController(ContentBenchmarkService service, InstagramOAuthService instagramOAuthService,
                                      InstagramSyncService instagramSyncService) {
        this.service = service;
        this.instagramOAuthService = instagramOAuthService;
        this.instagramSyncService = instagramSyncService;
    }

    @GetMapping("/benchmarks/formats")
    public String index(@RequestParam(defaultValue = "30") Integer periodDays, Model model) {
        model.addAttribute("report", service.report(periodDays));
        model.addAttribute("periodDays", periodDays);
        model.addAttribute("networks", SocialNetwork.values());
        model.addAttribute("types", PublicationType.values());
        model.addAttribute("instagramConfigured", instagramOAuthService.configured());
        return "benchmarks/formats";
    }

    @GetMapping("/api/benchmarks/formats")
    @ResponseBody
    public Object api(@RequestParam(defaultValue = "30") Integer periodDays) {
        return service.report(periodDays);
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
    public Object syncInstagram() {
        var result = instagramSyncService.syncAll();
        log.info("Sincronizacao manual do Instagram concluida: posts={}, stories={}, falhas={}",
                result.publications(), result.stories(), result.failedProfiles().size());
        return result;
    }

    @PostMapping("/api/benchmarks/formats/own-publications")
    @ResponseBody
    public Object ownPublication(@Valid @RequestBody OwnPublicationRequest request) {
        service.ingestOwnPublication(request);
        return service.report(30);
    }
}
