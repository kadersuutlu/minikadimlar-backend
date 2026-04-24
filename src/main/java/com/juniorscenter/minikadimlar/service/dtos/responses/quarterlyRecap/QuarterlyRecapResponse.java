package com.juniorscenter.minikadimlar.service.dtos.responses.quarterlyRecap;

import java.time.Instant;

public record QuarterlyRecapResponse(
        Long babyId,
        String title,
        Instant periodStart,
        Instant periodEnd,
        Long sleepDays,
        String sleepText,
        Long totalFedMl,
        String totalFedText,
        Double totalFedHour,
        String totalFedHourText,
        Double weightGainKg,
        String weightGainText,
        Double heightGainCm,
        String heightGainText
) {
}
