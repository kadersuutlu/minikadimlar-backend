package com.juniorscenter.minikadimlar.service.dtos.requests.sleepSession;

import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public record StartSleepTrackingRequest(
        @NotNull Long babyId,
        Instant startedAt
) {
}
