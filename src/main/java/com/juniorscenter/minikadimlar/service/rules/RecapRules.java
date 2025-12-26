package com.juniorscenter.minikadimlar.service.rules;

import com.juniorscenter.minikadimlar.core.crosscuttingconcerns.exceptions.types.BusinessException;
import com.juniorscenter.minikadimlar.entity.SleepTracking;
import com.juniorscenter.minikadimlar.entity.HeightRecord;
import com.juniorscenter.minikadimlar.entity.WeightRecord;
import org.springframework.stereotype.Service;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.*;

@Service
public class RecapRules {

    public void checkMonths(Integer months) {
        if (months != null && months < 1) {
            throw new BusinessException("getQuarterlyRecap.months: '1' değerinden büyük ya da eşit olmalı");
        }
    }

    public long computeDistinctSleepDays(List<SleepTracking> sleeps, Date winStart, Date winEnd, ZoneId zone) {
        if (sleeps == null || sleeps.isEmpty()) return 0L;
        Set<String> days = new HashSet<>();
        for (SleepTracking s : sleeps) {
            Date start = s.getStartedAt();
            Date end = s.getEndedAt() != null ? s.getEndedAt() : winEnd;
            Date overlapStart = start.after(winStart) ? start : winStart;
            Date overlapEnd = end.before(winEnd) ? end : winEnd;
            if (!overlapStart.before(overlapEnd)) continue;

            ZonedDateTime cur = overlapStart.toInstant().atZone(zone).toLocalDate().atStartOfDay(zone);
            ZonedDateTime lastDayStart = overlapEnd.toInstant().atZone(zone).toLocalDate().atStartOfDay(zone);
            while (!cur.isAfter(lastDayStart)) {
                days.add(cur.toLocalDate().toString());
                cur = cur.plusDays(1);
            }
        }
        return days.size();
    }

    public double computeGainKg(List<WeightRecord> weights){
        if (weights == null || weights.size() < 2) return 0d;
        weights.sort(Comparator.comparing(WeightRecord::getWeightDate));
        Double a = weights.get(0).getWeight();
        Double b = weights.get(weights.size()-1).getWeight();
        return (a == null || b == null) ? 0d : b - a;
    }

    public double computeGainCm(List<HeightRecord> heights){
        if (heights == null || heights.size() < 2) return 0d;
        heights.sort(Comparator.comparing(HeightRecord::getHeightDate));
        Double a = heights.get(0).getHeight();
        Double b = heights.get(heights.size()-1).getHeight();
        return (a == null || b == null) ? 0d : b - a;
    }

    public double round1(double v){
        return Math.round(v * 10.0) / 10.0;
    }
}
