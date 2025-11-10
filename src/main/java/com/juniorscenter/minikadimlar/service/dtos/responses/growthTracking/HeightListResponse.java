package com.juniorscenter.minikadimlar.service.dtos.responses.growthTracking;

import java.time.Instant;
import java.util.List;

public record HeightListResponse(
        Long babyId,
        List<HeightResponse> sessions
) {
}
