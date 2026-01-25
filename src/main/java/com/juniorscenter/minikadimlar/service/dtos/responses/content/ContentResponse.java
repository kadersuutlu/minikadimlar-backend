package com.juniorscenter.minikadimlar.service.dtos.responses.content;

public record ContentResponse(
        Long id,
        String title,
        String summary,
        String text,
        String photo,
        String contentAudience,
        Integer readingTime
) {
}
