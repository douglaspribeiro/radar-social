package com.radarsocial.controllers;

import com.radarsocial.models.PublicShareRequest;
import com.radarsocial.services.PublicShareService;
import com.radarsocial.services.PublicShareService.PublicShareAccessException;
import com.radarsocial.services.PublicShareService.PublicSharePasswordRequiredException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class PublicShareController {

    private final PublicShareService publicShareService;

    public PublicShareController(PublicShareService publicShareService) {
        this.publicShareService = publicShareService;
    }

    @GetMapping("/shares")
    public String shares(Model model) {
        model.addAttribute("links", publicShareService.recent());
        return "shares/index";
    }

    @PostMapping("/api/shares")
    @ResponseBody
    public Object create(@Valid @RequestBody PublicShareRequest request) {
        return publicShareService.create(request);
    }

    @GetMapping("/public/p/{token}")
    public String publicPanel(
            @PathVariable String token,
            @RequestParam(required = false) String password,
            HttpServletRequest request,
            Model model
    ) {
        try {
            model.addAttribute("snapshot", publicShareService.open(token, password, visitorKey(request)));
            return "shares/public";
        } catch (PublicSharePasswordRequiredException exception) {
            model.addAttribute("token", token);
            return "shares/password";
        } catch (PublicShareAccessException exception) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, exception.getMessage());
        }
    }

    @PostMapping("/api/public/p/{token}/conversion")
    @ResponseBody
    public void conversion(@PathVariable String token, HttpServletRequest request) {
        publicShareService.recordConversion(token, visitorKey(request));
    }

    private String visitorKey(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
