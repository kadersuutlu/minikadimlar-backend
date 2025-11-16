package com.juniorscenter.minikadimlar.service.concretes;

import com.juniorscenter.minikadimlar.entity.ReadingList;
import com.juniorscenter.minikadimlar.entity.enums.ContentAudience;
import com.juniorscenter.minikadimlar.repository.ReadingListRepository;
import com.juniorscenter.minikadimlar.service.abstracts.ReadingListService;
import com.juniorscenter.minikadimlar.service.dtos.requests.content.CreateReadingListRequest;
import com.juniorscenter.minikadimlar.service.dtos.requests.content.DeleteReadingListRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.content.ReadingListListResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.content.ReadingListResponse;
import com.juniorscenter.minikadimlar.service.mappers.ReadingListMapper;
import com.juniorscenter.minikadimlar.service.rules.ContentRules;
import com.juniorscenter.minikadimlar.service.rules.ReadingListRules;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReadingListServiceImpl implements ReadingListService {

    private final ReadingListRepository readingListRepository;
    private final ReadingListMapper readingListMapper;
    private final ReadingListRules readingListRules;
    private final ContentRules contentRules;

    public ReadingListServiceImpl(ReadingListRepository readingListRepository,
                                  ReadingListMapper readingListMapper,
                                  ReadingListRules readingListRules,
                                  ContentRules contentRules) {
        this.readingListRepository = readingListRepository;
        this.readingListMapper = readingListMapper;
        this.readingListRules = readingListRules;
        this.contentRules = contentRules;
    }

    @Override
    public ReadingListResponse addContentToReadingList(CreateReadingListRequest request) {
        contentRules.checkIfContentExists(request.contentId());
        readingListRules.checkIfAlreadyInReadingList(request.userId(), request.contentId());

        ReadingList entity = readingListMapper.readingListFromCreateRequest(request);
        ReadingList saved = readingListRepository.save(entity);

        return readingListMapper.toResponse(saved);
    }

    @Override
    public void removeFromReadingList(DeleteReadingListRequest request) {
        ReadingList entity = readingListRules.checkIfReadingListEntryExists(request.userId(), request.contentId());
        readingListRepository.delete(entity);
    }

    @Override
    public ReadingListListResponse getReadingListByAudience(Long userId, ContentAudience audience) {
        List<ReadingList> entities = readingListRepository.findByUserIdAndContentContentAudience(userId, audience);
        List<ReadingListResponse> responses = readingListMapper.toResponseList(entities);
        readingListRules.checkIfNoReadingListForAudience(audience, responses);

        return new ReadingListListResponse(userId, responses);
    }
}
