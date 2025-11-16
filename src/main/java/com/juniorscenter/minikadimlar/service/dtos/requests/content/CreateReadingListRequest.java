package com.juniorscenter.minikadimlar.service.dtos.requests.content;

import jakarta.validation.constraints.NotNull;

public record CreateReadingListRequest(
        @NotNull Long userId,
        @NotNull Long contentId
) {
}
