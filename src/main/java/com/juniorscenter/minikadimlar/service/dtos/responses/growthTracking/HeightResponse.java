package com.juniorscenter.minikadimlar.service.dtos.responses.growthTracking;

import java.time.Instant;

public record HeightResponse(
        Long id,
        Double height,
        Instant heightDate
) {
}
