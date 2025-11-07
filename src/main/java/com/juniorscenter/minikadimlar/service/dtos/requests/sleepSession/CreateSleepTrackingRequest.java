package com.juniorscenter.minikadimlar.service.dtos.requests.sleepSession;

import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.Date;

public record CreateSleepTrackingRequest(
        @NotNull Long babyId,
        @NotNull Instant startedAt,
        @NotNull Instant endedAt
) {
}
