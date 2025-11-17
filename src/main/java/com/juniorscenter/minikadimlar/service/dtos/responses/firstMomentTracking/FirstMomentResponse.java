package com.juniorscenter.minikadimlar.service.dtos.responses.firstMomentTracking;

import java.util.Date;

public record FirstMomentResponse(
        Long id,
        Long babyId,
        String title,
        String notes,
        Date date,
        String photo
) {
}
