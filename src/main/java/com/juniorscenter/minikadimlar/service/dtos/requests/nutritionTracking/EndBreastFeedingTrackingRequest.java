package com.juniorscenter.minikadimlar.service.dtos.requests.nutritionTracking;

import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public record EndBreastFeedingTrackingRequest(
        @NotNull Long id,
        @NotNull Instant endedAt
) {
}
