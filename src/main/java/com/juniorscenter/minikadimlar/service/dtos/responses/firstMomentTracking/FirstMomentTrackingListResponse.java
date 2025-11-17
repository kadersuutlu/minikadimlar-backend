package com.juniorscenter.minikadimlar.service.dtos.responses.firstMomentTracking;

import java.util.List;

public record FirstMomentTrackingListResponse(
        Long babyId,
        List<FirstMomentResponse> data
) {
}
