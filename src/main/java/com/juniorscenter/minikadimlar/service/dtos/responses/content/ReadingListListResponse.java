package com.juniorscenter.minikadimlar.service.dtos.responses.content;

import java.util.List;

public record ReadingListListResponse(
        Long userId,
        List<ReadingListResponse> data
) {
}
