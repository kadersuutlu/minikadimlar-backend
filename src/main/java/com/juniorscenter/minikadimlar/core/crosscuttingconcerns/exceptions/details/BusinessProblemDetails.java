package com.juniorscenter.minikadimlar.core.crosscuttingconcerns.exceptions.details;

import org.springframework.http.HttpStatus;

public class BusinessProblemDetails extends ProblemDetails{
    public BusinessProblemDetails(){
        setTitle("Business Rule Violation");
        setType("https://minikadimlar.com/problems/business");
        setStatus(HttpStatus.BAD_REQUEST.toString());
    }
}