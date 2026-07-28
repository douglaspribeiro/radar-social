package com.radarsocial.services;

import com.radarsocial.models.AuthUser;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import static org.springframework.http.HttpStatus.UNAUTHORIZED;

@Component
public class CurrentAccount {
    public static final String SESSION_USER_ID = "auth.user.id";
    private final AuthService authService;

    public CurrentAccount(AuthService authService) { this.authService = authService; }

    public AuthUser require(HttpSession session) {
        Object id = session.getAttribute(SESSION_USER_ID);
        if (!(id instanceof Long userId)) throw new ResponseStatusException(UNAUTHORIZED, "Autenticacao necessaria");
        return authService.findById(userId).orElseThrow(() -> new ResponseStatusException(UNAUTHORIZED, "Sessao invalida"));
    }

    public long requireId(HttpSession session) { return require(session).id(); }
}
