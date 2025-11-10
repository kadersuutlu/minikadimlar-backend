package com.juniorscenter.minikadimlar.service.dtos.requests.growthTracking;

import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public record CreateHeadCircumferenceRequest(
        @NotNull Long babyId,
        @NotNull Double headCircumference,
        @NotNull Instant headCircumferenceDate
) {
}
