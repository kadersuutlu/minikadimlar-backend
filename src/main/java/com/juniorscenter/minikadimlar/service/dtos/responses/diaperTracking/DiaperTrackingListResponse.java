package com.juniorscenter.minikadimlar.service.dtos.responses.diaperTracking;

import com.juniorscenter.minikadimlar.entity.DiaperTracking;

import java.util.List;

public record DiaperTrackingListResponse(
        Long babyId,
        List<DiaperTrackingResponse> sessions
) {
}
