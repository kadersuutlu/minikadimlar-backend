package com.juniorscenter.minikadimlar.service.abstracts;

public interface EmailService {
    void send(String to, String subject, String body);
}
