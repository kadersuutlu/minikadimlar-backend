package com.juniorscenter.minikadimlar.service.dtos.responses.content;

import java.util.List;

public record ContentListResponse(
        List<ContentResponse> data
) {
}
