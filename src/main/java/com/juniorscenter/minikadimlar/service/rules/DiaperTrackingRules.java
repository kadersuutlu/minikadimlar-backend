package com.juniorscenter.minikadimlar.service.rules;

import com.juniorscenter.minikadimlar.core.crosscuttingconcerns.exceptions.types.BusinessException;
import com.juniorscenter.minikadimlar.entity.DiaperTracking;
import com.juniorscenter.minikadimlar.repository.DiaperTrackingRepository;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;

@Service
public class DiaperTrackingRules {
    private final MessageSource messageSource;
    private final DiaperTrackingRepository diaperTrackingRepository;

    public DiaperTrackingRules(MessageSource messageSource, DiaperTrackingRepository diaperTrackingRepository) {
        this.messageSource = messageSource;
        this.diaperTrackingRepository = diaperTrackingRepository;
    }

    public void checkIfBabyHasDiaperRecords(Long babyId){
        boolean exists = diaperTrackingRepository.existsByBabyId(babyId);
        if(!exists)
            throw new BusinessException(msg("diaperTracking.notFoundForBaby"));
    }

    public DiaperTracking checkIfDiaperTrackingExists(Long id){
        return diaperTrackingRepository.findById(id)
                .orElseThrow(()-> new BusinessException(msg("diaperTracking.notFound")));
    }


    private String msg(String key) {
        return messageSource.getMessage(key, null, LocaleContextHolder.getLocale());
    }
}
