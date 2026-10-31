package com.juniorscenter.minikadimlar.service.rules;

import com.juniorscenter.minikadimlar.core.crosscuttingconcerns.exceptions.types.BusinessException;
import com.juniorscenter.minikadimlar.core.crosscuttingconcerns.exceptions.types.NotFoundException;
import com.juniorscenter.minikadimlar.entity.BottleFeedingTracking;
import com.juniorscenter.minikadimlar.entity.BreastFeedingTracking;
import com.juniorscenter.minikadimlar.entity.NutritionTracking;
import com.juniorscenter.minikadimlar.repository.NutritionTrackingRepository;
import com.juniorscenter.minikadimlar.service.dtos.responses.nutritionTracking.NutritionTrackingResponse;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@Service
public class NutritionTrackingRules {
    /**
     * Bitirilmemiş (endedAt = null) bir emzirme kaydı en fazla bu kadar süre "devam ediyor" sayılır.
     * Uygulama kapanıp kayıt bitirilmezse, eski açık kayıt sonraki tüm beslenme girişlerini
     * sonsuza kadar engellemesin ve listede günlerce uzamasın diye.
     */
    public static final Duration OPEN_BREAST_MAX_DURATION = Duration.ofHours(3);
    private final NutritionTrackingRepository nutritionTrackingRepository;
    private final MessageSource messageSource;


    public NutritionTrackingRules(NutritionTrackingRepository nutritionTrackingRepository, MessageSource messageSource) {
        this.nutritionTrackingRepository = nutritionTrackingRepository;
        this.messageSource = messageSource;
    }


    public void checkIfEndDateAfterStartDate(Date startedAt, Date endedAt){
        if (startedAt == null || endedAt == null) {
            return;
        }
        if (endedAt.getTime() < startedAt.getTime()) {
            throw new BusinessException(msg("nutritionTracking.end.before.start"));
        }
    }

    public NutritionTracking checkIfNutritionTrackingExists(Long id){
        return nutritionTrackingRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(msg("nutritionTracking.notFound")));
    }

    public void checkIfBabyHasNutritionRecords(Long babyId) {
        boolean exists = nutritionTrackingRepository.existsByBabyId(babyId);
        if (!exists) {
            throw new BusinessException(msg("nutritionTracking.notFoundForBaby"));
        }
    }

    public List<NutritionTrackingResponse> clipSessionsToDay(List<NutritionTracking> items, Date startOfDay, Date endOfDay) {
        return items.stream()
                .map(it -> {
                    if (it instanceof BreastFeedingTracking b) {
                        Date s = b.getStartedAt();
                        Date e = b.getEndedAt() != null ? b.getEndedAt() : Date.from(effectiveOpenEnd(s.toInstant()));

                        Date overlapStart = s.after(startOfDay) ? s : startOfDay;
                        Date overlapEnd = e.before(endOfDay) ? e : endOfDay;

                        if (overlapStart.before(overlapEnd)) {
                            long minutes = (overlapEnd.getTime() - overlapStart.getTime()) / (1000 * 60);
                            return new NutritionTrackingResponse(
                                    b.getId(),
                                    "BREAST",
                                    overlapStart.toInstant(),
                                    overlapEnd.toInstant(),
                                    minutes,
                                    null,
                                    b.getSide()
                            );
                        }
                        return null;
                    } else if (it instanceof BottleFeedingTracking bt) {
                        Date s = bt.getStartedAt();
                        if (!s.before(startOfDay) && !s.after(endOfDay)) {
                            return new NutritionTrackingResponse(
                                    bt.getId(),
                                    "BOTTLE",
                                    s.toInstant(),
                                    bt.getEndedAt() != null ? bt.getEndedAt().toInstant() : null,
                                    null,
                                    bt.getAmountMl(),
                                    null
                            );
                        }
                        return null;
                    }
                    return null;
                })
                .filter(Objects::nonNull)
                .toList();
    }

    public Long computeTotalBreastMinutes(List<NutritionTrackingResponse> responses) {
        if (responses == null) return 0L;
        long total = 0L;
        for (NutritionTrackingResponse r : responses) {
            if (r == null) continue;
            if ("BREAST".equals(r.type()) && r.durationMinutes() != null) {
                total += r.durationMinutes();
            }
        }
        return total;
    }

    public void checkIfNoNutritionRecordsForDate(List<NutritionTrackingResponse> sessionsForDay) {
        if (sessionsForDay == null || sessionsForDay.isEmpty()) {
            throw new BusinessException(msg("nutritionTracking.noRecordsForDate"));
        }
    }

    public void ensureNoActiveBreastForBaby(Long babyId) {
        boolean activeExists = nutritionTrackingRepository.findByBabyId(babyId).stream()
                .anyMatch(t -> t instanceof BreastFeedingTracking
                        && t.getEndedAt() == null
                        && t.getStartedAt() != null
                        && !isStaleOpenSession(t.getStartedAt().toInstant()));
        if (activeExists) {
            throw new BusinessException(msg("nutritionTracking.breast.active.exists"));
        }
    }

    public void ensureNoOverlappingNutrition(Long babyId, Date startedAt, Date endedAt) {
        Instant s = startedAt != null ? startedAt.toInstant() : null;
        Instant e = endedAt != null ? endedAt.toInstant() : null;
        ensureNoOverlappingNutrition(babyId, s, e);
    }

    public void ensureNoOverlappingNutrition(Long babyId, Instant startedAt, Instant endedAt) {
        if (babyId == null || startedAt == null) return;

        Instant newEnd = endedAt != null ? endedAt : startedAt;
        List<NutritionTracking> existing = nutritionTrackingRepository.findByBabyId(babyId);

        for (NutritionTracking t : existing) {
            if (t == null || t.getStartedAt() == null) continue;
            Instant sStart = t.getStartedAt().toInstant();
            Instant sEnd;

            if (t instanceof BreastFeedingTracking b) {
                sEnd = (b.getEndedAt() != null) ? b.getEndedAt().toInstant() : effectiveOpenEnd(sStart);
            } else {
                sEnd = sStart;
            }

            boolean overlaps = startedAt.isBefore(sEnd) && newEnd.isAfter(sStart);
            boolean sameInstant = startedAt.equals(sStart);
            if (overlaps || sameInstant) {
                throw new BusinessException(msg("nutritionTracking.overlap"));
            }
        }
    }

    public void ensureBreastNotAlreadyEnded(BreastFeedingTracking entity) {
        if (entity.getEndedAt() != null) {
            throw new BusinessException(msg("nutritionTracking.breast.alreadyEnded"));
        }
    }


    /** Açık emzirme kaydının etkin bitişi: şu an, ama başlangıçtan en fazla OPEN_BREAST_MAX_DURATION sonrası. */
    public Instant effectiveOpenEnd(Instant startedAt) {
        Instant cap = startedAt.plus(OPEN_BREAST_MAX_DURATION);
        Instant now = Instant.now();
        Instant end = now.isBefore(cap) ? now : cap;
        return end.isBefore(startedAt) ? startedAt : end;
    }

    /** Başlangıcının üzerinden OPEN_BREAST_MAX_DURATION geçmiş açık kayıt artık aktif sayılmaz. */
    public boolean isStaleOpenSession(Instant startedAt) {
        return Instant.now().isAfter(startedAt.plus(OPEN_BREAST_MAX_DURATION));
    }

    private String msg(String key) {
        return messageSource.getMessage(key, null, LocaleContextHolder.getLocale());
    }
}
