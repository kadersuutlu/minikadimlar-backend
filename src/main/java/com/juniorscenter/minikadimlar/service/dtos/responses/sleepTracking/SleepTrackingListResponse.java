package com.juniorscenter.minikadimlar.service.dtos.responses.sleepTracking;

import java.util.List;

public record SleepTrackingListResponse(
        Long babyId,
        List<SleepTrackingResponse> sessions
) {
}
