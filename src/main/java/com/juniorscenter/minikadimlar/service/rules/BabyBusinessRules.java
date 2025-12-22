package com.juniorscenter.minikadimlar.service.rules;

import com.juniorscenter.minikadimlar.core.crosscuttingconcerns.exceptions.types.BusinessException;
import com.juniorscenter.minikadimlar.entity.Baby;
import com.juniorscenter.minikadimlar.entity.User;
import com.juniorscenter.minikadimlar.repository.BabyRepository;
import com.juniorscenter.minikadimlar.repository.UserRepository;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;

@Service
public class BabyBusinessRules {

    private final UserRepository userRepository;
    private final MessageSource messageSource;
    private final BabyRepository repository;

    public BabyBusinessRules(UserRepository userRepository, MessageSource messageSource, BabyRepository repository) {
        this.userRepository = userRepository;
        this.messageSource = messageSource;
        this.repository = repository;
    }

    public Baby checkIfBabyExists(Long babyId) {
        return repository.findById(babyId)
                .orElseThrow(() -> new com.juniorscenter.minikadimlar.core.crosscuttingconcerns.exceptions.types.NotFoundException(msg("baby.notfound")));
    }

    public User getUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(msg("baby.userId.required")));
    }

    public User checkIfUserExists(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(msg("baby.userId.required")));
    }

    private String msg(String key) {
        return messageSource.getMessage(key, null, LocaleContextHolder.getLocale());
    }
}
