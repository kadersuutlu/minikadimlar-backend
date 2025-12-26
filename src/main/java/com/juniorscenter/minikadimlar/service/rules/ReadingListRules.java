package com.juniorscenter.minikadimlar.service.rules;

import com.juniorscenter.minikadimlar.core.crosscuttingconcerns.exceptions.types.BusinessException;
import com.juniorscenter.minikadimlar.core.crosscuttingconcerns.exceptions.types.NotFoundException;
import com.juniorscenter.minikadimlar.entity.ReadingList;
import com.juniorscenter.minikadimlar.entity.enums.ContentAudience;
import com.juniorscenter.minikadimlar.repository.ReadingListRepository;
import com.juniorscenter.minikadimlar.service.dtos.responses.content.ReadingListResponse;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReadingListRules {
    private final MessageSource messageSource;
    private final ReadingListRepository readingListRepository;

    public ReadingListRules(MessageSource messageSource, ReadingListRepository readingListRepository) {
        this.messageSource = messageSource;
        this.readingListRepository = readingListRepository;
    }

    public void checkIfAlreadyInReadingList(Long userId, Long contentId) {
        if (readingListRepository.existsByUserIdAndContentId(userId, contentId)) {
            throw new BusinessException(msg("readingList.alreadyExists"));
        }
    }

    public ReadingList checkIfReadingListEntryExists(Long userId, Long contentId) {
        return readingListRepository.findByUserIdAndContentId(userId, contentId)
                .orElseThrow(() -> new NotFoundException(msg("readingList.notFound")));
    }

    public void checkIfNoReadingListForAudience(ContentAudience audience,
                                                List<ReadingListResponse> list) {
        if (list == null || list.isEmpty()) {
            String key = switch (audience) {
                case BABY -> "readingList.noRecordsForBaby";
                case PARENT -> "readingList.noRecordsForParent";
            };
            throw new BusinessException(msg(key));
        }
    }

    private String msg(String key) {
        return messageSource.getMessage(key, null, LocaleContextHolder.getLocale());
    }
}
