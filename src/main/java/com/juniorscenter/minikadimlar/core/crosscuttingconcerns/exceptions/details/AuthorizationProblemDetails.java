package com.juniorscenter.minikadimlar.core.crosscuttingconcerns.exceptions.details;

import org.springframework.http.HttpStatus;

public class AuthorizationProblemDetails extends ProblemDetails {
    public AuthorizationProblemDetails(String detail, HttpStatus httpStatus) {
        setTitle("Authorization Error");
        setDetail(detail);
        setType("https://minikadimlar.com/problems/authorization");
        setStatus(httpStatus.toString());
    }
}