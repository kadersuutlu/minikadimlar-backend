package com.juniorscenter.minikadimlar.service.concretes;

import com.juniorscenter.minikadimlar.entity.*;
import com.juniorscenter.minikadimlar.entity.enums.EventType;
import com.juniorscenter.minikadimlar.repository.*;
import com.juniorscenter.minikadimlar.service.abstracts.PushNotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.WeekFields;
import java.util.Date;
import java.util.List;

@Service
public class EventNotificationScheduler {

    private static final Logger logger = LoggerFactory.getLogger(EventNotificationScheduler.class);
    private static final long DAY_MS = 24L * 60L * 60L * 1000L;

    private final EventRepository eventRepository;
    private final NotificationRepository notificationRepository;
    private final DeviceTokenRepository deviceTokenRepository;
    private final PushNotificationService pushNotificationService;
    private final UserRepository userRepository;
    private  final BabyRepository babyRepository;

    @Value("${notifications.scheduler.lookback-ms:120000}")
    private long lookBackMs;

    @Value("${notifications.scheduler.lookahead-ms:120000}")
    private long lookAheadMs;

    public EventNotificationScheduler(EventRepository eventRepository,
                                      NotificationRepository notificationRepository,
                                      DeviceTokenRepository deviceTokenRepository,
                                      PushNotificationService pushNotificationService,
                                      UserRepository userRepository,
                                      BabyRepository babyRepository) {
        this.eventRepository = eventRepository;
        this.notificationRepository = notificationRepository;
        this.deviceTokenRepository = deviceTokenRepository;
        this.pushNotificationService = pushNotificationService;
        this.userRepository = userRepository;
        this.babyRepository = babyRepository;
    }

    @Scheduled(fixedDelayString = "${notifications.scheduler.fixed-delay-ms:60000}")
    public void run() {
        long nowMs = System.currentTimeMillis();

        Date triggerFrom = new Date(nowMs - lookBackMs);
        Date triggerTo = new Date(nowMs + lookAheadMs);

        long maxOffsetMs = 7L * DAY_MS;
        Date eventFrom = triggerFrom;
        Date eventTo = new Date(triggerTo.getTime() + maxOffsetMs);

        List<Event> due = eventRepository.findByDateBetweenAndEventTypeIn(
                eventFrom,
                eventTo,
                List.of(EventType.APPOINTMENT, EventType.REMINDER)
        );

        for (Event event : due) {
            try {
                if (event == null || event.getId() == null || event.getBaby() == null || event.getBaby().getUser() == null) {
                    continue;
                }

                if (event.getDate() == null) {
                    continue;
                }

                User user = event.getBaby().getUser();

                List<OffsetSpec> specs = List.of(
                        new OffsetSpec("D-7", 7L * DAY_MS),
                        new OffsetSpec("D-2", 2L * DAY_MS),
                        new OffsetSpec("D-1", 1L * DAY_MS),
                        new OffsetSpec("D-0", 0L)
                );

                for (OffsetSpec spec : specs) {
                    long triggerAtMs = event.getDate().getTime() - spec.offsetMs;
                    if (triggerAtMs < triggerFrom.getTime() || triggerAtMs > triggerTo.getTime()) {
                        continue;
                    }

                    String prefix = buildPrefix(event.getEventType(), spec.key);
                    String title = prefix + " - " + nullSafe(event.getTitle());

                    Notification notification = new Notification();
                    notification.setUser(user);
                    notification.setTitle(title);
                    notification.setBody(buildBody(event));
                    notification.setType(event.getEventType() != null ? event.getEventType().name() : null);
                    notification.setData(buildData(event));
                    notification.setSourceType("EVENT");
                    notification.setSourceId(event.getId());
                    notification.setSourceKey(spec.key);
                    notification.setRead(false);

                    boolean inserted;
                    try {
                        notificationRepository.save(notification);
                        inserted = true;
                    } catch (DataIntegrityViolationException ex) {
                        inserted = false;
                        logger.debug("Notification already exists or could not be inserted for eventId={}, sourceKey={}", event.getId(), spec.key, ex);
                    }

                    if (!inserted) {
                        continue;
                    }

                    List<DeviceToken> tokens = deviceTokenRepository.findByUser_IdAndActiveTrue(user.getId());
                    List<String> playerIds = tokens.stream().map(DeviceToken::getToken).toList();
                    if (playerIds.isEmpty()) {
                        logger.info("Skipping push for event notification id={} because userId={} has no active device token", notification.getId(), user.getId());
                        continue;
                    }

                    pushNotificationService.sendToPlayerIds(playerIds, notification.getTitle(), notification.getBody(), notification.getData());
                }
            } catch (Exception ex) {
                Long eventId = event != null ? event.getId() : null;
                logger.error("Failed to process event notification. eventId={}", eventId, ex);
            }
        }
    }

    @Scheduled(cron = "0 0 9 ? * MON", zone = "Europe/Istanbul")
    public void sendWeeklyMonday09() {
        sendWeeklyNudge("MON_09", "Bebeğinin gelişimini kaydetmeyi unutma", "Kolayca ekleyebilirsin!");
    }

    @Scheduled(cron = "0 0 9 ? * WED", zone = "Europe/Istanbul")
    public void sendWeeklyWednesday09() {
        sendWeeklyNudge("WED_09", "Bebeğinin sağlık verilerini girmeyi unutma", "Hep güncel kalsın!");
    }

    @Scheduled(cron = "0 0 12 ? * SAT", zone = "Europe/Istanbul")
    public void sendWeeklySaturday12() {
        sendWeeklyNudge("SAT_12", "Küçük anlar büyük hatıralara dönüşür", "Bebeğinin ilklerini kaydetmeyi unutma!");
    }

    @Scheduled(cron = "0 0 10 * * ?", zone = "Europe/Istanbul")
    public void sendThreeMonthRecapNudge() {
        try {
            ZoneId zone = ZoneId.of("Europe/Istanbul");
            LocalDate today = LocalDate.now(zone);

            LocalDate targetDate = today.minusMonths(3);
            LocalDateTime startOfDay = targetDate.atStartOfDay();
            LocalDateTime endOfDay = targetDate.atTime(23, 59, 59, 999_999_999);

            List<Baby> dueBabies = babyRepository.findByCreatedAtBetween(startOfDay, endOfDay);

            for (Baby baby : dueBabies) {
                if (baby == null || baby.getUser() == null) continue;

                User user = baby.getUser();
                String title = "Harika Haber! " + baby.getName() + " ile 3 Ayı Geride Bıraktınız!";
                String body = "Bebeğinin bu süredeki uyku, beslenme ve gelişim özetini incelemek için hemen tıkla.";
                String slotKey = "RECAP_3_MONTHS_" + baby.getId();

                Notification notification = new Notification();
                notification.setUser(user);
                notification.setTitle(title);
                notification.setBody(body);
                notification.setType("QUARTERLY_RECAP");
                notification.setData("{\"sourceType\":\"QUARTERLY_RECAP\",\"babyId\":" + baby.getId() + ",\"months\":3}");
                notification.setSourceType("QUARTERLY_RECAP");
                notification.setSourceId(baby.getId());
                notification.setSourceKey(slotKey);
                notification.setRead(false);

                boolean inserted;
                try {
                    notificationRepository.save(notification);
                    inserted = true;
                } catch (DataIntegrityViolationException ex) {
                    inserted = false;
                    logger.debug("3-month recap nudge already exists for babyId={}", baby.getId());
                }

                if (!inserted) {
                    continue;
                }

                List<DeviceToken> tokens = deviceTokenRepository.findByUser_IdAndActiveTrue(user.getId());
                List<String> playerIds = tokens.stream().map(DeviceToken::getToken).toList();
                if (playerIds.isEmpty()) {
                    logger.info("Skipping recap push because userId={} has no active device token", user.getId());
                    continue;
                }

                pushNotificationService.sendToPlayerIds(playerIds, notification.getTitle(), notification.getBody(), notification.getData());
            }
        } catch (Exception ex) {
            logger.error("Failed to process 3-month recap notifications", ex);
        }
    }
    private void sendWeeklyNudge(String slotKey, String title, String body) {
        try {
            ZoneId zone = ZoneId.of("Europe/Istanbul");
            LocalDate now = LocalDate.now(zone);
            WeekFields wf = WeekFields.ISO;
            int weekBasedYear = now.get(wf.weekBasedYear());
            int week = now.get(wf.weekOfWeekBasedYear());
            long yearWeek = (weekBasedYear * 100L) + week;

            List<User> users = userRepository.findAll();
            for (User user : users) {
                if (user == null || user.getId() == null) {
                    continue;
                }

                Notification notification = new Notification();
                notification.setUser(user);
                notification.setTitle(title);
                notification.setBody(body);
                notification.setType("WEEKLY_NUDGE");
                notification.setData("{\"sourceType\":\"WEEKLY_NUDGE\",\"slot\":\"" + slotKey + "\"}");
                notification.setSourceType("WEEKLY_NUDGE");
                notification.setSourceId(yearWeek);
                notification.setSourceKey(slotKey);
                notification.setRead(false);

                boolean inserted;
                try {
                    notificationRepository.save(notification);
                    inserted = true;
                } catch (DataIntegrityViolationException ex) {
                    inserted = false;
                    logger.debug("Weekly nudge already exists or could not be inserted for userId={}, slotKey={}, yearWeek={}", user.getId(), slotKey, yearWeek, ex);
                }

                if (!inserted) {
                    continue;
                }

                List<DeviceToken> tokens = deviceTokenRepository.findByUser_IdAndActiveTrue(user.getId());
                List<String> playerIds = tokens.stream().map(DeviceToken::getToken).toList();
                if (playerIds.isEmpty()) {
                    logger.info("Skipping weekly push for notification id={} because userId={} has no active device token", notification.getId(), user.getId());
                    continue;
                }

                pushNotificationService.sendToPlayerIds(playerIds, notification.getTitle(), notification.getBody(), notification.getData());
            }
        } catch (Exception ex) {
            logger.error("Failed to process weekly notification slotKey={}", slotKey, ex);
        }
    }

    private String buildPrefix(EventType type, String key) {
        String kind = (type == EventType.APPOINTMENT) ? "randevunuz" : "hatırlatmanız";

        if ("D-0".equals(key)) {
            return "Bugün gerçekleşecek " + kind;
        }
        if ("D-1".equals(key)) {
            return "Yarın gerçekleşecek " + kind;
        }
        if ("D-2".equals(key)) {
            return "2 gün içinde gerçekleşecek " + kind;
        }
        if ("D-7".equals(key)) {
            return "7 gün içerisinde gerçekleşecek " + kind;
        }
        return "Yaklaşan " + kind;
    }

    private String buildBody(Event event) {
        if (event.getNotes() != null && !event.getNotes().isBlank()) {
            return event.getNotes();
        }

        if (event.getTitle() != null && !event.getTitle().isBlank()) {
            return event.getTitle();
        }

        return "Detayları uygulamada görebilirsin.";
    }

    private String buildData(Event event) {
        String type = event.getEventType() != null ? event.getEventType().name() : "";
        return "{\"sourceType\":\"EVENT\",\"eventId\":" + event.getId() + ",\"eventType\":\"" + type + "\"}";
    }

    private String nullSafe(String value) {
        return value == null ? "" : value;
    }

    private static final class OffsetSpec {
        private final String key;
        private final long offsetMs;

        private OffsetSpec(String key, long offsetMs) {
            this.key = key;
            this.offsetMs = offsetMs;
        }
    }
}
