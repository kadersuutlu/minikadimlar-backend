package com.juniorscenter.minikadimlar.service.concretes;

import com.juniorscenter.minikadimlar.core.utils.AppTime;
import com.juniorscenter.minikadimlar.entity.*;
import com.juniorscenter.minikadimlar.entity.enums.EventType;
import com.juniorscenter.minikadimlar.repository.*;
import com.juniorscenter.minikadimlar.service.abstracts.CalendarService;
import com.juniorscenter.minikadimlar.service.dtos.responses.calendar.CalendarCategory;
import com.juniorscenter.minikadimlar.service.dtos.responses.calendar.CalendarDayResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.calendar.CalendarEventDetail;
import com.juniorscenter.minikadimlar.service.dtos.responses.calendar.CalendarItem;
import com.juniorscenter.minikadimlar.service.rules.BabyBusinessRules;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class CalendarServiceImpl implements CalendarService {
    private final EventRepository eventRepository;
    private final DiaperTrackingRepository diaperRepository;
    private final NutritionTrackingRepository nutritionRepository;
    private final SleepTrackingRepository sleepRepository;
    private final HeightRecordRepository heightRepository;
    private final WeightRecordRepository weightRepository;
    private final HeadCircumferenceRecordRepository headCircRepository;
    private final HealthTrackingRepository healthRepository;
    private final FirstMomentTrackingRepository firstMomentRepository;
    private final BabyBusinessRules babyBusinessRules;
    private final MessageSource messageSource;

    public CalendarServiceImpl(EventRepository eventRepository,
                               DiaperTrackingRepository diaperRepository,
                               NutritionTrackingRepository nutritionRepository,
                               SleepTrackingRepository sleepRepository,
                               HeightRecordRepository heightRepository,
                               WeightRecordRepository weightRepository,
                               HeadCircumferenceRecordRepository headCircRepository,
                               HealthTrackingRepository healthRepository,
                               FirstMomentTrackingRepository firstMomentRepository,
                               BabyBusinessRules babyBusinessRules,
                               MessageSource messageSource) {
        this.eventRepository = eventRepository;
        this.diaperRepository = diaperRepository;
        this.nutritionRepository = nutritionRepository;
        this.sleepRepository = sleepRepository;
        this.heightRepository = heightRepository;
        this.weightRepository = weightRepository;
        this.headCircRepository = headCircRepository;
        this.healthRepository = healthRepository;
        this.firstMomentRepository = firstMomentRepository;
        this.babyBusinessRules = babyBusinessRules;
        this.messageSource = messageSource;
    }

    @Override
    public CalendarDayResponse getDay(Long babyId, Date date) {
        babyBusinessRules.checkOwnershipByBabyId(babyId);
        ZoneId zone = AppTime.ZONE;
        ZonedDateTime startZdt = date.toInstant().atZone(zone).toLocalDate().atStartOfDay(zone);
        ZonedDateTime endZdt = startZdt.plusDays(1).minusNanos(1);
        Date startOfDay = Date.from(startZdt.toInstant());
        Date endOfDay = Date.from(endZdt.toInstant());

        List<CalendarItem> items = new ArrayList<>();

        List<Event> reminders = eventRepository.findByBabyIdAndEventTypeAndDateBetween(babyId, EventType.REMINDER, startOfDay, endOfDay);
        if (!reminders.isEmpty()) {
            DateTimeFormatter timeFmt = DateTimeFormatter.ofPattern(msg("calendar.timePattern"));
            List<String> lines = new ArrayList<>();
            for (Event e : reminders) {
                lines.add(msg("calendar.reminder.prefix") + nullSafe(e.getTitle()));
                lines.add(formatTime(e.getDate(), zone, timeFmt));
            }
            List<CalendarEventDetail> events = reminders.stream()
                    .map(e -> new CalendarEventDetail(e.getId(), e.getEventType(), e.getTitle(), e.getNotes(), e.getDate()))
                    .collect(Collectors.toList());
            items.add(new CalendarItem(CalendarCategory.REMINDER, lines, events));
        }

        List<Event> appointments = eventRepository.findByBabyIdAndEventTypeAndDateBetween(babyId, EventType.APPOINTMENT, startOfDay, endOfDay);
        if (!appointments.isEmpty()) {
            DateTimeFormatter timeFmt = DateTimeFormatter.ofPattern(msg("calendar.timePattern"));
            List<String> lines = new ArrayList<>();
            for (Event e : appointments) {
                lines.add(nullSafe(e.getTitle()));
                lines.add(formatTime(e.getDate(), zone, timeFmt));
            }
            List<CalendarEventDetail> events = appointments.stream()
                    .map(e -> new CalendarEventDetail(e.getId(), e.getEventType(), e.getTitle(), e.getNotes(), e.getDate()))
                    .collect(Collectors.toList());
            items.add(new CalendarItem(CalendarCategory.APPOINTMENT, lines, events));
        }

        List<DiaperTracking> diapers = diaperRepository.findByBabyIdAndDateBetween(babyId, startOfDay, endOfDay);
        if (!diapers.isEmpty()) {
            int count = diapers.size();
            items.add(new CalendarItem(CalendarCategory.DIAPER, List.of(
                    msg("calendar.diaper.title"),
                    count + " " + msg("calendar.diaper.line.countSuffix")
            ), null));
        }

        List<NutritionTracking> nutritions = nutritionRepository.findByBabyIdAndStartedAtBetween(babyId, startOfDay, endOfDay);
        if (!nutritions.isEmpty()) {
            int totalMinutes = nutritions.stream()
                    .filter(n -> n instanceof BreastFeedingTracking)
                    .map(n -> (BreastFeedingTracking) n)
                    .map(BreastFeedingTracking::getDurationMinutes)
                    .filter(Objects::nonNull)
                    .mapToInt(Integer::intValue)
                    .sum();

            int totalMl = nutritions.stream()
                    .filter(n -> n instanceof BottleFeedingTracking)
                    .map(n -> (BottleFeedingTracking) n)
                    .map(BottleFeedingTracking::getAmountMl)
                    .filter(Objects::nonNull)
                    .mapToInt(Integer::intValue)
                    .sum();

            List<String> lines = new ArrayList<>();
            lines.add(msg("calendar.nutrition.title"));
            if (totalMinutes > 0) lines.add(msg("calendar.nutrition.breast.prefix") + totalMinutes + " " + msg("calendar.nutrition.breast.suffix").trim());
            if (totalMl > 0) lines.add(msg("calendar.nutrition.bottle.prefix") + totalMl + " " + msg("calendar.nutrition.bottle.suffix").trim());
            if (lines.size() > 1) items.add(new CalendarItem(CalendarCategory.NUTRITION, lines, null));
        }

        List<SleepTracking> sleeps = sleepRepository.findByBabyIdAndStartedAtBetween(babyId, startOfDay, endOfDay);
        if (!sleeps.isEmpty()) {
            long totalMillis = sleeps.stream()
                    .map(s -> durationMillis(s.getStartedAt(), effectiveSleepEnd(s)))
                    .filter(Objects::nonNull)
                    .mapToLong(Long::longValue)
                    .sum();
            String pretty = prettyDuration(totalMillis);
            items.add(new CalendarItem(CalendarCategory.SLEEP, List.of(
                    msg("calendar.sleep.title"),
                    msg("calendar.sleep.prefix") + pretty + " " + msg("calendar.sleep.suffix").trim()
            ), null));
        }

        List<String> growthLines = new ArrayList<>();
        List<WeightRecord> weights = weightRepository.findByBabyIdAndWeightDateBetween(babyId, startOfDay, endOfDay);
        if (!weights.isEmpty()) {
            WeightRecord w = weights.stream().max(Comparator.comparing(WeightRecord::getWeightDate)).orElse(null);
            if (w != null) growthLines.add(msg("calendar.growth.weight", w.getWeight()));
        }
        List<HeightRecord> heights = heightRepository.findByBabyIdAndHeightDateBetween(babyId, startOfDay, endOfDay);
        if (!heights.isEmpty()) {
            HeightRecord h = heights.stream().max(Comparator.comparing(HeightRecord::getHeightDate)).orElse(null);
            if (h != null) growthLines.add(msg("calendar.growth.height", h.getHeight()));
        }
        List<HeadCircumferenceRecord> heads = headCircRepository.findByBabyIdAndHeadCircumferenceDateBetween(babyId, startOfDay, endOfDay);
        if (!heads.isEmpty()) {
            HeadCircumferenceRecord hc = heads.stream().max(Comparator.comparing(HeadCircumferenceRecord::getHeadCircumferenceDate)).orElse(null);
            if (hc != null) growthLines.add(msg("calendar.growth.head", hc.getHeadCircumference()));
        }
        if (!growthLines.isEmpty()) {
            List<String> lines = new ArrayList<>();
            lines.add(msg("calendar.growth.title"));
            lines.addAll(growthLines);
            items.add(new CalendarItem(CalendarCategory.GROWTH, lines, null));
        }

        List<HealthTracking> health = healthRepository.findByBabyIdAndRecordTimeBetween(babyId, startOfDay, endOfDay);
        if (!health.isEmpty()) {
            List<String> lines = new ArrayList<>();
            lines.add(msg("calendar.health.title"));
            for (HealthTracking ht : health) {
                String categoryName = ht.getCategory() != null ? nullSafe(ht.getCategory().getName()) : "";
                String line = mapHealthCategoryToLine(categoryName);
                lines.add(line);
            }
            items.add(new CalendarItem(CalendarCategory.HEALTH, lines, null));
        }

        java.time.LocalDate localDate = date.toInstant().atZone(zone).toLocalDate();
        List<FirstMomentTracking> moments = firstMomentRepository.findByBabyIdAndDateOrderByDateDesc(babyId, localDate);
        if (!moments.isEmpty()) {
            List<String> lines = new ArrayList<>();
            lines.add(msg("calendar.first.title"));
            lines.addAll(moments.stream().map(m -> nullSafe(m.getTitle())).collect(Collectors.toList()));
            items.add(new CalendarItem(CalendarCategory.FIRST_MOMENT, lines, null));
        }

        if (items.isEmpty()) {
            return new CalendarDayResponse(babyId, Date.from(startZdt.toInstant()), List.of());
        }

        items = items.stream()
                .sorted(Comparator.comparingInt(i -> sortKey((CalendarItem) i)))
                .collect(Collectors.toList());

        return new CalendarDayResponse(babyId, Date.from(startZdt.toInstant()), items);
    }

    private int sortKey(CalendarItem i) {
        return switch (i.category()) {
            case REMINDER -> 0;
            case APPOINTMENT -> 1;
            default -> 2;
        };
    }

    private String formatTime(Date d, ZoneId zone, DateTimeFormatter fmt) {
        return d.toInstant().atZone(zone).toLocalTime().format(fmt);
    }

    private String nullSafe(String s) { return s == null ? "" : s; }

    /**
     * Bitirilmemiş uyku için o ana kadarki süre hesaplanır (en fazla SleepTrackingRules.MAX_SLEEP_DURATION).
     * Önceden bitiş saati olmayan uyku takvimde "0 dk" görünüyordu.
     */
    private Date effectiveSleepEnd(SleepTracking s) {
        if (s.getEndedAt() != null || s.getStartedAt() == null) return s.getEndedAt();
        java.time.Instant start = s.getStartedAt().toInstant();
        java.time.Instant cap = start.plus(com.juniorscenter.minikadimlar.service.rules.SleepTrackingRules.MAX_SLEEP_DURATION);
        java.time.Instant now = java.time.Instant.now();
        return Date.from(now.isBefore(cap) ? now : cap);
    }

    private Long durationMillis(Date start, Date end) {
        if (start == null || end == null) return 0L;
        long diff = end.getTime() - start.getTime();
        return Math.max(diff, 0);
        }

    private String prettyDuration(long millis) {
        long minutes = millis / (1000 * 60);
        long hours = minutes / 60;
        long mins = minutes % 60;
        String hUnit = msg("calendar.duration.hourSuffix");
        String mUnit = msg("calendar.duration.minSuffix");
        if (hours > 0) return hours + " " + hUnit + " " + mins + " " + mUnit;
        return mins + " " + mUnit;
    }

    private String mapHealthCategoryToLine(String name) {
        String n = name == null ? "" : name.toLowerCase(Locale.ROOT);
        if (n.contains("diş") || n.contains("tooth")) return msg("calendar.health.tooth");
        if (n.contains("ateş") || n.contains("ates") || n.contains("fever")) return msg("calendar.health.fever");
        if (n.contains("aşı") || n.contains("asi") || n.contains("vaccine")) return msg("calendar.health.vaccine");
        if (n.contains("ilaç") || n.contains("ilac") || n.contains("medicine")) return msg("calendar.health.medicine");
        return name;
    }

    private String msg(String key) {
        return messageSource.getMessage(key, null, LocaleContextHolder.getLocale());
    }

    private String msg(String key, Object... args) {
        return messageSource.getMessage(key, args, LocaleContextHolder.getLocale());
    }
}
