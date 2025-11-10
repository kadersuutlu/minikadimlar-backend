package com.juniorscenter.minikadimlar.service.dtos.requests.growthTracking;

import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public record CreateHeightRequest(
        @NotNull Long babyId,
        @NotNull Double height,
        @NotNull Instant heightDate
) {
}
