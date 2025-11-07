package com.juniorscenter.minikadimlar.service.dtos.responses.sleepTracking;

import java.time.Instant;

public record SleepTrackingResponse(
        Long id,
        Instant startedAt,
        Instant endedAt,
        Long durationMinutes
) {
}
