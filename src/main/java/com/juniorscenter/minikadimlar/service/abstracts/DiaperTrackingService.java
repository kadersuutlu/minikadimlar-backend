package com.juniorscenter.minikadimlar.service.abstracts;

import com.juniorscenter.minikadimlar.service.dtos.requests.diaperTracking.CreateDiaperTrackingRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.diaperTracking.DiaperTrackingListResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.diaperTracking.DiaperTrackingResponse;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public interface DiaperTrackingService {
    DiaperTrackingResponse createDiaperTracking(CreateDiaperTrackingRequest request);

    List<DiaperTrackingListResponse> getDiaperTrackingListByBabyId(Long babyId);
    List<DiaperTrackingListResponse> getDiaperTrackingListByBabyIdAndDate(Long babyId, Date date);

    void deleteDiaperTracking(Long id);

}
