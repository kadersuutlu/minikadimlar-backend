package com.juniorscenter.minikadimlar.service.concretes;

import com.juniorscenter.minikadimlar.core.file.FileHelper;
import com.juniorscenter.minikadimlar.entity.FirstMomentTracking;
import com.juniorscenter.minikadimlar.repository.FirstMomentTrackingRepository;
import com.juniorscenter.minikadimlar.service.abstracts.FirstMomentTrackingService;
import com.juniorscenter.minikadimlar.service.dtos.requests.firstMomentTracking.CreateFirstMomentRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.firstMomentTracking.UpdateFirstMomentRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.firstMomentTracking.FirstMomentResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.firstMomentTracking.FirstMomentTrackingListResponse;
import com.juniorscenter.minikadimlar.service.mappers.FirstMomentTrackingMapper;
import com.juniorscenter.minikadimlar.service.rules.BabyBusinessRules;
import com.juniorscenter.minikadimlar.service.rules.FirstMomentTrackingRules;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
public class FirstMomentTrackingServiceImpl implements FirstMomentTrackingService {

    private final FirstMomentTrackingRepository repository;
    private final FirstMomentTrackingMapper mapper;
    private final FirstMomentTrackingRules rules;
    private final BabyBusinessRules babyBusinessRules;
    private final FileHelper fileHelper;

    public FirstMomentTrackingServiceImpl(FirstMomentTrackingRepository repository,
                                          FirstMomentTrackingMapper mapper,
                                          FirstMomentTrackingRules rules,
                                          BabyBusinessRules babyBusinessRules,
                                          @Value("${file.upload-dir:uploads}") String uploadDir) {
        this.repository = repository;
        this.mapper = mapper;
        this.rules = rules;
        this.babyBusinessRules = babyBusinessRules;
        this.fileHelper = new FileHelper(uploadDir);
    }

    @Override
    public FirstMomentResponse createFirstMoment(CreateFirstMomentRequest request, MultipartFile photoFile) {
        babyBusinessRules.checkIfBabyExists(request.babyId());

        FirstMomentTracking entity = mapper.fromCreateRequest(request);

        if (photoFile != null && !photoFile.isEmpty()) {
            String fileName = fileHelper.saveFile(photoFile);
            entity.setPhoto(fileName);
        }

        FirstMomentTracking saved = repository.save(entity);

        return mapper.toResponse(saved);
    }

    @Override
    public FirstMomentResponse updateFirstMoment(Long id, UpdateFirstMomentRequest request, MultipartFile photoFile) {
        babyBusinessRules.checkIfBabyExists(request.babyId());
        FirstMomentTracking entity = rules.checkIfFirstMomentExists(id);

        if (photoFile != null && !photoFile.isEmpty()) {
            if (entity.getPhoto() != null && !entity.getPhoto().isEmpty()) {
                fileHelper.deleteFile(entity.getPhoto());
            }
            String fileName = fileHelper.saveFile(photoFile);
            entity.setPhoto(fileName);
        }

        mapper.updateFromRequest(request, entity);
        FirstMomentTracking saved = repository.save(entity);

        return mapper.toResponse(saved);
    }

    @Override
    public FirstMomentTrackingListResponse getFirstMomentsByBabyId(Long babyId) {
        babyBusinessRules.checkIfBabyExists(babyId);

        List<FirstMomentTracking> entities = repository.findByBabyIdOrderByDateDesc(babyId);
        List<FirstMomentResponse> responses = mapper.toResponseList(entities);
        rules.checkIfNoFirstMomentsForBaby(responses);

        return new FirstMomentTrackingListResponse(babyId, responses);
    }
}
