package com.juniorscenter.minikadimlar.service.abstracts;

public interface EmailService {
    void send(String to, String subject, String body);

    void sendWithInlineImage(String to,
                             String subject,
                             String htmlBody,
                             String contentId,
                             byte[] imageBytes,
                             String imageContentType);
}
