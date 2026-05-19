package com.juniorscenter.minikadimlar.service.concretes;

import com.juniorscenter.minikadimlar.entity.*;
import org.springframework.stereotype.Service;
import com.juniorscenter.minikadimlar.service.abstracts.RecapService;
import com.juniorscenter.minikadimlar.service.dtos.responses.quarterlyRecap.QuarterlyRecapResponse;
import com.juniorscenter.minikadimlar.service.dtos.requests.quarterlyRecap.QuarterlyRecapRequest;
import com.juniorscenter.minikadimlar.repository.SleepTrackingRepository;
import com.juniorscenter.minikadimlar.repository.NutritionTrackingRepository;
import com.juniorscenter.minikadimlar.repository.HeightRecordRepository;
import com.juniorscenter.minikadimlar.repository.WeightRecordRepository;
import com.juniorscenter.minikadimlar.service.rules.BabyBusinessRules;
import com.juniorscenter.minikadimlar.service.rules.RecapRules;
import com.juniorscenter.minikadimlar.service.mappers.RecapMapper;

import java.time.ZoneId;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.util.Date;
import java.util.List;

@Service
public class RecapServiceImpl implements RecapService {
    private static final ZoneId APP_ZONE = ZoneId.of("Europe/Istanbul");

    private final SleepTrackingRepository sleepRepo;
    private final NutritionTrackingRepository nutritionRepo;
    private final HeightRecordRepository heightRepo;
    private final WeightRecordRepository weightRepo;
    private final BabyBusinessRules babyBusinessRules;
    private final RecapRules recapRules;
    private final RecapMapper recapMapper;

    public RecapServiceImpl(
            SleepTrackingRepository sleepRepo,
            NutritionTrackingRepository nutritionRepo,
            HeightRecordRepository heightRepo,
            WeightRecordRepository weightRepo,
            BabyBusinessRules babyBusinessRules,
            RecapRules recapRules,
            RecapMapper recapMapper
    ) {
        this.sleepRepo = sleepRepo;
        this.nutritionRepo = nutritionRepo;
        this.heightRepo = heightRepo;
        this.weightRepo = weightRepo;
        this.babyBusinessRules = babyBusinessRules;
        this.recapRules = recapRules;
        this.recapMapper = recapMapper;
    }

    @Override
    public QuarterlyRecapResponse getQuarterlyRecap(QuarterlyRecapRequest request) {
        var baby = babyBusinessRules.checkOwnershipByBabyId(request.babyId());

        Long babyId = request.babyId();
        Integer months = request.months();

        recapRules.checkMonths(months);

        int m = (months == null) ? 3 : months;
        recapRules.ensureBabyOldEnoughForRecap(baby.getCreatedAt(), m, APP_ZONE);

        ZonedDateTime endZdt = ZonedDateTime.now(APP_ZONE).withHour(23).withMinute(59).withSecond(59).withNano(999_000_000);

        LocalDateTime createdAt = baby.getCreatedAt();
        ZonedDateTime startZdt = (createdAt == null)
                ? endZdt.minusMonths(m).withHour(0).withMinute(0).withSecond(0).withNano(0)
                : createdAt.atZone(APP_ZONE).toLocalDate().atStartOfDay(APP_ZONE);
        Date start = Date.from(startZdt.toInstant());
        Date end = Date.from(endZdt.toInstant());

        List<SleepTracking> sleeps = sleepRepo.findByBabyIdAndStartedAtBetween(babyId, start, end);
        long totalSleepMinutes = recapRules.computeTotalSleepMinutes(sleeps, start, end);
        long sleepDays = totalSleepMinutes / (60L * 24L);

        List<NutritionTracking> nutritions = nutritionRepo.findByBabyIdAndStartedAtBetween(babyId, start, end);
        long totalBottleMl = 0L;
        for (NutritionTracking n : nutritions) {
            if (n instanceof BottleFeedingTracking b) {
                if (b.getAmountMl() != null) totalBottleMl += b.getAmountMl();
            }
        }

        double totalFeedL = totalBottleMl / 1000.0;

        long totalBreastfeedingMinutes = 0L;

        for (NutritionTracking n : nutritions) {
            if (n instanceof BreastFeedingTracking b) {
                if (b.getDurationMinutes() != null) {
                    totalBreastfeedingMinutes += b.getDurationMinutes();
                }
            }
        }

        double totalFedHour = totalBreastfeedingMinutes / 60.0;

        List<WeightRecord> weights = weightRepo.findByBabyIdAndWeightDateBetween(babyId, start, end);
        double weightGain = recapRules.computeGainKg(weights);

        List<HeightRecord> heights = heightRepo.findByBabyIdAndHeightDateBetween(babyId, start, end);
        double heightGain = recapRules.computeGainCm(heights);

        String title = recapRules.buildTitle(baby.getName(), m);
        String sleepText = recapRules.buildSleepText(sleepDays);
        String totalFedText = recapRules.buildTotalFedText(totalFeedL);
        String totalFedHourText = recapRules.buildTotalFedHourText(totalFedHour);
        double weightGainRounded = recapRules.round1(weightGain);
        String weightGainText = recapRules.buildWeightGainText(weightGainRounded);
        double heightGainRounded = recapRules.round1(heightGain);
        String heightGainText = recapRules.buildHeightGainText(heightGainRounded);

        return recapMapper.toRecapResponse(
                babyId,
                title,
                startZdt.toInstant(),
                endZdt.toInstant(),
                sleepDays,
                sleepText,
                totalBottleMl,
                totalFedText,
                totalFedHour,
                totalFedHourText,
                weightGainRounded,
                weightGainText,
                heightGainRounded,
                heightGainText
        );
    }

}
