package com.juniorscenter.minikadimlar.service.dtos.responses.growthTracking;

import java.time.Instant;

public record WeightResponse(
        Long id,
        Double weight,
        Instant weightDate
) {
}