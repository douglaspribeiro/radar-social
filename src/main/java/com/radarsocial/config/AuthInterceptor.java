package com.radarsocial.config;

import com.radarsocial.services.CurrentAccount;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuthInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (request.getSession(false) != null && request.getSession(false).getAttribute(CurrentAccount.SESSION_USER_ID) != null) return true;
        if (request.getRequestURI().startsWith("/api/")) { response.sendError(HttpServletResponse.SC_UNAUTHORIZED); }
        else { response.sendRedirect("/login"); }
        return false;
    }
}
