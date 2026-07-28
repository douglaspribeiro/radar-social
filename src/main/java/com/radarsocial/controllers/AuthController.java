package com.radarsocial.controllers;

import com.radarsocial.services.AuthService;
import com.radarsocial.services.CurrentAccount;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) { this.authService = authService; }

    @GetMapping("/login")
    public String login() { return "auth/login"; }

    @PostMapping("/login")
    public String authenticate(@RequestParam String email, @RequestParam String password, HttpServletRequest request, Model model) {
        try {
            var user = authService.authenticate(email, password);
            request.getSession().invalidate();
            request.getSession(true).setAttribute(CurrentAccount.SESSION_USER_ID, user.id());
            return "redirect:/";
        } catch (RuntimeException exception) {
            model.addAttribute("error", "E-mail ou senha inválidos.");
            return "auth/login";
        }
    }

    @GetMapping("/register")
    public String register() { return "auth/register"; }

    @PostMapping("/register")
    public String create(@RequestParam String displayName, @RequestParam String email, @RequestParam String password,
                         HttpServletRequest request, Model model) {
        try {
            var user = authService.register(email, displayName, password);
            request.getSession().invalidate();
            request.getSession(true).setAttribute(CurrentAccount.SESSION_USER_ID, user.id());
            return "redirect:/";
        } catch (RuntimeException exception) {
            model.addAttribute("error", exception.getMessage());
            return "auth/register";
        }
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) { session.invalidate(); return "redirect:/login"; }
}
