package com.juniorscenter.minikadimlar.service.rules;

import com.juniorscenter.minikadimlar.core.crosscuttingconcerns.exceptions.types.BusinessException;
import com.juniorscenter.minikadimlar.core.crosscuttingconcerns.exceptions.types.NotFoundException;
import com.juniorscenter.minikadimlar.entity.Baby;
import com.juniorscenter.minikadimlar.entity.FirstMomentTracking;
import com.juniorscenter.minikadimlar.repository.BabyRepository;
import com.juniorscenter.minikadimlar.repository.FirstMomentTrackingRepository;
import com.juniorscenter.minikadimlar.service.dtos.responses.firstMomentTracking.FirstMomentResponse;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FirstMomentTrackingRules {

    private final MessageSource messageSource;
    private final FirstMomentTrackingRepository firstMomentTrackingRepository;
    private  final BabyRepository babyRepository;

    public FirstMomentTrackingRules(MessageSource messageSource,
                                    FirstMomentTrackingRepository firstMomentTrackingRepository, BabyRepository babyRepository) {
        this.messageSource = messageSource;
        this.firstMomentTrackingRepository = firstMomentTrackingRepository;
        this.babyRepository = babyRepository;
    }

    public FirstMomentTracking checkIfFirstMomentExists(Long id) {
        return firstMomentTrackingRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(msg("firstMoment.notFound")));
    }

    public void checkIfNoFirstMomentsForBaby(List<FirstMomentResponse> moments) {
        if (moments == null || moments.isEmpty()) {
            throw new BusinessException(msg("firstMoment.noRecordsForBaby"));
        }
    }


    private String msg(String key) {
        return messageSource.getMessage(key, null, LocaleContextHolder.getLocale());
    }
}
