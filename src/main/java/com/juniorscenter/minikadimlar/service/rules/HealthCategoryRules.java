package com.juniorscenter.minikadimlar.service.rules;

import com.juniorscenter.minikadimlar.core.crosscuttingconcerns.exceptions.types.BusinessException;
import com.juniorscenter.minikadimlar.entity.HealthCategory;
import com.juniorscenter.minikadimlar.repository.HealthCategoryRepository;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;

@Service
public class HealthCategoryRules {
    private final MessageSource messageSource;
    private final HealthCategoryRepository healthCategoryRepository;

    public HealthCategoryRules(MessageSource messageSource, HealthCategoryRepository healthCategoryRepository) {
        this.messageSource = messageSource;
        this.healthCategoryRepository = healthCategoryRepository;
    }

    public HealthCategory getCategoryByNameOrThrow(String name) {
        return healthCategoryRepository.findByName(name)
                .orElseThrow(() -> new BusinessException(msg("healthTracking.category.notFound")));
    }

    private String msg(String key) {
        return messageSource.getMessage(key, null, LocaleContextHolder.getLocale());
    }
}
