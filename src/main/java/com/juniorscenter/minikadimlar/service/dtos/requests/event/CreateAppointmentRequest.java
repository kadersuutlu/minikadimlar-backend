package com.juniorscenter.minikadimlar.service.dtos.requests.event;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.Date;

public record CreateAppointmentRequest(
        @NotNull Long babyId,
        @NotBlank String title,
        @NotBlank String notes,
        @NotNull Date date
) {
}
