package com.juniorscenter.minikadimlar.service.dtos.requests.diaperTracking;

import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public record CreateDiaperTrackingRequest(
        @NotNull Long babyId,
        @NotNull Instant date
) {
}
