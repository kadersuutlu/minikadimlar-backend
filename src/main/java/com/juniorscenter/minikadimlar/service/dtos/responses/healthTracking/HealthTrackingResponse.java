package com.juniorscenter.minikadimlar.service.dtos.responses.healthTracking;

import java.time.Instant;

public record HealthTrackingResponse(
        Long id,
        String category,
        Instant trackingDate,
        String notes
) {
}
