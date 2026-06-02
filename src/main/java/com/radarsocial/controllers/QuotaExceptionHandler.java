package com.radarsocial.controllers;

import com.radarsocial.services.QuotaExceededException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class QuotaExceptionHandler {

    @ExceptionHandler(QuotaExceededException.class)
    @ResponseStatus(HttpStatus.PAYMENT_REQUIRED)
    public ProblemDetail quotaExceeded(QuotaExceededException exception) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.PAYMENT_REQUIRED, exception.getMessage());
        problem.setTitle("Quota exceeded");
        problem.setProperty("checkoutUrl", "/checkout?plan=pro&source=quota_profiles");
        return problem;
    }
}

