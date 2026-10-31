package com.juniorscenter.minikadimlar.service.dtos.requests.growthTracking;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.Instant;

public record UpdateHeadCircumferenceRequest(
        @NotNull @Positive Double headCircumference,
        @NotNull Instant headCircumferenceDate
) {
}
