package com.juniorscenter.minikadimlar.core.crosscuttingconcerns.exceptions.details;

import org.springframework.http.HttpStatus;

public class NotFoundProblemDetails extends ProblemDetails {
    public NotFoundProblemDetails() {
        setTitle("Not Found");
        setType("https://minikadimlar.com/problems/not-found");
        setStatus(HttpStatus.NOT_FOUND.toString());
    }
}
