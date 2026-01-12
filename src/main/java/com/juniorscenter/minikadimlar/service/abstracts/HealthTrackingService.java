package com.juniorscenter.minikadimlar.service.abstracts;

import com.juniorscenter.minikadimlar.service.dtos.requests.healthTracking.*;
import com.juniorscenter.minikadimlar.service.dtos.responses.healthTracking.*;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface HealthTrackingService {
    HealthTrackingResponse createHealthRecord(CreateHealthTrackingRequest request);

    List<HealthTrackingResponse> getHealthRecordsByBabyId(Long babyId);

    List<HealthTrackingResponse> getHealthRecordsByBabyIdAndCategory(Long babyId, String categoryName);

    void deleteHealthRecord(Long id);

}
