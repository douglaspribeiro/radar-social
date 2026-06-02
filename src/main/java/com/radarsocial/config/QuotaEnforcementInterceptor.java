package com.radarsocial.config;

import com.radarsocial.services.QuotaService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class QuotaEnforcementInterceptor implements HandlerInterceptor {

    private final QuotaService quotaService;

    public QuotaEnforcementInterceptor(QuotaService quotaService) {
        this.quotaService = quotaService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if ("POST".equalsIgnoreCase(request.getMethod()) && "/api/profiles".equals(request.getRequestURI())) {
            var quota = quotaService.profileQuota();
            if (quota.limitReached()) {
                quotaService.queueNudge(quota);
                response.setStatus(HttpServletResponse.SC_PAYMENT_REQUIRED);
                response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                response.getWriter().write("""
                        {"error":"profile_quota_exceeded","checkoutUrl":"/checkout?plan=pro&source=quota_profiles"}
                        """);
                return false;
            }
        }
        return true;
    }
}

