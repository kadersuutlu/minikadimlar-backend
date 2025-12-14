package com.juniorscenter.minikadimlar.service.dtos.responses.quarterlyRecap;

import java.time.Instant;

public record QuarterlyRecapResponse(
        Long babyId,
        Instant periodStart,
        Instant periodEnd,
        Long sleepDays,
        Long totalFedMl,
        Double weightGainKg,
        Double heightGainCm
) {
}
