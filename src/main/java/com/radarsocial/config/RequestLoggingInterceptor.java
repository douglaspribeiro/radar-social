package com.radarsocial.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class RequestLoggingInterceptor implements HandlerInterceptor {
    private static final Logger log = LoggerFactory.getLogger(RequestLoggingInterceptor.class);
    private static final String START = RequestLoggingInterceptor.class.getName() + ".start";

    @Override public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        request.setAttribute(START, System.nanoTime());
        log.info("Backend request: {} {}", request.getMethod(), request.getRequestURI());
        return true;
    }

    @Override public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception exception) {
        Object started = request.getAttribute(START);
        long elapsedMs = started instanceof Long value ? (System.nanoTime() - value) / 1_000_000 : -1;
        if (exception == null) log.info("Backend response: {} {} status={} durationMs={}", request.getMethod(), request.getRequestURI(), response.getStatus(), elapsedMs);
        else log.warn("Backend failure: {} {} status={} durationMs={} error={}", request.getMethod(), request.getRequestURI(), response.getStatus(), elapsedMs, exception.getClass().getSimpleName());
    }
}
