package com.radarsocial.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final QuotaEnforcementInterceptor quotaEnforcementInterceptor;
    private final AuthInterceptor authInterceptor;
    private final RequestLoggingInterceptor requestLoggingInterceptor;

    public WebConfig(QuotaEnforcementInterceptor quotaEnforcementInterceptor, AuthInterceptor authInterceptor, RequestLoggingInterceptor requestLoggingInterceptor) {
        this.quotaEnforcementInterceptor = quotaEnforcementInterceptor;
        this.authInterceptor = authInterceptor;
        this.requestLoggingInterceptor = requestLoggingInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(requestLoggingInterceptor).addPathPatterns("/**").excludePathPatterns("/assets/**");
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns("/login", "/register", "/assets/**", "/error");
        registry.addInterceptor(quotaEnforcementInterceptor)
                .addPathPatterns("/api/profiles");
    }
}
