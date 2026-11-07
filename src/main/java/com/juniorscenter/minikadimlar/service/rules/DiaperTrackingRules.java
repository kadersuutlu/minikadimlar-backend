package com.juniorscenter.minikadimlar.service.rules;

import com.juniorscenter.minikadimlar.core.crosscuttingconcerns.exceptions.types.BusinessException;
import com.juniorscenter.minikadimlar.core.crosscuttingconcerns.exceptions.types.NotFoundException;
import com.juniorscenter.minikadimlar.entity.DiaperTracking;
import com.juniorscenter.minikadimlar.repository.DiaperTrackingRepository;
import com.juniorscenter.minikadimlar.service.dtos.responses.diaperTracking.DiaperTrackingResponse;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;

import java.time.Instant;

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
                .orElseThrow(() -> new NotFoundException(msg("diaperTracking.notFound")));
    }

    public void checkIfNoDiaperRecordsForDate(java.util.List<DiaperTrackingResponse> sessionsForDay) {
        if (sessionsForDay == null || sessionsForDay.isEmpty()) {
            throw new BusinessException(msg("diaperTracking.noRecordsForDate"));
        }
    }

    public void checkIfDateIsNotInFuture(Instant date) {
        // Telefon saati sunucudan birkaç dakika ileri olabilir; "şimdi" girilen kayıt reddedilmesin diye 5 dk tolerans
        if (date.isAfter(Instant.now().plus(java.time.Duration.ofMinutes(5)))) {
            throw new BusinessException(msg("diaperTracking.futureDateNotAllowed"));
        }
    }



    private String msg(String key) {
        return messageSource.getMessage(key, null, LocaleContextHolder.getLocale());
    }
}