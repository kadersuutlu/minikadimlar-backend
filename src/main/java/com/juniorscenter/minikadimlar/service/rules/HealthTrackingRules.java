package com.juniorscenter.minikadimlar.service.rules;

import com.juniorscenter.minikadimlar.core.crosscuttingconcerns.exceptions.types.BusinessException;
import com.juniorscenter.minikadimlar.core.crosscuttingconcerns.exceptions.types.NotFoundException;
import com.juniorscenter.minikadimlar.entity.HealthCategory;
import com.juniorscenter.minikadimlar.entity.HealthTracking;
import com.juniorscenter.minikadimlar.repository.HealthTrackingRepository;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;

@Service
public class HealthTrackingRules {
    private final MessageSource messageSource;
    private final HealthTrackingRepository healthRecordRepository;
    private final HealthCategoryRules healthCategoryRules;

    public HealthTrackingRules(MessageSource messageSource,
                               HealthTrackingRepository healthRecordRepository,
                               HealthCategoryRules healthCategoryRules) {
        this.messageSource = messageSource;
        this.healthRecordRepository = healthRecordRepository;
        this.healthCategoryRules = healthCategoryRules;
    }

    public void checkIfBabyHasHealthTrackingRecords(Long babyId){
        boolean exists = healthRecordRepository.existsByBabyId(babyId);
        if (!exists) throw new BusinessException(msg("healthTracking.notFoundForBaby"));
    }

    public void checkIfBabyHasHealthTrackingRecordsByCategory(Long babyId, String categoryName){
        HealthCategory category = healthCategoryRules.getCategoryByNameOrThrow(categoryName);
        boolean hasAny = !healthRecordRepository.findByBabyIdAndCategoryId(babyId, category.getId()).isEmpty();
        if(!hasAny) throw new BusinessException(msg("healthTracking.category.notFoundForBaby"));
    }

    public HealthTracking checkIfHealthTrackingExists(Long id) {
        return healthRecordRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(msg("healthTracking.notFound")));
    }


    private String msg(String key) {
        return messageSource.getMessage(key, null, LocaleContextHolder.getLocale());}
}
