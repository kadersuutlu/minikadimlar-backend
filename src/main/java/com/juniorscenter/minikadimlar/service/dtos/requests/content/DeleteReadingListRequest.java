package com.juniorscenter.minikadimlar.service.dtos.requests.content;

public record DeleteReadingListRequest(
        Long userId,
        Long contentId
) {
}
