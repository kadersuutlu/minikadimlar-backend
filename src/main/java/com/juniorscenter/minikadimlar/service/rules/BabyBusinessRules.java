package com.juniorscenter.minikadimlar.service.rules;

import com.juniorscenter.minikadimlar.core.crosscuttingconcerns.exceptions.types.AuthorizationException;
import com.juniorscenter.minikadimlar.core.crosscuttingconcerns.exceptions.types.NotFoundException;
import com.juniorscenter.minikadimlar.core.crosscuttingconcerns.exceptions.types.BusinessException;
import com.juniorscenter.minikadimlar.core.utils.SecurityService;
import com.juniorscenter.minikadimlar.entity.Baby;
import com.juniorscenter.minikadimlar.entity.User;
import com.juniorscenter.minikadimlar.repository.BabyRepository;
import com.juniorscenter.minikadimlar.repository.UserRepository;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import com.juniorscenter.minikadimlar.service.dtos.requests.baby.UpdateBabyRequest;

@Service
public class BabyBusinessRules {

    private final UserRepository userRepository;
    private final MessageSource messageSource;
    private final BabyRepository repository;
    private final SecurityService securityService;

    public BabyBusinessRules(UserRepository userRepository, MessageSource messageSource, BabyRepository repository, SecurityService securityService) {
        this.userRepository = userRepository;
        this.messageSource = messageSource;
        this.repository = repository;
        this.securityService = securityService;
    }

    public Baby checkIfBabyExists(Long babyId) {
        return repository.findById(babyId)
                .orElseThrow(() -> new NotFoundException(msg("baby.notfound")));
    }

    public User getUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException(msg("user.notfound")));
    }

    public User checkIfUserExists(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException(msg("user.notfound")));
    }

    public void ensureSameUser(Long callerUserId, Long targetUserId) {
        if (callerUserId == null || targetUserId == null || !callerUserId.equals(targetUserId)) {
            throw new AuthorizationException(msg("auth.forbidden"));
        }
    }

    public void ensureBabyOwnership(Long callerUserId, Baby baby) {
        if (baby == null || baby.getId() == null || callerUserId == null || !repository.existsByIdAndUserId(baby.getId(), callerUserId)) {
            throw new AuthorizationException(msg("auth.forbidden"));
        }
    }

    public void ensureUpdatePayloadNotEmpty(UpdateBabyRequest request, MultipartFile photoFile) {
        if (request == null && (photoFile == null || photoFile.isEmpty())) {
            throw new BusinessException(msg("validation.invalid"));
        }
    }

    public void checkOwnershipOfBaby(Baby baby) {
        Long currentUserId = securityService.getAuthenticatedUserId();

        if (baby == null || baby.getId() == null || !repository.existsByIdAndUserId(baby.getId(), currentUserId)) {
            throw new AuthorizationException(msg("baby.notaccess"));
        }
    }

    public Baby checkOwnershipByBabyId(Long babyId) {
        Baby baby = repository.findById(babyId)
                .orElseThrow(() -> new NotFoundException(msg("baby.notfound")));

        checkOwnershipOfBaby(baby);

        return baby;
    }


    /**
     * Geçmişe dönük kayıtlarda tarihin bebeğin doğum gününden önce olmamasını sağlar
     * (bez, büyüme vb. tüm takip kayıtları için ortak kural).
     */
    public void checkDateNotBeforeBirth(Baby baby, java.time.Instant date) {
        if (baby == null || baby.getBirthDate() == null || date == null) {
            return;
        }
        java.time.Instant birthStart = baby.getBirthDate()
                .atStartOfDay(com.juniorscenter.minikadimlar.core.utils.AppTime.ZONE)
                .toInstant();
        if (date.isBefore(birthStart)) {
            throw new BusinessException(msg("tracking.dateBeforeBirth"));
        }
    }

    private String msg(String key) {
        return messageSource.getMessage(key, null, LocaleContextHolder.getLocale());
    }
}
