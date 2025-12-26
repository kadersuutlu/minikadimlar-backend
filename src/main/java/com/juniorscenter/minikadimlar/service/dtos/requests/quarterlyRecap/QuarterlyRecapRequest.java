package com.juniorscenter.minikadimlar.service.dtos.requests.quarterlyRecap;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record QuarterlyRecapRequest(
        @NotNull Long babyId,
        @Min(1) Integer months
) {
}
