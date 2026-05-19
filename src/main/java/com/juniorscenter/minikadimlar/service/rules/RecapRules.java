package com.juniorscenter.minikadimlar.service.rules;

import com.juniorscenter.minikadimlar.core.crosscuttingconcerns.exceptions.types.BusinessException;
import com.juniorscenter.minikadimlar.entity.SleepTracking;
import com.juniorscenter.minikadimlar.entity.HeightRecord;
import com.juniorscenter.minikadimlar.entity.WeightRecord;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.*;

@Service
public class RecapRules {

    private static final Locale DEFAULT_LOCALE = Locale.forLanguageTag("tr-TR");

    private enum RecapLanguage {
        TR,
        EN
    }

    private final MessageSource messageSource;

    public RecapRules(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    public void checkMonths(Integer months) {
        if (months != null && months < 1) {
            throw new BusinessException(msg("recap.months.invalid"));
        }
    }

    public void ensureBabyOldEnoughForRecap(LocalDateTime babyCreatedAt, int months, ZoneId zone) {
        if (babyCreatedAt == null) {
            return;
        }

        ZoneId resolvedZone = zone == null ? ZoneId.of("Europe/Istanbul") : zone;
        ZonedDateTime availableAt = babyCreatedAt.atZone(resolvedZone).plusMonths(months);
        if (ZonedDateTime.now(resolvedZone).isBefore(availableAt)) {
            throw new BusinessException(msg("recap.notAvailableYet", months));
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

    public long computeTotalSleepMinutes(List<SleepTracking> sleeps, Date winStart, Date winEnd) {
        if (sleeps == null || sleeps.isEmpty()) return 0L;
        long total = 0L;
        for (SleepTracking s : sleeps) {
            Date sessionStart = s.getStartedAt();
            if (sessionStart == null) continue;
            if (s.getEndedAt() == null) continue;
            Date sessionEnd = s.getEndedAt();

            Date overlapStart = sessionStart.after(winStart) ? sessionStart : winStart;
            Date overlapEnd = sessionEnd.before(winEnd) ? sessionEnd : winEnd;
            if (!overlapStart.before(overlapEnd)) continue;

            long minutes = (overlapEnd.getTime() - overlapStart.getTime()) / (1000 * 60);
            if (minutes > 0) total += minutes;
        }
        return total;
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

    public String buildTitle(String babyName, int months) {
        String name = (babyName == null) ? "" : babyName.trim();
        Locale locale = LocaleContextHolder.getLocale();
        RecapLanguage lang = resolveLanguage(locale);
        String suffix = switch (lang) {
            case TR -> genitiveSuffix(name);
            case EN -> englishPossessiveSuffix(name);
        };
        return msg("recap.title", name, suffix, months);
    }

    public String buildSleepText(long sleepDays) {
        Locale locale = LocaleContextHolder.getLocale();
        return msg("recap.sleepText", formatLong(sleepDays, locale));
    }

    public String buildTotalFedText(double totalFedL) {
        Locale locale = LocaleContextHolder.getLocale();
        return msg("recap.totalFedText", formatDouble(totalFedL, locale));
    }

    public String buildTotalFedHourText(double totalFedHour) {
        Locale locale = LocaleContextHolder.getLocale();
        return msg("recap.totalFedHourText", formatDouble(totalFedHour, locale));
    }

    public String buildWeightGainText(double weightGainKg) {
        Locale locale = LocaleContextHolder.getLocale();
        return msg("recap.weightGainText", formatDouble(weightGainKg, locale));
    }

    public String buildHeightGainText(double heightGainCm) {
        Locale locale = LocaleContextHolder.getLocale();
        return msg("recap.heightGainText", formatDouble(heightGainCm, locale));
    }

    private String formatLong(long v, Locale locale) {
        Locale loc = (locale == null) ? DEFAULT_LOCALE : locale;
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(loc);
        DecimalFormat df = new DecimalFormat("#,###", symbols);
        df.setGroupingUsed(true);
        return df.format(v);
    }

    private String formatDouble(double v, Locale locale) {
        Locale loc = (locale == null) ? DEFAULT_LOCALE : locale;
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(loc);

        boolean isInt = Math.rint(v) == v;

        DecimalFormat df = new DecimalFormat(isInt ? "#,###" : "0.0", symbols);
        df.setGroupingUsed(true);

        return df.format(v);
    }

    private RecapLanguage resolveLanguage(Locale locale) {
        if (locale == null) return RecapLanguage.TR;
        String lang = locale.getLanguage();
        if (lang == null) return RecapLanguage.TR;
        if ("tr".equalsIgnoreCase(lang)) return RecapLanguage.TR;
        if ("en".equalsIgnoreCase(lang)) return RecapLanguage.EN;
        return RecapLanguage.TR;
    }

    private String msg(String key, Object... args) {
        return messageSource.getMessage(key, args, LocaleContextHolder.getLocale());
    }

    private String englishPossessiveSuffix(String name) {
        if (name == null) return "'s";
        String trimmed = name.trim();
        if (trimmed.isEmpty()) return "'s";
        char last = Character.toLowerCase(trimmed.charAt(trimmed.length() - 1));
        if (last == 's') return "'";
        return "'s";
    }

    private String genitiveSuffix(String name) {
        if (name == null || name.isBlank()) return "'in";

        String stem = extractSuffixStem(name);
        String lower = stem.toLowerCase(Locale.forLanguageTag("tr-TR"));
        char lastVowel = 0;
        for (int i = lower.length() - 1; i >= 0; i--) {
            char c = lower.charAt(i);
            if (isVowel(c)) {
                lastVowel = c;
                break;
            }
        }

        String harmony;
        if (lastVowel == 'a' || lastVowel == 'ı') harmony = "ın";
        else if (lastVowel == 'e' || lastVowel == 'i') harmony = "in";
        else if (lastVowel == 'o' || lastVowel == 'u') harmony = "un";
        else if (lastVowel == 'ö' || lastVowel == 'ü') harmony = "ün";
        else harmony = "in";

        char lastChar = lower.charAt(lower.length() - 1);
        if (isVowel(lastChar)) {
            return "'n" + harmony;
        }
        return "'" + harmony;
    }

    private String extractSuffixStem(String fullName) {
        String trimmed = fullName.trim();
        if (trimmed.isEmpty()) return trimmed;

        int lastSpace = trimmed.lastIndexOf(' ');
        String lastToken = (lastSpace >= 0) ? trimmed.substring(lastSpace + 1) : trimmed;

        int end = lastToken.length();
        while (end > 0 && !Character.isLetter(lastToken.charAt(end - 1))) {
            end--;
        }
        String cleaned = lastToken.substring(0, end);
        return cleaned.isEmpty() ? lastToken : cleaned;
    }

    private boolean isVowel(char c) {
        return c == 'a' || c == 'e' || c == 'ı' || c == 'i' || c == 'o' || c == 'ö' || c == 'u' || c == 'ü';
    }
}
