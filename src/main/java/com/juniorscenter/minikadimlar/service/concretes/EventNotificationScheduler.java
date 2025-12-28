package com.juniorscenter.minikadimlar.service.concretes;

import com.juniorscenter.minikadimlar.entity.DeviceToken;
import com.juniorscenter.minikadimlar.entity.Event;
import com.juniorscenter.minikadimlar.entity.Notification;
import com.juniorscenter.minikadimlar.entity.User;
import com.juniorscenter.minikadimlar.entity.enums.EventType;
import com.juniorscenter.minikadimlar.repository.DeviceTokenRepository;
import com.juniorscenter.minikadimlar.repository.EventRepository;
import com.juniorscenter.minikadimlar.repository.NotificationRepository;
import com.juniorscenter.minikadimlar.service.abstracts.PushNotificationService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;

import java.util.Date;
import java.util.List;

@Service
public class EventNotificationScheduler {

    private static final long DAY_MS = 24L * 60L * 60L * 1000L;

    private final EventRepository eventRepository;
    private final NotificationRepository notificationRepository;
    private final DeviceTokenRepository deviceTokenRepository;
    private final PushNotificationService pushNotificationService;

    @Value("${notifications.scheduler.lookback-ms:120000}")
    private long lookBackMs;

    @Value("${notifications.scheduler.lookahead-ms:120000}")
    private long lookAheadMs;

    public EventNotificationScheduler(EventRepository eventRepository,
                                      NotificationRepository notificationRepository,
                                      DeviceTokenRepository deviceTokenRepository,
                                      PushNotificationService pushNotificationService) {
        this.eventRepository = eventRepository;
        this.notificationRepository = notificationRepository;
        this.deviceTokenRepository = deviceTokenRepository;
        this.pushNotificationService = pushNotificationService;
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
                    notification.setBody(event.getNotes());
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
                    }

                    if (!inserted) {
                        continue;
                    }

                    List<DeviceToken> tokens = deviceTokenRepository.findByUser_IdAndActiveTrue(user.getId());
                    List<String> playerIds = tokens.stream().map(DeviceToken::getToken).toList();

                    pushNotificationService.sendToPlayerIds(playerIds, notification.getTitle(), notification.getBody(), notification.getData());
                }
            } catch (Exception ignored) {
            }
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
