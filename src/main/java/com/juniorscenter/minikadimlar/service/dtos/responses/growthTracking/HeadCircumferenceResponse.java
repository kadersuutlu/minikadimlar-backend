package com.juniorscenter.minikadimlar.service.dtos.responses.growthTracking;

import java.time.Instant;

public record HeadCircumferenceResponse(
        Long id,
        Double headCircumference,
        Instant headCircumferenceDate
) {
}
