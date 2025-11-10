package com.juniorscenter.minikadimlar.service.dtos.responses.growthTracking;

import java.util.List;

public record HeadCircumferenceListResponse(
        Long babyId,
        List<HeadCircumferenceResponse> sessions
) {
}
