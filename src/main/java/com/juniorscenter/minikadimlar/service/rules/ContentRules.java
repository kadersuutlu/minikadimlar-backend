package com.juniorscenter.minikadimlar.service.rules;

import com.juniorscenter.minikadimlar.core.crosscuttingconcerns.exceptions.types.BusinessException;
import com.juniorscenter.minikadimlar.entity.Content;
import com.juniorscenter.minikadimlar.repository.ContentRepository;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;

@Service
public class ContentRules {
    private final MessageSource messageSource;
    private final ContentRepository contentRepository;

    public ContentRules(MessageSource messageSource, ContentRepository contentRepository) {
        this.messageSource = messageSource;
        this.contentRepository = contentRepository;
    }

    public Content checkIfContentExists(Long id){
        return contentRepository.findById(id).
                orElseThrow(()-> new BusinessException(msg("content.notFound")));
    }

    private String msg(String key) {
        return messageSource.getMessage(key, null, LocaleContextHolder.getLocale());}
}
