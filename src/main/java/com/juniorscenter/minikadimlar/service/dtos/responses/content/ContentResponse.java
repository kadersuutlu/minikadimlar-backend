package com.juniorscenter.minikadimlar.service.dtos.responses.content;

public record ContentResponse(
        String title,
        String summary,
        String text,
        String photo,
        String contentAudience,
        Integer readingTime
) {
}
