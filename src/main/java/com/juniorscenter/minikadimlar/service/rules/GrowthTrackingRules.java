package com.juniorscenter.minikadimlar.service.rules;

import com.juniorscenter.minikadimlar.core.crosscuttingconcerns.exceptions.types.NotFoundException;
import com.juniorscenter.minikadimlar.repository.HeightRecordRepository;
import com.juniorscenter.minikadimlar.repository.WeightRecordRepository;
import com.juniorscenter.minikadimlar.repository.HeadCircumferenceRecordRepository;
import com.juniorscenter.minikadimlar.core.crosscuttingconcerns.exceptions.types.BusinessException;
import com.juniorscenter.minikadimlar.entity.HeightRecord;
import com.juniorscenter.minikadimlar.entity.WeightRecord;
import com.juniorscenter.minikadimlar.entity.HeadCircumferenceRecord;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;

@Service
public class GrowthTrackingRules {
    private final MessageSource messageSource;
    private final HeightRecordRepository heightRecordRepository;
    private final WeightRecordRepository weightRecordRepository;
    private final HeadCircumferenceRecordRepository headCircumferenceRecordRepository;


    public GrowthTrackingRules(MessageSource messageSource,
                               HeightRecordRepository heightRecordRepository,
                               WeightRecordRepository weightRecordRepository,
                               HeadCircumferenceRecordRepository headCircumferenceRecordRepository) {
        this.messageSource = messageSource;
        this.heightRecordRepository = heightRecordRepository;
        this.weightRecordRepository = weightRecordRepository;
        this.headCircumferenceRecordRepository = headCircumferenceRecordRepository;
    }

    public void checkIfBabyHasWeightRecords(Long babyId){
        boolean exists = weightRecordRepository.existsByBabyId(babyId);
        if(!exists){
            throw new BusinessException(msg("growthTracking.weight.notFoundForBaby"));
        }
    }

    public void checkIfBabyHasHeightRecords(Long babyId){
        boolean exists = heightRecordRepository.existsByBabyId(babyId);
        if(!exists){
            throw new BusinessException(msg("growthTracking.height.notFoundForBaby"));
        }
    }

    public void checkIfBabyHasHeadCircumferenceRecords(Long babyId){
        boolean exists = headCircumferenceRecordRepository.existsByBabyId(babyId);
        if(!exists){
            throw new BusinessException(msg("growthTracking.head.notFoundForBaby"));
        }
    }

    public HeightRecord checkIfHeightRecordExists(Long id) {
        return heightRecordRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(msg("growthTracking.height.notFound")));
    }

    public WeightRecord checkIfWeightRecordExists(Long id) {
        return weightRecordRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(msg("growthTracking.weight.notFound")));
    }

    public HeadCircumferenceRecord checkIfHeadCircumferenceRecordExists(Long id) {
        return headCircumferenceRecordRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(msg("growthTracking.head.notFound")));
    }

    public void checkIfDateIsNotInFuture(java.time.Instant date) {
        // Mobil saat dilimi farkı (örn. yerel saatin "Z" ile gönderilmesi) kayıtları reddetmesin diye
        // 1 günlük tolerans; sadece açıkça ileri bir tarih engellenir.
        if (date != null && date.isAfter(java.time.Instant.now().plus(java.time.Duration.ofDays(1)))) {
            throw new BusinessException(msg("growthTracking.futureDateNotAllowed"));
        }
    }

    private String msg(String key) {
        return messageSource.getMessage(key, null, LocaleContextHolder.getLocale());}
}
