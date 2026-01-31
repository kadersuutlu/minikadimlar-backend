package com.juniorscenter.minikadimlar.service.dtos.requests.event;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Date;

public record UpdateEventRequest(
        @NotBlank @Size(max = 30) String title,
        @NotBlank String notes,
        @NotNull Date date
) {
}
