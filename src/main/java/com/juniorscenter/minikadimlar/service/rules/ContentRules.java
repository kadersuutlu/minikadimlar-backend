package com.juniorscenter.minikadimlar.service.rules;

import com.juniorscenter.minikadimlar.core.crosscuttingconcerns.exceptions.types.BusinessException;
import com.juniorscenter.minikadimlar.entity.Content;
import com.juniorscenter.minikadimlar.entity.enums.ContentAudience;
import com.juniorscenter.minikadimlar.repository.ContentRepository;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static java.util.stream.Collectors.toList;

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

    public List<Content> checkIfContentListExists() {
        List<Content> contents = contentRepository.findAll();
        if (contents.isEmpty()) {
            throw new BusinessException(msg("content.notFound"));
        }
        return contents;
    }

    public List<Content> checkIfContentListByAudienceExists(ContentAudience audience) {
        List<Content> contents = contentRepository.findByContentAudience(audience);
        if (contents.isEmpty()) {
            throw new BusinessException(msg("content.notFound.forAudience"));
        }
        return contents;
    }

    public List<Content> checkIfContentListByKeywordExists(String keyword) {
        List<Content> allContents = checkIfContentListExists();

        String key = keyword.toLowerCase();

        List<Content> titleMatches = allContents.stream()
                .filter(c -> c.getTitle() != null && c.getTitle().toLowerCase().contains(key))
                .toList();

        List<Content> summaryMatches = allContents.stream()
                .filter(c -> (c.getSummary() != null && c.getSummary().toLowerCase().contains(key))
                        && !titleMatches.contains(c))
                .toList();

        List<Content> textMatches = allContents.stream()
                .filter(c -> (c.getText() != null && c.getText().toLowerCase().contains(key))
                        && !titleMatches.contains(c)
                        && !summaryMatches.contains(c))
                .toList();

        List<Content> filtered = Stream.of(titleMatches, summaryMatches, textMatches)
                .flatMap(List::stream)
                .toList();

        if (filtered.isEmpty()) {
            throw new BusinessException(msg("content.notFound.forKeyword"));
        }

        return filtered;
    }


    private String msg(String key) {
        return messageSource.getMessage(key, null, LocaleContextHolder.getLocale());}
}
