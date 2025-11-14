package com.juniorscenter.minikadimlar.service.dtos.responses.healthTracking;

import java.util.List;

public record HealthTrackingListResponse(
        Long babyId,
        List<HealthTrackingResponse> sessions
) {
}
