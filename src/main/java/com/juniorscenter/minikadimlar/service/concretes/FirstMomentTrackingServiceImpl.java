package com.juniorscenter.minikadimlar.service.concretes;

import com.juniorscenter.minikadimlar.core.crosscuttingconcerns.anatations.OwnsBaby;
import com.juniorscenter.minikadimlar.core.crosscuttingconcerns.exceptions.types.AuthorizationException;
import com.juniorscenter.minikadimlar.entity.FirstMomentTracking;
import com.juniorscenter.minikadimlar.entity.User;
import com.juniorscenter.minikadimlar.repository.FirstMomentTrackingRepository;
import com.juniorscenter.minikadimlar.repository.UserRepository;
import com.juniorscenter.minikadimlar.service.abstracts.FirstMomentTrackingService;
import com.juniorscenter.minikadimlar.service.dtos.requests.firstMomentTracking.CreateFirstMomentRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.firstMomentTracking.UpdateFirstMomentRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.firstMomentTracking.FirstMomentResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.firstMomentTracking.FirstMomentTrackingListResponse;
import com.juniorscenter.minikadimlar.service.mappers.FirstMomentTrackingMapper;
import com.juniorscenter.minikadimlar.service.rules.BabyBusinessRules;
import com.juniorscenter.minikadimlar.service.rules.FirstMomentTrackingRules;
import com.juniorscenter.minikadimlar.core.file.FileHelper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
public class FirstMomentTrackingServiceImpl implements FirstMomentTrackingService {

    private final FirstMomentTrackingRepository repository;
    private final FirstMomentTrackingMapper mapper;
    private final FirstMomentTrackingRules rules;
    private final BabyBusinessRules babyBusinessRules;
    private final UserRepository userRepository;
    private final MessageSource messageSource;
    private final FileHelper fileHelper;

    public FirstMomentTrackingServiceImpl(
            FirstMomentTrackingRepository repository,
            FirstMomentTrackingMapper mapper,
            FirstMomentTrackingRules rules,
            BabyBusinessRules babyBusinessRules,
            UserRepository userRepository, MessageSource messageSource,
            @Value("${file.upload-dir:uploads}") String uploadDir) {
        this.repository = repository;
        this.mapper = mapper;
        this.rules = rules;
        this.babyBusinessRules = babyBusinessRules;
        this.userRepository = userRepository;
        this.messageSource = messageSource;
        this.fileHelper = new FileHelper(uploadDir);
    }

    @Override
    public FirstMomentResponse createFirstMoment(CreateFirstMomentRequest request, MultipartFile photoFile) {

        var baby = babyBusinessRules.checkOwnershipByBabyId(request.babyId());

        FirstMomentTracking entity = mapper.fromCreateRequest(request);
        entity.setBaby(baby);

        if (photoFile != null && !photoFile.isEmpty()) {
            String fileName = fileHelper.saveFile(photoFile);
            entity.setPhoto(fileName);
        }

        FirstMomentTracking saved = repository.save(entity);
        return mapper.toResponse(saved);
    }

    @Override
    public FirstMomentResponse updateFirstMoment(Long id, UpdateFirstMomentRequest request, MultipartFile photoFile) {

        FirstMomentTracking entity = rules.checkIfFirstMomentExists(id);


        babyBusinessRules.checkOwnershipOfBaby(entity.getBaby());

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

        babyBusinessRules.checkOwnershipByBabyId(babyId);

        List<FirstMomentTracking> entities = repository.findByBabyIdOrderByDateDesc(babyId);
        List<FirstMomentResponse> responses = mapper.toResponseList(entities);

        return new FirstMomentTrackingListResponse(babyId, responses);
    }


    private String msg(String key) {
        return messageSource.getMessage(key, null, LocaleContextHolder.getLocale());
    }

}
