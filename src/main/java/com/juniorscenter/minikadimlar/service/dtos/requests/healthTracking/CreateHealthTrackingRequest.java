package com.juniorscenter.minikadimlar.service.dtos.requests.healthTracking;

import java.time.Instant;

public record CreateHealthTrackingRequest(
        Long babyId,
        String category,
        Instant trackingDate,
        String notes
) {
}
