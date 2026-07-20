package com.juniorscenter.minikadimlar.service.rules;

import com.juniorscenter.minikadimlar.core.crosscuttingconcerns.exceptions.types.AuthorizationException;
import com.juniorscenter.minikadimlar.core.crosscuttingconcerns.exceptions.types.BusinessException;
import com.juniorscenter.minikadimlar.core.crosscuttingconcerns.exceptions.types.NotFoundException;
import com.juniorscenter.minikadimlar.core.utils.SecurityService;
import com.juniorscenter.minikadimlar.entity.Baby;
import com.juniorscenter.minikadimlar.repository.BabyRepository;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;

@Service
public class ChatBusinessRules {

    private final BabyRepository babyRepository;
    private final SecurityService securityService;
    private final MessageSource messageSource;

    public ChatBusinessRules(BabyRepository babyRepository,
                             SecurityService securityService,
                             MessageSource messageSource) {
        this.babyRepository = babyRepository;
        this.securityService = securityService;
        this.messageSource = messageSource;
    }

    public Baby checkOwnershipByBabyId(Long babyId) {
        if (babyId == null) {
            return null;
        }

        Baby baby = babyRepository.findById(babyId)
                .orElseThrow(() -> new NotFoundException(msg("baby.notfound")));

        Long currentUserId = securityService.getAuthenticatedUserId();

        if (!babyRepository.existsByIdAndUserId(baby.getId(), currentUserId)) {
            throw new AuthorizationException(msg("baby.notaccess"));
        }

        return baby;
    }

    private String msg(String key) {
        return messageSource.getMessage(key, null, LocaleContextHolder.getLocale());
    }
}