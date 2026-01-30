package com.juniorscenter.minikadimlar.service.abstracts;

import com.juniorscenter.minikadimlar.service.dtos.requests.firstMomentTracking.CreateFirstMomentRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.firstMomentTracking.UpdateFirstMomentRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.firstMomentTracking.FirstMomentResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.firstMomentTracking.FirstMomentTrackingListResponse;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public interface FirstMomentTrackingService {

    FirstMomentResponse createFirstMoment(CreateFirstMomentRequest request, MultipartFile photoFile);

    FirstMomentResponse updateFirstMoment(Long id, UpdateFirstMomentRequest request, MultipartFile photoFile);

    FirstMomentResponse getFirstMomentById(Long id);

    FirstMomentTrackingListResponse getFirstMomentsByBabyId(Long babyId);

    void deleteFirstMoment(Long id);
}
