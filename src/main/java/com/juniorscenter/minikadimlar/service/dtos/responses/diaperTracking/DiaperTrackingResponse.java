package com.juniorscenter.minikadimlar.service.dtos.responses.diaperTracking;

import java.time.Instant;

public record DiaperTrackingResponse(
        Long id,
        Instant date
) {
}
