package com.juniorscenter.minikadimlar.service.dtos.requests.growthTracking;

import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public record CreateWeightRequest(
        @NotNull Long babyId,
        @NotNull Double weight,
        @NotNull Instant weightDate
) {
}
