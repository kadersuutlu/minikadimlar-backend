package com.juniorscenter.minikadimlar.core.crosscuttingconcerns.exceptions.details;

import org.springframework.http.HttpStatus;

public class InternalServerProblemDetails extends ProblemDetails{

    public InternalServerProblemDetails(){
        setTitle("Internal Server Error");
        setType("https://minikadimlar.com/problems/internal");
        setStatus(HttpStatus.INTERNAL_SERVER_ERROR.toString());
    }
}