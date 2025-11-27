package com.juniorscenter.minikadimlar.service.dtos.responses.event;

import java.util.List;

public record AppointmentListResponse(
        Long babyId,
        List<AppointmentResponse> data
) {
}
