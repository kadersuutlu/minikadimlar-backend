package com.juniorscenter.minikadimlar.service.concretes;

import com.juniorscenter.minikadimlar.core.crosscuttingconcerns.exceptions.types.AuthorizationException;
import com.juniorscenter.minikadimlar.core.crosscuttingconcerns.exceptions.types.NotFoundException;
import com.juniorscenter.minikadimlar.core.utils.SecurityService;
import com.juniorscenter.minikadimlar.entity.DeviceToken;
import com.juniorscenter.minikadimlar.entity.Notification;
import com.juniorscenter.minikadimlar.entity.User;
import com.juniorscenter.minikadimlar.repository.DeviceTokenRepository;
import com.juniorscenter.minikadimlar.repository.NotificationRepository;
import com.juniorscenter.minikadimlar.repository.UserRepository;
import com.juniorscenter.minikadimlar.service.abstracts.NotificationService;
import com.juniorscenter.minikadimlar.service.dtos.requests.notification.RegisterDeviceTokenRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.notification.DeviceTokenResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.notification.NotificationListResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.notification.NotificationResponse;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NotificationServiceImpl implements NotificationService {

    private final SecurityService securityService;
    private final UserRepository userRepository;
    private final DeviceTokenRepository deviceTokenRepository;
    private final NotificationRepository notificationRepository;
    private final MessageSource messageSource;

    public NotificationServiceImpl(SecurityService securityService,
                                   UserRepository userRepository,
                                   DeviceTokenRepository deviceTokenRepository,
                                   NotificationRepository notificationRepository,
                                   MessageSource messageSource) {
        this.securityService = securityService;
        this.userRepository = userRepository;
        this.deviceTokenRepository = deviceTokenRepository;
        this.notificationRepository = notificationRepository;
        this.messageSource = messageSource;
    }

    @Override
    public DeviceTokenResponse registerDeviceToken(RegisterDeviceTokenRequest request) {
        Long currentUserId = securityService.getAuthenticatedUserId();
        User user = userRepository.findById(currentUserId)
                .orElseThrow(() -> new NotFoundException(msg("user.notfound")));

        DeviceToken tokenEntity = deviceTokenRepository.findByUser_IdAndToken(currentUserId, request.token())
                .orElseGet(DeviceToken::new);

        tokenEntity.setUser(user);
        tokenEntity.setProvider("onesignal");
        tokenEntity.setToken(request.token());
        tokenEntity.setPlatform(request.platform());
        tokenEntity.setActive(true);
        tokenEntity.setLastSeenAt(LocalDateTime.now());

        DeviceToken saved = deviceTokenRepository.save(tokenEntity);

        return new DeviceTokenResponse(
                saved.getId(),
                saved.getProvider(),
                saved.getToken(),
                saved.getPlatform(),
                saved.isActive(),
                saved.getLastSeenAt()
        );
    }

    @Override
    public NotificationListResponse getNotifications(boolean unreadOnly) {
        Long currentUserId = securityService.getAuthenticatedUserId();

        List<Notification> entities = unreadOnly
                ? notificationRepository.findTop50ByUser_IdAndReadFalseOrderByIdDesc(currentUserId)
                : notificationRepository.findTop50ByUser_IdOrderByIdDesc(currentUserId);

        List<NotificationResponse> data = entities.stream()
                .map(n -> new NotificationResponse(
                        n.getId(),
                        n.getTitle(),
                        n.getBody(),
                        n.getType(),
                        n.getData(),
                        n.isRead(),
                        n.getCreatedAt()
                ))
                .toList();

        return new NotificationListResponse(data);
    }

    @Override
    public NotificationResponse markAsRead(Long notificationId) {
        Long currentUserId = securityService.getAuthenticatedUserId();

        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new NotFoundException(msg("notification.notfound")));

        if (notification.getUser() == null || notification.getUser().getId() == null
                || !notification.getUser().getId().equals(currentUserId)) {
            throw new AuthorizationException(msg("auth.unauthorized"));
        }

        notification.setRead(true);
        Notification saved = notificationRepository.save(notification);

        return new NotificationResponse(
                saved.getId(),
                saved.getTitle(),
                saved.getBody(),
                saved.getType(),
                saved.getData(),
                saved.isRead(),
                saved.getCreatedAt()
        );
    }

    private String msg(String key) {
        return messageSource.getMessage(key, null, LocaleContextHolder.getLocale());
    }
}
