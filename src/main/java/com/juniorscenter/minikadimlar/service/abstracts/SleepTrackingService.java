package com.juniorscenter.minikadimlar.service.abstracts;

import com.juniorscenter.minikadimlar.service.dtos.requests.sleepSession.CreateSleepTrackingRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.sleepSession.StartSleepTrackingRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.sleepSession.UpdateSleepTrackingRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.sleepTracking.SleepTrackingListResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.sleepTracking.SleepTrackingResponse;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public interface SleepTrackingService {

    SleepTrackingResponse addSleepTrackingManuel(CreateSleepTrackingRequest request);
    SleepTrackingResponse startSleepTracking(StartSleepTrackingRequest request);
    SleepTrackingResponse endSleepTracking(UpdateSleepTrackingRequest request);

    List<SleepTrackingListResponse> getSleepTrackingListByBabyId(Long babyId);
    List<SleepTrackingListResponse> getSleepTrackingListByBabyIdAndDate(Long babyId, Date date);

    // Devam eden (bitirilmemiş, 24 saati geçmemiş) uyku kaydı; yoksa null
    SleepTrackingResponse getActiveSleepTracking(Long babyId);

    void deleteSleepTracking(Long id);

}